import tensorflow as tf
import numpy as np
import pathlib
from PIL import Image

print("="*60)
print("DIAGNOSTIC TOOL - COIN CLASSIFIER")
print("="*60)

# ------------------- CONFIG -------------------
MODEL_PATH = "coin_model.keras"
DATASET_PATH = "coinsdataset"
IMAGE_SIZE = (224, 224)

# ------------------- CHECK 1: MODEL EXISTS -------------------
print("\n1. Checking if model file exists...")
model_path = pathlib.Path(MODEL_PATH)
if model_path.exists():
    size_mb = model_path.stat().st_size / (1024 * 1024)
    print(f"   ✓ Model found: {MODEL_PATH} ({size_mb:.1f} MB)")
    if size_mb < 5:
        print("   ⚠️  WARNING: Model file is very small - might be corrupted")
else:
    print(f"   ❌ Model not found: {MODEL_PATH}")
    print("   You need to train the model first!")
    exit(1)

# ------------------- CHECK 2: LOAD MODEL -------------------
print("\n2. Loading model...")
try:
    model = tf.keras.models.load_model(MODEL_PATH)
    print("   ✓ Model loaded successfully")
except Exception as e:
    print(f"   ❌ Failed to load model: {e}")
    exit(1)

# ------------------- CHECK 3: MODEL ARCHITECTURE -------------------
print("\n3. Checking model architecture...")
print(f"   Total layers: {len(model.layers)}")
print(f"   Total parameters: {model.count_params():,}")
trainable = sum(p.numpy().size for p in model.trainable_weights)
print(f"   Trainable parameters: {trainable:,}")

# ------------------- CHECK 4: LOAD TRAINING DATA -------------------
print("\n4. Loading training dataset...")
data_dir = pathlib.Path(DATASET_PATH)
if not data_dir.exists():
    print(f"   ❌ Dataset not found: {DATASET_PATH}")
    exit(1)

try:
    train_ds = tf.keras.utils.image_dataset_from_directory(
        data_dir,
        validation_split=0.2,
        subset="training",
        seed=123,
        image_size=IMAGE_SIZE,
        batch_size=16
    )
    class_names = train_ds.class_names
    print(f"   ✓ Dataset loaded: {len(class_names)} classes")
    print(f"   Classes: {class_names}")
except Exception as e:
    print(f"   ❌ Failed to load dataset: {e}")
    exit(1)

# ------------------- CHECK 5: EVALUATE ON TRAINING DATA -------------------
print("\n5. Evaluating model on training data...")
try:
    loss, accuracy = model.evaluate(train_ds.take(20), verbose=0)
    print(f"   Training accuracy: {accuracy*100:.2f}%")

    if accuracy < 0.30:
        print("   ❌ CRITICAL: Model is performing at chance level!")
        print("   The model never learned during training.")
    elif accuracy < 0.60:
        print("   ⚠️  Low accuracy - model learned poorly")
    elif accuracy < 0.80:
        print("   ✓ Moderate accuracy")
    else:
        print("   ✓ Good accuracy!")
except Exception as e:
    print(f"   ❌ Evaluation failed: {e}")

# ------------------- CHECK 6: PREDICTION DIVERSITY -------------------
print("\n6. Checking prediction diversity...")
print("   Testing on 10 training images...")

predictions_list = []
labels_list = []

for images, labels in train_ds.take(1):
    preds = model.predict(images[:10], verbose=0)
    predictions_list = preds
    labels_list = labels[:10]
    break

print(f"\n   First 5 predictions:")
for i in range(min(5, len(predictions_list))):
    pred_class = np.argmax(predictions_list[i])
    confidence = np.max(predictions_list[i])
    actual = labels_list[i]

    print(f"   Image {i+1}: Pred={class_names[pred_class]} ({confidence*100:.1f}%), "
          f"Actual={class_names[actual]}")
    print(f"           Raw: {predictions_list[i]}")

# Check if all predictions are identical
all_identical = True
first_pred = predictions_list[0]
for pred in predictions_list[1:]:
    if not np.allclose(pred, first_pred, atol=0.01):
        all_identical = False
        break

if all_identical:
    print("\n   ❌ CRITICAL: All predictions are IDENTICAL!")
    print("   This means the model is completely broken.")
    print("   The model outputs the same values regardless of input.")
else:
    print("\n   ✓ Predictions are diverse")

# Calculate prediction variance
pred_variance = np.var(predictions_list, axis=0).mean()
print(f"   Prediction variance: {pred_variance:.6f}")
if pred_variance < 0.001:
    print("   ❌ Variance too low - predictions barely differ")
else:
    print("   ✓ Good variance")

# ------------------- CHECK 7: TEST IMAGE PREPROCESSING -------------------
print("\n7. Checking test image preprocessing...")
test_dir = pathlib.Path("test_images")
if test_dir.exists():
    test_images = list(test_dir.glob("*.jpg")) + list(test_dir.glob("*.png"))
    if test_images:
        print(f"   Found {len(test_images)} test images")

        # Load and check first test image
        test_img_path = test_images[0]
        img = Image.open(test_img_path).convert("RGB")
        img = img.resize(IMAGE_SIZE)
        img_array = np.array(img)

        print(f"   Test image shape: {img_array.shape}")
        print(f"   Pixel value range: [{img_array.min()}, {img_array.max()}]")

        # Check if preprocessing matches training
        if img_array.max() > 1.0:
            print("   ✓ Test images in [0, 255] range")
        else:
            print("   ⚠️  Test images already normalized - might cause issues")

        # Test prediction
        img_batch = np.expand_dims(img_array, 0)
        pred = model.predict(img_batch, verbose=0)[0]
        print(f"   Prediction on test image: {pred}")
        print(f"   Predicted class: {class_names[np.argmax(pred)]} ({np.max(pred)*100:.1f}%)")
    else:
        print("   ⚠️  No test images found")
else:
    print("   ⚠️  test_images folder not found")

# ------------------- SUMMARY -------------------
print("\n" + "="*60)
print("DIAGNOSIS SUMMARY")
print("="*60)

issues = []
if accuracy < 0.30:
    issues.append("Model never learned (accuracy ~25%)")
if all_identical:
    issues.append("Model outputs identical predictions")
if pred_variance < 0.001:
    issues.append("Prediction variance too low")

if issues:
    print("\n❌ CRITICAL ISSUES FOUND:")
    for issue in issues:
        print(f"   • {issue}")

    print("\n🔧 RECOMMENDED ACTIONS:")
    print("   1. Check the training script output - did accuracy increase?")
    print("   2. Verify training completed without errors")
    print("   3. Check if dataset loaded correctly (all 4 classes)")
    print("   4. Delete the model file and retrain from scratch")
    print("   5. Share the FULL training output for debugging")
else:
    print("\n✅ Model appears healthy!")
    print("   If test predictions are still wrong, the issue is likely:")
    print("   • Test images very different from training images")
    print("   • Background mismatch between train and test")

print("="*60)