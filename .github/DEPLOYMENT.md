# GitHub Actions CI/CD Setup

## Required GitHub Secrets

Để workflow hoạt động, bạn cần setup các secrets sau trong GitHub repository:

1. **SSH_HOST**: IP address hoặc hostname của server (ví dụ: `160.250.186.99`)
2. **SSH_USERNAME**: Username để SSH vào server (ví dụ: `root`)
3. **SSH_PASSWORD**: Password để SSH vào server

## Cách setup GitHub Secrets

1. Vào repository trên GitHub: `https://github.com/FunnyCodeEdu/SEHUB-backend`
2. Click vào **Settings** → **Secrets and variables** → **Actions**
3. Click **New repository secret**
4. Thêm từng secret:
   - Name: `SSH_HOST`, Value: IP của server
   - Name: `SSH_USERNAME`, Value: Username SSH
   - Name: `SSH_PASSWORD`, Value: Password SSH

## Workflow Triggers

Workflow sẽ tự động chạy khi:
- Push code lên branch `master`
- Manual trigger từ GitHub Actions tab (workflow_dispatch)

## Deployment Process

1. ✅ Checkout code từ repository
2. ✅ Setup JDK 21
3. ✅ Build với Maven (`mvn clean package -DskipTests`)
4. ✅ Copy jar file về server qua SCP
5. ✅ Move jar vào `/opt/sehub/app.jar`
6. ✅ Restart systemd service `sehub`
7. ✅ Verify service status

## Manual Deployment

Nếu cần deploy manual từ server:

```bash
cd /var/www/SEHUB-backend
git pull origin master
mvn clean package -DskipTests
sudo cp target/Application-0.0.1-SNAPSHOT.jar /opt/sehub/app.jar
sudo systemctl restart sehub
```


