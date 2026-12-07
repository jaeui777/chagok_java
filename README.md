# chagok

## 로컬 실행 환경 설정 (.env)

JWT 서명에 쓰는 비밀 값(`JWT_SECRET`)은 git에 올리지 않고, 각자 PC의 `.env` 파일에 둡니다.
`application.properties`는 `jwt.secret=${JWT_SECRET}`로 값을 읽기만 하고, `.env`는 `.gitignore`로 제외되어 있습니다.

> `.env`가 없거나 값이 비어 있으면 서버가 `Could not resolve placeholder 'JWT_SECRET'` 오류로 시작되지 않습니다.

### 1. 비밀 값 만들기

PowerShell에서 아래 명령을 실행하면 32바이트 난수를 Base64로 만든 값이 출력됩니다.

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

- 값은 **Base64 형식, 32바이트 이상**이어야 합니다. 위 명령을 쓰면 조건을 만족합니다.
- 팀원마다 서로 다른 값을 써도 됩니다. 토큰은 각자 띄운 서버가 발급하고 검증합니다.

### 2. `.env` 파일 만들기x

프로젝트 루트(`build.gradle`이 있는 폴더)에 이름이 정확히 **`.env`** 인 파일을 만들고, 1번에서 나온 값을 넣습니다.

```properties
JWT_SECRET=1번에서_출력된_값
```

- 파일 이름은 `.env` 그대로여야 합니다. `JWT_SECRET.env`, `.env.txt`처럼 바꾸면 git에서 제외되지 않고 서버도 읽지 못합니다.
- 값에 따옴표(`"`)를 붙이지 않습니다.
- 메모장으로 만들 경우 인코딩은 **UTF-8**(BOM 없음)로 저장합니다.

PowerShell로 한 번에 만들 수도 있습니다. 프로젝트 루트에서 실행하세요.

```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); "JWT_SECRET=" + [Convert]::ToBase64String($b) | Out-File -Encoding ascii .env
```

### 3. git에서 제외됐는지 확인

```powershell
git check-ignore -v .env
```

`.gitignore:...:.env    .env`처럼 규칙이 출력되면 정상입니다. 아무것도 출력되지 않으면 파일 이름을 다시 확인하세요.
`git status`에 `.env`가 보이면 **커밋하지 말고** 이름과 `.gitignore`부터 확인합니다.

### 4. 서버 실행

`.env`는 서버를 실행하는 폴더 기준으로 읽습니다. VS Code에서 프로젝트 루트 폴더를 열고 실행하면 됩니다.

```powershell
.\gradlew.bat bootRun
```

### 선택 설정

| 키 | 기본값 | 설명 |
|---|---|---|
| `JWT_EXPIRATION_MS` | `3600000` (1시간) | 토큰 유효 시간(밀리초). 필요하면 `.env`에 `JWT_EXPIRATION_MS=7200000`처럼 추가 |

### 주의

- `.env`의 값을 커밋, 메신저, 이슈 등에 붙여 넣지 않습니다. 이 값을 알면 누구든 관리자 토큰을 만들 수 있습니다.
- 값이 외부에 노출됐다면 새 값으로 바꾸고 서버를 다시 시작합니다. 기존에 발급된 토큰은 모두 무효가 됩니다.
- 배포 서버에서는 `.env` 대신 서버의 환경 변수 `JWT_SECRET`으로 넣습니다.
