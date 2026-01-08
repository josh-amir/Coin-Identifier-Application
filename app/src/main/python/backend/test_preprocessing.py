import tensorflow as tf
import numpy as np
from PIL import Image, ImageOps
from tensorflow.keras.applications.efficientnet import preprocess_input
import pathlib
import os
import sys

# Change to script directory
script_dir = pathlib.Path(__file__).parent.absolute()
os.chdir(script_dir)
print(f"📁 Working directory: {os.getcwd()}")

# ---------------- CONFIG ----------------
IMAGE_SIZE = (448, 448)

# Auto-detect model and class files
import os

# Find model file (.keras or .h5)
MODEL_PATH = None
for ext in ["coin_model.keras", "coin_model.h5", "model.keras", "model.h5"]:
    if os.path.exists(ext):
        MODEL_PATH = ext
        break

if MODEL_PATH is None:
    print("❌ ERROR: Model file not found!")
    print("   Looking for: coin_model.keras, coin_model.h5, model.keras, or model.h5")
    print(f"   Current directory: {os.getcwd()}")
    print(f"   Files in directory: {os.listdir('.')}")
    exit(1)

print(f"✅ Found model: {MODEL_PATH}")

# Find class names file (.npy or .txt)
CLASS_NAMES = None
if os.path.exists("class_names.npy"):
    CLASS_NAMES = np.load("class_names.npy").tolist()
    print(f"✅ Loaded class names from .npy: {CLASS_NAMES}")
elif os.path.exists("class_names.txt"):
    with open("class_names.txt", "r") as f:
        CLASS_NAMES = [line.strip() for line in f if line.strip()]
    print(f"✅ Loaded class names from .txt: {CLASS_NAMES}")
else:
    print("⚠️  WARNING: class_names file not found, using defaults")
    CLASS_NAMES = ["10 Peso", "1 Peso", "20 Peso", "5 Peso"]
    print(f"   Using: {CLASS_NAMES}")

# ---------------- LOAD MODEL ----------------
print(f"📦 Loading model from {MODEL_PATH}...")
model = tf.keras.models.load_model(MODEL_PATH)
print("✅ Model loaded successfully!")

# ---------------- TEST DIFFERENT PREPROCESSING ----------------
def test_preprocessing_methods(image_path):
    """Test different preprocessing approaches to find the right one"""

    image = Image.open(image_path).convert("RGB")
    image = ImageOps.exif_transpose(image)
    image = ImageOps.fit(image, IMAGE_SIZE, method=Image.Resampling.LANCZOS)

    print("=" * 60)
    print(f"Testing image: {image_path}")
    print("=" * 60)

    # Method 1: EfficientNet preprocess_input (your current Python code)
    print("\n1️⃣ EfficientNet preprocess_input (CURRENT):")
    img_array = np.array(image, dtype=np.float32)
    img_efficientnet = preprocess_input(img_array.copy())
    img_efficientnet_batch = np.expand_dims(img_efficientnet, axis=0)

    print(f"   First pixel: {img_efficientnet[0, 0]}")
    print(f"   Value range: [{img_efficientnet.min():.3f}, {img_efficientnet.max():.3f}]")
    print(f"   Mean: {img_efficientnet.mean():.3f}, Std: {img_efficientnet.std():.3f}")

    preds1 = model.predict(img_efficientnet_batch, verbose=0)
    top_idx1 = np.argmax(preds1[0])
    print(f"   ✅ Prediction: {CLASS_NAMES[top_idx1]} ({preds1[0][top_idx1]:.2%})")
    print(f"   Top 3: {', '.join([f'{CLASS_NAMES[i]}({preds1[0][i]:.2%})' for i in np.argsort(preds1[0])[-3:][::-1]])}")

    # Method 2: Simple [0, 1] normalization
    print("\n2️⃣ Simple [0, 1] normalization:")
    img_array = np.array(image, dtype=np.float32)
    img_01 = img_array / 255.0
    img_01_batch = np.expand_dims(img_01, axis=0)

    print(f"   First pixel: {img_01[0, 0]}")
    print(f"   Value range: [{img_01.min():.3f}, {img_01.max():.3f}]")

    preds2 = model.predict(img_01_batch, verbose=0)
    top_idx2 = np.argmax(preds2[0])
    print(f"   Prediction: {CLASS_NAMES[top_idx2]} ({preds2[0][top_idx2]:.2%})")

    # Method 3: [-1, 1] normalization
    print("\n3️⃣ [-1, 1] normalization:")
    img_array = np.array(image, dtype=np.float32)
    img_norm = (img_array / 127.5) - 1.0
    img_norm_batch = np.expand_dims(img_norm, axis=0)

    print(f"   First pixel: {img_norm[0, 0]}")
    print(f"   Value range: [{img_norm.min():.3f}, {img_norm.max():.3f}]")

    preds3 = model.predict(img_norm_batch, verbose=0)
    top_idx3 = np.argmax(preds3[0])
    print(f"   Prediction: {CLASS_NAMES[top_idx3]} ({preds3[0][top_idx3]:.2%})")

    # Method 4: Manual EfficientNet constants
    print("\n4️⃣ Manual EfficientNet (Android approach):")
    img_array = np.array(image, dtype=np.float32)
    MEAN = np.array([123.675, 116.28, 103.53])
    STD = np.array([58.395, 57.12, 57.375])
    img_manual = (img_array - MEAN) / STD
    img_manual_batch = np.expand_dims(img_manual, axis=0)

    print(f"   First pixel: {img_manual[0, 0]}")
    print(f"   Value range: [{img_manual.min():.3f}, {img_manual.max():.3f}]")

    preds4 = model.predict(img_manual_batch, verbose=0)
    top_idx4 = np.argmax(preds4[0])
    print(f"   Prediction: {CLASS_NAMES[top_idx4]} ({preds4[0][top_idx4]:.2%})")

    # Method 5: No preprocessing (raw pixels)
    print("\n5️⃣ No preprocessing (raw [0-255]):")
    img_array = np.array(image, dtype=np.float32)
    img_raw_batch = np.expand_dims(img_array, axis=0)

    print(f"   First pixel: {img_array[0, 0]}")
    print(f"   Value range: [{img_array.min():.3f}, {img_array.max():.3f}]")

    preds5 = model.predict(img_raw_batch, verbose=0)
    top_idx5 = np.argmax(preds5[0])
    print(f"   Prediction: {CLASS_NAMES[top_idx5]} ({preds5[0][top_idx5]:.2%})")

    print("\n" + "=" * 60)
    print("COMPARISON SUMMARY:")
    print("=" * 60)
    methods = [
        ("EfficientNet preprocess_input", preds1[0][top_idx1], CLASS_NAMES[top_idx1]),
        ("[0, 1] normalization", preds2[0][top_idx2], CLASS_NAMES[top_idx2]),
        ("[-1, 1] normalization", preds3[0][top_idx3], CLASS_NAMES[top_idx3]),
        ("Manual EfficientNet", preds4[0][top_idx4], CLASS_NAMES[top_idx4]),
        ("Raw [0-255]", preds5[0][top_idx5], CLASS_NAMES[top_idx5])
    ]

    for method, conf, pred in methods:
        print(f"{method:30s}: {pred:10s} ({conf:.2%})")

    best_method = max(methods, key=lambda x: x[1])
    print(f"\n🏆 BEST METHOD: {best_method[0]} with {best_method[1]:.2%} confidence")
    print("\n⚠️  Use the preprocessing method with the HIGHEST confidence for your Android app!")

# ---------------- RUN TESTS ----------------
# Find test images folder
test_folder = None
for folder_name in ["test_images", "test", "images", "samples"]:
    if os.path.exists(folder_name):
        test_folder = pathlib.Path(folder_name)
        break

if test_folder is None:
    print("\n❌ ERROR: Test images folder not found!")
    print("   Looking for folders: test_images, test, images, or samples")
    print(f"   Current directory: {os.getcwd()}")
    print("\n💡 SOLUTION:")
    print("   1. Create a 'test_images' folder in the same directory as this script")
    print("   2. Add some coin images (.jpg, .jpeg, or .png)")
    print("   3. Run the script again")
    exit(1)

# Check if folder has images
image_files = list(test_folder.glob("*.jpg")) + list(test_folder.glob("*.jpeg")) + list(test_folder.glob("*.png"))
if not image_files:
    print(f"\n❌ ERROR: No images found in {test_folder}/")
    print("   Please add some .jpg, .jpeg, or .png images to the folder")
    exit(1)

print(f"\n✅ Found {len(image_files)} test images in {test_folder}/")

print("\n" + "=" * 60)
print("🔬 PREPROCESSING DIAGNOSTIC TOOL")
print("This will test 5 different preprocessing methods on your images")
print("=" * 60)

for image_path in image_files:
    test_preprocessing_methods(str(image_path))
    print("\n\n")