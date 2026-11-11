package com.unimeal.nabeul.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.QRCodeUtils;

/**
 * Affiche le QR code d'une réservation confirmée.
 * Le QR code encode uniquement l'identifiant unique de la réservation (qrCodeId).
 */
public class QRCodeActivity extends AppCompatActivity {

    private TextView tvQRDate, tvQRService, tvQRStatus, tvQRId, tvError;
    private ImageView ivQRCode;
    private ProgressBar progressBar;

    private ReservationRepository reservRepo;
    private String reservationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrcode);

        reservRepo = new ReservationRepository();
        reservationId = getIntent().getStringExtra("reservation_id");

        initViews();
        loadReservation();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mon QR Code");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvQRDate = findViewById(R.id.tvQRDate);
        tvQRService = findViewById(R.id.tvQRService);
        tvQRStatus = findViewById(R.id.tvQRStatus);
        tvQRId = findViewById(R.id.tvQRId);
        ivQRCode = findViewById(R.id.ivQRCode);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
    }

    private void loadReservation() {
        if (reservationId == null) {
            tvError.setText("Identifiant de réservation manquant.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        reservRepo.getReservationById(reservationId,
                reservation -> {
                    progressBar.setVisibility(View.GONE);

                    // Remplir les informations textuelles
                    tvQRDate.setText("Date : " + DateUtils.formatDate(reservation.getDate()));
                    tvQRService.setText("Service : " + DateUtils.getMealServiceDisplay(reservation.getMealService()));
                    tvQRStatus.setText(reservation.getStatus());

                    String qrId = reservation.getQrCodeId();
                    if (qrId != null && qrId.length() >= 8) {
                        tvQRId.setText("ID: " + qrId.substring(0, 8) + "...");
                    }

                    // Statut visuel
                    if (reservation.isQrUsed() || Constants.STATUS_COLLECTED.equals(reservation.getStatus())) {
                        tvQRStatus.setText(Constants.STATUS_COLLECTED);
                        tvQRStatus.setBackgroundResource(R.drawable.bg_status_collected);
                        ivQRCode.setAlpha(0.3f);
                        tvError.setText("Ce repas a déjà été récupéré.");
                        tvError.setVisibility(View.VISIBLE);
                    } else if (Constants.STATUS_CANCELLED.equals(reservation.getStatus())) {
                        tvQRStatus.setText(Constants.STATUS_CANCELLED);
                        tvQRStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
                        ivQRCode.setAlpha(0.3f);
                        tvError.setText("Cette réservation a été annulée.");
                        tvError.setVisibility(View.VISIBLE);
                    } else {
                        tvQRStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
                    }

                    // Générer le QR code
                    if (qrId != null && !qrId.isEmpty()) {
                        Bitmap qrBitmap = QRCodeUtils.generateQRCode(qrId, Constants.QR_CODE_SIZE);
                        if (qrBitmap != null) {
                            ivQRCode.setImageBitmap(qrBitmap);
                        } else {
                            tvError.setText("Impossible de générer le QR code.");
                            tvError.setVisibility(View.VISIBLE);
                        }
                    }
                },
                e -> {
                    progressBar.setVisibility(View.GONE);
                    tvError.setText("Réservation introuvable : " +
                            (e.getMessage() != null ? e.getMessage() : ""));
                    tvError.setVisibility(View.VISIBLE);
                }
        );
    }
}
