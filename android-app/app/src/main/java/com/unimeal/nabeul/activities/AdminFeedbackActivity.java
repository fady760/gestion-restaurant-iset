package com.unimeal.nabeul.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.FeedbackAdapter;
import com.unimeal.nabeul.models.Feedback;
import com.unimeal.nabeul.repositories.FeedbackRepository;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Consultation des avis étudiants (administrateur).
 */
public class AdminFeedbackActivity extends AppCompatActivity {

    private RecyclerView rvFeedback;
    private TextView tvNoFeedback, tvFeedbackSummary;
    private ProgressBar progressBar;

    private FeedbackRepository feedbackRepo;
    private FeedbackAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_feedback);

        feedbackRepo = new FeedbackRepository();
        initViews();
        loadFeedback();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Avis des étudiants");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvFeedback = findViewById(R.id.rvFeedback);
        tvNoFeedback = findViewById(R.id.tvNoFeedback);
        tvFeedbackSummary = findViewById(R.id.tvFeedbackSummary);
        progressBar = findViewById(R.id.progressBar);

        adapter = new FeedbackAdapter(this, new ArrayList<>());
        rvFeedback.setLayoutManager(new LinearLayoutManager(this));
        rvFeedback.setAdapter(adapter);
    }

    private void loadFeedback() {
        progressBar.setVisibility(View.VISIBLE);
        feedbackRepo.getAllFeedback(feedbacks -> {
            progressBar.setVisibility(View.GONE);
            adapter.updateData(feedbacks);

            boolean isEmpty = feedbacks.isEmpty();
            tvNoFeedback.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvFeedback.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

            if (!isEmpty && tvFeedbackSummary != null) {
                double avgRating = feedbacks.stream()
                        .mapToInt(Feedback::getRating).average().orElse(0);
                tvFeedbackSummary.setText(String.format(
                        "%d avis — Note moyenne : %.1f/5", feedbacks.size(), avgRating));
            }
        }, e -> {
            progressBar.setVisibility(View.GONE);
            UIUtils.showToast(this, "Erreur de chargement des avis");
        });
    }
}
