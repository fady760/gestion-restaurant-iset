package com.unimeal.nabeul.models;

import com.google.firebase.Timestamp;

import java.util.HashMap;
import java.util.Map;

import java.util.HashMap;

/**
 * Modèle utilisateur pour l'application UniMeal.
 * Représente un étudiant ou un administrateur du restaurant universitaire de Nabeul.
 */
public class User {

    private String uid;
    private String fullName;
    private String email;
    private String studentId;
    private String role; // "student" ou "admin"
    private boolean isActive;
    private Timestamp createdAt;
    private String profileImageUrl;

    /** Constructeur vide requis par Firestore */
    public User() {}

    /**
     * Constructeur principal.
     *
     * @param uid       Identifiant Firebase Auth unique
     * @param fullName  Nom complet de l'utilisateur
     * @param email     Adresse e-mail
     * @param studentId Numéro étudiant universitaire
     * @param role      Rôle : "student" ou "admin"
     */
    public User(String uid, String fullName, String email, String studentId, String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.studentId = studentId;
        this.role = role;
        this.isActive = true;
        this.profileImageUrl = "";
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public void setUserId(String userId) { this.uid = userId; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid);
        map.put("fullName", fullName);
        map.put("email", email);
        map.put("studentId", studentId);
        map.put("role", role);
        map.put("isActive", isActive);
        map.put("createdAt", createdAt);
        map.put("profileImageUrl", profileImageUrl);
        return map;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }
    public boolean getIsActive() { return isActive; }
    public void setIsActive(boolean isActive) { this.isActive = isActive; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
}
