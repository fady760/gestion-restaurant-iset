# UniMeal — Module d'Intelligence Artificielle & Service de Prédiction

**Restaurant Universitaire de Nabeul | Python + Scikit-Learn + FastAPI**

Ce module implémente le système complet de prédiction de la demande en repas pour la cantine universitaire.

---

## 🚀 Fonctionnalités Clés

1. **Génération de données synthétiques réalistes** (`dataset/generate_dataset.py`) : simulateur multi-années simulant le calendrier universitaire tunisien, les jours fériés, la saisonnalité et l'affluence.
2. **Entraînement de modèle de régression** (`train_model.py`) : utilisation de `RandomForestRegressor` avec split temporel strict (sans fuite temporelle).
3. **Évaluation et métriques** (`evaluate_model.py`) : calcul du MAE, RMSE, R² et génération automatique de graphiques analytiques (actual vs predicted, distribution des résidus, importance des features).
4. **Service Web REST haute performance** (`main.py`) : propulsé par **FastAPI** et **Pydantic** pour servir les prédictions en direct à l'application mobile Android (`AdminPredictionActivity`).
5. **Outil CLI interactif** (`predict.py`) : pour tester rapidement des prédictions depuis un terminal sans lancer de serveur.

---

## 🛠️ Installation & Démarrage

### 1. Environnement Python

Il est recommandé d'utiliser un environnement virtuel dédié (Python 3.10+) :

```bash
cd UniMeal/ai_model

# Création du venv
python -m venv venv

# Activation (Windows PowerShell / CMD)
venv\Scripts\activate

# Activation (Linux / macOS)
source venv/bin/activate
```

### 2. Installation des dépendances

```bash
pip install -r requirements.txt
```

---

## 🔄 Cycle d'Exécution Complet

### Étape 1 : Générer le Dataset
```bash
python dataset/generate_dataset.py
```
*Génère `dataset/unimeal_meal_demand.csv` contenant ~20 000 enregistrements journaliers.*

### Étape 2 : Entraîner le Modèle
```bash
python train_model.py
```
*Sauvegarde le modèle entraîné dans `models/rf_model.joblib` et les métadonnées dans `models/feature_names.json`.*

### Étape 3 : Évaluer et Visualiser
```bash
python evaluate_model.py
```
*Génère les graphiques d'analyse dans le dossier `results/`.*

### Étape 4 : Lancer le Serveur API
```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```
L'API est accessible localement à l'adresse : `http://localhost:8000`
- Documentation interactive Swagger : `http://localhost:8000/docs`
- Documentation alternative ReDoc : `http://localhost:8000/redoc`

---

## 📡 API Endpoints

### 1. `GET /health`
Vérification de l'état du service et statut de chargement du modèle.

### 2. `GET /model-info`
Détails sur l'architecture du modèle, nombre d'estimateurs, variables utilisées et importances Gini.

### 3. `POST /predict`
Prédit le nombre de repas consommés.

**Corps de requête JSON :**
```json
{
  "day_of_week": 1,
  "month": 11,
  "is_weekend": 0,
  "is_university_holiday": 0,
  "is_special_event": 0,
  "meal_service": 0,
  "menu_category": 0,
  "total_reservations": 650,
  "meal_capacity": 800,
  "prediction_date": "2026-11-17"
}
```

**Réponse JSON :**
```json
{
  "predicted_meals": 534,
  "meal_capacity": 800,
  "utilization_percentage": 66.8,
  "meal_service": "Déjeuner",
  "prediction_date": "2026-11-17",
  "model": "RandomForestRegressor",
  "data_source": "synthetic_demo",
  "recommendation": "✅ Demande normale (67%) — Production standard recommandée.",
  "confidence_note": "Prédiction basée sur un modèle RandomForest entraîné sur données synthétiques..."
}
```

---

## 💻 Test en Ligne de Commande (CLI)

```bash
# Exemple pour le déjeuner
python predict.py --date 2026-11-17 --service lunch --reservations 620

# Exemple pour le dîner
python predict.py --date 2026-11-17 --service dinner --reservations 240
```
