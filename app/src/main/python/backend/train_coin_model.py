import tensorflow as tf
from tensorflow.keras import layers, models
import pathlib
import os

# ------------------- CONFIG -------------------
DATASET_PATH = "coinsdataset"     # folder that contains coin1peso/, coin5peso/, etc.
IMAGE_SIZE = (224, 224)
BATCH_SIZE = 16
EPOCHS = 20
MODEL_NAME = "coin_model.keras"
TFLITE_NAME = "coin_model.tflite"

# ----------------------------------------------
data_dir = pathlib.Path(DATASET_PATH)

# Load dataset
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
print("Detected Classes:", class_names)

# Improve performance
train_ds = train_ds.prefetch(buffer_size=tf.data.AUTOTUNE)
val_ds = val_ds.prefetch(buffer_size=tf.data.AUTOTUNE)

# ------------------- MODEL (Transfer Learning) -------------------
data_augmentation = tf.keras.Sequential([
    layers.RandomFlip("horizontal"),
    layers.RandomRotation(0.2),
    layers.RandomZoom(0.2),
    layers.RandomContrast(0.2),
])

base_model = tf.keras.applications.MobileNetV2(
    input_shape=(IMAGE_SIZE[0], IMAGE_SIZE[1], 3),
    include_top=False,
    weights="imagenet"
)

base_model.trainable = False  # freeze base weights

model = models.Sequential([
    layers.Rescaling(1./127.5, offset=-1),
    data_augmentation,
    base_model,
    layers.GlobalAveragePooling2D(),
    layers.Dense(128, activation='relu'),
    layers.Dropout(0.3),
    layers.Dense(len(class_names), activation='softmax')
])

model.compile(
    optimizer="adam",
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

model.summary()

# ------------------- TRAIN -------------------
history = model.fit(
    train_ds,
    validation_data=val_ds,
    epochs=EPOCHS
)

# ------------------- FINE TUNE -------------------
print("Unfreezing top layers for fine-tuning...")

base_model.trainable = True  # allow training

# (optional but recommended)
# Freeze lower layers to avoid overfitting and speed training
for layer in base_model.layers[:120]:
    layer.trainable = False

# Recompile with a smaller learning rate
model.compile(
    optimizer=tf.keras.optimizers.Adam(1e-4),
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

fine_tune_epochs = 10
history_fine = model.fit(
    train_ds,
    validation_data=val_ds,
    epochs=fine_tune_epochs
)

# ------------------- SAVE MODEL -------------------
model.save(MODEL_NAME)
print(f"Exported SavedModel to {MODEL_NAME}")

# ------------------- OPTIONAL: EXPORT TFLITE -------------------
converter = tf.lite.TFLiteConverter.from_keras_model(model)
tflite_model = converter.convert()

with open("coin_model.tflite", "wb") as f:
    f.write(tflite_model)

print("Saved TensorFlow Lite model as coin_model.tflite")
