package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.UIUtils;

/**
 * Scanner QR Code administrateur.
 * Scanne et valide le QR code d'une réservation, puis marque le repas comme récupéré.
 */
public class QRScannerActivity extends AppCompatActivity {

    private TextView tvScanStatus, tvScanDetails;
    private MaterialButton btnStartScan, btnScanAgain;
    private View layoutSuccess, layoutError;

    private ReservationRepository reservRepo;
    private String adminId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        reservRepo = new ReservationRepository();
        adminId = FirebaseManager.getInstance().getCurrentUserId();

        initViews();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Scanner QR Code");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvScanStatus = findViewById(R.id.tvScanStatus);
        tvScanDetails = findViewById(R.id.tvScanDetails);
        btnStartScan = findViewById(R.id.btnStartScan);
        btnScanAgain = findViewById(R.id.btnScanAgain);
        layoutSuccess = findViewById(R.id.layoutSuccess);
        layoutError = findViewById(R.id.layoutError);

        btnStartScan.setOnClickListener(v -> startScanner());
        if (btnScanAgain != null) btnScanAgain.setOnClickListener(v -> {
            resetUI();
            startScanner();
        });
    }

    private void startScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt("Pointez la caméra vers le QR code de la réservation");
        integrator.setCameraId(0);
        integrator.setBeepEnabled(true);
        integrator.setBarcodeImageEnabled(false);
        integrator.setOrientationLocked(true);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                processQRCode(result.getContents());
            } else {
                UIUtils.showToast(this, "Scan annulé.");
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void processQRCode(String qrCodeId) {
        tvScanStatus.setText("Vérification en cours…");

        reservRepo.validateQRCode(qrCodeId,
                reservation -> {
                    // QR valide — marquer comme récupéré
                    reservRepo.markAsCollected(
                            reservation.getReservationId(),
                            reservation.getMenuId(),
                            adminId,
                            task -> {
                                if (task.isSuccessful()) {
                                    showSuccess(reservation);
                                } else {
                                    String msg = task.getException() != null
                                            ? task.getException().getMessage() : "";
                                    if (msg != null && msg.contains("already_used")) {
                                        showError(getString(R.string.qr_already_used));
                                    } else {
                                        showError(getString(R.string.qr_scan_error));
                                    }
                                }
                            }
                    );
                },
                e -> {
                    String msg = e.getMessage() != null ? e.getMessage() : "";
                    if (msg.contains("already_used")) {
                        showError(getString(R.string.qr_already_used));
                    } else if (msg.contains("wrong_date")) {
                        showError(getString(R.string.qr_wrong_date));
                    } else if (msg.contains("not_found")) {
                        showError(getString(R.string.qr_not_found));
                    } else {
                        showError(getString(R.string.qr_scan_error));
                    }
                }
        );
    }

    private void showSuccess(Reservation reservation) {
        if (layoutSuccess != null) layoutSuccess.setVisibility(View.VISIBLE);
        if (layoutError != null) layoutError.setVisibility(View.GONE);
        tvScanStatus.setText("✅ " + getString(R.string.qr_scan_success));
        String details = "Étudiant : " + reservation.getStudentName()
                + "\nService : " + DateUtils.getMealServiceDisplay(reservation.getMealService())
                + "\nDate : " + DateUtils.formatDate(reservation.getDate());
        tvScanDetails.setText(details);
    }

    private void showError(String errorMsg) {
        if (layoutSuccess != null) layoutSuccess.setVisibility(View.GONE);
        if (layoutError != null) layoutError.setVisibility(View.VISIBLE);
        tvScanStatus.setText("❌ " + errorMsg);
        tvScanDetails.setText("");
    }

    private void resetUI() {
        if (layoutSuccess != null) layoutSuccess.setVisibility(View.GONE);
        if (layoutError != null) layoutError.setVisibility(View.GONE);
        tvScanStatus.setText("Prêt à scanner");
        tvScanDetails.setText("");
    }
}
