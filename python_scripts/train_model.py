"""
Train an Iris Classification Model
This script trains a simple ML model on the Iris dataset and saves it for later use.
"""

import pickle
from sklearn.datasets import load_iris
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import accuracy_score
import os

def train_and_save_model():
    """Train a Random Forest classifier on the Iris dataset and save it."""
    
    print("=" * 50)
    print("IRIS CLASSIFICATION MODEL TRAINING")
    print("=" * 50)
    
    # Load the famous Iris dataset
    print("\n[1] Loading Iris dataset...")
    iris = load_iris()
    X = iris.data  # Features: sepal length, sepal width, petal length, petal width
    y = iris.target  # Labels: 0=setosa, 1=versicolor, 2=virginica
    
    print(f"    - Total samples: {len(X)}")
    print(f"    - Features: {iris.feature_names}")
    print(f"    - Classes: {iris.target_names.tolist()}")
    
    # Split data into training and testing sets
    print("\n[2] Splitting data (80% train, 20% test)...")
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42
    )
    print(f"    - Training samples: {len(X_train)}")
    print(f"    - Testing samples: {len(X_test)}")
    
    # Train the Random Forest model
    print("\n[3] Training Random Forest Classifier...")
    model = RandomForestClassifier(n_estimators=100, random_state=42)
    model.fit(X_train, y_train)
    print("    - Model trained successfully!")
    
    # Evaluate the model
    print("\n[4] Evaluating model accuracy...")
    y_pred = model.predict(X_test)
    accuracy = accuracy_score(y_test, y_pred)
    print(f"    - Test Accuracy: {accuracy * 100:.2f}%")
    
    # Save the model
    print("\n[5] Saving model to 'iris_model.pkl'...")
    model_path = os.path.join(os.path.dirname(__file__), 'iris_model.pkl')
    with open(model_path, 'wb') as f:
        pickle.dump(model, f)
    print(f"    - Model saved to: {model_path}")
    
    # Also save the class names for reference
    class_names_path = os.path.join(os.path.dirname(__file__), 'class_names.pkl')
    with open(class_names_path, 'wb') as f:
        pickle.dump(iris.target_names.tolist(), f)
    print(f"    - Class names saved to: {class_names_path}")
    
    print("\n" + "=" * 50)
    print("MODEL TRAINING COMPLETE!")
    print("=" * 50)
    
    return model, accuracy

if __name__ == "__main__":
    train_and_save_model()

