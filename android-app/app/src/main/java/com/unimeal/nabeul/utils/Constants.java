package com.unimeal.nabeul.utils;

import com.unimeal.nabeul.BuildConfig;

/**
 * Constantes globales de l'application UniMeal.
 * Restaurant Universitaire de Nabeul.
 */
public final class Constants {

    // ─── Constructeur privé – classe utilitaire non instanciable ──────────────
    private Constants() {}

    // ─── Rôles utilisateur ────────────────────────────────────────────────────
    public static final String ROLE_STUDENT = "student";
    public static final String ROLE_ADMIN   = "admin";

    // ─── Statuts de réservation ───────────────────────────────────────────────
    public static final String STATUS_CONFIRMED  = "confirmée";
    public static final String STATUS_CANCELLED  = "annulée";
    public static final String STATUS_COLLECTED  = "récupérée";
    public static final String STATUS_MISSED     = "non présentée";

    // ─── Statuts de menu ──────────────────────────────────────────────────────
    public static final String MENU_STATUS_PUBLISHED = "published";
    public static final String MENU_STATUS_DRAFT     = "draft";

    // ─── Services de restauration (clés internes) ─────────────────────────────
    public static final String SERVICE_LUNCH  = "lunch";
    public static final String SERVICE_DINNER = "dinner";

    // ─── Services de restauration (libellés affichés) ─────────────────────────
    public static final String SERVICE_LUNCH_DISPLAY  = "Déjeuner";
    public static final String SERVICE_DINNER_DISPLAY = "Dîner";

    // ─── Noms des collections Firestore ───────────────────────────────────────
    public static final String COLLECTION_USERS            = "users";
    public static final String COLLECTION_MENUS            = "menus";
    public static final String COLLECTION_RESERVATIONS     = "reservations";
    public static final String COLLECTION_MEAL_COLLECTIONS = "meal_collections";
    public static final String COLLECTION_FEEDBACK         = "feedback";
    public static final String COLLECTION_ANNOUNCEMENTS    = "announcements";
    public static final String COLLECTION_PREDICTIONS      = "predictions";
    public static final String COLLECTION_SETTINGS         = "restaurant_settings";

    // ─── Champs Firestore ─────────────────────────────────────────────────────
    public static final String FIELD_ROLE       = "role";
    public static final String FIELD_IS_ACTIVE  = "isActive";
    public static final String FIELD_EMAIL      = "email";
    public static final String FIELD_STUDENT_ID = "studentId";
    public static final String FIELD_FULL_NAME  = "fullName";

    // ─── Document principal des paramètres ────────────────────────────────────
    public static final String SETTINGS_DOC_ID = "main";

    // ─── URL de l'API IA (injectée via BuildConfig) ───────────────────────────
    public static final String AI_API_BASE_URL = BuildConfig.AI_API_BASE_URL;

    // ─── Taille du QR code généré (en pixels) ────────────────────────────────
    public static final int QR_CODE_SIZE = 600;

    // ─── SharedPreferences ────────────────────────────────────────────────────
    public static final String PREFS_NAME    = "unimeal_prefs";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_ID   = "user_id";
}
