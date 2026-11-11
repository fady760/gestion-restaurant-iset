package com.unimeal.nabeul.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

/**
 * FirebaseManager — Singleton centralisant les instances Firebase.
 * Fournit un accès unique à FirebaseAuth, FirebaseFirestore et FirebaseStorage
 * depuis n'importe quelle couche de l'application UniMeal.
 */
public class FirebaseManager {

    private static volatile FirebaseManager instance;

    private final FirebaseAuth      auth;
    private final FirebaseFirestore firestore;
    private final FirebaseStorage   storage;

    // -------------------------------------------------------------------------
    // Constructeur privé
    // -------------------------------------------------------------------------

    private FirebaseManager() {
        auth      = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        storage   = FirebaseStorage.getInstance();
    }

    // -------------------------------------------------------------------------
    // Accès singleton (double-checked locking)
    // -------------------------------------------------------------------------

    /**
     * Retourne l'instance unique de FirebaseManager.
     * Thread-safe grâce au double-checked locking.
     */
    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    // -------------------------------------------------------------------------
    // Accesseurs aux services Firebase
    // -------------------------------------------------------------------------

    /** Retourne l'instance FirebaseAuth. */
    public FirebaseAuth getAuth() {
        return auth;
    }

    /** Retourne l'instance FirebaseFirestore. */
    public FirebaseFirestore getFirestore() {
        return firestore;
    }

    /** Retourne l'instance FirebaseStorage. */
    public FirebaseStorage getStorage() {
        return storage;
    }

    // -------------------------------------------------------------------------
    // Méthodes utilitaires d'authentification
    // -------------------------------------------------------------------------

    /**
     * Vérifie si un utilisateur est actuellement connecté.
     *
     * @return true si un utilisateur Firebase est authentifié, false sinon.
     */
    public boolean isUserLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    /**
     * Retourne l'UID de l'utilisateur connecté.
     *
     * @return UID sous forme de String, ou null si aucun utilisateur n'est connecté.
     */
    public String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    /**
     * Déconnecte l'utilisateur actuellement authentifié via Firebase Auth.
     */
    public void signOut() {
        auth.signOut();
    }
}
