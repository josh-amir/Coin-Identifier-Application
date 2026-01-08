import tensorflow as tf
import numpy as np
from PIL import Image, ImageOps
import pathlib

print("="*60)
print("TFLITE CONVERSION FIX")
print("="*60)

# Load the Keras model
print("\n📦 Loading Keras model...")
model = tf.keras.models.load_model("coin_model.keras")
print("✅ Keras model loaded")

# Load test image
test_image_path = "test_images/coin1.jpg"
image = Image.open(test_image_path).convert("RGB")
image = ImageOps.exif_transpose(image)
image = ImageOps.fit(image, (448, 448), method=Image.Resampling.LANCZOS)
img_array = np.array(image, dtype=np.float32)
img_batch = np.expand_dims(img_array, axis=0)

# Test Keras model
print("\n🧪 Testing Keras model with RAW [0-255] input...")
keras_pred = model.predict(img_batch, verbose=0)
keras_class = np.argmax(keras_pred[0])
keras_conf = keras_pred[0][keras_class]
print(f"   Keras: Class {keras_class}, Confidence: {keras_conf:.2%}")
print(f"   All probs: {keras_pred[0]}")

# Convert to TFLite with PROPER settings
print("\n🔄 Converting to TFLite...")
converter = tf.lite.TFLiteConverter.from_keras_model(model)

# CRITICAL: Set these options for better conversion
converter.optimizations = []  # No quantization
converter.target_spec.supported_types = []  # Keep float32
converter.experimental_new_converter = True

tflite_model = converter.convert()

# Save the new TFLite model
with open("../../assets/coin_model_fixed.tflite", "wb") as f:
    f.write(tflite_model)
print("✅ TFLite model saved as coin_model_fixed.tflite")

# Test TFLite model
print("\n🧪 Testing TFLite model...")
interpreter = tf.lite.Interpreter(model_content=tflite_model)
interpreter.allocate_tensors()

input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

print(f"   Input shape: {input_details[0]['shape']}")
print(f"   Input dtype: {input_details[0]['dtype']}")
print(f"   Output shape: {output_details[0]['shape']}")
print(f"   Output dtype: {output_details[0]['dtype']}")

# Run inference with TFLite
interpreter.set_tensor(input_details[0]['index'], img_batch)
interpreter.invoke()
tflite_pred = interpreter.get_tensor(output_details[0]['index'])

tflite_class = np.argmax(tflite_pred[0])
tflite_conf = tflite_pred[0][tflite_class]

print(f"\n   TFLite: Class {tflite_class}, Confidence: {tflite_conf:.2%}")
print(f"   All probs: {tflite_pred[0]}")

# Compare results
print("\n" + "="*60)
print("COMPARISON:")
print("="*60)
print(f"Keras confidence:  {keras_conf:.2%}")
print(f"TFLite confidence: {tflite_conf:.2%}")
print(f"Difference: {abs(keras_conf - tflite_conf):.2%}")

if abs(keras_conf - tflite_conf) < 0.01:
    print("\n✅ SUCCESS! TFLite model matches Keras model!")
    print("   Replace your coin_model.tflite with coin_model_fixed.tflite")
else:
    print("\n⚠️  WARNING: TFLite model differs from Keras model")
    print("   There may be a conversion issue")

# Test with multiple images
print("\n" + "="*60)
print("TESTING WITH MULTIPLE IMAGES:")
print("="*60)

test_folder = pathlib.Path("test_images")
for img_path in list(test_folder.glob("*.jpg"))[:3]:
    image = Image.open(str(img_path)).convert("RGB")
    image = ImageOps.exif_transpose(image)
    image = ImageOps.fit(image, (448, 448), method=Image.Resampling.LANCZOS)
    img_array = np.array(image, dtype=np.float32)
    img_batch = np.expand_dims(img_array, axis=0)

    # Keras
    keras_pred = model.predict(img_batch, verbose=0)
    keras_conf = np.max(keras_pred[0])

    # TFLite
    interpreter.set_tensor(input_details[0]['index'], img_batch)
    interpreter.invoke()
    tflite_pred = interpreter.get_tensor(output_details[0]['index'])
    tflite_conf = np.max(tflite_pred[0])

    print(f"\n{img_path.name}:")
    print(f"  Keras:  {keras_conf:.2%}")
    print(f"  TFLite: {tflite_conf:.2%}")

print("\n" + "="*60)
print("If TFLite confidence is consistently high (>90%),")
print("replace your Android app's coin_model.tflite file!")
print("="*60)