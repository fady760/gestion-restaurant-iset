package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Feedback;
import com.unimeal.nabeul.repositories.FeedbackRepository;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.PreferencesUtils;
import com.unimeal.nabeul.utils.UIUtils;

/**
 * Formulaire d'évaluation d'un repas par l'étudiant.
 */
public class FeedbackActivity extends AppCompatActivity {

    private TextView tvFeedbackMenuInfo;
    private RatingBar ratingBar;
    private Spinner spinnerCategory;
    private TextInputEditText etComment;
    private MaterialButton btnSubmit;
    private ProgressBar progressBar;

    private FeedbackRepository feedbackRepo;
    private PreferencesUtils prefs;
    private String currentUserId, menuId, date, mealService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        feedbackRepo = new FeedbackRepository();
        prefs = new PreferencesUtils(this);
        currentUserId = FirebaseManager.getInstance().getCurrentUserId();

        menuId = getIntent().getStringExtra("menu_id");
        date = getIntent().getStringExtra("date");
        mealService = getIntent().getStringExtra("meal_service");
        if (date == null) date = DateUtils.getTodayDate();

        initViews();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Votre avis");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvFeedbackMenuInfo = findViewById(R.id.tvFeedbackMenuInfo);
        ratingBar = findViewById(R.id.ratingBar);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etComment = findViewById(R.id.etComment);
        btnSubmit = findViewById(R.id.btnSubmitFeedback);
        progressBar = findViewById(R.id.progressBar);

        // Info menu
        tvFeedbackMenuInfo.setText(DateUtils.getMealServiceDisplay(mealService)
                + " — " + DateUtils.formatDate(date));

        // Catégories
        String[] categories = {"Compliment", "Réclamation", "Suggestion", "Problème signalé"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        btnSubmit.setOnClickListener(v -> submitFeedback());
    }

    private void submitFeedback() {
        int rating = (int) ratingBar.getRating();
        if (rating == 0) {
            UIUtils.showToast(this, "Veuillez attribuer une note.");
            return;
        }

        String comment = etComment.getText() != null ? etComment.getText().toString().trim() : "";
        String[] categories = {"compliment", "réclamation", "suggestion", "problème"};
        String category = categories[spinnerCategory.getSelectedItemPosition()];

        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        Feedback feedback = new Feedback();
        feedback.setStudentId(currentUserId);
        feedback.setStudentName(prefs.getUserName());
        feedback.setMenuId(menuId != null ? menuId : "");
        feedback.setDate(date);
        feedback.setMealService(mealService != null ? mealService : "lunch");
        feedback.setRating(rating);
        feedback.setComment(comment);
        feedback.setCategory(category);

        feedbackRepo.submitFeedback(feedback, task -> {
            progressBar.setVisibility(View.GONE);
            btnSubmit.setEnabled(true);
            if (task.isSuccessful()) {
                UIUtils.showToast(this, getString(R.string.feedback_success));
                finish();
            } else {
                UIUtils.showToast(this, getString(R.string.error_generic));
            }
        });
    }
}
