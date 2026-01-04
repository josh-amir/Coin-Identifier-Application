import tensorflow as tf
import numpy as np
from PIL import Image, ImageOps
from tensorflow.keras.applications.efficientnet import preprocess_input
import pathlib

# ---------------- CONFIG ----------------
MODEL_PATH = "coin_model.keras"
IMAGE_SIZE = (448, 448)

# IMPORTANT: load class order from training
CLASS_NAMES = np.load("class_names.npy").tolist()

# ---------------- LOAD MODEL ----------------
model = tf.keras.models.load_model(MODEL_PATH)
print("Model loaded successfully!")

# ---------------- IMAGE PREPROCESS ----------------
def preprocess_image(image_path):
    image = Image.open(image_path).convert("RGB")
    image = ImageOps.exif_transpose(image)

    # preserve aspect ratio
    image = ImageOps.fit(image, IMAGE_SIZE, method=Image.Resampling.LANCZOS)

    img_array = np.array(image, dtype=np.float32)
    img_array = preprocess_input(img_array)  # MUST match training
    img_array = np.expand_dims(img_array, axis=0)

    return img_array

# ---------------- PREDICT ----------------
def predict_coin(image_path):
    img = preprocess_image(image_path)
    preds = model.predict_on_batch(img)

    class_id = np.argmax(preds[0])
    confidence = float(preds[0][class_id])

    print(preds)
    return CLASS_NAMES[class_id], confidence

# ---------------- TEST ----------------
test_folder = pathlib.Path("test_images")

for image_path in test_folder.glob("*.*"):
    if image_path.suffix.lower() in [".jpg", ".jpeg", ".png"]:
        coin, conf = predict_coin(str(image_path))
        print(f"{image_path.name} -> Predicted: {coin} | Confidence: {conf:.2f}")
