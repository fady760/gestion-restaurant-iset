package com.unimeal.nabeul.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.models.RestaurantSettings;
import com.unimeal.nabeul.repositories.SettingsRepository;
import com.unimeal.nabeul.utils.UIUtils;

/**
 * Paramètres du restaurant (administrateur).
 */
public class AdminSettingsActivity extends AppCompatActivity {

    private TextInputEditText etRestaurantName, etOpeningHours, etLunchStart,
            etLunchEnd, etDinnerStart, etDinnerEnd, etDefaultCapacity,
            etReservationDeadline, etCancellationDeadline;
    private MaterialButton btnSave;
    private ProgressBar progressBar;

    private SettingsRepository settingsRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_settings);

        settingsRepo = new SettingsRepository();
        initViews();
        loadSettings();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Paramètres du restaurant");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        etRestaurantName = findViewById(R.id.etRestaurantName);
        etOpeningHours = findViewById(R.id.etOpeningHours);
        etLunchStart = findViewById(R.id.etLunchStart);
        etLunchEnd = findViewById(R.id.etLunchEnd);
        etDinnerStart = findViewById(R.id.etDinnerStart);
        etDinnerEnd = findViewById(R.id.etDinnerEnd);
        etDefaultCapacity = findViewById(R.id.etDefaultCapacity);
        etReservationDeadline = findViewById(R.id.etReservationDeadline);
        etCancellationDeadline = findViewById(R.id.etCancellationDeadline);
        btnSave = findViewById(R.id.btnSaveSettings);
        progressBar = findViewById(R.id.progressBar);

        btnSave.setOnClickListener(v -> saveSettings());
    }

    private void loadSettings() {
        progressBar.setVisibility(View.VISIBLE);
        settingsRepo.getRestaurantSettings(settings -> {
            progressBar.setVisibility(View.GONE);
            populateForm(settings);
        }, e -> {
            progressBar.setVisibility(View.GONE);
            populateForm(RestaurantSettings.getDefaultSettings());
        });
    }

    private void populateForm(RestaurantSettings s) {
        etRestaurantName.setText(s.getRestaurantName());
        etOpeningHours.setText(s.getOpeningHours());
        etLunchStart.setText(s.getLunchStart());
        etLunchEnd.setText(s.getLunchEnd());
        etDinnerStart.setText(s.getDinnerStart());
        etDinnerEnd.setText(s.getDinnerEnd());
        etDefaultCapacity.setText(String.valueOf(s.getDefaultCapacity()));
        etReservationDeadline.setText(String.valueOf(s.getReservationDeadlineHours()));
        etCancellationDeadline.setText(String.valueOf(s.getCancellationDeadlineHours()));
    }

    private void saveSettings() {
        RestaurantSettings settings = new RestaurantSettings();
        settings.setRestaurantName(getText(etRestaurantName));
        settings.setOpeningHours(getText(etOpeningHours));
        settings.setLunchStart(getText(etLunchStart));
        settings.setLunchEnd(getText(etLunchEnd));
        settings.setDinnerStart(getText(etDinnerStart));
        settings.setDinnerEnd(getText(etDinnerEnd));

        try {
            settings.setDefaultCapacity(Integer.parseInt(getText(etDefaultCapacity)));
        } catch (NumberFormatException e) { settings.setDefaultCapacity(250); }
        try {
            settings.setReservationDeadlineHours(Integer.parseInt(getText(etReservationDeadline)));
        } catch (NumberFormatException e) { settings.setReservationDeadlineHours(2); }
        try {
            settings.setCancellationDeadlineHours(Integer.parseInt(getText(etCancellationDeadline)));
        } catch (NumberFormatException e) { settings.setCancellationDeadlineHours(4); }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        settingsRepo.saveRestaurantSettings(settings, task -> {
            progressBar.setVisibility(View.GONE);
            btnSave.setEnabled(true);
            if (task.isSuccessful()) {
                UIUtils.showToast(this, getString(R.string.settings_saved));
            } else {
                UIUtils.showToast(this, getString(R.string.error_generic));
            }
        });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
