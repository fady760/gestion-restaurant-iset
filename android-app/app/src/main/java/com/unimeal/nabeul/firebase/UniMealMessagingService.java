package com.unimeal.nabeul.firebase;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.unimeal.nabeul.R;
import com.unimeal.nabeul.activities.SplashActivity;

/**
 * UniMealMessagingService — Service Firebase Cloud Messaging (FCM).
 * Gère la réception des notifications push et le rafraîchissement du token FCM.
 * Enregistré dans le manifeste avec l'intent-filter MESSAGING_EVENT.
 */
public class UniMealMessagingService extends FirebaseMessagingService {

    // -------------------------------------------------------------------------
    // Constantes
    // -------------------------------------------------------------------------

    private static final String TAG             = "UniMealFCM";
    private static final String CHANNEL_ID      = "unimeal_channel";
    private static final String CHANNEL_NAME    = "UniMeal Notifications";
    private static final int    NOTIFICATION_ID = 1001;

    // -------------------------------------------------------------------------
    // Réception d'un message FCM
    // -------------------------------------------------------------------------

    /**
     * Appelé lorsque l'application reçoit un message FCM en premier plan.
     * Affiche une notification système avec le titre et le corps du message.
     *
     * @param remoteMessage Le message reçu depuis Firebase Cloud Messaging.
     */
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        Log.d(TAG, "Message reçu de : " + remoteMessage.getFrom());

        // Extraire le titre et le corps de la notification FCM
        String title = "UniMeal";
        String body  = "Vous avez une nouvelle notification.";

        if (remoteMessage.getNotification() != null) {
            if (remoteMessage.getNotification().getTitle() != null) {
                title = remoteMessage.getNotification().getTitle();
            }
            if (remoteMessage.getNotification().getBody() != null) {
                body = remoteMessage.getNotification().getBody();
            }
        }

        // Si le message contient uniquement des données (data payload)
        if (!remoteMessage.getData().isEmpty()) {
            Log.d(TAG, "Données du message : " + remoteMessage.getData());
            if (remoteMessage.getData().containsKey("title")) {
                title = remoteMessage.getData().get("title");
            }
            if (remoteMessage.getData().containsKey("body")) {
                body = remoteMessage.getData().get("body");
            }
        }

        afficherNotification(title, body);
    }

    // -------------------------------------------------------------------------
    // Rafraîchissement du token FCM
    // -------------------------------------------------------------------------

    /**
     * Appelé lorsqu'un nouveau token FCM est généré pour cet appareil.
     * À utiliser pour enregistrer/mettre à jour le token dans Firestore.
     *
     * @param token Le nouveau token FCM.
     */
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "Nouveau token FCM : " + token);
        // TODO : envoyer le token vers Firestore via UserRepository
        //        ex. : userRepository.updateFcmToken(uid, token);
    }

    // -------------------------------------------------------------------------
    // Méthode privée — construction et affichage de la notification
    // -------------------------------------------------------------------------

    /**
     * Construit et affiche une notification système.
     *
     * @param title Titre de la notification.
     * @param body  Corps (texte) de la notification.
     */
    private void afficherNotification(String title, String body) {

        // Intent ouvrant SplashActivity au tap sur la notification
        Intent intent = new Intent(this, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, flags
        );

        // Création du NotificationManager
        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Création du canal de notification requis pour Android O et supérieur
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications de l'application UniMeal — Restaurant Universitaire de Nabeul");
            channel.enableVibration(true);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Construction de la notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)   // drawable à fournir dans les ressources
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent);

        // Affichage de la notification
        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        }
    }
}
