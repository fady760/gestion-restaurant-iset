package com.unimeal.nabeul.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.unimeal.nabeul.R;

/**
 * Utilitaires d'interface utilisateur pour UniMeal.
 * Regroupement des helpers Toast, Snackbar, ProgressBar et badges de statut.
 * Toutes les méthodes sont statiques – classe non instanciable.
 */
public final class UIUtils {

    // ─── Constructeur privé ───────────────────────────────────────────────────
    private UIUtils() {}

    // ─────────────────────────────────────────────────────────────────────────
    //  Toast
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Affiche un Toast court.
     *
     * @param ctx contexte Android
     * @param msg message à afficher
     */
    public static void showToast(Context ctx, String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }

    /**
     * Affiche un Toast long.
     *
     * @param ctx contexte Android
     * @param msg message à afficher
     */
    public static void showLongToast(Context ctx, String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Snackbar
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Affiche une Snackbar standard (durée longue).
     *
     * @param view vue racine servant d'ancrage
     * @param msg  message à afficher
     */
    public static void showSnackbar(View view, String msg) {
        Snackbar.make(view, msg, Snackbar.LENGTH_LONG).show();
    }

    public static void showSnackbar(View view, String msg, boolean isError) {
        if (isError) {
            showErrorSnackbar(view, msg);
        } else {
            showSuccessSnackbar(view, msg);
        }
    }

    /**
     * Affiche une Snackbar d'erreur sur fond rouge.
     *
     * @param view vue racine servant d'ancrage
     * @param msg  message d'erreur
     */
    public static void showErrorSnackbar(View view, String msg) {
        Snackbar snackbar = Snackbar.make(view, msg, Snackbar.LENGTH_LONG);
        snackbar.getView().setBackgroundTintList(
                ColorStateList.valueOf(Color.parseColor("#D32F2F"))
        );
        snackbar.show();
    }

    /**
     * Affiche une Snackbar de succès sur fond vert.
     *
     * @param view vue racine servant d'ancrage
     * @param msg  message de succès
     */
    public static void showSuccessSnackbar(View view, String msg) {
        Snackbar snackbar = Snackbar.make(view, msg, Snackbar.LENGTH_LONG);
        snackbar.getView().setBackgroundTintList(
                ColorStateList.valueOf(Color.parseColor("#388E3C"))
        );
        snackbar.show();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  ProgressBar
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Rend un {@link ProgressBar} visible (état de chargement actif).
     *
     * @param pb barre de progression à afficher
     */
    public static void showLoading(ProgressBar pb) {
        if (pb != null) pb.setVisibility(View.VISIBLE);
    }

    /**
     * Masque un {@link ProgressBar} (état de chargement terminé).
     *
     * @param pb barre de progression à masquer
     */
    public static void hideLoading(ProgressBar pb) {
        if (pb != null) pb.setVisibility(View.GONE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Statuts de réservation
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Retourne la couleur associée à un statut de réservation.
     *
     * @param status statut (voir {@link Constants})
     * @param ctx    contexte pour résoudre les ressources couleur
     * @return couleur résolue en entier ARGB
     */
    public static int getStatusColor(String status, Context ctx) {
        if (status == null) return ContextCompat.getColor(ctx, R.color.status_default);
        switch (status) {
            case Constants.STATUS_CONFIRMED:
                return ContextCompat.getColor(ctx, R.color.status_confirmed);
            case Constants.STATUS_COLLECTED:
                return ContextCompat.getColor(ctx, R.color.status_collected);
            case Constants.STATUS_CANCELLED:
                return ContextCompat.getColor(ctx, R.color.status_cancelled);
            case Constants.STATUS_MISSED:
                return ContextCompat.getColor(ctx, R.color.status_missed);
            default:
                return ContextCompat.getColor(ctx, R.color.status_default);
        }
    }

    /**
     * Retourne l'identifiant du drawable de fond associé à un statut de réservation.
     *
     * @param status statut (voir {@link Constants})
     * @return identifiant du drawable correspondant
     */
    public static int getStatusBackground(String status) {
        if (status == null) return R.drawable.bg_status_default;
        switch (status) {
            case Constants.STATUS_CONFIRMED:
                return R.drawable.bg_status_confirmed;
            case Constants.STATUS_COLLECTED:
                return R.drawable.bg_status_collected;
            case Constants.STATUS_CANCELLED:
                return R.drawable.bg_status_cancelled;
            case Constants.STATUS_MISSED:
                return R.drawable.bg_status_missed;
            default:
                return R.drawable.bg_status_default;
        }
    }

    /**
     * Configure un {@link TextView} utilisé comme badge de statut :
     * met à jour le texte et applique le drawable de fond correspondant.
     *
     * @param tv     TextView servant de badge
     * @param status statut à afficher (voir {@link Constants})
     */
    public static void setStatusChip(TextView tv, String status) {
        if (tv == null) return;
        tv.setText(status != null ? status : "-");
        tv.setBackgroundResource(getStatusBackground(status));
    }
}
