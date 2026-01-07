@echo off
echo ===========================================
echo Building Lambda Container Image
echo ===========================================

echo 1. Install AWS CLI if not installed...
where aws >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo AWS CLI not found. Please install from: https://aws.amazon.com/cli/
    pause
    exit /b 1
)

echo 2. Login to ECR...
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com

echo 3. Create ECR repository...
aws ecr create-repository --repository-name coin-identifier --region us-east-1

echo 4. Build Docker image...
docker build -t coin-identifier .

echo 5. Tag image...
docker tag coin-identifier:latest YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/coin-identifier:latest

echo 6. Push to ECR...
docker push YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/coin-identifier:latest

echo 7. Create/Update Lambda function...
echo.
echo Go to AWS Console -> Lambda
echo 1. Create new function
echo 2. Choose "Container image"
echo 3. Browse to your ECR image
echo 4. Set memory: 2048MB, timeout: 30 seconds
echo.
pause