package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.databinding.ActivityLoginBinding;
import com.unimeal.nabeul.repositories.UserRepository;
import com.unimeal.nabeul.utils.PreferencesUtils;
import com.unimeal.nabeul.utils.UIUtils;
import com.unimeal.nabeul.utils.ValidationUtils;

/**
 * Activité de connexion de UniMeal.
 *
 * Permet à l'utilisateur (étudiant ou administrateur) de s'authentifier
 * via son adresse e-mail et son mot de passe Firebase.
 * Redirige vers le tableau de bord approprié selon le rôle récupéré depuis Firestore.
 */
public class LoginActivity extends AppCompatActivity {

    /** View Binding généré pour activity_login.xml */
    private ActivityLoginBinding binding;

    /** Référentiel d'accès aux données utilisateur (Firebase Auth + Firestore). */
    private UserRepository userRepository;

    /** Utilitaire de gestion des préférences partagées (rôle, session…). */
    private PreferencesUtils prefsUtils;

    // ─────────────────────────────────────────────────────────────
    //  Cycle de vie
    // ─────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialisation du View Binding
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialisation des dépendances
        userRepository = new UserRepository();
        prefsUtils     = new PreferencesUtils(this);

        // Configuration des écouteurs de clics
        setupClickListeners();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Libération du binding pour éviter les fuites mémoire
        binding = null;
    }

    // ─────────────────────────────────────────────────────────────
    //  Configuration des interactions UI
    // ─────────────────────────────────────────────────────────────

    /**
     * Associe les écouteurs de clics aux boutons et liens de l'interface.
     */
    private void setupClickListeners() {
        // Bouton "Se connecter"
        binding.btnLogin.setOnClickListener(v -> loginUser());

        // Lien "Mot de passe oublié ?"
        binding.tvForgotPassword.setOnClickListener(v -> forgotPassword());

        // Lien "Pas encore de compte ? S'inscrire"
        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    // ─────────────────────────────────────────────────────────────
    //  Logique de connexion
    // ─────────────────────────────────────────────────────────────

    /**
     * Collecte et valide les champs de connexion, puis lance l'authentification
     * Firebase. Redirige vers le tableau de bord adapté au rôle de l'utilisateur.
     */
    private void loginUser() {
        // Lecture des champs
        String email    = binding.etEmail.getText() != null
                          ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null
                          ? binding.etPassword.getText().toString().trim() : "";

        // Validation côté client
        String validationError = ValidationUtils.validateLogin(email, password);
        if (validationError != null) {
            UIUtils.showSnackbar(binding.getRoot(), validationError, false);
            return;
        }

        // Affichage de l'indicateur de chargement
        showLoading(true);

        // Appel au référentiel : authentification + récupération du rôle
        userRepository.loginUser(
            email,
            password,
            role -> {
                // ── Succès ──────────────────────────────────────────────
                showLoading(false);

                // Persistance du rôle en préférences partagées
                prefsUtils.saveUserRole(role);

                // Redirection selon le rôle
                if ("admin".equals(role)) {
                    startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
                } else {
                    startActivity(new Intent(LoginActivity.this, StudentDashboardActivity.class));
                }
                finish();
            },
            e -> {
                // ── Échec ────────────────────────────────────────────────
                showLoading(false);
                String errorMsg = resolveLoginError(e);
                UIUtils.showSnackbar(binding.getRoot(), errorMsg, false);
            }
        );
    }

    /**
     * Traduit une exception Firebase Auth en message d'erreur en français.
     *
     * @param e Exception levée par Firebase Auth.
     * @return Message d'erreur localisé en français.
     */
    private String resolveLoginError(Exception e) {
        if (e == null) {
            return getString(R.string.error_generic);
        }

        // Utilisateur inexistant (email introuvable)
        if (e instanceof FirebaseAuthInvalidUserException) {
            String errorCode = ((FirebaseAuthInvalidUserException) e).getErrorCode();
            if ("ERROR_USER_NOT_FOUND".equals(errorCode)
                    || "user-not-found".equals(errorCode)) {
                return "Email introuvable. Vérifiez votre adresse e-mail.";
            }
        }

        // Mot de passe incorrect
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            String errorCode = ((FirebaseAuthInvalidCredentialsException) e).getErrorCode();
            if ("ERROR_WRONG_PASSWORD".equals(errorCode)
                    || "wrong-password".equals(errorCode)) {
                return "Mot de passe incorrect. Veuillez réessayer.";
            }
        }

        // Analyse du message d'erreur brut pour les autres cas Firebase
        String message = e.getMessage();
        if (message != null) {
            if (message.contains("user-not-found")) {
                return "Email introuvable. Vérifiez votre adresse e-mail.";
            } else if (message.contains("wrong-password")) {
                return "Mot de passe incorrect. Veuillez réessayer.";
            } else if (message.contains("network")) {
                return "Erreur réseau. Vérifiez votre connexion Internet.";
            } else if (message.contains("too-many-requests")) {
                return "Trop de tentatives. Veuillez patienter avant de réessayer.";
            }
        }

        return getString(R.string.error_generic);
    }

    // ─────────────────────────────────────────────────────────────
    //  Mot de passe oublié
    // ─────────────────────────────────────────────────────────────

    /**
     * Envoie un e-mail de réinitialisation de mot de passe à l'adresse saisie.
     * Affiche un message de confirmation ou d'erreur via Snackbar.
     */
    private void forgotPassword() {
        String email = binding.etEmail.getText() != null
                       ? binding.etEmail.getText().toString().trim() : "";

        if (email.isEmpty()) {
            UIUtils.showSnackbar(
                    binding.getRoot(),
                    "Veuillez saisir votre adresse e-mail pour réinitialiser votre mot de passe.",
                    false);
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            UIUtils.showSnackbar(
                    binding.getRoot(),
                    "L'adresse e-mail saisie n'est pas valide.",
                    false);
            return;
        }

        // Envoi de l'e-mail de réinitialisation via Firebase Auth
        FirebaseAuth.getInstance()
                .sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        UIUtils.showSnackbar(
                                binding.getRoot(),
                                "E-mail de réinitialisation envoyé à " + email,
                                true);
                    } else {
                        UIUtils.showSnackbar(
                                binding.getRoot(),
                                "Impossible d'envoyer l'e-mail. Vérifiez l'adresse saisie.",
                                false);
                    }
                });
    }

    // ─────────────────────────────────────────────────────────────
    //  Helpers UI
    // ─────────────────────────────────────────────────────────────

    /**
     * Affiche ou masque l'indicateur de chargement et désactive/réactive
     * les contrôles interactifs de l'écran.
     *
     * @param loading {@code true} pour afficher le chargement, {@code false} pour le masquer.
     */
    private void showLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!loading);
        binding.etEmail.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);
        binding.tvForgotPassword.setEnabled(!loading);
        binding.tvRegister.setEnabled(!loading);
    }
}
