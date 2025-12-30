import tensorflow as tf
import numpy as np
from PIL import Image, ImageOps
from io import BytesIO
import pathlib

# ---------------- CONFIG ----------------
MODEL_PATH = "coin_model.keras"
CLASS_NAMES = ["coin1peso", "coin5peso", "coin10peso", "coin20peso"]  # replace with your detected classes
IMAGE_SIZE = (224, 224)

# ---------------- LOAD MODEL ----------------
# Keras 3 SavedModel format
model = tf.keras.models.load_model(MODEL_PATH)

print("Model loaded successfully!")

# ---------------- IMAGE PREPROCESS FUNCTION ----------------
def preprocess_image(image_path):
    """
    Loads an image from disk and preprocesses it for prediction
    """
    image = Image.open(image_path).convert("RGB")
    image = ImageOps.exif_transpose(image)
    image = image.resize(IMAGE_SIZE)
    img_array = np.array(image) / 255.0
    img_array = np.expand_dims(img_array, axis=0)  # batch dimension
    return img_array

# ---------------- PREDICT FUNCTION ----------------
def predict_coin(image_path):
    img = preprocess_image(image_path)
    preds = model.predict(img)
    class_id = np.argmax(preds[0])
    confidence = float(np.max(preds[0]))
    return {
        "coin_type": CLASS_NAMES[class_id],
        "confidence": round(confidence, 2)
    }

# ---------------- TESTING ----------------
if __name__ == "__main__":
    # Example test image path
    test_image_path = "test_images/coin1.jpg"  # replace with your test image

    result = predict_coin(test_image_path)
    print(f"Predicted Coin: {result['coin_type']}, Confidence: {result['confidence']}")
