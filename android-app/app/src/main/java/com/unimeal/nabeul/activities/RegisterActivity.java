package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.databinding.ActivityRegisterBinding;
import com.unimeal.nabeul.models.User;
import com.unimeal.nabeul.repositories.UserRepository;
import com.unimeal.nabeul.utils.UIUtils;
import com.unimeal.nabeul.utils.ValidationUtils;

/**
 * Activité d'inscription des nouveaux étudiants de UniMeal.
 *
 * Permet à un étudiant de créer un compte en saisissant ses informations
 * personnelles. Le compte est créé via Firebase Auth et les données sont
 * stockées dans Firestore avec le rôle "student" et le statut actif.
 */
public class RegisterActivity extends AppCompatActivity {

    /** View Binding généré pour activity_register.xml */
    private ActivityRegisterBinding binding;

    /** Référentiel d'accès aux données utilisateur (Firebase Auth + Firestore). */
    private UserRepository userRepository;

    // ─────────────────────────────────────────────────────────────
    //  Cycle de vie
    // ─────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialisation du View Binding
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialisation du référentiel
        userRepository = new UserRepository();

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
        // Bouton "S'inscrire"
        binding.btnRegister.setOnClickListener(v -> registerStudent());

        // Lien "Déjà un compte ? Se connecter"
        binding.tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    // ─────────────────────────────────────────────────────────────
    //  Logique d'inscription
    // ─────────────────────────────────────────────────────────────

    /**
     * Collecte et valide les données du formulaire d'inscription, puis crée
     * le compte Firebase Auth et le profil Firestore de l'étudiant.
     */
    private void registerStudent() {
        // ── Lecture des champs ──────────────────────────────────────
        String fullName       = binding.etFullName.getText() != null
                                ? binding.etFullName.getText().toString().trim() : "";
        String email          = binding.etEmail.getText() != null
                                ? binding.etEmail.getText().toString().trim() : "";
        String studentId      = binding.etStudentId.getText() != null
                                ? binding.etStudentId.getText().toString().trim() : "";
        String password       = binding.etPassword.getText() != null
                                ? binding.etPassword.getText().toString().trim() : "";
        String confirmPassword = binding.etConfirmPassword.getText() != null
                                ? binding.etConfirmPassword.getText().toString().trim() : "";

        // ── Validation côté client ──────────────────────────────────
        String validationError = ValidationUtils.validateRegistration(
                fullName, email, studentId, password, confirmPassword);
        if (validationError != null) {
            UIUtils.showSnackbar(binding.getRoot(), validationError, false);
            return;
        }

        // ── Affichage du chargement ─────────────────────────────────
        showLoading(true);

        // ── Construction de l'objet User ────────────────────────────
        User newStudent = new User();
        newStudent.setFullName(fullName);
        newStudent.setEmail(email);
        newStudent.setStudentId(studentId);
        newStudent.setRole("student");
        newStudent.setActive(true);

        // ── Création du compte via le référentiel ───────────────────
        userRepository.registerUser(
            email,
            password,
            newStudent,
            task -> {
                showLoading(false);
                if (task.isSuccessful()) {
                    Toast.makeText(
                            RegisterActivity.this,
                            "Inscription réussie ! Bienvenue " + fullName + " 🎉",
                            Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(RegisterActivity.this, StudentDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    String errorMsg = resolveRegistrationError(task.getException());
                    UIUtils.showSnackbar(binding.getRoot(), errorMsg, false);
                }
            }
        );
    }

    /**
     * Traduit une exception Firebase en message d'erreur compréhensible en français.
     *
     * @param e Exception levée par Firebase lors de l'inscription.
     * @return Message d'erreur localisé en français.
     */
    private String resolveRegistrationError(Exception e) {
        if (e == null) {
            return getString(R.string.error_generic);
        }

        String message = e.getMessage();
        if (message != null) {
            if (message.contains("email-already-in-use")
                    || message.contains("already-exists")) {
                return "Cette adresse e-mail est déjà utilisée par un autre compte.";
            } else if (message.contains("invalid-email")) {
                return "L'adresse e-mail saisie n'est pas valide.";
            } else if (message.contains("weak-password")) {
                return "Le mot de passe est trop faible. Utilisez au moins 6 caractères.";
            } else if (message.contains("network")) {
                return "Erreur réseau. Vérifiez votre connexion Internet.";
            } else if (message.contains("operation-not-allowed")) {
                return "L'authentification par e-mail/mot de passe n'est pas activée dans Firebase Console.";
            }
        }

        return message != null ? "Erreur : " + message : getString(R.string.error_generic);
    }

    // ─────────────────────────────────────────────────────────────
    //  Helpers UI
    // ─────────────────────────────────────────────────────────────

    /**
     * Affiche ou masque l'indicateur de chargement et désactive/réactive
     * les contrôles interactifs du formulaire d'inscription.
     *
     * @param loading {@code true} pour afficher le chargement, {@code false} pour le masquer.
     */
    private void showLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!loading);
        binding.etFullName.setEnabled(!loading);
        binding.etEmail.setEnabled(!loading);
        binding.etStudentId.setEnabled(!loading);
        binding.etPassword.setEnabled(!loading);
        binding.etConfirmPassword.setEnabled(!loading);
        binding.tvLogin.setEnabled(!loading);
    }
}
