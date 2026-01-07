import json
import base64
import tempfile
import numpy as np
from io import BytesIO
from PIL import Image, ImageOps
import tensorflow as tf

# Initialize model globally (outside handler for cold start optimization)
model = None
CLASS_NAMES = ["1 Peso", "5 Peso", "10 Peso", "20 Peso"]

def load_model():
    """Load TensorFlow model once per Lambda instance"""
    global model
    if model is None:
        try:
            # Model should be in the same directory
            model = tf.keras.models.load_model('/opt/coin_model.keras')
            print("Model loaded successfully")
        except Exception as e:
            print(f"Error loading model: {e}")
            raise
    return model

def preprocess_image(image_bytes):
    """Preprocess image for model prediction"""
    try:
        image = Image.open(BytesIO(image_bytes)).convert("RGB")
        image = ImageOps.exif_transpose(image)
        image = image.resize((448, 448))
        img_array = np.array(image) / 255.0
        img_array = np.expand_dims(img_array, axis=0)
        return img_array
    except Exception as e:
        print(f"Error preprocessing image: {e}")
        raise

def lambda_handler(event, context):
    """Main Lambda handler"""
    print("Lambda function invoked")

    # Handle both API Gateway and direct invocations
    try:
        # Check if it's an API Gateway request
        if 'body' in event:
            # Parse API Gateway request
            body = json.loads(event['body'])

            if 'image' in body:
                # Image is base64 encoded
                image_data = base64.b64decode(body['image'])
            elif 'image_url' in body:
                # Optional: Download from URL
                import requests
                response = requests.get(body['image_url'])
                image_data = response.content
            else:
                return {
                    'statusCode': 400,
                    'body': json.dumps({'error': 'No image provided'})
                }
        else:
            # Direct invocation (for testing)
            if 'image' not in event:
                return {
                    'statusCode': 400,
                    'body': json.dumps({'error': 'No image provided'})
                }
            image_data = base64.b64decode(event['image'])

        # Load model
        model = load_model()

        # Preprocess and predict
        img_array = preprocess_image(image_data)
        predictions = model.predict(img_array, verbose=0)

        # Get results
        class_id = np.argmax(predictions[0])
        confidence = float(np.max(predictions[0]))
        coin_type = CLASS_NAMES[class_id]

        # Get additional coin details
        coin_details = get_coin_details(coin_type, confidence)

        response = {
            'coin_type': coin_type,
            'confidence': confidence,
            'details': coin_details,
            'success': True
        }

        return {
            'statusCode': 200,
            'headers': {
                'Content-Type': 'application/json',
                'Access-Control-Allow-Origin': '*',
                'Access-Control-Allow-Headers': 'Content-Type',
                'Access-Control-Allow-Methods': 'OPTIONS,POST'
            },
            'body': json.dumps(response)
        }

    except Exception as e:
        print(f"Error in lambda handler: {e}")
        return {
            'statusCode': 500,
            'body': json.dumps({
                'error': str(e),
                'success': False
            })
        }

def get_coin_details(coin_type, confidence):
    """Get additional details about the coin"""
    details = {
        "1 Peso": {
            "country": "Philippines",
            "denomination": "1 Peso",
            "reference_price": "₱1.00",
            "composition": "Nickel plated Steel",
            "years": "2017-2023"
        },
        "5 Peso": {
            "country": "Philippines",
            "denomination": "5 Peso",
            "reference_price": "₱5.00",
            "composition": "Copper-Nickel-Zinc",
            "years": "2018-2023"
        },
        "10 Peso": {
            "country": "Philippines",
            "denomination": "10 Peso",
            "reference_price": "₱10.00",
            "composition": "Copper-Nickel Alloy",
            "years": "2018-2023"
        },
        "20 Peso": {
            "country": "Philippines",
            "denomination": "20 Peso",
            "reference_price": "₱20.00",
            "composition": "Nickel-Brass",
            "years": "2019-2023"
        }
    }

    return details.get(coin_type, {
        "country": "Philippines",
        "denomination": coin_type,
        "reference_price": "Unknown",
        "composition": "Unknown",
        "years": "Unknown"
    })