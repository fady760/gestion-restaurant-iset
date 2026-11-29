package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.ReservationAdapter;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.models.User;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.repositories.UserRepository;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.PreferencesUtils;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Profil et statistiques de l'étudiant connecté.
 * Inclut l'historique des réservations (avec filtres) directement dans la page.
 */
public class StudentProfileActivity extends AppCompatActivity {

    // ── Profile views ──────────────────────────────────────────────────────────
    private TextView tvProfileName, tvProfileEmail, tvProfileRole;
    private TextView tvInfoName, tvInfoStudentId, tvInfoEmail, tvInfoJoined;
    private TextView tvStatReservations, tvStatCollected;
    private MaterialButton btnLogout;
    private ProgressBar progressBar;
    private BottomNavigationView bottomNav;

    // ── History views ───────────────────────────────────────────────────────────
    private RecyclerView rvReservations;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvNoReservations;
    private ProgressBar progressBarHistory;
    private Chip chipAll, chipConfirmed, chipCollected, chipCancelled, chipMissed;

    // ── Repositories ────────────────────────────────────────────────────────────
    private UserRepository userRepo;
    private ReservationRepository reservRepo;
    private PreferencesUtils prefs;
    private String currentUserId;

    // ── History state ───────────────────────────────────────────────────────────
    private ReservationAdapter reservationAdapter;
    private List<Reservation> allReservations = new ArrayList<>();
    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        userRepo = new UserRepository();
        reservRepo = new ReservationRepository();
        prefs = new PreferencesUtils(this);
        currentUserId = FirebaseManager.getInstance().getCurrentUserId();

        initViews();
        setupBottomNavigation();
        loadProfileData();
        loadReservations();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mon profil");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Profile info
        tvProfileName    = findViewById(R.id.tvProfileName);
        tvProfileEmail   = findViewById(R.id.tvProfileEmail);
        tvProfileRole    = findViewById(R.id.tvProfileRole);
        tvInfoName       = findViewById(R.id.tvInfoName);
        tvInfoStudentId  = findViewById(R.id.tvInfoStudentId);
        tvInfoEmail      = findViewById(R.id.tvInfoEmail);
        tvInfoJoined     = findViewById(R.id.tvInfoJoined);
        tvStatReservations = findViewById(R.id.tvStatReservations);
        tvStatCollected  = findViewById(R.id.tvStatCollected);
        btnLogout        = findViewById(R.id.btnLogout);
        progressBar      = findViewById(R.id.progressBar);
        bottomNav        = findViewById(R.id.bottomNav);

        // History section
        rvReservations    = findViewById(R.id.rvReservations);
        swipeRefresh      = findViewById(R.id.swipeRefresh);
        tvNoReservations  = findViewById(R.id.tvNoReservations);
        progressBarHistory = findViewById(R.id.progressBarHistory);
        chipAll           = findViewById(R.id.chipAll);
        chipConfirmed     = findViewById(R.id.chipConfirmed);
        chipCollected     = findViewById(R.id.chipCollected);
        chipCancelled     = findViewById(R.id.chipCancelled);
        chipMissed        = findViewById(R.id.chipMissed);

        // History adapter
        reservationAdapter = new ReservationAdapter(this, new ArrayList<>(),
                new ReservationAdapter.OnReservationClickListener() {
                    @Override
                    public void onReservationClick(Reservation reservation) { }

                    @Override
                    public void onActionClick(Reservation reservation) {
                        if (Constants.STATUS_CONFIRMED.equals(reservation.getStatus())) {
                            Intent intent = new Intent(StudentProfileActivity.this, QRCodeActivity.class);
                            intent.putExtra("reservation_id", reservation.getReservationId());
                            startActivity(intent);
                        }
                    }
                }, false);

        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        rvReservations.setAdapter(reservationAdapter);

        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeResources(R.color.primary);
            swipeRefresh.setOnRefreshListener(this::loadReservations);
        }

        // Chip filters
        if (chipAll != null)       chipAll.setOnClickListener(v -> filterReservations("all"));
        if (chipConfirmed != null) chipConfirmed.setOnClickListener(v -> filterReservations(Constants.STATUS_CONFIRMED));
        if (chipCollected != null) chipCollected.setOnClickListener(v -> filterReservations(Constants.STATUS_COLLECTED));
        if (chipCancelled != null) chipCancelled.setOnClickListener(v -> filterReservations(Constants.STATUS_CANCELLED));
        if (chipMissed != null)    chipMissed.setOnClickListener(v -> filterReservations(Constants.STATUS_MISSED));

        // Logout
        btnLogout.setOnClickListener(v -> logout());
    }

    private void setupBottomNavigation() {
        if (bottomNav == null) return;
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) {
                return true;
            } else if (id == R.id.nav_home) {
                startActivity(new Intent(this, StudentDashboardActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_menu) {
                startActivity(new Intent(this, MenuActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_reservations) {
                // Réservations is now this profile screen – already here
                return true;
            }
            return false;
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Profile data
    // ─────────────────────────────────────────────────────────────────────────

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

    // ─────────────────────────────────────────────────────────────────────────
    //  Reservation history
    // ─────────────────────────────────────────────────────────────────────────

    private void loadReservations() {
        if (currentUserId == null) return;
        if (progressBarHistory != null) progressBarHistory.setVisibility(View.VISIBLE);
        reservRepo.getStudentReservations(currentUserId,
                reservations -> {
                    if (progressBarHistory != null) progressBarHistory.setVisibility(View.GONE);
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                    allReservations = reservations;
                    filterReservations(currentFilter);
                },
                e -> {
                    if (progressBarHistory != null) progressBarHistory.setVisibility(View.GONE);
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                    UIUtils.showToast(this, "Erreur de chargement des réservations");
                }
        );
    }

    private void filterReservations(String filter) {
        currentFilter = filter;
        List<Reservation> filtered;
        if ("all".equals(filter)) {
            filtered = allReservations;
        } else {
            filtered = allReservations.stream()
                    .filter(r -> filter.equals(r.getStatus()))
                    .collect(Collectors.toList());
        }
        reservationAdapter.updateData(filtered);
        boolean isEmpty = filtered.isEmpty();
        if (tvNoReservations != null) tvNoReservations.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (rvReservations != null) rvReservations.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Logout
    // ─────────────────────────────────────────────────────────────────────────

    private void logout() {
        prefs.clearAll();
        FirebaseManager.getInstance().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservations();
    }
}
