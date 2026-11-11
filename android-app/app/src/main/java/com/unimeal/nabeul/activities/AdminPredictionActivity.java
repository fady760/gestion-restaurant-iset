package com.unimeal.nabeul.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.unimeal.nabeul.BuildConfig;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.PredictionAdapter;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Prediction;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.repositories.SettingsRepository;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.UIUtils;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Écran de prévision IA (administrateur).
 * Envoie une requête au service FastAPI et affiche le résultat.
 */
public class AdminPredictionActivity extends AppCompatActivity {

    private TextInputEditText etPredictionDate;
    private RadioGroup rgService;
    private RadioButton rbLunch, rbDinner;
    private MaterialButton btnCalculate;
    private TextView tvPredictionResult, tvRecommendation, tvDataSource,
            tvReservationsInput, tvApiError;
    private ProgressBar progressBar;
    private RecyclerView rvPredictionHistory;

    private SettingsRepository settingsRepo;
    private ReservationRepository reservRepo;
    private PredictionAdapter historyAdapter;
    private String selectedDate;
    private String adminId;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_prediction);

        settingsRepo = new SettingsRepository();
        reservRepo = new ReservationRepository();
        adminId = FirebaseManager.getInstance().getCurrentUserId();

        initViews();
        loadPredictionHistory();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Prévisions IA");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        etPredictionDate = findViewById(R.id.etPredictionDate);
        rgService = findViewById(R.id.rgService);
        rbLunch = findViewById(R.id.rbLunch);
        rbDinner = findViewById(R.id.rbDinner);
        btnCalculate = findViewById(R.id.btnCalculate);
        tvPredictionResult = findViewById(R.id.tvPredictionResult);
        tvRecommendation = findViewById(R.id.tvRecommendation);
        tvDataSource = findViewById(R.id.tvDataSource);
        tvReservationsInput = findViewById(R.id.tvReservationsInput);
        tvApiError = findViewById(R.id.tvApiError);
        progressBar = findViewById(R.id.progressBar);
        rvPredictionHistory = findViewById(R.id.rvPredictionHistory);

        // Date par défaut : demain
        selectedDate = DateUtils.getNextDays(2).get(1);
        etPredictionDate.setText(DateUtils.formatDate(selectedDate));
        etPredictionDate.setFocusable(false);
        etPredictionDate.setOnClickListener(v -> showDatePicker());

        historyAdapter = new PredictionAdapter(this, new ArrayList<>());
        rvPredictionHistory.setLayoutManager(new LinearLayoutManager(this));
        rvPredictionHistory.setAdapter(historyAdapter);
        rvPredictionHistory.setNestedScrollingEnabled(false);

        btnCalculate.setOnClickListener(v -> calculatePrediction());
    }

    private void showDatePicker() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        new android.app.DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
            etPredictionDate.setText(DateUtils.formatDate(selectedDate));
        }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)).show();
    }

    private void calculatePrediction() {
        if (selectedDate == null) {
            UIUtils.showToast(this, "Veuillez sélectionner une date.");
            return;
        }

        String service = rbDinner.isChecked() ? Constants.SERVICE_DINNER : Constants.SERVICE_LUNCH;
        progressBar.setVisibility(View.VISIBLE);
        btnCalculate.setEnabled(false);
        tvApiError.setVisibility(View.GONE);
        tvPredictionResult.setText("Calcul en cours…");
        tvRecommendation.setText("");

        // Récupérer les réservations pour la date/service depuis Firestore
        reservRepo.getReservationsByDateAndService(selectedDate, service,
                reservations -> {
                    int totalReservations = reservations != null ? reservations.size() : 0;
                    if (tvReservationsInput != null) {
                        tvReservationsInput.setText("Réservations connues : " + totalReservations);
                    }
                    // Appeler l'API de prévision
                    callPredictionAPI(selectedDate, service, totalReservations);
                },
                e -> callPredictionAPI(selectedDate, service, 0)
        );
    }

    private void callPredictionAPI(String date, String service, int totalReservations) {
        executor.execute(() -> {
            try {
                String apiUrl = BuildConfig.AI_API_BASE_URL + "predict";
                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);

                // Construire le payload
                java.util.Calendar cal = java.util.Calendar.getInstance();
                try {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd",
                            java.util.Locale.getDefault());
                    java.util.Date d = sdf.parse(date);
                    cal.setTime(d);
                } catch (Exception ignored) {}

                JSONObject payload = new JSONObject();
                payload.put("date", date);
                payload.put("meal_service", service);
                payload.put("day_of_week", cal.get(java.util.Calendar.DAY_OF_WEEK) - 2);
                payload.put("month", cal.get(java.util.Calendar.MONTH) + 1);
                payload.put("is_weekend", (cal.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.SATURDAY
                        || cal.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.SUNDAY) ? 1 : 0);
                payload.put("is_university_holiday", 0);
                payload.put("is_special_event", 0);
                payload.put("total_reservations", totalReservations);
                payload.put("previous_day_attendance", 0);
                payload.put("previous_week_same_day_attendance", 0);
                payload.put("average_attendance_last_7_days", 0);
                payload.put("average_attendance_last_30_days", 0);
                payload.put("meal_capacity", 250);

                OutputStream os = conn.getOutputStream();
                os.write(payload.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();

                    JSONObject response = new JSONObject(sb.toString());
                    int predictedMeals = response.getInt("predicted_meals");
                    String recommendation = response.optString("recommendation",
                            "Préparer environ " + predictedMeals + " repas");
                    String dataSource = response.optString("data_source", "model");

                    runOnUiThread(() -> handlePredictionSuccess(
                            date, service, predictedMeals, totalReservations,
                            recommendation, dataSource));
                } else {
                    runOnUiThread(() -> handleAPIError("Service IA indisponible (code " + responseCode + ")"));
                }
            } catch (Exception e) {
                runOnUiThread(() -> handleAPIError(getString(R.string.prediction_api_unavailable)));
            }
        });
    }

    private void handlePredictionSuccess(String date, String service, int predictedMeals,
                                          int totalReservations, String recommendation,
                                          String dataSource) {
        progressBar.setVisibility(View.GONE);
        btnCalculate.setEnabled(true);

        tvPredictionResult.setText("Repas prévus : " + predictedMeals);
        tvRecommendation.setText("💡 " + recommendation);

        if ("synthetic_demo".equals(dataSource)) {
            tvDataSource.setText("⚠ " + getString(R.string.prediction_demo_data));
            tvDataSource.setVisibility(View.VISIBLE);
        } else {
            tvDataSource.setVisibility(View.GONE);
        }

        // Sauvegarder en Firestore
        Prediction prediction = new Prediction();
        prediction.setPredictionDate(date);
        prediction.setMealService(service);
        prediction.setPredictedMeals(predictedMeals);
        prediction.setTotalReservations(totalReservations);
        prediction.setModelName("RandomForestRegressor");
        prediction.setRecommendation(recommendation);
        prediction.setDataSource(dataSource);
        prediction.setCreatedBy(adminId);

        settingsRepo.savePrediction(prediction, task -> loadPredictionHistory());
    }

    private void handleAPIError(String message) {
        progressBar.setVisibility(View.GONE);
        btnCalculate.setEnabled(true);
        tvPredictionResult.setText("Prévision indisponible");
        tvRecommendation.setText("");
        tvApiError.setText(message);
        tvApiError.setVisibility(View.VISIBLE);
    }

    private void loadPredictionHistory() {
        settingsRepo.getPredictionHistory(predictions -> {
            historyAdapter.updateData(predictions);
        }, e -> { /* ignore */ });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
