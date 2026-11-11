package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.MenuAdapter;
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.repositories.MenuRepository;
import com.unimeal.nabeul.utils.UIUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Liste des menus côté administrateur.
 * Permet de créer, modifier, publier et supprimer des menus.
 */
public class AdminMenuActivity extends AppCompatActivity {

    private RecyclerView rvMenus;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvNoMenus;
    private ProgressBar progressBar;
    private FloatingActionButton fabAddMenu;

    private MenuRepository menuRepo;
    private MenuAdapter adapter;
    private List<Menu> menuList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_menu);

        menuRepo = new MenuRepository();
        initViews();
        loadMenus();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Gestion des menus");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvMenus = findViewById(R.id.rvMenus);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tvNoMenus = findViewById(R.id.tvNoMenus);
        progressBar = findViewById(R.id.progressBar);
        fabAddMenu = findViewById(R.id.fabAddMenu);

        adapter = new MenuAdapter(this, menuList,
                new MenuAdapter.OnMenuClickListener() {
                    @Override
                    public void onMenuClick(Menu menu) {
                        // Ouvrir le formulaire d'édition
                        Intent intent = new Intent(AdminMenuActivity.this, AdminMenuFormActivity.class);
                        intent.putExtra("menu_id", menu.getMenuId());
                        startActivity(intent);
                    }

                    @Override
                    public void onReserveClick(Menu menu) {
                        showMenuOptions(menu);
                    }

                    @Override
                    public void onDeleteMenu(Menu menu) {
                        confirmDelete(menu);
                    }
                }, true);

        rvMenus.setLayoutManager(new LinearLayoutManager(this));
        rvMenus.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadMenus);

        fabAddMenu.setOnClickListener(v ->
                startActivity(new Intent(this, AdminMenuFormActivity.class)));
    }

    private void loadMenus() {
        progressBar.setVisibility(View.VISIBLE);
        menuRepo.getAllMenus(menus -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            menuList = menus;
            adapter.updateData(menus);
            boolean isEmpty = menus.isEmpty();
            tvNoMenus.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvMenus.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }, e -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            UIUtils.showToast(this, "Erreur de chargement des menus");
        });
    }

    private void showMenuOptions(Menu menu) {
        String[] options = {"Modifier", "Publier", "Supprimer"};
        new AlertDialog.Builder(this)
                .setTitle("Options — " + menu.getMenuName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            Intent intent = new Intent(this, AdminMenuFormActivity.class);
                            intent.putExtra("menu_id", menu.getMenuId());
                            startActivity(intent);
                            break;
                        case 1:
                            menuRepo.publishMenu(menu.getMenuId(), task -> {
                                if (task.isSuccessful()) {
                                    UIUtils.showToast(this, "Menu publié.");
                                    loadMenus();
                                }
                            });
                            break;
                        case 2:
                            confirmDelete(menu);
                            break;
                    }
                }).show();
    }

    private void confirmDelete(Menu menu) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le menu")
                .setMessage("Voulez-vous supprimer ce menu ? Cette action est irréversible.")
                .setPositiveButton("Supprimer", (d, w) ->
                        menuRepo.deleteMenu(menu.getMenuId(), task -> {
                            if (task.isSuccessful()) {
                                UIUtils.showToast(this, "Menu supprimé.");
                                loadMenus();
                            }
                        }))
                .setNegativeButton("Annuler", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        menu.add(0, 101, 0, "Générer menus tunisiens")
                .setIcon(R.drawable.ic_menu_food)
                .setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == 101) {
            seedTunisianMenus();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void seedTunisianMenus() {
        progressBar.setVisibility(View.VISIBLE);
        java.util.List<Menu> sampleMenus = com.unimeal.nabeul.utils.TunisianMenuPresets.generateWeekMenus(
                com.unimeal.nabeul.utils.DateUtils.getTodayDate()
        );

        final int total = sampleMenus.size();
        final int[] completed = {0};

        for (Menu m : sampleMenus) {
            menuRepo.createMenu(m, task -> {
                completed[0]++;
                if (completed[0] >= total) {
                    progressBar.setVisibility(View.GONE);
                    UIUtils.showToast(this, total + " menus tunisiens (Nabeul) créés avec succès !");
                    loadMenus();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMenus();
    }
}
