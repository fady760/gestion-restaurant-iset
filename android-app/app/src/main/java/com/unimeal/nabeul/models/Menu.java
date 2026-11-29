package com.unimeal.nabeul.models;

import com.google.firebase.Timestamp;

/**
 * Modèle Menu pour l'application UniMeal.
 * Représente un menu journalier (déjeuner ou dîner) du restaurant universitaire de Nabeul.
 */
public class Menu {

    private String menuId;
    private String date;         // Format "yyyy-MM-dd"
    private String mealService;  // "lunch" ou "dinner"
    private String menuName;
    private String starter;      // Entrée
    private String mainCourse;   // Plat principal
    private String sideDish;     // Accompagnement
    private String dessert;
    private String beverage;     // Boisson
    private String description;
    private int capacity;        // Capacité totale du service
    private int reservedCount;   // Nombre de réservations actuelles
    private String status;       // "draft" ou "published"
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String createdBy;    // UID de l'administrateur ayant créé le menu

    /** Constructeur vide requis par Firestore */
    public Menu() {}

    /**
     * Constructeur complet.
     *
     * @param menuId       Identifiant unique du menu
     * @param date         Date du menu au format "yyyy-MM-dd"
     * @param mealService  Service : "lunch" ou "dinner"
     * @param menuName     Nom du menu
     * @param starter      Entrée
     * @param mainCourse   Plat principal
     * @param sideDish     Accompagnement
     * @param dessert      Dessert
     * @param beverage     Boisson
     * @param description  Description générale du menu
     * @param capacity     Capacité maximale du service
     * @param status       Statut : "draft" ou "published"
     * @param createdBy    UID de l'administrateur créateur
     */
    public Menu(String menuId, String date, String mealService, String menuName,
                String starter, String mainCourse, String sideDish, String dessert,
                String beverage, String description, int capacity, String status,
                String createdBy) {
        this.menuId = menuId;
        this.date = date;
        this.mealService = mealService;
        this.menuName = menuName;
        this.starter = starter;
        this.mainCourse = mainCourse;
        this.sideDish = sideDish;
        this.dessert = dessert;
        this.beverage = beverage;
        this.description = description;
        this.capacity = capacity;
        this.reservedCount = 0;
        this.status = status;
        this.createdBy = createdBy;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getMenuId() { return menuId; }
    public void setMenuId(String menuId) { this.menuId = menuId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getMealService() { return mealService; }
    public void setMealService(String mealService) { this.mealService = mealService; }

    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }

    public String getStarter() { return starter; }
    public void setStarter(String starter) { this.starter = starter; }

    public String getMainCourse() { return mainCourse; }
    public void setMainCourse(String mainCourse) { this.mainCourse = mainCourse; }

    public String getSideDish() { return sideDish; }
    public void setSideDish(String sideDish) { this.sideDish = sideDish; }

    public String getDessert() { return dessert; }
    public void setDessert(String dessert) { this.dessert = dessert; }

    public String getBeverage() { return beverage; }
    public void setBeverage(String beverage) { this.beverage = beverage; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getReservedCount() { return reservedCount; }
    public void setReservedCount(int reservedCount) { this.reservedCount = reservedCount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    // ─── Méthodes utilitaires ─────────────────────────────────────────────────

    /**
     * Retourne le nombre de places encore disponibles pour ce service.
     *
     * @return Nombre de places disponibles (peut être négatif si surréservé)
     */
    public int getAvailableSlots() {
        return capacity - reservedCount;
    }

    /**
     * Indique si le menu est complet (aucune place disponible).
     *
     * @return true si le menu est complet
     */
    public boolean isFull() {
        return reservedCount >= capacity;
    }

    /**
     * Indique si le menu est publié et visible par les étudiants.
     *
     * @return true si le statut est "published"
     */
    public boolean isPublished() {
        return status == null || "published".equals(status);
    }
}
