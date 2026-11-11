package com.unimeal.nabeul.models;

import com.google.firebase.Timestamp;

/**
 * Modèle Annonce pour l'application UniMeal.
 * Représente une annonce officielle publiée par l'administration du restaurant
 * universitaire de Nabeul à destination des étudiants.
 */
public class Announcement {

    private String announcementId;
    private String title;        // Titre de l'annonce
    private String body;         // Corps du message
    private boolean isActive;    // true si l'annonce est visible par les étudiants
    private Timestamp createdAt;
    private String createdBy;    // UID de l'administrateur ayant publié l'annonce

    /** Constructeur vide requis par Firestore */
    public Announcement() {}

    /**
     * Constructeur principal.
     *
     * @param announcementId Identifiant unique de l'annonce
     * @param title          Titre de l'annonce
     * @param body           Corps du message
     * @param isActive       Visibilité de l'annonce
     * @param createdBy      UID de l'administrateur créateur
     */
    public Announcement(String announcementId, String title, String body,
                        boolean isActive, String createdBy) {
        this.announcementId = announcementId;
        this.title = title;
        this.body = body;
        this.isActive = isActive;
        this.createdBy = createdBy;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getAnnouncementId() { return announcementId; }
    public void setAnnouncementId(String announcementId) { this.announcementId = announcementId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    // ─── Méthodes utilitaires ─────────────────────────────────────────────────

    /**
     * Retourne un extrait du corps de l'annonce (100 premiers caractères).
     * Utile pour les aperçus dans les listes.
     *
     * @return Extrait du message suivi de "..." si tronqué
     */
    public String getBodyPreview() {
        if (body == null || body.isEmpty()) return "";
        if (body.length() <= 100) return body;
        return body.substring(0, 100) + "…";
    }
}
