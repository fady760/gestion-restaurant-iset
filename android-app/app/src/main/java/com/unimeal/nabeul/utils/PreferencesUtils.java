package com.unimeal.nabeul.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper SharedPreferences pour UniMeal.
 * Encapsule la persistance locale des données de session de l'utilisateur.
 */
public class PreferencesUtils {

    /** Instance SharedPreferences partagée dans toute la session. */
    private final SharedPreferences prefs;

    // ─────────────────────────────────────────────────────────────────────────
    //  Constructeur
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Initialise le helper avec le fichier de préférences de l'application.
     *
     * @param context contexte Android (Activity, Fragment, Service, etc.)
     */
    public PreferencesUtils(Context context) {
        prefs = context.getApplicationContext()
                       .getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Rôle utilisateur
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sauvegarde le rôle de l'utilisateur connecté.
     *
     * @param role {@link Constants#ROLE_STUDENT} ou {@link Constants#ROLE_ADMIN}
     */
    public void saveUserRole(String role) {
        prefs.edit().putString(Constants.KEY_USER_ROLE, role).apply();
    }

    /**
     * Récupère le rôle sauvegardé de l'utilisateur.
     *
     * @return rôle sauvegardé, ou {@code ""} si absent
     */
    public String getUserRole() {
        return prefs.getString(Constants.KEY_USER_ROLE, "");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Nom de l'utilisateur
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sauvegarde le nom complet de l'utilisateur connecté.
     *
     * @param name nom complet
     */
    public void saveUserName(String name) {
        prefs.edit().putString(Constants.KEY_USER_NAME, name).apply();
    }

    /**
     * Récupère le nom sauvegardé de l'utilisateur.
     *
     * @return nom sauvegardé, ou {@code ""} si absent
     */
    public String getUserName() {
        return prefs.getString(Constants.KEY_USER_NAME, "");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Identifiant utilisateur (UID Firebase)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sauvegarde l'UID Firebase de l'utilisateur connecté.
     *
     * @param id UID Firebase Auth
     */
    public void saveUserId(String id) {
        prefs.edit().putString(Constants.KEY_USER_ID, id).apply();
    }

    /**
     * Récupère l'UID Firebase sauvegardé.
     *
     * @return UID sauvegardé, ou {@code ""} si absent
     */
    public String getUserId() {
        return prefs.getString(Constants.KEY_USER_ID, "");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Nettoyage (déconnexion)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Efface l'intégralité des préférences sauvegardées.
     * Doit être appelé lors de la déconnexion de l'utilisateur.
     */
    public void clearAll() {
        prefs.edit().clear().apply();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers génériques booléens
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sauvegarde une valeur booléenne arbitraire.
     *
     * @param key   clé de préférence
     * @param value valeur à sauvegarder
     */
    public void saveBoolean(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    /**
     * Récupère une valeur booléenne arbitraire.
     *
     * @param key    clé de préférence
     * @param defVal valeur par défaut si la clé est absente
     * @return valeur sauvegardée ou {@code defVal}
     */
    public boolean getBoolean(String key, boolean defVal) {
        return prefs.getBoolean(key, defVal);
    }
}
