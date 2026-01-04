import tensorflow as tf
from tensorflow.keras import layers, models
import pathlib
import numpy as np
from collections import Counter

print("="*60)
print("COIN CLASSIFIER TRAINING - DEBUG MODE")
print("="*60)

# ------------------- CONFIG -------------------
DATASET_PATH = "coinsdataset"
IMAGE_SIZE = (224, 224)
BATCH_SIZE = 16
EPOCHS = 5  # Start with just 5 epochs to test
MODEL_NAME = "coin_model_debug.keras"

# ------------------- LOAD DATASET -------------------
print("\n📁 Loading dataset...")
data_dir = pathlib.Path(DATASET_PATH)

train_ds = tf.keras.utils.image_dataset_from_directory(
    data_dir,
    validation_split=0.2,
    subset="training",
    seed=123,
    image_size=IMAGE_SIZE,
    batch_size=BATCH_SIZE
)

val_ds = tf.keras.utils.image_dataset_from_directory(
    data_dir,
    validation_split=0.2,
    subset="validation",
    seed=123,
    image_size=IMAGE_SIZE,
    batch_size=BATCH_SIZE
)

class_names = train_ds.class_names
print(f"✓ Classes: {class_names}")

# ------------------- VISUALIZE DATA -------------------
print("\n🔍 Checking first batch of data...")
for images, labels in train_ds.take(1):
    print(f"  Batch shape: {images.shape}")
    print(f"  Pixel range: [{images.numpy().min():.1f}, {images.numpy().max():.1f}]")
    print(f"  Labels: {labels.numpy()[:5]}")
    print(f"  Label distribution in batch: {np.bincount(labels.numpy())}")

# ------------------- OPTIMIZE PIPELINE -------------------
train_ds = train_ds.cache().prefetch(buffer_size=tf.data.AUTOTUNE)
val_ds = val_ds.cache().prefetch(buffer_size=tf.data.AUTOTUNE)

# ------------------- SIMPLE MODEL (NO AUGMENTATION FOR DEBUGGING) -------------------
print("\n🏗️  Building SIMPLE model for debugging...")

base_model = tf.keras.applications.EfficientNetB0(
    input_shape=(IMAGE_SIZE[0], IMAGE_SIZE[1], 3),
    include_top=False,
    weights="imagenet"
)
base_model.trainable = False

# SIMPLEST POSSIBLE MODEL - NO AUGMENTATION
model = models.Sequential([
    layers.Rescaling(1./255),  # Only rescaling
    base_model,
    layers.GlobalAveragePooling2D(),
    layers.Dense(128, activation='relu'),
    layers.Dropout(0.3),
    layers.Dense(len(class_names), activation='softmax')
], name="simple_debug_model")

model.compile(
    optimizer=tf.keras.optimizers.Adam(learning_rate=1e-3),
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

print("\n📊 Model summary:")
model.summary()

# ------------------- TEST FORWARD PASS -------------------
print("\n🧪 Testing forward pass...")
for images, labels in train_ds.take(1):
    test_pred = model.predict(images[:3], verbose=0)
    print(f"  Test predictions shape: {test_pred.shape}")
    print(f"  Test predictions:")
    for i in range(3):
        print(f"    Image {i+1}: {test_pred[i]} -> {class_names[np.argmax(test_pred[i])]}")

    # Check if predictions are diverse BEFORE training
    if np.allclose(test_pred[0], test_pred[1], atol=0.01):
        print("  ⚠️  WARNING: Predictions already identical before training!")
    else:
        print("  ✓ Predictions are diverse before training")

# ------------------- TRAIN -------------------
print("\n" + "="*60)
print("🚀 STARTING TRAINING (5 epochs for testing)")
print("="*60)

class DetailedCallback(tf.keras.callbacks.Callback):
    def on_epoch_end(self, epoch, logs=None):
        print(f"\n  Epoch {epoch+1} complete:")
        print(f"    Training accuracy: {logs['accuracy']*100:.2f}%")
        print(f"    Validation accuracy: {logs['val_accuracy']*100:.2f}%")
        print(f"    Training loss: {logs['loss']:.4f}")
        print(f"    Validation loss: {logs['val_loss']:.4f}")

        if logs['accuracy'] < 0.30 and epoch > 0:
            print("    ⚠️  Training accuracy stuck at random!")

history = model.fit(
    train_ds,
    validation_data=val_ds,
    epochs=EPOCHS,
    callbacks=[DetailedCallback()],
    verbose=2  # Show progress bar
)

# ------------------- EVALUATE -------------------
print("\n" + "="*60)
print("📊 EVALUATION AFTER 5 EPOCHS")
print("="*60)

train_loss, train_acc = model.evaluate(train_ds, verbose=0)
val_loss, val_acc = model.evaluate(val_ds, verbose=0)

print(f"\nFinal Training Accuracy:   {train_acc*100:.2f}%")
print(f"Final Validation Accuracy: {val_acc*100:.2f}%")

if train_acc < 0.30:
    print("\n❌ TRAINING FAILED!")
    print("Model accuracy did not improve from random (25%)")
    print("\nPossible causes:")
    print("  1. Learning rate too high/low")
    print("  2. Data preprocessing issue")
    print("  3. Model architecture problem")
    print("  4. Dataset labeling is wrong")
elif train_acc > 0.50:
    print("\n✅ TRAINING WORKING!")
    print("Model is learning - accuracy improved significantly")

# ------------------- CHECK PREDICTIONS -------------------
print("\n🔍 Checking predictions after training...")
for images, labels in train_ds.take(1):
    preds = model.predict(images[:5], verbose=0)

    print("\nPredictions on 5 training images:")
    for i in range(5):
        pred_class = np.argmax(preds[i])
        confidence = np.max(preds[i])
        actual_class = labels[i].numpy()
        match = "✓" if pred_class == actual_class else "✗"

        print(f"  {match} Image {i+1}: {class_names[pred_class]} ({confidence*100:.1f}%) "
              f"[Actual: {class_names[actual_class]}]")
        print(f"         Raw: {preds[i]}")

    # Check diversity
    if np.allclose(preds[0], preds[1], atol=0.01):
        print("\n  ❌ Predictions still identical after training!")
    else:
        print("\n  ✓ Predictions are now diverse!")

# ------------------- SAVE -------------------
model.save(MODEL_NAME)
print(f"\n✓ Debug model saved to {MODEL_NAME}")

print("\n" + "="*60)
print("DEBUG TRAINING COMPLETE")
print("="*60)

if train_acc < 0.30:
    print("\n❌ CRITICAL: Model failed to learn")
    print("\nNext steps:")
    print("1. Check if the dataset images are correct")
    print("2. Verify labels match the images")
    print("3. Try a different model architecture")
    print("4. Share this output for further debugging")
elif train_acc > 0.50:
    print("\n✅ SUCCESS: Model is learning!")
    print("\nNext steps:")
    print("1. Train for full 30+ epochs")
    print("2. Add data augmentation back")
    print("3. Test with your test images")

print("="*60)