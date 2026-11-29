package com.unimeal.nabeul.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.adapters.AnnouncementAdapter;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Announcement;
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.repositories.MenuRepository;
import com.unimeal.nabeul.repositories.ReservationRepository;
import com.unimeal.nabeul.repositories.SettingsRepository;
import com.unimeal.nabeul.repositories.UserRepository;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;
import com.unimeal.nabeul.utils.PreferencesUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Tableau de bord principal de l'espace étudiant.
 * Affiche le menu du jour, la prochaine réservation et les annonces.
 */
public class StudentDashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvDate, tvMenuService, tvMenuStarter, tvMenuMain,
            tvMenuDessert, tvNoReservation, tvNextResDate, tvNextResService,
            tvNextResStatus, tvNoAnnouncements;
    private MaterialCardView cardTodayMenu, cardNextReservation;
    private View layoutReservationDetails;
    private MaterialButton btnReserveNow, btnViewQR;
    private RecyclerView rvAnnouncements;
    private ProgressBar progressBar;
    private BottomNavigationView bottomNav;

    private UserRepository userRepo;
    private MenuRepository menuRepo;
    private ReservationRepository reservRepo;
    private SettingsRepository settingsRepo;
    private PreferencesUtils prefs;
    private AnnouncementAdapter announcementAdapter;
    private String currentUserId;
    private String currentReservationId;
    private String currentMenuService = Constants.SERVICE_LUNCH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        initRepositories();
        initViews();
        setupBottomNavigation();
        loadData();
    }

    private void initRepositories() {
        userRepo = new UserRepository();
        menuRepo = new MenuRepository();
        reservRepo = new ReservationRepository();
        settingsRepo = new SettingsRepository();
        prefs = new PreferencesUtils(this);
        currentUserId = FirebaseManager.getInstance().getCurrentUserId();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvDate = findViewById(R.id.tvDate);
        tvMenuService = findViewById(R.id.tvMenuService);
        tvMenuStarter = findViewById(R.id.tvMenuStarter);
        tvMenuMain = findViewById(R.id.tvMenuMain);
        tvMenuDessert = findViewById(R.id.tvMenuDessert);
        cardTodayMenu = findViewById(R.id.cardTodayMenu);
        cardNextReservation = findViewById(R.id.cardNextReservation);
        tvNoReservation = findViewById(R.id.tvNoReservation);
        layoutReservationDetails = findViewById(R.id.layoutReservationDetails);
        tvNextResDate = findViewById(R.id.tvNextResDate);
        tvNextResService = findViewById(R.id.tvNextResService);
        tvNextResStatus = findViewById(R.id.tvNextResStatus);
        btnReserveNow = findViewById(R.id.btnReserveNow);
        btnViewQR = findViewById(R.id.btnViewQR);
        rvAnnouncements = findViewById(R.id.rvAnnouncements);
        tvNoAnnouncements = findViewById(R.id.tvNoAnnouncements);
        bottomNav = findViewById(R.id.bottomNav);

        announcementAdapter = new AnnouncementAdapter(this, new ArrayList<>());
        rvAnnouncements.setLayoutManager(new LinearLayoutManager(this));
        rvAnnouncements.setAdapter(announcementAdapter);
        rvAnnouncements.setNestedScrollingEnabled(false);

        tvDate.setText(DateUtils.formatDate(DateUtils.getTodayDate()));

        if (cardTodayMenu != null) {
            cardTodayMenu.setOnClickListener(v ->
                    startActivity(new Intent(this, MenuActivity.class)));
        }

        btnReserveNow.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReservationActivity.class);
            intent.putExtra("menu_service", currentMenuService);
            startActivity(intent);
        });

        if (btnViewQR != null) {
            btnViewQR.setOnClickListener(v -> {
                if (currentReservationId != null) {
                    Intent intent = new Intent(this, QRCodeActivity.class);
                    intent.putExtra("reservation_id", currentReservationId);
                    startActivity(intent);
                }
            });
        }
    }

    private void setupBottomNavigation() {
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_menu) {
                startActivity(new Intent(this, MenuActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, StudentProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, StudentProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void loadData() {
        loadUserData();
        loadTodayMenu();
        loadNextReservation();
        loadAnnouncements();
    }

    private void loadUserData() {
        if (currentUserId == null) return;
        userRepo.getUserById(currentUserId,
                user -> {
                    String name = user.getFullName();
                    prefs.saveUserName(name);
                    String firstName = name.contains(" ") ? name.substring(0, name.indexOf(" ")) : name;
                    tvWelcome.setText("Bonjour, " + firstName + " !");
                },
                e -> tvWelcome.setText("Bonjour !")
        );
    }

    private void loadTodayMenu() {
        menuRepo.getTodayMenus(
                menus -> {
                    if (menus == null || menus.isEmpty()) {
                        tvMenuService.setText("Aucun menu disponible aujourd'hui");
                        tvMenuStarter.setText("-");
                        tvMenuMain.setText("-");
                        tvMenuDessert.setText("-");
                        return;
                    }
                    // Afficher déjeuner en priorité
                    Menu menu = null;
                    for (Menu m : menus) {
                        if (Constants.SERVICE_LUNCH.equals(m.getMealService()) && m.isPublished()) {
                            menu = m;
                            break;
                        }
                    }
                    if (menu == null) menu = menus.get(0);

                    currentMenuService = menu.getMealService();
                    tvMenuService.setText(DateUtils.getMealServiceDisplay(menu.getMealService()));
                    tvMenuStarter.setText(menu.getStarter() != null ? menu.getStarter() : "-");
                    tvMenuMain.setText(menu.getMainCourse() != null ? menu.getMainCourse() : "-");
                    tvMenuDessert.setText(menu.getDessert() != null ? menu.getDessert() : "-");
                },
                e -> tvMenuService.setText("Erreur de chargement du menu")
        );
    }

    private void loadNextReservation() {
        if (currentUserId == null) return;
        reservRepo.getStudentActiveReservations(currentUserId,
                reservations -> {
                    // Trouver la première réservation présente ou future
                    Reservation next = null;
                    String today = DateUtils.getTodayDate();
                    for (Reservation r : reservations) {
                        if (r.getDate() != null && r.getDate().compareTo(today) >= 0) {
                            next = r;
                            break;
                        }
                    }
                    if (next != null) {
                        currentReservationId = next.getReservationId();
                        tvNoReservation.setVisibility(View.GONE);
                        layoutReservationDetails.setVisibility(View.VISIBLE);
                        tvNextResDate.setText(DateUtils.formatDate(next.getDate()));
                        tvNextResService.setText(DateUtils.getMealServiceDisplay(next.getMealService()));
                        tvNextResStatus.setText(next.getStatus());
                    } else {
                        tvNoReservation.setVisibility(View.VISIBLE);
                        layoutReservationDetails.setVisibility(View.GONE);
                    }
                },
                e -> {
                    tvNoReservation.setVisibility(View.VISIBLE);
                    layoutReservationDetails.setVisibility(View.GONE);
                }
        );
    }

    private void loadAnnouncements() {
        settingsRepo.getActiveAnnouncements(
                announcements -> {
                    if (announcements.isEmpty()) {
                        tvNoAnnouncements.setVisibility(View.VISIBLE);
                        rvAnnouncements.setVisibility(View.GONE);
                    } else {
                        tvNoAnnouncements.setVisibility(View.GONE);
                        rvAnnouncements.setVisibility(View.VISIBLE);
                        announcementAdapter.updateData(announcements);
                    }
                },
                e -> {
                    tvNoAnnouncements.setVisibility(View.VISIBLE);
                    rvAnnouncements.setVisibility(View.GONE);
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rafraîchir la prochaine réservation à chaque retour sur l'écran
        loadNextReservation();
        loadTodayMenu();
    }
}
