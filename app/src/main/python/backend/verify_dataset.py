import pathlib
import tensorflow as tf
import matplotlib.pyplot as plt
import numpy as np

# ---------------- CONFIG ----------------
DATASET_PATH = "coinsdataset"  # your dataset folder
IMAGE_SIZE = (224, 224)
BATCH_SIZE = 16
HEAD_IMAGES_PER_CLASS = 2  # number of images to inspect per class

# ---------------- LOAD DATASET ----------------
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

print("Detected classes:", train_ds.class_names)

# ---------------- FUNCTION TO GET HEAD ----------------
def get_head_images(dataset, n_per_class=1):
    """
    Collect up to n_per_class images per class from the dataset
    """
    collected = {cls: [] for cls in dataset.class_names}

    for images, labels in dataset:
        for img, label in zip(images, labels):
            cls_name = dataset.class_names[label]
            if len(collected[cls_name]) < n_per_class:
                collected[cls_name].append(img.numpy())
        if all(len(imgs) >= n_per_class for imgs in collected.values()):
            break

    return collected

# ---------------- GET HEAD ----------------
head_images = get_head_images(train_ds, HEAD_IMAGES_PER_CLASS)

# ---------------- VISUALIZE HEAD IMAGES ----------------
for cls_name, imgs in head_images.items():
    plt.figure(figsize=(8, 2))
    for i, img in enumerate(imgs):
        ax = plt.subplot(1, len(imgs), i + 1)
        plt.imshow(img.astype("uint8"))
        plt.title(cls_name)
        plt.axis("off")
    plt.show()

# ---------------- COUNT IMAGES PER CLASS ----------------
def count_images(dataset):
    counts = {cls: 0 for cls in dataset.class_names}
    for _, labels in dataset:
        for label in labels.numpy():
            counts[dataset.class_names[label]] += 1
    return counts

print("Number of images per class (training):", count_images(train_ds))
print("Number of images per class (validation):", count_images(val_ds))
