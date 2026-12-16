# UMCine 백엔드 배포 (EC2 + RDS)

`{...}`는 본인 값으로 바꿔요. 비밀번호, JWT 키, `.pem` 파일은 저장소에 넣지 않아요.

## 0. 비용 확인
AWS 결제 콘솔에서 크레딧/Free Tier를 확인하고 예산 알림을 먼저 만들어요. 리전은 서울(ap-northeast-2)로 통일해요.

## 1. EC2 만들기
- Amazon Linux 2023, 작은 인스턴스(Free Tier 표시 확인), 퍼블릭 IP 자동 할당
- 키 페어(.pem)를 만들어 `C:\Users\user\.ssh\`에 저장
- 보안 그룹 인바운드: SSH 22 = 내 IP, TCP 3000 = 0.0.0.0/0 (Vercel 서버가 접속해야 해요)

## 2. RDS 만들기
- MySQL 8.4, 작은 인스턴스, EC2와 같은 VPC, **퍼블릭 액세스 아니요**
- "EC2 컴퓨팅 리소스에 연결"을 선택하면 3306 보안 그룹이 자동으로 구성돼요
- 마스터 사용자 비밀번호를 기록하고, 생성 후 엔드포인트를 확인

## 3. 빌드와 복사 (내 PC, PowerShell)
```powershell
Set-Location C:\Users\user\11th-PE-Web\zambok\week10\backend
```
```powershell
pnpm test; pnpm test:e2e; pnpm build
```
```powershell
icacls "$HOME\.ssh\{KEY_FILE}.pem" /inheritance:r /grant:r "$($env:USERNAME):R"
```
```powershell
ssh -i "$HOME\.ssh\{KEY_FILE}.pem" ec2-user@{EC2_PUBLIC_IP} "mkdir -p movie-app"
```
```powershell
scp -i "$HOME\.ssh\{KEY_FILE}.pem" -r dist package.json pnpm-lock.yaml pnpm-workspace.yaml sql/schema.sql ec2-user@{EC2_PUBLIC_IP}:movie-app/
```

## 4. DB 준비 (EC2 안)
```powershell
ssh -i "$HOME\.ssh\{KEY_FILE}.pem" ec2-user@{EC2_PUBLIC_IP}
```
```bash
sudo dnf install -y mariadb105
cd ~/movie-app
curl -O https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem
mysql -h {RDS_ENDPOINT} -u admin -p --ssl-ca=global-bundle.pem --ssl-verify-server-cert
```
MySQL 프롬프트에서 실행해요. `{DB_PASSWORD}`는 새 비밀번호예요.
```sql
CREATE DATABASE movie_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'movie_app'@'%' IDENTIFIED BY '{DB_PASSWORD}';
GRANT SELECT, INSERT, UPDATE, DELETE ON movie_db.* TO 'movie_app'@'%';
USE movie_db;
SOURCE schema.sql;
SHOW TABLES;
EXIT;
```

## 5. 실행 (EC2 안)
```bash
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.40.3/install.sh | bash
source ~/.bashrc
nvm install 24
npm install -g pnpm@12.4.2
cd ~/movie-app
pnpm install --prod --frozen-lockfile
openssl rand -base64 48   # 출력값을 JWT_SECRET에 사용
nano .env.production
```
```
NODE_ENV=production
PORT=3000
DB_HOST={RDS_ENDPOINT}
DB_PORT=3306
DB_SSL=true
DB_NAME=movie_db
DB_USER=movie_app
DB_PASSWORD={DB_PASSWORD}
JWT_SECRET={위에서_만든_값}
JWT_ACCESS_EXPIRATION=3600
FRONTEND_ORIGIN={프론트_주소, 배포 전이면 http://localhost:3001}
```
```bash
chmod 600 .env.production
NODE_ENV=production nohup node dist/main.js > ~/movie-app.log 2>&1 &
tail -n 30 ~/movie-app.log
curl -i http://localhost:3000/swagger-ui
exit
```

## 6. 외부에서 점검
SSH를 닫은 뒤 `http://{EC2_PUBLIC_IP}:3000/swagger-ui`를 열고 순서대로 확인해요.
1. `POST /members` 201
2. `POST /auth/login` 200
3. `GET /members/me` 토큰 없이 401, 토큰 넣고 200
4. `POST /ratings` 후 `GET /members/{memberId}/ratings`
5. `POST /favorites` 후 `GET /favorites/{movieId}`, `GET /favorites`
6. 중복 등록 409

캡처할 때 토큰과 비밀번호는 가려요. HTTP 통신은 암호화되지 않으니 평소 쓰는 비밀번호는 쓰지 않아요.

## 7. 정리 (캡처를 마친 뒤)
EC2와 RDS를 중지하거나 삭제해요. 중지해도 스토리지와 퍼블릭 IPv4 등의 비용이 남을 수 있고, 중지한 RDS는 7일 뒤 자동으로 다시 시작돼요. 남은 스냅샷도 확인해요.
