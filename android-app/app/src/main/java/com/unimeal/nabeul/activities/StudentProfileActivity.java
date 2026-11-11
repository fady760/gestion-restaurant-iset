package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.User;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.repositories.UserRepository;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.PreferencesUtils;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.stream.Collectors;

/**
 * Profil et statistiques de l'étudiant connecté.
 */
public class StudentProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileEmail, tvProfileRole;
    private TextView tvInfoName, tvInfoStudentId, tvInfoEmail, tvInfoJoined;
    private TextView tvStatReservations, tvStatCollected;
    private MaterialButton btnLogout, btnFeedback;
    private ProgressBar progressBar;

    private UserRepository userRepo;
    private ReservationRepository reservRepo;
    private PreferencesUtils prefs;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        userRepo = new UserRepository();
        reservRepo = new ReservationRepository();
        prefs = new PreferencesUtils(this);
        currentUserId = FirebaseManager.getInstance().getCurrentUserId();

        initViews();
        loadProfileData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mon profil");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileRole = findViewById(R.id.tvProfileRole);
        tvInfoName = findViewById(R.id.tvInfoName);
        tvInfoStudentId = findViewById(R.id.tvInfoStudentId);
        tvInfoEmail = findViewById(R.id.tvInfoEmail);
        tvInfoJoined = findViewById(R.id.tvInfoJoined);
        tvStatReservations = findViewById(R.id.tvStatReservations);
        tvStatCollected = findViewById(R.id.tvStatCollected);
        btnLogout = findViewById(R.id.btnLogout);
        btnFeedback = findViewById(R.id.btnFeedback);
        progressBar = findViewById(R.id.progressBar);

        if (btnFeedback != null) {
            btnFeedback.setOnClickListener(v ->
                    startActivity(new Intent(this, FeedbackActivity.class)));
        }

        btnLogout.setOnClickListener(v -> logout());
    }

    private void loadProfileData() {
        if (currentUserId == null) return;
        progressBar.setVisibility(View.VISIBLE);

        userRepo.getUserById(currentUserId,
                user -> {
                    progressBar.setVisibility(View.GONE);
                    populateUser(user);
                    loadStats();
                },
                e -> {
                    progressBar.setVisibility(View.GONE);
                    UIUtils.showToast(this, "Erreur de chargement du profil");
                }
        );
    }

    private void populateUser(User user) {
        tvProfileName.setText(user.getFullName());
        tvProfileEmail.setText(user.getEmail());
        tvProfileRole.setText("Étudiant");
        tvInfoName.setText(user.getFullName());
        tvInfoStudentId.setText(user.getStudentId() != null ? user.getStudentId() : "-");
        tvInfoEmail.setText(user.getEmail());
        if (user.getCreatedAt() != null) {
            tvInfoJoined.setText(DateUtils.formatTimestamp(user.getCreatedAt()));
        }
    }

    private void loadStats() {
        reservRepo.getStudentReservations(currentUserId,
                reservations -> {
                    tvStatReservations.setText(String.valueOf(reservations.size()));
                    long collected = reservations.stream()
                            .filter(r -> "récupérée".equals(r.getStatus()))
                            .count();
                    tvStatCollected.setText(String.valueOf(collected));
                },
                e -> { /* ignore */ }
        );
    }

    private void logout() {
        prefs.clearAll();
        FirebaseManager.getInstance().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
