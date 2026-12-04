package com.example.chagok.config.jwt;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// 요청에 담긴 JWT를 검사하고 인증 정보를 등록
public class JwtFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final AuthenticationEntryPoint authenticationEntryPoint;

    public JwtFilter(
            JwtProvider jwtProvider,
            AuthenticationEntryPoint authenticationEntryPoint) {

        this.jwtProvider = jwtProvider;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Authorization 헤더 읽기
        String authorization =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        // 2. 헤더가 없으면 다음 필터에서 접근 권한을 판단 (토큰 없어도 로그인,회원가입은 가능)
        if (authorization == null) {
            filterChain.doFilter(request, response);
            return;
        }
        // 토큰 사용자 확인, 사용자 등록
        try {
            // 3. Bearer 인증 형식을 확인
            if (!authorization.regionMatches(
                    true, 0, "Bearer ", 0, 7)) {
                throw new BadCredentialsException(
                        "Bearer 인증 형식이 필요합니다.");
            }

            // 4. Bearer 뒤에 있는 토큰 문자열 꺼내기 -> 토큰
            String token = authorization.substring(7).trim();

            // 5. 토큰의 서명·만료·사용자 정보를 검증
            if (!jwtProvider.validateToken(token)) {
                throw new BadCredentialsException("유효하지 않은 토큰입니다.");
            }

            // 6. 토큰에서 사용자 ID와 권한을 추출
            Long id = jwtProvider.getId(token);
            String role = jwtProvider.getRole(token);

            // 7. 로그인 사용자 정보를 생성
            LoginUser loginUser = new LoginUser(id, role);

            // 8. Spring Security가 사용할 인증정보를 생성
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            loginUser,
                            null,
                            List.of(new SimpleGrantedAuthority(role)));

            // 9. 현재 요청의 인증 정보로 등록
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

        } catch (JwtException
                | IllegalArgumentException
                | AuthenticationException exception) {

            SecurityContextHolder.clearContext();

            // JWT 검증 실패를 공통 401 응답으로 처리합니다.
            authenticationEntryPoint.commence(
                    request, response,
                    new BadCredentialsException(
                            "유효하지 않은 인증 정보입니다.", exception));
            return;
        }

        // 10. 인증 정보 등록 후 다음 필터로 전달합니다.
        filterChain.doFilter(request, response);
    }
}