package com.unimeal.nabeul;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import com.google.firebase.FirebaseApp;

/**
 * Classe Application principale de UniMeal.
 * Initialise Firebase et crée le canal de notifications au démarrage.
 */
public class UniMealApplication extends Application {

    /** Identifiant du canal de notifications UniMeal. */
    public static final String NOTIFICATION_CHANNEL_ID = "unimeal_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialisation de Firebase
        FirebaseApp.initializeApp(this);
        // Création du canal de notifications (Android 8+)
        createNotificationChannel();
    }

    /**
     * Crée le canal de notifications requis sur Android Oreo (API 26) et supérieur.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    "UniMeal Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Notifications UniMeal - Réservations et annonces");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
