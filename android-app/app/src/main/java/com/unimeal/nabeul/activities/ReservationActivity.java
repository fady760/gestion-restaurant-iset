package com.unimeal.nabeul.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.repositories.MenuRepository;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.PreferencesUtils;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;

/**
 * Écran de réservation d'un repas.
 * Permet à l'étudiant de choisir date et service, vérifie la disponibilité et crée la réservation.
 */
public class ReservationActivity extends AppCompatActivity {

    private TextInputEditText etDate;
    private RadioGroup rgMealService;
    private RadioButton rbLunch, rbDinner;
    private TextView tvPreviewMenu, tvCapacityInfo, tvError;
    private MaterialButton btnConfirm;
    private ProgressBar progressBar;

    private MenuRepository menuRepo;
    private ReservationRepository reservRepo;
    private PreferencesUtils prefs;

    private String selectedDate;
    private String selectedService = Constants.SERVICE_LUNCH;
    private Menu currentMenu;
    private String currentUserId;
    private String currentUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        menuRepo = new MenuRepository();
        reservRepo = new ReservationRepository();
        prefs = new PreferencesUtils(this);
        currentUserId = FirebaseManager.getInstance().getCurrentUserId();
        currentUserName = prefs.getUserName();

        selectedDate = DateUtils.getTodayDate();

        initViews();

        etDate.setText(DateUtils.formatDate(selectedDate));
        etDate.setEnabled(false);

        String extraService = getIntent().getStringExtra("menu_service");
        if (Constants.SERVICE_DINNER.equals(extraService)) {
            rbDinner.setChecked(true);
            selectedService = Constants.SERVICE_DINNER;
        }
        loadMenuPreview();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Nouvelle réservation");
            }
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } else {
            View btnBack = findViewById(R.id.btnBack);
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> onBackPressed());
            }
        }

        etDate = findViewById(R.id.etDate);
        rgMealService = findViewById(R.id.rgMealService);
        rbLunch = findViewById(R.id.rbLunch);
        rbDinner = findViewById(R.id.rbDinner);
        tvPreviewMenu = findViewById(R.id.tvPreviewMenu);
        tvCapacityInfo = findViewById(R.id.tvCapacityInfo);
        tvError = findViewById(R.id.tvError);
        btnConfirm = findViewById(R.id.btnConfirmReservation);
        progressBar = findViewById(R.id.progressBar);

        // Sélecteur de date
        etDate.setOnClickListener(v -> showDatePicker());
        etDate.setFocusable(false);

        // Service repas
        rgMealService.setOnCheckedChangeListener((group, checkedId) -> {
            selectedService = (checkedId == R.id.rbDinner)
                    ? Constants.SERVICE_DINNER : Constants.SERVICE_LUNCH;
            if (selectedDate != null) loadMenuPreview();
        });

        btnConfirm.setOnClickListener(v -> confirmReservation());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
                    etDate.setText(DateUtils.formatDate(selectedDate));
                    loadMenuPreview();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void loadMenuPreview() {
        if (selectedDate == null) return;
        tvPreviewMenu.setText("Chargement du menu…");
        tvCapacityInfo.setText("");
        currentMenu = null;

        menuRepo.getMenusByDate(selectedDate, menus -> {
            Menu found = null;
            if (menus != null && !menus.isEmpty()) {
                for (Menu m : menus) {
                    if (selectedService.equalsIgnoreCase(m.getMealService())) {
                        found = m;
                        break;
                    }
                }
                if (found == null) {
                    found = menus.get(0);
                    selectedService = found.getMealService();
                    if (Constants.SERVICE_DINNER.equalsIgnoreCase(selectedService)) {
                        rbDinner.setChecked(true);
                    } else {
                        rbLunch.setChecked(true);
                    }
                }
            }

            if (found == null) {
                tvPreviewMenu.setText("Aucun menu disponible pour ce service.");
                tvCapacityInfo.setText("");
                currentMenu = null;
            } else {
                currentMenu = found;
                String preview = "Entrée : " + (found.getStarter() != null ? found.getStarter() : "-")
                        + "\nPlat : " + (found.getMainCourse() != null ? found.getMainCourse() : "-")
                        + "\nDessert : " + (found.getDessert() != null ? found.getDessert() : "-");
                tvPreviewMenu.setText(preview);
                int available = found.getCapacity() - found.getReservedCount();
                tvCapacityInfo.setText("Places disponibles : " + available + "/" + found.getCapacity());
                if (found.isFull()) {
                    tvCapacityInfo.setText("⚠ Capacité maximale atteinte");
                    tvCapacityInfo.setTextColor(getColor(R.color.error));
                }
            }
        }, e -> tvPreviewMenu.setText("Erreur lors du chargement du menu."));
    }

    private void confirmReservation() {
        tvError.setVisibility(View.GONE);

        if (selectedDate == null) {
            tvError.setText("Veuillez sélectionner une date.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }
        if (currentMenu == null) {
            tvError.setText("Aucun menu disponible pour ce service à cette date.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }
        if (currentMenu.isFull()) {
            tvError.setText(getString(R.string.error_capacity_full));
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnConfirm.setEnabled(false);

        // Vérifier doublon
        reservRepo.checkDuplicateReservation(currentUserId, selectedDate, selectedService,
                isDuplicate -> {
                    if (isDuplicate) {
                        progressBar.setVisibility(View.GONE);
                        btnConfirm.setEnabled(true);
                        tvError.setText(getString(R.string.error_duplicate_reservation));
                        tvError.setVisibility(View.VISIBLE);
                        return;
                    }
                    // Créer la réservation
                    Reservation reservation = new Reservation();
                    reservation.setStudentId(currentUserId);
                    reservation.setStudentName(currentUserName != null ? currentUserName : "Étudiant");
                    reservation.setStudentNumber(prefs.getUserId());
                    reservation.setMenuId(currentMenu.getMenuId());
                    reservation.setDate(selectedDate);
                    reservation.setMealService(selectedService);
                    reservation.setStatus(Constants.STATUS_CONFIRMED);
                    reservation.setQrCodeId(UUID.randomUUID().toString());
                    reservation.setQrUsed(false);

                    reservRepo.createReservation(reservation, task -> {
                        progressBar.setVisibility(View.GONE);
                        btnConfirm.setEnabled(true);
                        if (task.isSuccessful()) {
                            showSuccessDialog(reservation.getReservationId());
                        } else {
                            String msg = task.getException() != null
                                    ? task.getException().getMessage() : "Erreur inconnue";
                            if (msg != null && msg.contains("capacity_full")) {
                                tvError.setText(getString(R.string.error_capacity_full));
                            } else {
                                tvError.setText(getString(R.string.error_generic));
                            }
                            tvError.setVisibility(View.VISIBLE);
                        }
                    });
                },
                e -> {
                    progressBar.setVisibility(View.GONE);
                    btnConfirm.setEnabled(true);
                    tvError.setText(getString(R.string.error_generic));
                    tvError.setVisibility(View.VISIBLE);
                }
        );
    }

    private void showSuccessDialog(String reservationId) {
        new AlertDialog.Builder(this)
                .setTitle("✅ Réservation confirmée !")
                .setMessage(getString(R.string.success_reservation))
                .setPositiveButton("Voir QR Code", (d, w) -> {
                    Intent intent = new Intent(this, QRCodeActivity.class);
                    intent.putExtra("reservation_id", reservationId);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Fermer", (d, w) -> {
                    startActivity(new Intent(this, StudentDashboardActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                    finish();
                })
                .setCancelable(false)
                .show();
    }
}
