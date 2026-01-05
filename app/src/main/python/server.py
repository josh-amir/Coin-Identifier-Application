from fastapi import FastAPI, File, UploadFile
from fastapi.middleware.cors import CORSMiddleware
import numpy as np
import os
import tensorflow as tf
from io import BytesIO
from PIL import Image
from PIL import ImageOps

app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ---------------- Load TensorFlow Model ----------------
model = None

try:
    model = tf.keras.models.load_model("backend/coin_model.keras")
    print("[SUCCESS] Model loaded successfully from backend/coin_model.keras")  # REMOVE EMOJI
except Exception as e:
    print(f"[ERROR] Error loading model: {e}")  # REMOVE EMOJI
    print(f"Current directory: {os.getcwd()}")
    model = None

CLASS_NAMES = ["1 Peso", "5 Peso", "10 Peso", "20 Peso"]

def preprocess_image(image_bytes):
    image = Image.open(BytesIO(image_bytes)).convert("RGB")
    image = ImageOps.exif_transpose(image)
    image = image.resize((448, 448))
    img_array = np.array(image) / 255.0
    img_array = np.expand_dims(img_array, axis=0)
    return img_array

@app.get("/")
def home():
    return {"status": "TensorFlow Coin API Running"}

@app.get("/health")
def health_check():
    return {
        "status": "healthy" if model is not None else "unhealthy",
        "model_loaded": model is not None,
        "model_exists": os.path.exists("backend/coin_model.keras") if model is None else True
    }

@app.post("/predict")
async def predict_coin(file: UploadFile = File(...)):
    if model is None:
        return {
            "error": "Model not loaded",
            "coin_type": "Unknown",
            "confidence": 0.0
        }

    try:
        img_bytes = await file.read()
        img = preprocess_image(img_bytes)

        preds = model.predict(img, verbose=0)

        class_id = np.argmax(preds[0])
        confidence = float(np.max(preds[0]))

        return {
            "coin_type": CLASS_NAMES[class_id],
            "confidence": confidence
        }

    except Exception as e:
        return {
            "error": str(e),
            "coin_type": "Error",
            "confidence": 0.0
        }