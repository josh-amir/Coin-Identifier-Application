import pathlib

data_dir = pathlib.Path("coinsdataset")

for class_folder in sorted(data_dir.iterdir()):
    if class_folder.is_dir():
        print(f"\n{class_folder.name}/")

        # Check for subdirectories
        subdirs = [d for d in class_folder.iterdir() if d.is_dir()]
        if subdirs:
            print(f"  ❌ HAS SUBDIRECTORIES: {[d.name for d in subdirs]}")
            print(f"  This will cause problems!")

        # Count images
        images = list(class_folder.glob("*.jpg")) + list(class_folder.glob("*.png"))
        print(f"  Images directly in folder: {len(images)}")

        # Show first 3 filenames
        for img in images[:3]:
            print(f"    - {img.name}")
