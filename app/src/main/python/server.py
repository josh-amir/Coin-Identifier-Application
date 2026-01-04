from fastapi import FastAPI, File, UploadFile
from fastapi.middleware.cors import CORSMiddleware
import numpy as np
import cv2
import tensorflow as tf
from io import BytesIO
from PIL import Image
from PIL import ImageOps

app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # Allow Android
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ---------------- Load TensorFlow Model ----------------
model = tf.keras.models.load_model("coin_model.keras")   # <-- your trained model
CLASS_NAMES = ["1 Peso", "5 Peso", "10 Peso", "20 Peso"]


def preprocess_image(image_bytes):
    image = Image.open(BytesIO(image_bytes)).convert("RGB")
    image = ImageOps.exif_transpose(image)
    image = image.resize((224, 224))
    img_array = np.array(image) / 255.0
    img_array = np.expand_dims(img_array, axis=0)
    return img_array


@app.post("/predict")
async def predict_coin(file: UploadFile = File(...)):
    img_bytes = await file.read()
    img = preprocess_image(img_bytes)

    preds = model.predict(img)
    class_id = np.argmax(preds[0])
    confidence = float(np.max(preds[0]))

    return {
        "coin_type": CLASS_NAMES[class_id],
        "confidence": confidence
    }


@app.get("/")
def home():
    return {"status": "TensorFlow Coin API Running"}
