import requests
from PIL import Image

base_url = "http://localhost:8000"

# Test home endpoint
print("Testing / endpoint...")
response = requests.get(base_url)
print(f"Status: {response.status_code}")
print(f"Response: {response.json()}\n")

# Test health endpoint
print("Testing /health endpoint...")
response = requests.get(f"{base_url}/health")
print(f"Status: {response.status_code}")
print(f"Response: {response.json()}\n")

# Test predict endpoint
print("Testing /predict endpoint...")
# Create a test image first

img = Image.new('RGB', (448, 448), color='red')
img.save('test_coin.jpg')

with open('test_coin.jpg', 'rb') as f:
    files = {'file': f}
    response = requests.post(f"{base_url}/predict", files=files)
    print(f"Status: {response.status_code}")
    print(f"Response: {response.json()}")