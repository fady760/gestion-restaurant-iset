package com.unimeal.nabeul.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.repositories.MenuRepository;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/**
 * Formulaire de création/modification d'un menu (administrateur).
 */
public class AdminMenuFormActivity extends AppCompatActivity {

    private TextInputEditText etMenuName, etDate, etStarter, etMain, etSide,
            etDessert, etBeverage, etCapacity, etDescription;
    private RadioGroup rgMealService;
    private RadioButton rbLunch, rbDinner;
    private MaterialButton btnSave, btnChoosePreset;
    private ProgressBar progressBar;
    private TextView tvTitle;

    private MenuRepository menuRepo;
    private String menuId; // null si création
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_menu_form);

        menuRepo = new MenuRepository();
        menuId = getIntent().getStringExtra("menu_id");

        initViews();
        if (menuId != null) {
            loadMenuForEditing();
        }
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(menuId != null ? "Modifier le menu" : "Nouveau menu");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        etMenuName = findViewById(R.id.etMenuName);
        etDate = findViewById(R.id.etMenuDate);
        etStarter = findViewById(R.id.etStarter);
        etMain = findViewById(R.id.etMain);
        etSide = findViewById(R.id.etSide);
        etDessert = findViewById(R.id.etDessert);
        etBeverage = findViewById(R.id.etBeverage);
        etCapacity = findViewById(R.id.etCapacity);
        etDescription = findViewById(R.id.etDescription);
        rgMealService = findViewById(R.id.rgMealService);
        rbLunch = findViewById(R.id.rbLunch);
        rbDinner = findViewById(R.id.rbDinner);
        btnSave = findViewById(R.id.btnSaveMenu);
        btnChoosePreset = findViewById(R.id.btnChoosePreset);
        progressBar = findViewById(R.id.progressBar);

        if (btnChoosePreset != null) {
            btnChoosePreset.setOnClickListener(v -> showPresetDialog());
        }

        // Date par défaut : aujourd'hui
        selectedDate = DateUtils.getTodayDate();
        etDate.setText(DateUtils.formatDate(selectedDate));
        etDate.setFocusable(false);
        etDate.setOnClickListener(v -> showDatePicker());

        // Capacité par défaut
        etCapacity.setText("250");

        btnSave.setOnClickListener(v -> saveMenu());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
            etDate.setText(DateUtils.formatDate(selectedDate));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadMenuForEditing() {
        progressBar.setVisibility(View.VISIBLE);
        menuRepo.getMenuById(menuId, menu -> {
            progressBar.setVisibility(View.GONE);
            populateForm(menu);
        }, e -> {
            progressBar.setVisibility(View.GONE);
            UIUtils.showToast(this, "Erreur de chargement du menu");
        });
    }

    private void populateForm(Menu menu) {
        if (menu.getMenuName() != null) etMenuName.setText(menu.getMenuName());
        if (menu.getDate() != null) {
            selectedDate = menu.getDate();
            etDate.setText(DateUtils.formatDate(selectedDate));
        }
        if (menu.getStarter() != null) etStarter.setText(menu.getStarter());
        if (menu.getMainCourse() != null) etMain.setText(menu.getMainCourse());
        if (menu.getSideDish() != null) etSide.setText(menu.getSideDish());
        if (menu.getDessert() != null) etDessert.setText(menu.getDessert());
        if (menu.getBeverage() != null) etBeverage.setText(menu.getBeverage());
        etCapacity.setText(String.valueOf(menu.getCapacity()));
        if (menu.getDescription() != null) etDescription.setText(menu.getDescription());

        if ("dinner".equals(menu.getMealService())) rbDinner.setChecked(true);
        else rbLunch.setChecked(true);
    }

    private void saveMenu() {
        String name = getText(etMenuName);
        String starter = getText(etStarter);
        String main = getText(etMain);
        String side = getText(etSide);
        String dessert = getText(etDessert);
        String beverage = getText(etBeverage);
        String desc = getText(etDescription);
        String capStr = getText(etCapacity);
        String service = rbDinner.isChecked() ? "dinner" : "lunch";

        if (name.isEmpty() || selectedDate == null || main.isEmpty()) {
            UIUtils.showToast(this, "Veuillez remplir le nom, la date et le plat principal.");
            return;
        }

        int capacity = 250;
        try { capacity = Integer.parseInt(capStr); } catch (NumberFormatException e) { /* défaut */ }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        if (menuId == null) {
            // Création
            Menu menu = new Menu();
            menu.setMenuName(name);
            menu.setDate(selectedDate);
            menu.setMealService(service);
            menu.setStarter(starter);
            menu.setMainCourse(main);
            menu.setSideDish(side);
            menu.setDessert(dessert);
            menu.setBeverage(beverage);
            menu.setDescription(desc);
            menu.setCapacity(capacity);
            menu.setStatus("published");
            menu.setCreatedBy(FirebaseManager.getInstance().getCurrentUserId());

            menuRepo.createMenu(menu, task -> {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                if (task.isSuccessful()) {
                    UIUtils.showToast(this, "Menu créé avec succès.");
                    finish();
                } else {
                    UIUtils.showToast(this, "Erreur lors de la création du menu.");
                }
            });
        } else {
            // Modification
            Map<String, Object> updates = new HashMap<>();
            updates.put("menuName", name);
            updates.put("date", selectedDate);
            updates.put("mealService", service);
            updates.put("starter", starter);
            updates.put("mainCourse", main);
            updates.put("sideDish", side);
            updates.put("dessert", dessert);
            updates.put("beverage", beverage);
            updates.put("description", desc);
            updates.put("capacity", capacity);

            menuRepo.updateMenu(menuId, updates, task -> {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                if (task.isSuccessful()) {
                    UIUtils.showToast(this, "Menu mis à jour.");
                    finish();
                } else {
                    UIUtils.showToast(this, "Erreur lors de la mise à jour.");
                }
            });
        }
    }

    private void showPresetDialog() {
        java.util.List<com.unimeal.nabeul.utils.TunisianMenuPresets.MenuPreset> presets =
                com.unimeal.nabeul.utils.TunisianMenuPresets.getPresets();
        String[] titles = new String[presets.size()];
        for (int i = 0; i < presets.size(); i++) {
            titles[i] = presets.get(i).title;
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Plats Tunisiens — RU Nabeul")
                .setItems(titles, (dialog, which) -> {
                    com.unimeal.nabeul.utils.TunisianMenuPresets.MenuPreset p = presets.get(which);
                    etMenuName.setText(p.title);
                    if (com.unimeal.nabeul.utils.Constants.SERVICE_LUNCH.equals(p.mealService)) {
                        rbLunch.setChecked(true);
                        etCapacity.setText("800");
                    } else {
                        rbDinner.setChecked(true);
                        etCapacity.setText("400");
                    }
                    etStarter.setText(p.starter);
                    etMain.setText(p.mainCourse);
                    etSide.setText(p.sideDish);
                    etDessert.setText(p.dessert);
                    etBeverage.setText(p.beverage);
                    etDescription.setText(p.description);
                    com.unimeal.nabeul.utils.UIUtils.showToast(this, "Modèle appliqué : " + p.mainCourse);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
