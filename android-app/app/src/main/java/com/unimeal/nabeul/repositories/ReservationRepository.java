package com.unimeal.nabeul.repositories;

import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository pour la gestion des réservations dans Firestore.
 * Toutes les opérations sont atomiques et empêchent la surréservation.
 */
public class ReservationRepository {

    private static final String TAG = "ReservationRepo";
    private final FirebaseFirestore db;

    public ReservationRepository() {
        this.db = FirebaseManager.getInstance().getFirestore();
    }

    /**
     * Crée une nouvelle réservation avec vérification transactionnelle.
     * Vérifie: pas de doublon, capacité disponible.
     */
    public void createReservation(Reservation reservation, OnCompleteListener<Void> callback) {
        db.runTransaction(transaction -> {
            // Vérifier la capacité du menu
            DocumentReference menuRef = db.collection(Constants.COLLECTION_MENUS)
                    .document(reservation.getMenuId());
            DocumentSnapshot menuSnap = transaction.get(menuRef);

            long capacity = menuSnap.getLong("capacity") != null ?
                    menuSnap.getLong("capacity") : 250;
            long reserved = menuSnap.getLong("reservedCount") != null ?
                    menuSnap.getLong("reservedCount") : 0;

            if (reserved >= capacity) {
                throw new RuntimeException("capacity_full: La capacité maximale est atteinte.");
            }

            // Vérifier l'absence de doublon (géré par Firestore query avant appel)
            // Créer la réservation
            reservation.setCreatedAt(Timestamp.now());
            reservation.setUpdatedAt(Timestamp.now());

            DocumentReference resRef = db.collection(Constants.COLLECTION_RESERVATIONS).document();
            reservation.setReservationId(resRef.getId());
            transaction.set(resRef, reservation);

            // Incrémenter le compteur du menu
            transaction.update(menuRef, "reservedCount", FieldValue.increment(1));

            return null;
        }).addOnCompleteListener((OnCompleteListener) callback);
    }

    /**
     * Vérifie si une réservation en doublon existe.
     */
    public void checkDuplicateReservation(String studentId, String date, String mealService,
                                           OnSuccessListener<Boolean> callback,
                                           OnFailureListener failure) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("date", date)
                .whereEqualTo("mealService", mealService)
                .whereEqualTo("status", Constants.STATUS_CONFIRMED)
                .get()
                .addOnSuccessListener(query -> callback.onSuccess(!query.isEmpty()))
                .addOnFailureListener(failure);
    }

    /** Récupère une réservation par son ID. */
    public void getReservationById(String reservationId,
                                   OnSuccessListener<Reservation> success,
                                   OnFailureListener failure) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .document(reservationId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Reservation r = doc.toObject(Reservation.class);
                        success.onSuccess(r);
                    } else {
                        failure.onFailure(new Exception("Réservation introuvable"));
                    }
                })
                .addOnFailureListener(failure);
    }

    /** Récupère toutes les réservations d'un étudiant. */
    public void getStudentReservations(String studentId,
                                       OnSuccessListener<List<Reservation>> success,
                                       OnFailureListener failure) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnSuccessListener(query -> {
                    List<Reservation> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Reservation r = doc.toObject(Reservation.class);
                        if (r != null) list.add(r);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Réservations actives (confirmées) d'un étudiant. */
    public void getStudentActiveReservations(String studentId,
                                             OnSuccessListener<List<Reservation>> success,
                                             OnFailureListener failure) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("status", Constants.STATUS_CONFIRMED)
                .get()
                .addOnSuccessListener(query -> {
                    List<Reservation> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Reservation r = doc.toObject(Reservation.class);
                        if (r != null) list.add(r);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Annule une réservation et décrémente le compteur du menu. */
    public void cancelReservation(String reservationId, String menuId,
                                  OnCompleteListener<Void> callback) {
        WriteBatch batch = db.batch();

        DocumentReference resRef = db.collection(Constants.COLLECTION_RESERVATIONS)
                .document(reservationId);
        Map<String, Object> resUpdates = new HashMap<>();
        resUpdates.put("status", Constants.STATUS_CANCELLED);
        resUpdates.put("updatedAt", Timestamp.now());
        batch.update(resRef, resUpdates);

        DocumentReference menuRef = db.collection(Constants.COLLECTION_MENUS).document(menuId);
        batch.update(menuRef, "reservedCount", FieldValue.increment(-1));

        batch.commit().addOnCompleteListener(callback);
    }

    /** Récupère toutes les réservations pour une date donnée. */
    public void getAllReservationsByDate(String date,
                                        OnSuccessListener<List<Reservation>> success,
                                        OnFailureListener failure) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("date", date)
                .get()
                .addOnSuccessListener(query -> {
                    List<Reservation> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Reservation r = doc.toObject(Reservation.class);
                        if (r != null) list.add(r);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Réservations filtrées par date et service. */
    public void getReservationsByDateAndService(String date, String service,
                                                OnSuccessListener<List<Reservation>> success,
                                                OnFailureListener failure) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("date", date)
                .whereEqualTo("mealService", service)
                .get()
                .addOnSuccessListener(query -> {
                    List<Reservation> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Reservation r = doc.toObject(Reservation.class);
                        if (r != null) list.add(r);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /**
     * Valide un QR code et retourne la réservation correspondante.
     * Vérifie: existence, statut confirmé, non utilisé.
     */
    public void validateQRCode(String qrCodeId,
                                OnSuccessListener<Reservation> success,
                                OnFailureListener failure) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("qrCodeId", qrCodeId)
                .limit(1)
                .get()
                .addOnSuccessListener(query -> {
                    if (query.isEmpty()) {
                        failure.onFailure(new Exception("not_found: QR code introuvable"));
                        return;
                    }
                    Reservation r = query.getDocuments().get(0).toObject(Reservation.class);
                    if (r == null) {
                        failure.onFailure(new Exception("not_found: Réservation invalide"));
                        return;
                    }
                    if (r.isQrUsed()) {
                        failure.onFailure(new Exception("already_used: Ce repas a déjà été récupéré"));
                        return;
                    }
                    if (!r.getStatus().equals(Constants.STATUS_CONFIRMED)) {
                        failure.onFailure(new Exception("invalid_status: Réservation non valide (statut: " + r.getStatus() + ")"));
                        return;
                    }
                    String today = DateUtils.getTodayDate();
                    if (!r.getDate().equals(today)) {
                        failure.onFailure(new Exception("wrong_date: Ce QR code n'est pas valable aujourd'hui"));
                        return;
                    }
                    success.onSuccess(r);
                })
                .addOnFailureListener(failure);
    }

    /**
     * Marque une réservation comme récupérée (repas collecté).
     * Met à jour le statut et crée un enregistrement dans meal_collections.
     */
    public void markAsCollected(String reservationId, String menuId, String adminId,
                                OnCompleteListener<Void> callback) {
        db.runTransaction(transaction -> {
            DocumentReference resRef = db.collection(Constants.COLLECTION_RESERVATIONS)
                    .document(reservationId);
            DocumentSnapshot resSnap = transaction.get(resRef);

            if (!resSnap.exists()) {
                throw new RuntimeException("Réservation introuvable");
            }

            Boolean alreadyUsed = resSnap.getBoolean("qrUsed");
            if (Boolean.TRUE.equals(alreadyUsed)) {
                throw new RuntimeException("already_used: Ce repas a déjà été récupéré");
            }

            // Mettre à jour la réservation
            transaction.update(resRef,
                    "status", Constants.STATUS_COLLECTED,
                    "qrUsed", true,
                    "updatedAt", Timestamp.now()
            );

            // Créer un enregistrement de collecte
            Map<String, Object> collectionRecord = new HashMap<>();
            collectionRecord.put("reservationId", reservationId);
            collectionRecord.put("studentId", resSnap.getString("studentId"));
            collectionRecord.put("studentName", resSnap.getString("studentName"));
            collectionRecord.put("menuId", menuId);
            collectionRecord.put("date", resSnap.getString("date"));
            collectionRecord.put("mealService", resSnap.getString("mealService"));
            collectionRecord.put("collectedAt", Timestamp.now());
            collectionRecord.put("validatedBy", adminId);

            DocumentReference colRef = db.collection(Constants.COLLECTION_MEAL_COLLECTIONS).document();
            transaction.set(colRef, collectionRecord);

            return null;
        }).addOnCompleteListener((OnCompleteListener) callback);
    }

    /** Listener temps réel sur les réservations d'une date. */
    public void listenToReservationsByDate(String date, EventListener<QuerySnapshot> listener) {
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("date", date)
                .addSnapshotListener(listener);
    }

    /** Statistiques du jour pour le tableau de bord administrateur. */
    public void getTodayStats(OnSuccessListener<Map<String, Integer>> success,
                              OnFailureListener failure) {
        String today = DateUtils.getTodayDate();
        db.collection(Constants.COLLECTION_RESERVATIONS)
                .whereEqualTo("date", today)
                .get()
                .addOnSuccessListener(query -> {
                    int total = 0, collected = 0, cancelled = 0;
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        total++;
                        String status = doc.getString("status");
                        if (Constants.STATUS_COLLECTED.equals(status)) collected++;
                        else if (Constants.STATUS_CANCELLED.equals(status)) cancelled++;
                    }
                    Map<String, Integer> stats = new HashMap<>();
                    stats.put("total", total);
                    stats.put("collected", collected);
                    stats.put("remaining", total - collected - cancelled);
                    stats.put("cancelled", cancelled);
                    success.onSuccess(stats);
                })
                .addOnFailureListener(failure);
    }
}
