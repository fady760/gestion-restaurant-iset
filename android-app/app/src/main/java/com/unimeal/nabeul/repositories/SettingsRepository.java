package com.unimeal.nabeul.repositories;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Announcement;
import com.unimeal.nabeul.models.Prediction;
import com.unimeal.nabeul.models.RestaurantSettings;
import com.unimeal.nabeul.utils.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository pour les prévisions IA, paramètres restaurant et annonces.
 */
public class SettingsRepository {

    private final FirebaseFirestore db;

    public SettingsRepository() {
        this.db = FirebaseManager.getInstance().getFirestore();
    }

    // ─── Paramètres restaurant ───────────────────────────────────────────────

    /** Récupère les paramètres restaurant. Retourne les valeurs par défaut si absent. */
    public void getRestaurantSettings(OnSuccessListener<RestaurantSettings> success,
                                      OnFailureListener failure) {
        db.collection(Constants.COLLECTION_SETTINGS)
                .document(Constants.SETTINGS_DOC_ID)
                .get()
                .addOnSuccessListener(doc -> {
                    RestaurantSettings settings;
                    if (doc.exists()) {
                        settings = doc.toObject(RestaurantSettings.class);
                        if (settings == null) settings = RestaurantSettings.getDefaultSettings();
                    } else {
                        settings = RestaurantSettings.getDefaultSettings();
                    }
                    success.onSuccess(settings);
                })
                .addOnFailureListener(failure);
    }

    /** Enregistre les paramètres restaurant. */
    public void saveRestaurantSettings(RestaurantSettings settings,
                                        OnCompleteListener<Void> callback) {
        settings.setUpdatedAt(Timestamp.now());
        db.collection(Constants.COLLECTION_SETTINGS)
                .document(Constants.SETTINGS_DOC_ID)
                .set(settings)
                .addOnCompleteListener(callback);
    }

    // ─── Annonces ─────────────────────────────────────────────────────────────

    /** Récupère les annonces actives. */
    public void getActiveAnnouncements(OnSuccessListener<List<Announcement>> success,
                                       OnFailureListener failure) {
        db.collection(Constants.COLLECTION_ANNOUNCEMENTS)
                .whereEqualTo("isActive", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(5)
                .get()
                .addOnSuccessListener(query -> {
                    List<Announcement> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Announcement a = doc.toObject(Announcement.class);
                        if (a != null) list.add(a);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Crée une annonce. */
    public void createAnnouncement(Announcement announcement,
                                   OnCompleteListener<DocumentReference> callback) {
        announcement.setCreatedAt(Timestamp.now());
        db.collection(Constants.COLLECTION_ANNOUNCEMENTS)
                .add(announcement)
                .addOnCompleteListener(callback);
    }

    // ─── Prévisions IA ────────────────────────────────────────────────────────

    /** Sauvegarde une prévision IA en Firestore. */
    public void savePrediction(Prediction prediction,
                                OnCompleteListener<DocumentReference> callback) {
        prediction.setCreatedAt(Timestamp.now());
        db.collection(Constants.COLLECTION_PREDICTIONS)
                .add(prediction)
                .addOnSuccessListener(ref -> {
                    prediction.setPredictionId(ref.getId());
                    ref.update("predictionId", ref.getId());
                })
                .addOnCompleteListener(callback);
    }

    /** Récupère l'historique des prévisions IA (10 dernières). */
    public void getPredictionHistory(OnSuccessListener<List<Prediction>> success,
                                     OnFailureListener failure) {
        db.collection(Constants.COLLECTION_PREDICTIONS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .addOnSuccessListener(query -> {
                    List<Prediction> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Prediction p = doc.toObject(Prediction.class);
                        if (p != null) list.add(p);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Données historiques pour le contexte IA (7 derniers jours de stats). */
    public void getHistoricalAttendance(int days,
                                        OnSuccessListener<List<Map<String, Object>>> success,
                                        OnFailureListener failure) {
        db.collection(Constants.COLLECTION_MEAL_COLLECTIONS)
                .orderBy("collectedAt", Query.Direction.DESCENDING)
                .limit(days * 2L)
                .get()
                .addOnSuccessListener(query -> {
                    List<Map<String, Object>> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        list.add(doc.getData());
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }
}
