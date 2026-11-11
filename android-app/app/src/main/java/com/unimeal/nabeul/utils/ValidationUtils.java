package com.unimeal.nabeul.utils;

import android.util.Patterns;

/**
 * Utilitaires de validation des saisies utilisateur pour UniMeal.
 * Toutes les méthodes sont statiques – classe non instanciable.
 */
public final class ValidationUtils {

    // ─── Constructeur privé ───────────────────────────────────────────────────
    private ValidationUtils() {}

    // ─────────────────────────────────────────────────────────────────────────
    //  Validations individuelles
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Vérifie si l'adresse e-mail est valide selon {@link Patterns#EMAIL_ADDRESS}.
     *
     * @param email adresse e-mail à tester
     * @return true si valide
     */
    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    /**
     * Vérifie si le mot de passe respecte la longueur minimale (6 caractères).
     *
     * @param password mot de passe à tester
     * @return true si valide
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Vérifie que les deux mots de passe saisis sont identiques.
     *
     * @param p1 premier mot de passe
     * @param p2 confirmation du mot de passe
     * @return true si identiques (et non null)
     */
    public static boolean isPasswordMatch(String p1, String p2) {
        return p1 != null && p1.equals(p2);
    }

    /**
     * Vérifie qu'une chaîne n'est ni null ni vide (après trim).
     *
     * @param s chaîne à tester
     * @return true si non vide
     */
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    /**
     * Vérifie si l'identifiant étudiant est valide :
     * non vide et d'au moins 4 caractères.
     *
     * @param id identifiant étudiant
     * @return true si valide
     */
    public static boolean isValidStudentId(String id) {
        return isNotEmpty(id) && id.trim().length() >= 4;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Validation globale de l'inscription
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Valide l'ensemble des champs du formulaire d'inscription.
     *
     * @param fullName        nom complet de l'étudiant
     * @param email           adresse e-mail universitaire
     * @param studentId       numéro d'étudiant
     * @param password        mot de passe choisi
     * @param confirmPassword confirmation du mot de passe
     * @return {@code null} si tous les champs sont valides,
     *         sinon un message d'erreur en français
     */
    public static String validateRegistration(
            String fullName,
            String email,
            String studentId,
            String password,
            String confirmPassword) {

        if (!isNotEmpty(fullName)) {
            return "Veuillez saisir votre nom complet.";
        }

        if (!isValidEmail(email)) {
            return "Veuillez saisir une adresse e-mail valide.";
        }

        if (!isValidStudentId(studentId)) {
            return "Le numéro étudiant doit comporter au moins 4 caractères.";
        }

        if (!isValidPassword(password)) {
            return "Le mot de passe doit contenir au moins 6 caractères.";
        }

        if (!isPasswordMatch(password, confirmPassword)) {
            return "Les mots de passe ne correspondent pas.";
        }

        // Tous les champs sont valides
        return null;
    }

    /**
     * Valide les champs de connexion (e-mail et mot de passe).
     *
     * @param email    adresse e-mail
     * @param password mot de passe
     * @return null si valide, sinon un message d'erreur
     */
    public static String validateLogin(String email, String password) {
        if (!isValidEmail(email)) {
            return "Veuillez saisir une adresse e-mail valide.";
        }
        if (!isValidPassword(password)) {
            return "Le mot de passe doit contenir au moins 6 caractères.";
        }
        return null;
    }
}
