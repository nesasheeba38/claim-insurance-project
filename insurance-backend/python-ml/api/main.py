"""
main.py  –  FastAPI service exposing the fraud-detection model.
Start: uvicorn api.main:app --host 0.0.0.0 --port 8000 --reload
"""

import os
from datetime import datetime
from typing import List, Optional

import joblib
import numpy as np
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

# ── Model loading ─────────────────────────────────────────────────────────────
MODELS_DIR = os.path.join(os.path.dirname(__file__), "..", "models", "saved_models")

_model = None
_label_encoder = None

def load_models():
    global _model, _label_encoder
    model_path = os.path.join(MODELS_DIR, "fraud_model.pkl")
    le_path    = os.path.join(MODELS_DIR, "label_encoder.pkl")
    if os.path.exists(model_path) and os.path.exists(le_path):
        _model         = joblib.load(model_path)
        _label_encoder = joblib.load(le_path)
        return True
    return False

# ── Pydantic schemas ──────────────────────────────────────────────────────────
class ClaimFeaturesRequest(BaseModel):
    claim_id:           int
    claimed_amount:     float
    coverage_amount:    float
    customer_id:        int
    policy_type:        str
    incident_date:      str
    submission_date:    str
    incident_location:  Optional[str] = ""
    description_length: Optional[int] = 200
    recent_claims_12m:  Optional[int] = 0
    days_active:        Optional[int] = 180
    days_to_expiry:     Optional[int] = 180

class FraudPredictionResponse(BaseModel):
    claim_id:          int
    fraud_score:       float
    risk_level:        str
    is_fraud:          bool
    detected_patterns: List[str]
    risk_factors:      List[str]
    model_version:     str
    analyzed_at:       str

# ── FastAPI app ───────────────────────────────────────────────────────────────
app = FastAPI(
    title="Insurance Fraud Detection ML Service",
    description="ML-powered fraud detection for insurance claims",
    version="1.0.0",
)

@app.on_event("startup")
async def startup_event():
    loaded = load_models()
    if not loaded:
        print("WARNING: ML models not found. Run `python models/train_model.py` first.")
        print("Falling back to rule-based detection.")

@app.get("/health")
def health():
    return {"status": "ok", "model_loaded": _model is not None, "timestamp": datetime.utcnow().isoformat()}

@app.post("/predict/fraud", response_model=FraudPredictionResponse)
def predict_fraud(request: ClaimFeaturesRequest):
    if _model is None or _label_encoder is None:
        return _rule_based_prediction(request)

    try:
        claim_ratio = request.claimed_amount / max(request.coverage_amount, 1)

        try:
            policy_type_enc = int(_label_encoder.transform([request.policy_type])[0])
        except ValueError:
            policy_type_enc = 0

        features = np.array([[
            request.claimed_amount,
            request.coverage_amount,
            claim_ratio,
            request.days_active,
            request.days_to_expiry,
            request.recent_claims_12m,
            request.description_length,
            policy_type_enc,
        ]])

        fraud_proba = float(_model.predict_proba(features)[0][1])
        patterns, factors = _extract_patterns(request, claim_ratio)
        risk_level = _score_to_level(fraud_proba)

        return FraudPredictionResponse(
            claim_id=request.claim_id,
            fraud_score=round(fraud_proba, 4),
            risk_level=risk_level,
            is_fraud=fraud_proba > 0.5,
            detected_patterns=patterns,
            risk_factors=factors,
            model_version="gbm-1.0.0",
            analyzed_at=datetime.utcnow().isoformat(),
        )
    except Exception as exc:
        raise HTTPException(status_code=500, detail=f"Prediction error: {exc}")


# ── Helpers ───────────────────────────────────────────────────────────────────
def _rule_based_prediction(req: ClaimFeaturesRequest) -> FraudPredictionResponse:
    score = 0.0
    patterns: List[str] = []
    factors:  List[str] = []

    claim_ratio = req.claimed_amount / max(req.coverage_amount, 1)
    if claim_ratio > 0.9:
        score += 0.35; patterns.append("HIGH_VALUE_CLAIM"); factors.append("Claim > 90% of coverage")
    elif claim_ratio > 0.7:
        score += 0.15; factors.append("Claim > 70% of coverage")

    if req.days_active < 30:
        score += 0.30; patterns.append("EARLY_CLAIM"); factors.append("Claim within 30 days of policy start")
    elif req.days_active < 90:
        score += 0.10; factors.append("Claim within 90 days of policy start")

    if req.recent_claims_12m > 3:
        score += 0.20; patterns.append("FREQUENT_CLAIMANT"); factors.append(f"{req.recent_claims_12m} claims in 12 months")
    elif req.recent_claims_12m > 1:
        score += 0.10

    if req.days_to_expiry < 30:
        score += 0.15; patterns.append("EXPIRY_CLAIM"); factors.append("Claim near policy expiry")

    score = min(score, 1.0)
    return FraudPredictionResponse(
        claim_id=req.claim_id,
        fraud_score=round(score, 4),
        risk_level=_score_to_level(score),
        is_fraud=score > 0.5,
        detected_patterns=patterns,
        risk_factors=factors,
        model_version="rules-1.0.0",
        analyzed_at=datetime.utcnow().isoformat(),
    )


def _extract_patterns(req: ClaimFeaturesRequest, ratio: float):
    patterns, factors = [], []
    if ratio > 0.9:
        patterns.append("HIGH_VALUE_CLAIM"); factors.append("Claim > 90% of coverage")
    elif ratio > 0.7:
        factors.append("Claim > 70% of coverage")
    if req.days_active < 30:
        patterns.append("EARLY_CLAIM"); factors.append("Claim within 30 days")
    elif req.days_active < 90:
        factors.append("Claim within 90 days")
    if req.recent_claims_12m > 3:
        patterns.append("FREQUENT_CLAIMANT"); factors.append(f"{req.recent_claims_12m} claims in 12 months")
    if req.days_to_expiry < 30:
        patterns.append("EXPIRY_CLAIM"); factors.append("Claim near policy expiry")
    return patterns, factors


def _score_to_level(score: float) -> str:
    if score < 0.30: return "LOW"
    if score < 0.60: return "MEDIUM"
    if score < 0.80: return "HIGH"
    return "CRITICAL"
