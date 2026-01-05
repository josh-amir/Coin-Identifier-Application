@echo off
echo Installing all dependencies...
pip install -r requirements.txt

echo Starting Coin Identifier Server...
cd /d "C:\Users\MerAndreas\Documents\GitHub\Coin-Identifier-Application\app\src\main\python"
uvicorn server:app --host 0.0.0.0 --port 8000 --reload
pause