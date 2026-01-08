# Script to Pull Missing Assets from Repository

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Pulling Missing ML Model Assets" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$projectPath = "C:\Documents\GitHub\Coin-Identifier-Application"
$assetsPath = "$projectPath\app\src\main\assets"

Write-Host "1. Checking project directory..." -ForegroundColor Yellow
if (Test-Path $projectPath) {
    Write-Host "   ✓ Project directory found" -ForegroundColor Green
} else {
    Write-Host "   ✗ Project directory not found!" -ForegroundColor Red
    exit
}

Write-Host ""
Write-Host "2. Creating assets directory if missing..." -ForegroundColor Yellow
if (-not (Test-Path $assetsPath)) {
    New-Item -ItemType Directory -Path $assetsPath -Force | Out-Null
    Write-Host "   ✓ Assets directory created" -ForegroundColor Green
} else {
    Write-Host "   ✓ Assets directory already exists" -ForegroundColor Green
}

Write-Host ""
Write-Host "3. Pulling files from repository..." -ForegroundColor Yellow
Set-Location $projectPath

# Try to pull from git
try {
    git fetch origin main
    git checkout origin/main -- app/src/main/assets/class_names.txt
    git checkout origin/main -- app/src/main/assets/coin_model_fixed.tflite
    Write-Host "   ✓ Git checkout completed" -ForegroundColor Green
} catch {
    Write-Host "   ! Git checkout failed, trying alternative method..." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "4. Verifying files..." -ForegroundColor Yellow

$classNames = Test-Path "$assetsPath\class_names.txt"
$model = Test-Path "$assetsPath\coin_model_fixed.tflite"

if ($classNames) {
    Write-Host "   ✓ class_names.txt found" -ForegroundColor Green
} else {
    Write-Host "   ✗ class_names.txt MISSING" -ForegroundColor Red
}

if ($model) {
    Write-Host "   ✓ coin_model_fixed.tflite found" -ForegroundColor Green
    $size = (Get-Item "$assetsPath\coin_model_fixed.tflite").Length / 1MB
    Write-Host "     Model size: $([math]::Round($size, 2)) MB" -ForegroundColor Cyan
} else {
    Write-Host "   ✗ coin_model_fixed.tflite MISSING" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan

if ($classNames -and $model) {
    Write-Host "  SUCCESS! All assets are present." -ForegroundColor Green
    Write-Host "  You can now sync your Android Studio project." -ForegroundColor Green
} else {
    Write-Host "  FILES STILL MISSING!" -ForegroundColor Red
    Write-Host ""
    Write-Host "  Manual steps required:" -ForegroundColor Yellow
    Write-Host "  1. Go to your GitHub repository" -ForegroundColor White
    Write-Host "  2. Navigate to app/src/main/assets/" -ForegroundColor White
    Write-Host "  3. Download both files manually" -ForegroundColor White
    Write-Host "  4. Place them in: $assetsPath" -ForegroundColor White
}

Write-Host "========================================" -ForegroundColor Cyan

