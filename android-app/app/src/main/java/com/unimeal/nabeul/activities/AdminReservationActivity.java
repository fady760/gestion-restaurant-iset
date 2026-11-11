package com.unimeal.nabeul.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.textfield.TextInputEditText;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.ReservationAdapter;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gestion des réservations côté administrateur.
 * Affiche toutes les réservations du jour avec filtres.
 */
public class AdminReservationActivity extends AppCompatActivity {

    private RecyclerView rvReservations;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvNoReservations, tvDateHeader;
    private TextInputEditText etSearch;
    private ProgressBar progressBar;

    private ReservationRepository reservRepo;
    private ReservationAdapter adapter;
    private List<Reservation> allReservations = new ArrayList<>();
    private String currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reservation);

        reservRepo = new ReservationRepository();
        currentDate = DateUtils.getTodayDate();

        initViews();
        loadReservations();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Gestion des réservations");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvReservations = findViewById(R.id.rvReservations);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tvNoReservations = findViewById(R.id.tvNoReservations);
        tvDateHeader = findViewById(R.id.tvDateHeader);
        etSearch = findViewById(R.id.etSearch);
        progressBar = findViewById(R.id.progressBar);

        tvDateHeader.setText("Réservations — " + DateUtils.formatDate(currentDate));

        adapter = new ReservationAdapter(this, allReservations,
                new ReservationAdapter.OnReservationClickListener() {
                    @Override
                    public void onReservationClick(Reservation reservation) { }

                    @Override
                    public void onActionClick(Reservation reservation) {
                        // Afficher détails de la réservation
                        UIUtils.showToast(AdminReservationActivity.this,
                                reservation.getStudentName() + " — " + reservation.getStatus());
                    }
                }, true);

        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        rvReservations.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadReservations);

        // Recherche par nom ou numéro étudiant
        if (etSearch != null) {
            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                    filterBySearch(s.toString());
                }
                @Override public void afterTextChanged(android.text.Editable s) {}
            });
        }
    }

    private void loadReservations() {
        progressBar.setVisibility(View.VISIBLE);
        reservRepo.getAllReservationsByDate(currentDate, reservations -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            allReservations = reservations;
            adapter.updateData(allReservations);
            boolean isEmpty = allReservations.isEmpty();
            tvNoReservations.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvReservations.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }, e -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            UIUtils.showToast(this, "Erreur de chargement");
        });
    }

    private void filterBySearch(String query) {
        if (query.isEmpty()) {
            adapter.updateData(allReservations);
            return;
        }
        String lq = query.toLowerCase();
        List<Reservation> filtered = allReservations.stream()
                .filter(r -> (r.getStudentName() != null && r.getStudentName().toLowerCase().contains(lq))
                        || (r.getStudentNumber() != null && r.getStudentNumber().contains(lq)))
                .collect(Collectors.toList());
        adapter.updateData(filtered);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservations();
    }
}
