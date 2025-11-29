"""
Iris Flower Prediction Script
This script is called by Java to make predictions using the trained ML model.

Usage: python predict.py <sepal_length> <sepal_width> <petal_length> <petal_width>
Output: JSON with prediction result
"""

import sys
import pickle
import json
import os

def load_model():
    """Load the trained model and class names."""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    
    model_path = os.path.join(script_dir, 'iris_model.pkl')
    class_names_path = os.path.join(script_dir, 'class_names.pkl')
    
    if not os.path.exists(model_path):
        raise FileNotFoundError(
            f"Model not found at {model_path}. "
            "Please run train_model.py first!"
        )
    
    with open(model_path, 'rb') as f:
        model = pickle.load(f)
    
    with open(class_names_path, 'rb') as f:
        class_names = pickle.load(f)
    
    return model, class_names

def predict(sepal_length, sepal_width, petal_length, petal_width):
    """Make a prediction for the given flower measurements."""
    
    # Load the model
    model, class_names = load_model()
    
    # Prepare features as 2D array (model expects this format)
    features = [[sepal_length, sepal_width, petal_length, petal_width]]
    
    # Make prediction
    prediction_index = model.predict(features)[0]
    prediction_proba = model.predict_proba(features)[0]
    
    # Get the predicted class name
    predicted_class = class_names[prediction_index]
    
    # Build confidence scores for all classes
    confidence_scores = {
        class_names[i]: round(prob * 100, 2) 
        for i, prob in enumerate(prediction_proba)
    }
    
    # Create result dictionary
    result = {
        "status": "success",
        "input": {
            "sepal_length": sepal_length,
            "sepal_width": sepal_width,
            "petal_length": petal_length,
            "petal_width": petal_width
        },
        "prediction": {
            "class": predicted_class,
            "class_index": int(prediction_index),
            "confidence": round(max(prediction_proba) * 100, 2)
        },
        "all_probabilities": confidence_scores
    }
    
    return result

def main():
    """Main entry point - parse arguments and make prediction."""
    
    # Check for correct number of arguments
    if len(sys.argv) != 5:
        error_result = {
            "status": "error",
            "message": "Usage: python predict.py <sepal_length> <sepal_width> <petal_length> <petal_width>",
            "example": "python predict.py 5.1 3.5 1.4 0.2"
        }
        print(json.dumps(error_result))
        sys.exit(1)
    
    try:
        # Parse the flower measurements from command line arguments
        sepal_length = float(sys.argv[1])
        sepal_width = float(sys.argv[2])
        petal_length = float(sys.argv[3])
        petal_width = float(sys.argv[4])
        
        # Make prediction
        result = predict(sepal_length, sepal_width, petal_length, petal_width)
        
        # Output result as JSON (Java will parse this)
        print(json.dumps(result, indent=2))
        
    except ValueError as e:
        error_result = {
            "status": "error",
            "message": f"Invalid input: All measurements must be numbers. {str(e)}"
        }
        print(json.dumps(error_result))
        sys.exit(1)
        
    except FileNotFoundError as e:
        error_result = {
            "status": "error",
            "message": str(e)
        }
        print(json.dumps(error_result))
        sys.exit(1)
        
    except Exception as e:
        error_result = {
            "status": "error",
            "message": f"Unexpected error: {str(e)}"
        }
        print(json.dumps(error_result))
        sys.exit(1)

if __name__ == "__main__":
    main()

