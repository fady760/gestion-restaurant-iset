package com.unimeal.nabeul.models;

import com.google.firebase.Timestamp;

/**
 * Modèle Prédiction pour l'application UniMeal.
 * Représente une prédiction de fréquentation générée par le module d'intelligence
 * artificielle du restaurant universitaire de Nabeul.
 * Utilisé pour aider l'administration à anticiper le nombre de repas à préparer.
 */
public class Prediction {

    private String predictionId;
    private String predictionDate;          // Date ciblée par la prédiction "yyyy-MM-dd"
    private String mealService;             // "lunch" ou "dinner"
    private int predictedMeals;             // Nombre de repas prédit par le modèle
    private int totalReservations;          // Nombre total de réservations enregistrées
    private int previousDayAttendance;      // Fréquentation du jour précédent (même service)
    private String modelName;              // Nom/version du modèle IA utilisé
    private String recommendation;         // Recommandation textuelle pour l'administration
    private String dataSource;             // Source des données utilisées pour la prédiction
    private Timestamp createdAt;
    private String createdBy;              // UID de l'admin ou "system" si automatique

    /** Constructeur vide requis par Firestore */
    public Prediction() {}

    /**
     * Constructeur principal.
     *
     * @param predictionId            Identifiant unique de la prédiction
     * @param predictionDate          Date ciblée au format "yyyy-MM-dd"
     * @param mealService             Service : "lunch" ou "dinner"
     * @param predictedMeals          Nombre de repas prédit
     * @param totalReservations       Nombre de réservations enregistrées
     * @param previousDayAttendance   Fréquentation du jour précédent
     * @param modelName               Nom du modèle IA utilisé
     * @param recommendation          Recommandation pour l'administration
     * @param dataSource              Source des données d'entrainement/prédiction
     * @param createdBy               UID de l'admin déclencheur ou "system"
     */
    public Prediction(String predictionId, String predictionDate, String mealService,
                      int predictedMeals, int totalReservations, int previousDayAttendance,
                      String modelName, String recommendation, String dataSource,
                      String createdBy) {
        this.predictionId = predictionId;
        this.predictionDate = predictionDate;
        this.mealService = mealService;
        this.predictedMeals = predictedMeals;
        this.totalReservations = totalReservations;
        this.previousDayAttendance = previousDayAttendance;
        this.modelName = modelName;
        this.recommendation = recommendation;
        this.dataSource = dataSource;
        this.createdBy = createdBy;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getPredictionId() { return predictionId; }
    public void setPredictionId(String predictionId) { this.predictionId = predictionId; }

    public String getPredictionDate() { return predictionDate; }
    public void setPredictionDate(String predictionDate) { this.predictionDate = predictionDate; }

    public String getMealService() { return mealService; }
    public void setMealService(String mealService) { this.mealService = mealService; }

    public int getPredictedMeals() { return predictedMeals; }
    public void setPredictedMeals(int predictedMeals) { this.predictedMeals = predictedMeals; }

    public int getTotalReservations() { return totalReservations; }
    public void setTotalReservations(int totalReservations) { this.totalReservations = totalReservations; }

    public int getPreviousDayAttendance() { return previousDayAttendance; }
    public void setPreviousDayAttendance(int previousDayAttendance) { this.previousDayAttendance = previousDayAttendance; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    // ─── Méthodes utilitaires ─────────────────────────────────────────────────

    /**
     * Calcule le taux de réservation par rapport aux repas prédits.
     * Retourne 0 si aucun repas n'est prédit pour éviter une division par zéro.
     *
     * @return Taux de réservation en pourcentage (0–100+)
     */
    public double getReservationRate() {
        if (predictedMeals == 0) return 0.0;
        return (double) totalReservations / predictedMeals * 100.0;
    }

    /**
     * Indique si la demande est supérieure à la prédiction (surcharge potentielle).
     *
     * @return true si les réservations dépassent les repas prédits
     */
    public boolean isOverCapacity() {
        return totalReservations > predictedMeals;
    }
}
