"""
train_model.py  –  Train and save the fraud detection model.
Run once before starting the API:  python train_model.py
"""

import numpy as np
import pandas as pd
from sklearn.ensemble import GradientBoostingClassifier, RandomForestClassifier
from sklearn.preprocessing import LabelEncoder, StandardScaler
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.metrics import classification_report, roc_auc_score
import joblib
import os

MODELS_DIR = os.path.join(os.path.dirname(__file__), "saved_models")
os.makedirs(MODELS_DIR, exist_ok=True)

POLICY_TYPES = ["HEALTH", "LIFE", "AUTO", "HOME", "PROPERTY", "TRAVEL", "BUSINESS", "LIABILITY"]

def generate_synthetic_data(n=5000):
    np.random.seed(42)
    df = pd.DataFrame({
        "claimed_amount":     np.random.exponential(15000, n),
        "coverage_amount":    np.random.exponential(50000, n),
        "days_active":        np.random.randint(1, 1000, n),
        "days_to_expiry":     np.random.randint(1, 365, n),
        "recent_claims_12m":  np.random.poisson(0.5, n),
        "description_length": np.random.randint(50, 2000, n),
        "policy_type":        np.random.choice(POLICY_TYPES, n),
    })

    df["claim_ratio"] = df["claimed_amount"] / df["coverage_amount"].clip(lower=1)

    # Fraud label logic
    fraud_score  = np.zeros(n)
    fraud_score += np.where(df["claim_ratio"] > 0.9,  0.35, 0)
    fraud_score += np.where(df["claim_ratio"] > 0.7,  0.15, 0)
    fraud_score += np.where(df["days_active"] < 30,   0.30, 0)
    fraud_score += np.where(df["days_active"] < 90,   0.10, 0)
    fraud_score += np.where(df["recent_claims_12m"] > 3, 0.20, 0)
    fraud_score += np.where(df["recent_claims_12m"] > 1, 0.10, 0)
    fraud_score += np.where(df["days_to_expiry"] < 30, 0.15, 0)

    noise = np.random.normal(0, 0.05, n)
    df["fraud_label"] = ((fraud_score + noise) > 0.45).astype(int)
    return df


def train():
    print("Generating training data…")
    df = generate_synthetic_data(5000)

    le = LabelEncoder()
    df["policy_type_enc"] = le.fit_transform(df["policy_type"])

    features = ["claimed_amount", "coverage_amount", "claim_ratio",
                "days_active", "days_to_expiry", "recent_claims_12m",
                "description_length", "policy_type_enc"]

    X, y = df[features], df["fraud_label"]
    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

    pipeline = Pipeline([
        ("scaler", StandardScaler()),
        ("clf", GradientBoostingClassifier(n_estimators=200, max_depth=4,
                                           learning_rate=0.05, random_state=42)),
    ])
    print("Training model…")
    pipeline.fit(X_train, y_train)

    y_pred  = pipeline.predict(X_test)
    y_prob  = pipeline.predict_proba(X_test)[:, 1]
    auc     = roc_auc_score(y_test, y_prob)
    print(f"\nModel AUC-ROC: {auc:.4f}")
    print(classification_report(y_test, y_pred))

    joblib.dump(pipeline, os.path.join(MODELS_DIR, "fraud_model.pkl"))
    joblib.dump(le,       os.path.join(MODELS_DIR, "label_encoder.pkl"))
    print(f"\nModel saved to {MODELS_DIR}/")


if __name__ == "__main__":
    train()
