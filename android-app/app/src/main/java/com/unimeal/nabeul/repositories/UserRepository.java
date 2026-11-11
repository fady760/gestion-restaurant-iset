package com.unimeal.nabeul.repositories;

import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.unimeal.nabeul.firebase.FirebaseManager;
import com.unimeal.nabeul.models.User;
import com.unimeal.nabeul.utils.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UserRepository — Couche d'accès aux données utilisateur.
 * Encapsule toutes les opérations Firebase Auth et Firestore relatives aux utilisateurs
 * (étudiants, administrateurs, gestionnaires) du restaurant universitaire UniMeal.
 *
 * Collection Firestore : {@value Constants#COLLECTION_USERS}
 */
public class UserRepository {

    private static final String TAG = "UserRepository";

    /** Instance Firestore récupérée via le singleton FirebaseManager. */
    private final FirebaseFirestore firestore;

    /** Instance unique de FirebaseManager. */
    private final FirebaseManager firebaseManager;

    // -------------------------------------------------------------------------
    // Constructeur
    // -------------------------------------------------------------------------

    public UserRepository() {
        firebaseManager = FirebaseManager.getInstance();
        firestore       = firebaseManager.getFirestore();
    }

    // -------------------------------------------------------------------------
    // Inscription
    // -------------------------------------------------------------------------

    /**
     * Inscrit un nouvel utilisateur via Firebase Auth, puis crée son document
     * dans la collection Firestore {@code users/{uid}}.
     *
     * @param email    Adresse e-mail de l'utilisateur.
     * @param password Mot de passe choisi par l'utilisateur.
     * @param user     Objet {@link User} contenant les métadonnées (nom, rôle, etc.).
     * @param callback Listener appelé à la fin de l'opération (succès ou échec).
     */
    public void registerUser(String email,
                             String password,
                             User user,
                             OnCompleteListener<Void> callback) {

        firebaseManager.getAuth()
                .createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(authTask -> {
                    if (authTask.isSuccessful() && authTask.getResult() != null) {

                        // Récupérer l'UID généré par Firebase Auth
                        String uid = authTask.getResult().getUser().getUid();
                        user.setUserId(uid);

                        Log.d(TAG, "Compte Firebase Auth créé — UID : " + uid);

                        // Persister l'objet User dans Firestore
                        firestore.collection(Constants.COLLECTION_USERS)
                                .document(uid)
                                .set(user.toMap())
                                .addOnCompleteListener(callback);

                    } else {
                        // Propager l'échec de la création Auth via le callback
                        Log.e(TAG, "Échec de la création du compte Auth", authTask.getException());
                        // On wrap l'exception dans une tâche terminée en échec
                        TaskCompletionSource<Void> tcs =
                                new TaskCompletionSource<>();
                        tcs.setException(authTask.getException() != null
                                ? authTask.getException()
                                : new Exception("Erreur inconnue lors de la création du compte"));
                        tcs.getTask().addOnCompleteListener(callback);
                    }
                });
    }

    // -------------------------------------------------------------------------
    // Connexion
    // -------------------------------------------------------------------------

    /**
     * Connecte un utilisateur via Firebase Auth, puis récupère son rôle dans Firestore
     * pour le fournir au callback de succès.
     *
     * @param email          Adresse e-mail.
     * @param password       Mot de passe.
     * @param roleCallback   Listener de succès — reçoit le rôle (String) de l'utilisateur.
     * @param failureCallback Listener d'échec.
     */
    public void loginUser(String email,
                          String password,
                          OnSuccessListener<String> roleCallback,
                          OnFailureListener failureCallback) {

        firebaseManager.getAuth()
                .signInWithEmailAndPassword(email, password)
                .addOnSuccessListener((AuthResult authResult) -> {
                    String uid = authResult.getUser().getUid();
                    Log.d(TAG, "Connexion réussie — UID : " + uid);

                    // Récupérer le rôle depuis Firestore
                    firestore.collection(Constants.COLLECTION_USERS)
                            .document(uid)
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists()) {
                                    String role = documentSnapshot.getString(Constants.FIELD_ROLE);
                                    roleCallback.onSuccess(role != null ? role : Constants.ROLE_STUDENT);
                                } else {
                                    // Document absent — rôle par défaut étudiant
                                    Log.w(TAG, "Document utilisateur introuvable pour UID : " + uid);
                                    roleCallback.onSuccess(Constants.ROLE_STUDENT);
                                }
                            })
                            .addOnFailureListener(failureCallback);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Échec de la connexion", e);
                    failureCallback.onFailure(e);
                });
    }

    // -------------------------------------------------------------------------
    // Lecture — utilisateur par ID
    // -------------------------------------------------------------------------

    /**
     * Récupère un utilisateur depuis Firestore via son identifiant unique.
     *
     * @param userId  Identifiant Firebase de l'utilisateur.
     * @param success Listener de succès — reçoit l'objet {@link User} désérialisé.
     * @param failure Listener d'échec.
     */
    public void getUserById(String userId,
                            OnSuccessListener<User> success,
                            OnFailureListener failure) {

        firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            user.setUserId(documentSnapshot.getId());
                        }
                        success.onSuccess(user);
                    } else {
                        Log.w(TAG, "Utilisateur introuvable — ID : " + userId);
                        failure.onFailure(new Exception("Utilisateur introuvable"));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erreur lors de la récupération de l'utilisateur : " + userId, e);
                    failure.onFailure(e);
                });
    }

    // -------------------------------------------------------------------------
    // Mise à jour
    // -------------------------------------------------------------------------

    /**
     * Met à jour les champs spécifiés du document utilisateur dans Firestore.
     *
     * @param userId   Identifiant de l'utilisateur à mettre à jour.
     * @param updates  Map des champs à mettre à jour (clé → valeur).
     * @param callback Listener appelé à la fin de l'opération.
     */
    public void updateUser(String userId,
                           Map<String, Object> updates,
                           OnCompleteListener<Void> callback) {

        firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .update(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Utilisateur mis à jour — ID : " + userId);
                    } else {
                        Log.e(TAG, "Échec de la mise à jour de l'utilisateur : " + userId,
                                task.getException());
                    }
                    callback.onComplete(task);
                });
    }

    // -------------------------------------------------------------------------
    // Liste des étudiants
    // -------------------------------------------------------------------------

    /**
     * Récupère la liste de tous les utilisateurs ayant le rôle {@code "student"}.
     *
     * @param success Listener de succès — reçoit une {@link List} d'objets {@link User}.
     * @param failure Listener d'échec.
     */
    public void getAllStudents(OnSuccessListener<List<User>> success,
                               OnFailureListener failure) {

        firestore.collection(Constants.COLLECTION_USERS)
                .whereEqualTo(Constants.FIELD_ROLE, Constants.ROLE_STUDENT)
                .get()
                .addOnSuccessListener((QuerySnapshot querySnapshot) -> {
                    List<User> students = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        User student = doc.toObject(User.class);
                        if (student != null) {
                            student.setUserId(doc.getId());
                            students.add(student);
                        }
                    }
                    Log.d(TAG, "Étudiants récupérés : " + students.size());
                    success.onSuccess(students);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erreur lors de la récupération des étudiants", e);
                    failure.onFailure(e);
                });
    }

    // -------------------------------------------------------------------------
    // Activation / Désactivation d'un utilisateur
    // -------------------------------------------------------------------------

    /**
     * Active ou désactive un compte utilisateur (champ {@code isActive}).
     * Utilisé par les administrateurs pour gérer l'accès à l'application.
     *
     * @param userId   Identifiant de l'utilisateur.
     * @param active   {@code true} pour activer, {@code false} pour désactiver.
     * @param callback Listener de complétion.
     */
    public void setUserActive(String userId,
                              boolean active,
                              OnCompleteListener<Void> callback) {

        HashMap<String, Object> update = new HashMap<>();
        update.put(Constants.FIELD_IS_ACTIVE, active);

        firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .update(update)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Statut actif mis à jour pour UID " + userId + " → " + active);
                    } else {
                        Log.e(TAG, "Erreur setUserActive pour UID : " + userId, task.getException());
                    }
                    callback.onComplete(task);
                });
    }

    // -------------------------------------------------------------------------
    // Écoute en temps réel
    // -------------------------------------------------------------------------

    /**
     * Attache un écouteur en temps réel sur le document d'un utilisateur.
     * L'écouteur est déclenché à chaque modification du document.
     *
     * @param userId   Identifiant de l'utilisateur à observer.
     * @param listener {@link EventListener} Firestore recevant les snapshots.
     */
    public void listenToUserChanges(String userId,
                                    EventListener<DocumentSnapshot> listener) {

        firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .addSnapshotListener(listener);

        Log.d(TAG, "Écoute en temps réel activée pour UID : " + userId);
    }

    /**
     * Récupère l'utilisateur actuellement connecté.
     */
    public void getCurrentUser(OnSuccessListener<User> success, OnFailureListener failure) {
        String uid = firebaseManager.getCurrentUserId();
        if (uid != null) {
            getUserById(uid, success, failure);
        } else {
            failure.onFailure(new Exception("No user logged in"));
        }
    }

    /**
     * Supprime un utilisateur de Firestore.
     */
    public void deleteUser(String userId, OnCompleteListener<Void> callback) {
        firestore.collection(Constants.COLLECTION_USERS)
                .document(userId)
                .delete()
                .addOnCompleteListener(callback);
    }
}
