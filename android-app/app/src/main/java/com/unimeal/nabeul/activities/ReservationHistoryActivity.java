package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.Chip;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.ReservationAdapter;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Historique de toutes les réservations de l'étudiant avec filtres par statut.
 */
public class ReservationHistoryActivity extends AppCompatActivity {

    private RecyclerView rvReservations;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvNoReservations;
    private ProgressBar progressBar;
    private Chip chipAll, chipConfirmed, chipCollected, chipCancelled, chipMissed;

    private ReservationRepository reservRepo;
    private ReservationAdapter adapter;
    private List<Reservation> allReservations = new ArrayList<>();
    private String currentFilter = "all";
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_history);

        reservRepo = new ReservationRepository();
        currentUserId = FirebaseManager.getInstance().getCurrentUserId();

        initViews();
        setupChipFilters();
        loadReservations();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mes réservations");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvReservations = findViewById(R.id.rvReservations);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tvNoReservations = findViewById(R.id.tvNoReservations);
        progressBar = findViewById(R.id.progressBar);
        chipAll = findViewById(R.id.chipAll);
        chipConfirmed = findViewById(R.id.chipConfirmed);
        chipCollected = findViewById(R.id.chipCollected);
        chipCancelled = findViewById(R.id.chipCancelled);
        chipMissed = findViewById(R.id.chipMissed);

        adapter = new ReservationAdapter(this, new ArrayList<>(),
                new ReservationAdapter.OnReservationClickListener() {
                    @Override
                    public void onReservationClick(Reservation reservation) {
                        // rien pour l'instant (détails inline)
                    }

                    @Override
                    public void onActionClick(Reservation reservation) {
                        if (Constants.STATUS_CONFIRMED.equals(reservation.getStatus())) {
                            Intent intent = new Intent(ReservationHistoryActivity.this, QRCodeActivity.class);
                            intent.putExtra("reservation_id", reservation.getReservationId());
                            startActivity(intent);
                        }
                    }
                }, false);

        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        rvReservations.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(() -> loadReservations());
    }

    private void setupChipFilters() {
        chipAll.setOnClickListener(v -> filterReservations("all"));
        chipConfirmed.setOnClickListener(v -> filterReservations(Constants.STATUS_CONFIRMED));
        chipCollected.setOnClickListener(v -> filterReservations(Constants.STATUS_COLLECTED));
        chipCancelled.setOnClickListener(v -> filterReservations(Constants.STATUS_CANCELLED));
        chipMissed.setOnClickListener(v -> filterReservations(Constants.STATUS_MISSED));
    }

    private void loadReservations() {
        if (currentUserId == null) return;
        progressBar.setVisibility(View.VISIBLE);
        reservRepo.getStudentReservations(currentUserId,
                reservations -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    allReservations = reservations;
                    filterReservations(currentFilter);
                },
                e -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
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
        adapter.updateData(filtered);
        boolean isEmpty = filtered.isEmpty();
        tvNoReservations.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvReservations.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
