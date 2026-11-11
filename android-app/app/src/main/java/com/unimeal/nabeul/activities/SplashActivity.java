package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.User;
import com.unimeal.nabeul.repositories.UserRepository;

/**
 * Activité de démarrage (Splash Screen) de UniMeal.
 *
 * Vérifie si l'utilisateur est connecté via Firebase, puis redirige
 * vers le tableau de bord approprié selon son rôle (admin / étudiant),
 * ou vers l'écran de connexion si aucune session n'est active.
 */
public class SplashActivity extends AppCompatActivity {

    /** Délai d'affichage du splash screen en millisecondes. */
    private static final int SPLASH_DELAY_MS = 1500;

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        userRepository = new UserRepository();

        // Vérification de l'état de connexion Firebase
        if (!FirebaseManager.getInstance().isUserLoggedIn()) {
            // Aucun utilisateur connecté → aller à LoginActivity après le délai
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish();
            }, SPLASH_DELAY_MS);
        } else {
            // Utilisateur connecté → récupérer son profil Firestore pour connaître son rôle
            fetchCurrentUserAndNavigate();
        }
    }

    /**
     * Récupère le profil de l'utilisateur actuellement connecté depuis Firestore,
     * puis appelle {@link #navigateByRole(String, boolean)} pour la redirection.
     */
    private void fetchCurrentUserAndNavigate() {
        userRepository.getCurrentUser(user -> {
            if (user != null) {
                navigateByRole(user.getRole(), user.isActive());
            } else {
                // Profil introuvable → déconnexion préventive et retour au login
                FirebaseManager.getInstance().signOut();
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish();
            }
        }, e -> {
            // Erreur réseau ou Firestore → retour au login par sécurité
            FirebaseManager.getInstance().signOut();
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        });
    }

    /**
     * Redirige l'utilisateur vers l'activité correspondant à son rôle.
     *
     * @param role     Rôle de l'utilisateur : "admin" ou "student".
     * @param isActive Indique si le compte étudiant est actif.
     */
    private void navigateByRole(String role, boolean isActive) {
        if (role == null) {
            // Rôle non défini → retour au login
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
            return;
        }

        switch (role) {
            case "admin":
                // Administrateur → tableau de bord admin
                startActivity(new Intent(SplashActivity.this, AdminDashboardActivity.class));
                finish();
                break;

            case "student":
                if (isActive) {
                    // Étudiant actif → tableau de bord étudiant
                    startActivity(new Intent(SplashActivity.this, StudentDashboardActivity.class));
                    finish();
                } else {
                    // Compte désactivé → déconnexion et message d'erreur
                    FirebaseManager.getInstance().signOut();
                    Toast.makeText(this, "Compte désactivé", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                    finish();
                }
                break;

            default:
                // Rôle inconnu → retour au login par sécurité
                FirebaseManager.getInstance().signOut();
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish();
                break;
        }
    }
}
