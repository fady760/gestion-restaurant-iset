package com.unimeal.nabeul.models;

import com.google.firebase.Timestamp;

/**
 * Modèle Réservation pour l'application UniMeal.
 * Représente la réservation d'un repas par un étudiant au restaurant universitaire de Nabeul.
 */
public class Reservation {

    // ─── Constantes de statut ─────────────────────────────────────────────────
    public static final String STATUS_CONFIRMEE      = "confirmée";
    public static final String STATUS_ANNULEE        = "annulée";
    public static final String STATUS_RECUPEREE      = "récupérée";
    public static final String STATUS_NON_PRESENTEE  = "non présentée";

    private String reservationId;
    private String studentId;      // UID Firebase de l'étudiant
    private String studentName;    // Nom complet de l'étudiant
    private String studentNumber;  // Numéro d'étudiant universitaire
    private String menuId;         // Référence au document Menu
    private String date;           // Format "yyyy-MM-dd"
    private String mealService;    // "lunch" ou "dinner"
    private String status;         // Voir constantes STATUS_* ci-dessus
    private String qrCodeId;       // UUID unique pour le QR code de validation
    private boolean qrUsed;        // true si le QR code a déjà été scanné
    private Timestamp createdAt;
    private Timestamp updatedAt;

    /** Constructeur vide requis par Firestore */
    public Reservation() {}

    /**
     * Constructeur principal.
     *
     * @param reservationId Identifiant unique de la réservation
     * @param studentId     UID Firebase de l'étudiant
     * @param studentName   Nom complet de l'étudiant
     * @param studentNumber Numéro d'étudiant universitaire
     * @param menuId        Identifiant du menu réservé
     * @param date          Date du repas au format "yyyy-MM-dd"
     * @param mealService   Service : "lunch" ou "dinner"
     * @param qrCodeId      UUID généré pour le QR code
     */
    public Reservation(String reservationId, String studentId, String studentName,
                       String studentNumber, String menuId, String date,
                       String mealService, String qrCodeId) {
        this.reservationId = reservationId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentNumber = studentNumber;
        this.menuId = menuId;
        this.date = date;
        this.mealService = mealService;
        this.status = STATUS_CONFIRMEE;
        this.qrCodeId = qrCodeId;
        this.qrUsed = false;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getReservationId() { return reservationId; }
    public void setReservationId(String reservationId) { this.reservationId = reservationId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getMenuId() { return menuId; }
    public void setMenuId(String menuId) { this.menuId = menuId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMealService() { return mealService; }
    public void setMealService(String mealService) { this.mealService = mealService; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getQrCodeId() { return qrCodeId; }
    public void setQrCodeId(String qrCodeId) { this.qrCodeId = qrCodeId; }

    public boolean isQrUsed() { return qrUsed; }
    public void setQrUsed(boolean qrUsed) { this.qrUsed = qrUsed; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    // ─── Méthodes utilitaires ─────────────────────────────────────────────────

    /**
     * Indique si cette réservation est encore active (non annulée, non récupérée).
     *
     * @return true si le statut est "confirmée"
     */
    public boolean isConfirmed() {
        return STATUS_CONFIRMEE.equals(status);
    }

    /**
     * Indique si cette réservation a été annulée.
     *
     * @return true si le statut est "annulée"
     */
    public boolean isCancelled() {
        return STATUS_ANNULEE.equals(status);
    }

    /**
     * Indique si le repas a été récupéré (QR code scanné avec succès).
     *
     * @return true si le statut est "récupérée"
     */
    public boolean isCollected() {
        return STATUS_RECUPEREE.equals(status);
    }

    /**
     * Indique si l'étudiant ne s'est pas présenté.
     *
     * @return true si le statut est "non présentée"
     */
    public boolean isNoShow() {
        return STATUS_NON_PRESENTEE.equals(status);
    }
}
