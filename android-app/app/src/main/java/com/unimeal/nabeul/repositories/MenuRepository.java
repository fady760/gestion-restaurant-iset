package com.unimeal.nabeul.repositories;

import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository pour la gestion des menus dans Firestore.
 */
public class MenuRepository {

    private static final String TAG = "MenuRepo";
    private final FirebaseFirestore db;

    public MenuRepository() {
        this.db = FirebaseManager.getInstance().getFirestore();
    }

    /** Crée un nouveau menu et génère son ID automatiquement. */
    public void createMenu(Menu menu, OnCompleteListener<DocumentReference> callback) {
        menu.setCreatedAt(Timestamp.now());
        menu.setUpdatedAt(Timestamp.now());
        menu.setReservedCount(0);
        db.collection(Constants.COLLECTION_MENUS)
                .add(menu)
                .addOnSuccessListener(ref -> {
                    menu.setMenuId(ref.getId());
                    ref.update("menuId", ref.getId());
                })
                .addOnCompleteListener(callback);
    }

    /** Met à jour les champs spécifiés d'un menu. */
    public void updateMenu(String menuId, Map<String, Object> updates,
                           OnCompleteListener<Void> callback) {
        updates.put("updatedAt", Timestamp.now());
        db.collection(Constants.COLLECTION_MENUS)
                .document(menuId)
                .update(updates)
                .addOnCompleteListener(callback);
    }

    /** Supprime un menu. */
    public void deleteMenu(String menuId, OnCompleteListener<Void> callback) {
        db.collection(Constants.COLLECTION_MENUS)
                .document(menuId)
                .delete()
                .addOnCompleteListener(callback);
    }

    /** Récupère un menu par son ID. */
    public void getMenuById(String menuId,
                            OnSuccessListener<Menu> success,
                            OnFailureListener failure) {
        db.collection(Constants.COLLECTION_MENUS)
                .document(menuId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Menu m = doc.toObject(Menu.class);
                        success.onSuccess(m);
                    } else {
                        failure.onFailure(new Exception("Menu introuvable"));
                    }
                })
                .addOnFailureListener(failure);
    }

    /** Menus publiés pour aujourd'hui. */
    public void getTodayMenus(OnSuccessListener<List<Menu>> success,
                              OnFailureListener failure) {
        getMenusByDate(DateUtils.getTodayDate(), success, failure);
    }

    /** Menus pour une date donnée (tous statuts — pour admin). */
    public void getMenusByDate(String date,
                               OnSuccessListener<List<Menu>> success,
                               OnFailureListener failure) {
        db.collection(Constants.COLLECTION_MENUS)
                .whereEqualTo("date", date)
                .get()
                .addOnSuccessListener(query -> {
                    List<Menu> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Menu m = doc.toObject(Menu.class);
                        if (m != null) list.add(m);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Menus publiés pour une liste de dates (semaine). */
    public void getWeeklyMenus(List<String> dates,
                               OnSuccessListener<List<Menu>> success,
                               OnFailureListener failure) {
        if (dates == null || dates.isEmpty()) {
            success.onSuccess(new ArrayList<>());
            return;
        }
        db.collection(Constants.COLLECTION_MENUS)
                .whereIn("date", dates)
                .whereEqualTo("status", "published")
                .get()
                .addOnSuccessListener(query -> {
                    List<Menu> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Menu m = doc.toObject(Menu.class);
                        if (m != null) list.add(m);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Tous les menus (administrateur). */
    public void getAllMenus(OnSuccessListener<List<Menu>> success,
                            OnFailureListener failure) {
        db.collection(Constants.COLLECTION_MENUS)
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    List<Menu> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Menu m = doc.toObject(Menu.class);
                        if (m != null) list.add(m);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Publie un menu (passe son statut à "published"). */
    public void publishMenu(String menuId, OnCompleteListener<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "published");
        updates.put("updatedAt", Timestamp.now());
        db.collection(Constants.COLLECTION_MENUS)
                .document(menuId)
                .update(updates)
                .addOnCompleteListener(callback);
    }

    /** Incrémente ou décrémente le compteur de réservations du menu. */
    public void incrementReservedCount(String menuId, int delta,
                                       OnCompleteListener<Void> callback) {
        db.collection(Constants.COLLECTION_MENUS)
                .document(menuId)
                .update("reservedCount", FieldValue.increment(delta))
                .addOnCompleteListener(callback);
    }

    /** Nombre total de menus publiés (pour le tableau de bord). */
    public void getPublishedMenuCount(OnSuccessListener<Integer> success,
                                      OnFailureListener failure) {
        db.collection(Constants.COLLECTION_MENUS)
                .whereEqualTo("status", "published")
                .get()
                .addOnSuccessListener(query -> success.onSuccess(query.size()))
                .addOnFailureListener(failure);
    }
}
