package com.unimeal.nabeul.models;

import com.google.firebase.Timestamp;

/**
 * Modèle Avis/Feedback pour l'application UniMeal.
 * Représente un retour d'expérience soumis par un étudiant après un repas
 * au restaurant universitaire de Nabeul.
 */
public class Feedback {

    // ─── Constantes de catégorie ──────────────────────────────────────────────
    public static final String CATEGORY_COMPLIMENT  = "compliment";
    public static final String CATEGORY_RECLAMATION = "réclamation";
    public static final String CATEGORY_SUGGESTION  = "suggestion";
    public static final String CATEGORY_PROBLEME    = "problème";

    // ─── Note minimale et maximale ────────────────────────────────────────────
    public static final int RATING_MIN = 1;
    public static final int RATING_MAX = 5;

    private String feedbackId;
    private String studentId;    // UID Firebase de l'étudiant
    private String studentName;  // Nom complet de l'étudiant
    private String menuId;       // Référence au document Menu évalué
    private String date;         // Format "yyyy-MM-dd"
    private String mealService;  // "lunch" ou "dinner"
    private int rating;          // Note de 1 (mauvais) à 5 (excellent)
    private String comment;      // Commentaire libre
    private String category;     // Voir constantes CATEGORY_* ci-dessus
    private Timestamp createdAt;

    /** Constructeur vide requis par Firestore */
    public Feedback() {}

    /**
     * Constructeur principal.
     *
     * @param feedbackId   Identifiant unique du feedback
     * @param studentId    UID Firebase de l'étudiant
     * @param studentName  Nom complet de l'étudiant
     * @param menuId       Identifiant du menu évalué
     * @param date         Date du repas au format "yyyy-MM-dd"
     * @param mealService  Service : "lunch" ou "dinner"
     * @param rating       Note entre 1 et 5
     * @param comment      Commentaire de l'étudiant
     * @param category     Catégorie du feedback
     */
    public Feedback(String feedbackId, String studentId, String studentName,
                    String menuId, String date, String mealService,
                    int rating, String comment, String category) {
        this.feedbackId = feedbackId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.menuId = menuId;
        this.date = date;
        this.mealService = mealService;
        this.rating = Math.max(RATING_MIN, Math.min(RATING_MAX, rating)); // Clamp entre 1 et 5
        this.comment = comment;
        this.category = category;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getFeedbackId() { return feedbackId; }
    public void setFeedbackId(String feedbackId) { this.feedbackId = feedbackId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getMenuId() { return menuId; }
    public void setMenuId(String menuId) { this.menuId = menuId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMealService() { return mealService; }
    public void setMealService(String mealService) { this.mealService = mealService; }

    public int getRating() { return rating; }
    public void setRating(int rating) {
        this.rating = Math.max(RATING_MIN, Math.min(RATING_MAX, rating));
    }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    // ─── Méthodes utilitaires ─────────────────────────────────────────────────

    /**
     * Indique si ce feedback est positif (note ≥ 4).
     *
     * @return true si la note est de 4 ou 5
     */
    public boolean isPositive() {
        return rating >= 4;
    }

    /**
     * Indique si ce feedback est négatif (note ≤ 2).
     *
     * @return true si la note est de 1 ou 2
     */
    public boolean isNegative() {
        return rating <= 2;
    }

    /**
     * Retourne une représentation textuelle de la note sous forme d'étoiles.
     * Exemple : note 3 → "★★★☆☆"
     *
     * @return Chaîne d'étoiles correspondant à la note
     */
    public String getRatingStars() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= RATING_MAX; i++) {
            sb.append(i <= rating ? "★" : "☆");
        }
        return sb.toString();
    }
}
