package com.unimeal.nabeul.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.textfield.TextInputEditText;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.StudentAdapter;
import com.unimeal.nabeul.models.User;
import com.unimeal.nabeul.repositories.UserRepository;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Gestion des comptes étudiants (administrateur).
 */
public class AdminStudentActivity extends AppCompatActivity {

    private RecyclerView rvStudents;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvNoStudents, tvStudentCount;
    private TextInputEditText etSearch;
    private ProgressBar progressBar;

    private UserRepository userRepo;
    private StudentAdapter adapter;
    private List<User> allStudents = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_student);

        userRepo = new UserRepository();
        initViews();
        loadStudents();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Gestion des étudiants");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvStudents = findViewById(R.id.rvStudents);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tvNoStudents = findViewById(R.id.tvNoStudents);
        tvStudentCount = findViewById(R.id.tvStudentCount);
        etSearch = findViewById(R.id.etSearch);
        progressBar = findViewById(R.id.progressBar);

        adapter = new StudentAdapter(this, allStudents,
                new StudentAdapter.OnStudentClickListener() {
                    @Override
                    public void onStudentClick(User student) {
                        showStudentDetails(student);
                    }

                    @Override
                    public void onToggleActive(User student) {
                        confirmToggleActive(student);
                    }

                    @Override
                    public void onDeleteStudent(User student) {
                        confirmDeleteStudent(student);
                    }
                });

        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        rvStudents.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadStudents);

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                    filterStudents(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);
        userRepo.getAllStudents(students -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            allStudents = students;
            adapter.updateData(students);
            if (tvStudentCount != null) {
                tvStudentCount.setText(students.size() + " étudiant(s) inscrit(s)");
            }
            boolean isEmpty = students.isEmpty();
            tvNoStudents.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvStudents.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }, e -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            UIUtils.showToast(this, "Erreur de chargement des étudiants");
        });
    }

    private void filterStudents(String query) {
        if (query.isEmpty()) {
            adapter.updateData(allStudents);
            return;
        }
        String lq = query.toLowerCase();
        List<User> filtered = allStudents.stream()
                .filter(u -> (u.getFullName() != null && u.getFullName().toLowerCase().contains(lq))
                        || (u.getStudentId() != null && u.getStudentId().contains(lq))
                        || (u.getEmail() != null && u.getEmail().toLowerCase().contains(lq)))
                .collect(Collectors.toList());
        adapter.updateData(filtered);
    }

    private void showStudentDetails(User student) {
        String details = "Nom : " + student.getFullName()
                + "\nEmail : " + student.getEmail()
                + "\nNuméro étudiant : " + (student.getStudentId() != null ? student.getStudentId() : "-")
                + "\nStatut : " + (student.isActive() ? "Actif" : "Inactif");
        new AlertDialog.Builder(this)
                .setTitle("Fiche étudiant")
                .setMessage(details)
                .setPositiveButton("Fermer", null)
                .show();
    }

    private void confirmToggleActive(User student) {
        String action = student.isActive() ? "désactiver" : "activer";
        new AlertDialog.Builder(this)
                .setTitle("Modifier le compte")
                .setMessage("Voulez-vous " + action + " le compte de " + student.getFullName() + " ?")
                .setPositiveButton("Confirmer", (d, w) -> toggleStudentActive(student))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void toggleStudentActive(User student) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("isActive", !student.isActive());
        userRepo.updateUser(student.getUid(), updates, task -> {
            if (task.isSuccessful()) {
                UIUtils.showToast(this, "Compte mis à jour.");
                loadStudents();
            } else {
                UIUtils.showToast(this, "Erreur de mise à jour.");
            }
        });
    }

    private void confirmDeleteStudent(User student) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le compte")
                .setMessage("Voulez-vous supprimer définitivement le compte de " + student.getFullName() + " ?")
                .setPositiveButton("Supprimer", (d, w) -> deleteStudent(student))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteStudent(User student) {
        userRepo.deleteUser(student.getUid(), task -> {
            if (task.isSuccessful()) {
                UIUtils.showToast(this, "Étudiant supprimé avec succès.");
                loadStudents();
            } else {
                UIUtils.showToast(this, "Erreur lors de la suppression.");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }
}
