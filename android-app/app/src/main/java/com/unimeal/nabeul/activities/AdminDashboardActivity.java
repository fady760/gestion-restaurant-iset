package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.repositories.MenuRepository;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.repositories.SettingsRepository;
import com.unimeal.nabeul.repositories.UserRepository;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.Map;

/**
 * Tableau de bord administrateur.
 * Affiche les KPIs en temps réel et donne accès aux modules de gestion.
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvStatStudents, tvStatReservations, tvStatCollected,
            tvStatRemaining, tvStatCancelled, tvStatMenus;
    private ProgressBar progressBar;
    private BottomNavigationView bottomNav;

    private UserRepository userRepo;
    private MenuRepository menuRepo;
    private ReservationRepository reservRepo;
    private SettingsRepository settingsRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        userRepo = new UserRepository();
        menuRepo = new MenuRepository();
        reservRepo = new ReservationRepository();
        settingsRepo = new SettingsRepository();

        initViews();
        setupBottomNavigation();
        loadStats();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tableau de bord");
        }

        tvStatStudents = findViewById(R.id.tvStatStudents);
        tvStatReservations = findViewById(R.id.tvStatReservations);
        tvStatCollected = findViewById(R.id.tvStatCollected);
        tvStatRemaining = findViewById(R.id.tvStatRemaining);
        tvStatCancelled = findViewById(R.id.tvStatCancelled);
        tvStatMenus = findViewById(R.id.tvStatMenus);
        progressBar = findViewById(R.id.progressBar);
        bottomNav = findViewById(R.id.bottomNav);

        // Quick action cards
        MaterialCardView cardMenus = findViewById(R.id.cardQuickMenus);
        MaterialCardView cardReservations = findViewById(R.id.cardQuickReservations);
        MaterialCardView cardStudents = findViewById(R.id.cardQuickStudents);
        MaterialCardView cardPredictions = findViewById(R.id.cardQuickPredictions);
        MaterialCardView cardScanner = findViewById(R.id.cardQuickScanner);
        MaterialCardView cardFeedback = findViewById(R.id.cardQuickFeedback);
        MaterialCardView cardSettings = findViewById(R.id.cardQuickSettings);

        if (cardMenus != null) cardMenus.setOnClickListener(v ->
                startActivity(new Intent(this, AdminMenuActivity.class)));
        if (cardReservations != null) cardReservations.setOnClickListener(v ->
                startActivity(new Intent(this, AdminReservationActivity.class)));
        if (cardStudents != null) cardStudents.setOnClickListener(v ->
                startActivity(new Intent(this, AdminStudentActivity.class)));
        if (cardPredictions != null) cardPredictions.setOnClickListener(v ->
                startActivity(new Intent(this, AdminPredictionActivity.class)));
        if (cardScanner != null) cardScanner.setOnClickListener(v ->
                startActivity(new Intent(this, QRScannerActivity.class)));
        if (cardFeedback != null) cardFeedback.setOnClickListener(v ->
                startActivity(new Intent(this, AdminFeedbackActivity.class)));
        if (cardSettings != null) cardSettings.setOnClickListener(v ->
                startActivity(new Intent(this, AdminSettingsActivity.class)));
    }

    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.admin_nav_dashboard);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.admin_nav_dashboard) {
                return true;
            } else if (id == R.id.admin_nav_menus) {
                startActivity(new Intent(this, AdminMenuActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.admin_nav_reservations) {
                startActivity(new Intent(this, AdminReservationActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.admin_nav_students) {
                startActivity(new Intent(this, AdminStudentActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.admin_nav_predictions) {
                startActivity(new Intent(this, AdminPredictionActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void loadStats() {
        progressBar.setVisibility(View.VISIBLE);

        // Réservations du jour
        reservRepo.getTodayStats(stats -> {
            tvStatReservations.setText(String.valueOf(stats.getOrDefault("total", 0)));
            tvStatCollected.setText(String.valueOf(stats.getOrDefault("collected", 0)));
            tvStatRemaining.setText(String.valueOf(stats.getOrDefault("remaining", 0)));
            tvStatCancelled.setText(String.valueOf(stats.getOrDefault("cancelled", 0)));
            progressBar.setVisibility(View.GONE);
        }, e -> progressBar.setVisibility(View.GONE));

        // Nombre d'étudiants
        userRepo.getAllStudents(students -> {
            tvStatStudents.setText(String.valueOf(students.size()));
        }, e -> tvStatStudents.setText("?"));

        // Menus publiés
        menuRepo.getPublishedMenuCount(count -> {
            tvStatMenus.setText(String.valueOf(count));
        }, e -> tvStatMenus.setText("?"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            FirebaseManager.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
