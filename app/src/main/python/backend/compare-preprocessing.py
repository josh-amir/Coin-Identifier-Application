import tensorflow as tf
import numpy as np
from PIL import Image, ImageOps
import pathlib

"""
This script will help you verify if Android preprocessing matches Python.
You'll need to:
1. Save a test image from Android (already captured)
2. Run this script on that same image
3. Compare the predictions
"""

print("="*60)
print("ANDROID vs PYTHON PREPROCESSING COMPARISON")
print("="*60)

# Load model
model = tf.keras.models.load_model("coin_model.keras")
class_names = np.load("class_names.npy").tolist()

# Function to preprocess exactly like Android should
def preprocess_android_style(image_path):
    """Mimics Android's preprocessing"""
    image = Image.open(image_path).convert("RGB")

    # Android uses EXIF handling
    image = ImageOps.exif_transpose(image)

    # Android's centerCropAndResize
    target_w, target_h = 448, 448
    src_w, src_h = image.size

    scale = max(target_w / src_w, target_h / src_h)
    scaled_w = int(scale * src_w)
    scaled_h = int(scale * src_h)

    scaled = image.resize((scaled_w, scaled_h), Image.Resampling.LANCZOS)

    x = (scaled_w - target_w) // 2
    y = (scaled_h - target_h) // 2
    cropped = scaled.crop((x, y, x + target_w, y + target_h))

    # Convert to numpy array (RAW [0-255])
    img_array = np.array(cropped, dtype=np.float32)

    return img_array, cropped

# Test on your captured images
print("\n📸 Testing on images from Android...")
print("   (These should be the same images you're capturing in the app)")

test_folder = pathlib.Path("test_images")
for img_path in list(test_folder.glob("*.png"))[:3]:
    print(f"\n{'='*60}")
    print(f"Testing: {img_path.name}")
    print(f"{'='*60}")

    img_array, pil_image = preprocess_android_style(str(img_path))

    print(f"📐 Preprocessed shape: {img_array.shape}")
    print(f"📊 Value range: [{img_array.min():.0f}, {img_array.max():.0f}]")
    print(f"🎨 First pixel: {img_array[0, 0]}")
    print(f"📈 Mean: {img_array.mean():.2f}, Std: {img_array.std():.2f}")

    # Test with model
    img_batch = np.expand_dims(img_array, axis=0)
    preds = model.predict(img_batch, verbose=0)

    top_idx = np.argmax(preds[0])
    top_conf = preds[0][top_idx]

    print(f"\n🏆 Prediction: {class_names[top_idx]} ({top_conf:.2%})")
    print(f"📊 All probabilities:")
    for i, (name, prob) in enumerate(zip(class_names, preds[0])):
        print(f"   {name:12s}: {prob:.2%}")

    if top_conf < 0.50:
        print("\n⚠️  LOW CONFIDENCE!")
        print("   This suggests the image quality is poor or doesn't match training data")
        print("   Try:")
        print("   - Better lighting")
        print("   - Clearer focus")
        print("   - Full coin visible")
        print("   - Similar background to training images")

print("\n" + "="*60)
print("ANDROID DEBUGGING INSTRUCTIONS:")
print("="*60)
print("1. Save a test image from your Android camera to:")
print("   test_images/android_test.jpg")
print("2. Run this script again")
print("3. Compare:")
print("   - First pixel values (should match Android log)")
print("   - Predictions (should be 95%+ confidence)")
print("   - If still low, the issue is image quality/lighting")
print("="*60)