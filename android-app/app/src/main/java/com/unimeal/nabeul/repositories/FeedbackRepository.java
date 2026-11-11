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
import com.unimeal.nabeul.models.Feedback;
import com.unimeal.nabeul.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository pour les avis et évaluations des repas.
 */
public class FeedbackRepository {

    private final FirebaseFirestore db;

    public FeedbackRepository() {
        this.db = FirebaseManager.getInstance().getFirestore();
    }

    /** Soumet un nouvel avis. */
    public void submitFeedback(Feedback feedback, OnCompleteListener<DocumentReference> callback) {
        feedback.setCreatedAt(Timestamp.now());
        db.collection(Constants.COLLECTION_FEEDBACK)
                .add(feedback)
                .addOnSuccessListener(ref -> {
                    feedback.setFeedbackId(ref.getId());
                    ref.update("feedbackId", ref.getId());
                })
                .addOnCompleteListener(callback);
    }

    /** Récupère tous les avis (admin), triés par date desc. */
    public void getAllFeedback(OnSuccessListener<List<Feedback>> success,
                               OnFailureListener failure) {
        db.collection(Constants.COLLECTION_FEEDBACK)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    List<Feedback> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Feedback f = doc.toObject(Feedback.class);
                        if (f != null) list.add(f);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Avis d'un étudiant. */
    public void getStudentFeedback(String studentId,
                                   OnSuccessListener<List<Feedback>> success,
                                   OnFailureListener failure) {
        db.collection(Constants.COLLECTION_FEEDBACK)
                .whereEqualTo("studentId", studentId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    List<Feedback> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Feedback f = doc.toObject(Feedback.class);
                        if (f != null) list.add(f);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }

    /** Avis filtrés par date. */
    public void getFeedbackByDate(String date,
                                  OnSuccessListener<List<Feedback>> success,
                                  OnFailureListener failure) {
        db.collection(Constants.COLLECTION_FEEDBACK)
                .whereEqualTo("date", date)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    List<Feedback> list = new ArrayList<>();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        Feedback f = doc.toObject(Feedback.class);
                        if (f != null) list.add(f);
                    }
                    success.onSuccess(list);
                })
                .addOnFailureListener(failure);
    }
}
