package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.MenuAdapter;
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.repositories.MenuRepository;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Navigation et consultation du menu de la semaine (espace étudiant).
 */
public class MenuActivity extends AppCompatActivity {

    private RecyclerView rvMenus;
    private TextView tvNoMenu, tvSelectedDate;
    private ProgressBar progressBar;

    private MenuRepository menuRepo;
    private MenuAdapter adapter;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        menuRepo = new MenuRepository();
        selectedDate = DateUtils.getTodayDate();

        initViews();
        loadMenusForDate(selectedDate);
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Menu de la semaine");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvMenus = findViewById(R.id.rvMenus);
        tvNoMenu = findViewById(R.id.tvNoMenu);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        progressBar = findViewById(R.id.progressBar);

        adapter = new MenuAdapter(this, new ArrayList<>(),
                new MenuAdapter.OnMenuClickListener() {
                    @Override
                    public void onMenuClick(Menu menu) {
                        Intent intent = new Intent(MenuActivity.this, MenuDetailActivity.class);
                        intent.putExtra("menu_id", menu.getMenuId());
                        startActivity(intent);
                    }

                    @Override
                    public void onReserveClick(Menu menu) {
                        Intent intent = new Intent(MenuActivity.this, ReservationActivity.class);
                        intent.putExtra("menu_date", menu.getDate());
                        intent.putExtra("menu_service", menu.getMealService());
                        startActivity(intent);
                    }

                    @Override
                    public void onDeleteMenu(Menu menu) {
                        // Non applicable pour l'étudiant
                    }
                }, false);

        rvMenus.setLayoutManager(new LinearLayoutManager(this));
        rvMenus.setAdapter(adapter);

        setupDayTabs();
    }

    private void setupDayTabs() {
        List<String> next7days = DateUtils.getNextDays(7);
        android.widget.HorizontalScrollView hscroll = findViewById(R.id.dayTabsScrollView);
        android.widget.LinearLayout tabContainer = findViewById(R.id.layoutDayTabs);
        if (tabContainer == null) return;

        for (String date : next7days) {
            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(this);
            chip.setText(DateUtils.getDayOfWeekFrench(date).substring(0, 3)
                    + " " + date.substring(8));
            chip.setCheckable(true);
            chip.setClickable(true);
            if (date.equals(selectedDate)) chip.setChecked(true);
            chip.setOnClickListener(v -> {
                selectedDate = date;
                loadMenusForDate(date);
            });
            tabContainer.addView(chip);
        }
    }

    private void loadMenusForDate(String date) {
        tvSelectedDate.setText(DateUtils.getDayOfWeekFrench(date) + " "
                + DateUtils.formatDate(date));
        progressBar.setVisibility(View.VISIBLE);

        menuRepo.getMenusByDate(date, menus -> {
            progressBar.setVisibility(View.GONE);
            // Filtrer seulement les publiés pour les étudiants
            List<Menu> published = new ArrayList<>();
            for (Menu m : menus) {
                if (m.isPublished()) published.add(m);
            }
            adapter.updateData(published);
            boolean isEmpty = published.isEmpty();
            tvNoMenu.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvMenus.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }, e -> {
            progressBar.setVisibility(View.GONE);
            tvNoMenu.setVisibility(View.VISIBLE);
            rvMenus.setVisibility(View.GONE);
        });
    }
}
