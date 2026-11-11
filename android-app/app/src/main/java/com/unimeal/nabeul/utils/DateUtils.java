package com.unimeal.nabeul.utils;

import android.util.Log;

import com.google.firebase.Timestamp;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Utilitaires de manipulation et de formatage des dates pour UniMeal.
 * Toutes les méthodes sont statiques – classe non instanciable.
 */
public final class DateUtils {

    private static final String TAG = "DateUtils";

    /** Format de stockage interne : "yyyy-MM-dd" */
    private static final String FORMAT_STORAGE = "yyyy-MM-dd";

    /** Format d'affichage complet en français : "dd MMMM yyyy" */
    private static final String FORMAT_DISPLAY = "dd MMMM yyyy";

    /** Format d'affichage date/heure : "dd/MM/yyyy HH:mm" */
    private static final String FORMAT_DATETIME = "dd/MM/yyyy HH:mm";

    // ─── Constructeur privé ───────────────────────────────────────────────────
    private DateUtils() {}

    // ─────────────────────────────────────────────────────────────────────────
    //  Méthodes publiques
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Retourne la date d'aujourd'hui au format "yyyy-MM-dd".
     *
     * @return chaîne représentant la date du jour
     */
    public static String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_STORAGE, Locale.FRENCH);
        return sdf.format(new Date());
    }

    /**
     * Convertit une date "yyyy-MM-dd" en libellé français "dd MMMM yyyy".
     *
     * @param dateStr date au format "yyyy-MM-dd"
     * @return date formatée, ou la chaîne originale en cas d'erreur
     */
    public static String formatDate(String dateStr) {
        try {
            SimpleDateFormat parser    = new SimpleDateFormat(FORMAT_STORAGE, Locale.FRENCH);
            SimpleDateFormat formatter = new SimpleDateFormat(FORMAT_DISPLAY,  Locale.FRENCH);
            Date date = parser.parse(dateStr);
            return date != null ? formatter.format(date) : dateStr;
        } catch (ParseException e) {
            Log.e(TAG, "formatDate – erreur de parsing : " + dateStr, e);
            return dateStr;
        }
    }

    /**
     * Formate un {@link Timestamp} Firestore en "dd/MM/yyyy HH:mm".
     *
     * @param ts Timestamp Firestore (peut être null)
     * @return chaîne formatée, ou "-" si le timestamp est null
     */
    public static String formatTimestamp(Timestamp ts) {
        if (ts == null) return "-";
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DATETIME, Locale.FRENCH);
        return sdf.format(ts.toDate());
    }

    /**
     * Retourne le nom français du jour de la semaine pour une date "yyyy-MM-dd".
     *
     * @param dateStr date au format "yyyy-MM-dd"
     * @return nom du jour ("Lundi", "Mardi", …), ou "" en cas d'erreur
     */
    public static String getDayOfWeekFrench(String dateStr) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat(FORMAT_STORAGE, Locale.FRENCH);
            Date date = parser.parse(dateStr);
            if (date == null) return "";

            SimpleDateFormat dayFormatter = new SimpleDateFormat("EEEE", Locale.FRENCH);
            String day = dayFormatter.format(date);
            // Met la première lettre en majuscule
            return day.substring(0, 1).toUpperCase(Locale.FRENCH) + day.substring(1);
        } catch (ParseException e) {
            Log.e(TAG, "getDayOfWeekFrench – erreur de parsing : " + dateStr, e);
            return "";
        }
    }

    /**
     * Vérifie si la date fournie correspond à aujourd'hui.
     *
     * @param dateStr date au format "yyyy-MM-dd"
     * @return true si c'est aujourd'hui
     */
    public static boolean isToday(String dateStr) {
        return getTodayDate().equals(dateStr);
    }

    /**
     * Vérifie si la date fournie est postérieure à aujourd'hui.
     *
     * @param dateStr date au format "yyyy-MM-dd"
     * @return true si la date est dans le futur
     */
    public static boolean isFuture(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_STORAGE, Locale.FRENCH);
            Date date  = sdf.parse(dateStr);
            Date today = sdf.parse(getTodayDate());
            return date != null && today != null && date.after(today);
        } catch (ParseException e) {
            Log.e(TAG, "isFuture – erreur de parsing : " + dateStr, e);
            return false;
        }
    }

    /**
     * Vérifie si la date fournie est antérieure à aujourd'hui.
     *
     * @param dateStr date au format "yyyy-MM-dd"
     * @return true si la date est dans le passé
     */
    public static boolean isPast(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_STORAGE, Locale.FRENCH);
            Date date  = sdf.parse(dateStr);
            Date today = sdf.parse(getTodayDate());
            return date != null && today != null && date.before(today);
        } catch (ParseException e) {
            Log.e(TAG, "isPast – erreur de parsing : " + dateStr, e);
            return false;
        }
    }

    /**
     * Retourne la liste des prochains {@code count} jours (aujourd'hui inclus)
     * sous forme de chaînes "yyyy-MM-dd".
     *
     * @param count nombre de jours à récupérer (≥ 1)
     * @return liste ordonnée de dates
     */
    public static List<String> getNextDays(int count) {
        List<String> days = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_STORAGE, Locale.FRENCH);
        Calendar calendar = Calendar.getInstance();

        for (int i = 0; i < count; i++) {
            days.add(sdf.format(calendar.getTime()));
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        return days;
    }

    /**
     * Retourne le libellé d'affichage d'un service de restauration.
     *
     * @param service clé interne du service ("lunch" ou "dinner")
     * @return "Déjeuner", "Dîner", ou la clé originale si inconnue
     */
    public static String getMealServiceDisplay(String service) {
        if (service == null) return "";
        switch (service) {
            case Constants.SERVICE_LUNCH:  return Constants.SERVICE_LUNCH_DISPLAY;
            case Constants.SERVICE_DINNER: return Constants.SERVICE_DINNER_DISPLAY;
            default:                       return service;
        }
    }
}
