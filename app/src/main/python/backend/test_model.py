import tensorflow as tf
import numpy as np
from PIL import Image, ImageOps
import pathlib

# ---------------- CONFIG ----------------
MODEL_PATH = "coin_model.keras"
CLASS_NAMES = ["coin1peso", "coin5peso", "coin10peso", "coin20peso"]  # replace with your detected classes
IMAGE_SIZE = (224, 224)

# ---------------- LOAD MODEL ----------------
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
    preds = model.predict(img, verbose=0)
    class_id = np.argmax(preds[0])
    confidence = float(np.max(preds[0]))
    return {
        "coin_type": CLASS_NAMES[class_id],
        "confidence": round(confidence, 2)
    }

# ---------------- TESTING ----------------
if __name__ == "__main__":
    test_folder = pathlib.Path("test_images")

    # iterate through images in folder
    for image_path in test_folder.glob("*.*"):
        if image_path.suffix.lower() not in [".jpg", ".jpeg", ".png"]:
            continue

        result = predict_coin(str(image_path))
        print(f"{image_path.name} -> Predicted: {result['coin_type']} | Confidence: {result['confidence']}")
