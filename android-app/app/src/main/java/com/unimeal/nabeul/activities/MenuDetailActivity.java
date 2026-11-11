package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.repositories.MenuRepository;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.UIUtils;

/**
 * Détail d'un menu avec option de réservation directe.
 */
public class MenuDetailActivity extends AppCompatActivity {

    private TextView tvDetailService, tvDetailDate, tvDetailStatus,
            tvDetailStarter, tvDetailMain, tvDetailSide, tvDetailDessert,
            tvDetailBeverage, tvDetailDescription, tvDetailCapacity;
    private MaterialButton btnReserveFromDetail;
    private ProgressBar progressBar;

    private MenuRepository menuRepo;
    private String menuId;
    private Menu currentMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_detail);

        menuRepo = new MenuRepository();
        menuId = getIntent().getStringExtra("menu_id");

        initViews();
        loadMenu();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Détails du menu");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvDetailService = findViewById(R.id.tvDetailService);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailStarter = findViewById(R.id.tvDetailStarter);
        tvDetailMain = findViewById(R.id.tvDetailMain);
        tvDetailSide = findViewById(R.id.tvDetailSide);
        tvDetailDessert = findViewById(R.id.tvDetailDessert);
        tvDetailBeverage = findViewById(R.id.tvDetailBeverage);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailCapacity = findViewById(R.id.tvDetailCapacity);
        btnReserveFromDetail = findViewById(R.id.btnReserveFromDetail);
        progressBar = findViewById(R.id.progressBar);

        btnReserveFromDetail.setOnClickListener(v -> {
            if (currentMenu != null) {
                Intent intent = new Intent(this, ReservationActivity.class);
                intent.putExtra("menu_date", currentMenu.getDate());
                intent.putExtra("menu_service", currentMenu.getMealService());
                startActivity(intent);
            }
        });
    }

    private void loadMenu() {
        if (menuId == null) { finish(); return; }
        progressBar.setVisibility(View.VISIBLE);

        menuRepo.getMenuById(menuId, menu -> {
            progressBar.setVisibility(View.GONE);
            currentMenu = menu;
            populateMenu(menu);
        }, e -> {
            progressBar.setVisibility(View.GONE);
            UIUtils.showToast(this, "Erreur de chargement du menu.");
            finish();
        });
    }

    private void populateMenu(Menu menu) {
        tvDetailService.setText(DateUtils.getMealServiceDisplay(menu.getMealService()));
        tvDetailDate.setText(DateUtils.formatDate(menu.getDate()));
        tvDetailStatus.setText(menu.isPublished() ? "Disponible" : "Non disponible");
        tvDetailStarter.setText(menu.getStarter() != null ? menu.getStarter() : "-");
        tvDetailMain.setText(menu.getMainCourse() != null ? menu.getMainCourse() : "-");
        tvDetailSide.setText(menu.getSideDish() != null ? menu.getSideDish() : "-");
        tvDetailDessert.setText(menu.getDessert() != null ? menu.getDessert() : "-");
        tvDetailBeverage.setText(menu.getBeverage() != null ? menu.getBeverage() : "-");
        tvDetailDescription.setText(menu.getDescription() != null
                && !menu.getDescription().isEmpty() ? menu.getDescription() : "Aucune description.");
        int available = menu.getCapacity() - menu.getReservedCount();
        tvDetailCapacity.setText("Places disponibles : " + available + " / " + menu.getCapacity());

        boolean canReserve = menu.isPublished() && !menu.isFull();
        btnReserveFromDetail.setEnabled(canReserve);
        btnReserveFromDetail.setText(menu.isFull() ? "Complet" : "Réserver ce repas");
    }
}
