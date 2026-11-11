package com.unimeal.nabeul.models;

import com.google.firebase.Timestamp;

/**
 * Modèle Paramètres du Restaurant pour l'application UniMeal.
 * Contient la configuration générale du restaurant universitaire de Nabeul :
 * horaires d'ouverture, capacités, délais de réservation et d'annulation.
 * Ce document est unique dans Firestore (singleton) sous la collection "settings".
 */
public class RestaurantSettings {

    private String restaurantName;
    private String openingHours;                // Horaires lisibles ex: "11:30 - 14:00 / 18:30 - 20:00"
    private String lunchStart;                  // Heure début déjeuner ex: "11:30"
    private String lunchEnd;                    // Heure fin déjeuner ex: "14:00"
    private String dinnerStart;                 // Heure début dîner ex: "18:30"
    private String dinnerEnd;                   // Heure fin dîner ex: "20:00"
    private int defaultCapacity;                // Capacité par défaut par service
    private int reservationDeadlineHours;       // Délai limite (heures) avant le repas pour réserver
    private int cancellationDeadlineHours;      // Délai limite (heures) avant le repas pour annuler
    private Timestamp updatedAt;

    /** Constructeur vide requis par Firestore */
    public RestaurantSettings() {}

    /**
     * Constructeur complet.
     *
     * @param restaurantName              Nom officiel du restaurant
     * @param openingHours                Plage horaire lisible
     * @param lunchStart                  Heure de début du déjeuner (HH:mm)
     * @param lunchEnd                    Heure de fin du déjeuner (HH:mm)
     * @param dinnerStart                 Heure de début du dîner (HH:mm)
     * @param dinnerEnd                   Heure de fin du dîner (HH:mm)
     * @param defaultCapacity             Nombre de places par service par défaut
     * @param reservationDeadlineHours    Délai minimum avant le repas pour réserver (heures)
     * @param cancellationDeadlineHours   Délai minimum avant le repas pour annuler (heures)
     */
    public RestaurantSettings(String restaurantName, String openingHours,
                              String lunchStart, String lunchEnd,
                              String dinnerStart, String dinnerEnd,
                              int defaultCapacity, int reservationDeadlineHours,
                              int cancellationDeadlineHours) {
        this.restaurantName = restaurantName;
        this.openingHours = openingHours;
        this.lunchStart = lunchStart;
        this.lunchEnd = lunchEnd;
        this.dinnerStart = dinnerStart;
        this.dinnerEnd = dinnerEnd;
        this.defaultCapacity = defaultCapacity;
        this.reservationDeadlineHours = reservationDeadlineHours;
        this.cancellationDeadlineHours = cancellationDeadlineHours;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }

    public String getLunchStart() { return lunchStart; }
    public void setLunchStart(String lunchStart) { this.lunchStart = lunchStart; }

    public String getLunchEnd() { return lunchEnd; }
    public void setLunchEnd(String lunchEnd) { this.lunchEnd = lunchEnd; }

    public String getDinnerStart() { return dinnerStart; }
    public void setDinnerStart(String dinnerStart) { this.dinnerStart = dinnerStart; }

    public String getDinnerEnd() { return dinnerEnd; }
    public void setDinnerEnd(String dinnerEnd) { this.dinnerEnd = dinnerEnd; }

    public int getDefaultCapacity() { return defaultCapacity; }
    public void setDefaultCapacity(int defaultCapacity) { this.defaultCapacity = defaultCapacity; }

    public int getReservationDeadlineHours() { return reservationDeadlineHours; }
    public void setReservationDeadlineHours(int reservationDeadlineHours) {
        this.reservationDeadlineHours = reservationDeadlineHours;
    }

    public int getCancellationDeadlineHours() { return cancellationDeadlineHours; }
    public void setCancellationDeadlineHours(int cancellationDeadlineHours) {
        this.cancellationDeadlineHours = cancellationDeadlineHours;
    }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    // ─── Méthode statique : paramètres par défaut ─────────────────────────────

    /**
     * Retourne une instance de {@link RestaurantSettings} pré-configurée
     * avec les valeurs par défaut du restaurant universitaire de Nabeul.
     *
     * <ul>
     *   <li>Nom : Restaurant Universitaire de Nabeul</li>
     *   <li>Déjeuner : 11h30 – 14h00</li>
     *   <li>Dîner : 18h30 – 20h00</li>
     *   <li>Capacité par défaut : 250 places</li>
     *   <li>Délai de réservation : 2 heures avant le repas</li>
     *   <li>Délai d'annulation : 4 heures avant le repas</li>
     * </ul>
     *
     * @return Instance de {@link RestaurantSettings} avec les valeurs par défaut
     */
    public static RestaurantSettings getDefaultSettings() {
        return new RestaurantSettings(
                "Restaurant Universitaire de Nabeul",   // restaurantName
                "11:30 - 14:00 / 18:30 - 20:00",        // openingHours
                "11:30",                                 // lunchStart
                "14:00",                                 // lunchEnd
                "18:30",                                 // dinnerStart
                "20:00",                                 // dinnerEnd
                250,                                     // defaultCapacity
                2,                                       // reservationDeadlineHours
                4                                        // cancellationDeadlineHours
        );
    }

    // ─── Méthodes utilitaires ─────────────────────────────────────────────────

    /**
     * Retourne la plage horaire formatée du déjeuner.
     *
     * @return Exemple : "11:30 - 14:00"
     */
    public String getLunchRange() {
        return lunchStart + " - " + lunchEnd;
    }

    /**
     * Retourne la plage horaire formatée du dîner.
     *
     * @return Exemple : "18:30 - 20:00"
     */
    public String getDinnerRange() {
        return dinnerStart + " - " + dinnerEnd;
    }
}
