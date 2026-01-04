import tensorflow as tf
from tensorflow.keras import layers, models
import pathlib
import numpy as np
from collections import Counter

print("="*60)
print("COIN CLASSIFIER - UNIVERSAL FIX")
print("="*60)

# ================= CONFIG =================
DATASET_PATH = "coinsdataset"
IMAGE_SIZE = (448, 448)
BATCH_SIZE = 16
EPOCHS = 60
MODEL_NAME = "coin_model.keras"

# ================= LOAD DATASET =================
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
num_classes = len(class_names)
print(f"✓ Classes: {class_names}")
np.save("class_names.npy", class_names)

# ================= CLASS WEIGHTS =================
class_counts = Counter()
for class_index, class_name in enumerate(class_names):
    class_dir = data_dir / class_name
    num_images = len(list(class_dir.glob("*.*")))
    class_counts[class_index] = num_images

total_samples = sum(class_counts.values())
class_weights = {
    class_index: total_samples / (num_classes * count)
    for class_index, count in class_counts.items()
}

print(f"Class weights: {class_weights}")

# ================= OPTIMIZE PIPELINE =================
train_ds = train_ds.cache().prefetch(buffer_size=tf.data.AUTOTUNE)
val_ds = val_ds.cache().prefetch(buffer_size=tf.data.AUTOTUNE)

# ================= DATA AUGMENTATION =================
data_augmentation = tf.keras.Sequential([
    layers.RandomFlip("horizontal_and_vertical"),
    layers.RandomRotation(0.3),
    layers.RandomZoom(0.2),
    layers.RandomContrast(0.2),
    layers.RandomBrightness(0.2),
], name="augmentation")

# ================= BUILD MODEL (SIMPLE, CLEAN APPROACH) =================
print("\n🏗️  Building model...")

# Use MobileNetV2 instead (no built-in preprocessing issues)
inputs = tf.keras.Input(shape=(IMAGE_SIZE[0], IMAGE_SIZE[1], 3))

# Augmentation and rescaling
x = data_augmentation(inputs)
x = layers.Rescaling(1./255)(x)

# Base model - MobileNetV2 works cleanly with simple rescaling
base_model = tf.keras.applications.MobileNetV2(
    include_top=False,
    weights="imagenet",
    input_shape=(IMAGE_SIZE[0], IMAGE_SIZE[1], 3)
)
base_model.trainable = False

# Apply base model
x = base_model(x)

# Classifier head
x = layers.GlobalAveragePooling2D()(x)
x = layers.Dense(256, activation='relu', kernel_regularizer=tf.keras.regularizers.l2(0.01))(x)
x = layers.Dropout(0.4)(x)
x = layers.Dense(128, activation='relu', kernel_regularizer=tf.keras.regularizers.l2(0.01))(x)
x = layers.Dropout(0.3)(x)
outputs = layers.Dense(num_classes, activation='softmax')(x)

model = tf.keras.Model(inputs=inputs, outputs=outputs, name="coin_classifier")

# ================= COMPILE =================
model.compile(
    optimizer=tf.keras.optimizers.Adam(learning_rate=1e-3),
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

print("\n📋 Model Summary:")
model.summary()

trainable_count = sum([tf.size(w).numpy() for w in model.trainable_weights])
print(f"\n✓ Trainable parameters: {trainable_count:,}")

if trainable_count < 10000:
    print("❌ ERROR: Too few trainable parameters!")
    exit(1)

# ================= CALLBACKS =================
early_stop = tf.keras.callbacks.EarlyStopping(
    monitor='val_accuracy',
    patience=10,
    restore_best_weights=True,
    verbose=1
)

reduce_lr = tf.keras.callbacks.ReduceLROnPlateau(
    monitor='val_loss',
    factor=0.5,
    patience=5,
    min_lr=1e-7,
    verbose=1
)

class TrainingMonitor(tf.keras.callbacks.Callback):
    def on_epoch_end(self, epoch, logs=None):
        if epoch == 0:
            print(f"\n  First epoch: Train acc={logs['accuracy']:.3f}, Val acc={logs['val_accuracy']:.3f}")
            if logs['accuracy'] < 0.30:
                print("  ⚠️  Starting accuracy is low, but this is normal for first epoch")
        elif epoch == 4:
            print(f"\n  After 5 epochs: Train acc={logs['accuracy']:.3f}, Val acc={logs['val_accuracy']:.3f}")
            if logs['accuracy'] < 0.35:
                print("  ⚠️  WARNING: Accuracy not improving - model may not be learning!")

# ================= TRAIN PHASE 1 =================
print("\n" + "="*60)
print("PHASE 1: Training (base frozen)")
print("="*60)

history = model.fit(
    train_ds,
    validation_data=val_ds,
    epochs=EPOCHS,
    class_weight=class_weights,
    callbacks=[early_stop, reduce_lr, TrainingMonitor()],
    verbose=1
)

# ================= CHECK IF LEARNING HAPPENED =================
final_train_acc = history.history['accuracy'][-1]
print(f"\n✓ Final training accuracy after phase 1: {final_train_acc*100:.2f}%")

if final_train_acc < 0.40:
    print("\n❌ CRITICAL: Model is not learning!")
    print("Accuracy should be at least 40% by now.")
    print("There may be a fundamental issue with the dataset or setup.")
    print("\nSkipping fine-tuning and saving broken model for inspection...")
    model.save("broken_model.keras")
    exit(1)

# ================= FINE-TUNING =================
print("\n" + "="*60)
print("PHASE 2: Fine-tuning")
print("="*60)

base_model.trainable = True
for layer in base_model.layers[:100]:
    layer.trainable = False

print(f"Unfrozen {sum(1 for l in base_model.layers if l.trainable)} layers")

model.compile(
    optimizer=tf.keras.optimizers.Adam(learning_rate=1e-5),
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

history_fine = model.fit(
    train_ds,
    validation_data=val_ds,
    epochs=30,
    class_weight=class_weights,
    callbacks=[early_stop, reduce_lr],
    verbose=1
)

# ================= EVALUATE =================
print("\n" + "="*60)
print("FINAL RESULTS")
print("="*60)

train_loss, train_acc = model.evaluate(train_ds, verbose=0)
val_loss, val_acc = model.evaluate(val_ds, verbose=0)

print(f"\nTraining Accuracy:   {train_acc*100:.2f}%")
print(f"Validation Accuracy: {val_acc*100:.2f}%")

if val_acc < 0.30:
    print("\n❌ FAILED - Model didn't learn")
elif val_acc < 0.60:
    print("\n⚠️  Low accuracy - needs improvement")
elif val_acc < 0.80:
    print("\n✅ Moderate accuracy - acceptable for testing")
else:
    print("\n🎉 Excellent accuracy!")

# ================= TEST PREDICTIONS =================
print("\n" + "="*60)
print("TESTING PREDICTIONS")
print("="*60)

for images, labels in train_ds.take(1):
    preds = model.predict(images[:5], verbose=0)

    print("\nSample predictions on training data:")
    for i in range(5):
        pred_class = np.argmax(preds[i])
        confidence = np.max(preds[i])
        actual = labels[i].numpy()

        match = "✓" if pred_class == actual else "✗"
        print(f"  {match} Pred: {class_names[pred_class]} ({confidence*100:.1f}%), "
              f"Actual: {class_names[actual]}")
        print(f"      Probs: {preds[i]}")

    # Check diversity
    if np.allclose(preds[0], preds[1], atol=0.05) and np.allclose(preds[1], preds[2], atol=0.05):
        print("\n  ❌ WARNING: Predictions are too similar!")
    else:
        print("\n  ✅ Predictions are diverse - model is working!")

# ================= SAVE =================
model.save(MODEL_NAME)
print(f"\n✓ Model saved to {MODEL_NAME}")

converter = tf.lite.TFLiteConverter.from_keras_model(model)
tflite_model = converter.convert()
with open("coin_model.tflite", "wb") as f:
    f.write(tflite_model)
print("✓ TFLite saved")

print("\n" + "="*60)
print("TRAINING COMPLETE!")
print("="*60)
print("\nIf validation accuracy is >70%, test with your test images.")
print("If accuracy is 40-70%, the model learned but needs more data/training.")
print("If accuracy is <40%, there's a fundamental problem.")
print("="*60)