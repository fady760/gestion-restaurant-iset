package com.unimeal.nabeul.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.models.Reservation;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.List;

/**
 * Adaptateur RecyclerView pour les réservations.
 */
public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    public interface OnReservationClickListener {
        void onReservationClick(Reservation reservation);
        void onActionClick(Reservation reservation);
    }

    private final Context context;
    private List<Reservation> reservationList;
    private final OnReservationClickListener listener;
    private final boolean isAdminMode;

    public ReservationAdapter(Context context, List<Reservation> reservationList,
                               OnReservationClickListener listener, boolean isAdminMode) {
        this.context = context;
        this.reservationList = reservationList;
        this.listener = listener;
        this.isAdminMode = isAdminMode;
    }

    public void updateData(List<Reservation> newData) {
        this.reservationList = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_reservation_card, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation reservation = reservationList.get(position);

        holder.tvDate.setText(DateUtils.formatDate(reservation.getDate()));
        holder.tvService.setText(DateUtils.getMealServiceDisplay(reservation.getMealService()));

        // Nom étudiant (admin) ou info menu (étudiant)
        if (isAdminMode && reservation.getStudentName() != null) {
            holder.tvInfo.setText(reservation.getStudentName() + " — " + reservation.getStudentNumber());
        } else {
            holder.tvInfo.setText("Service : " + DateUtils.getMealServiceDisplay(reservation.getMealService()));
        }

        // Statut avec couleur
        String status = reservation.getStatus();
        holder.tvStatus.setText(status != null ? status : "-");
        switch (status != null ? status : "") {
            case Constants.STATUS_CONFIRMED:
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_confirmed));
                break;
            case Constants.STATUS_CANCELLED:
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_cancelled));
                break;
            case Constants.STATUS_COLLECTED:
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_collected);
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_collected));
                break;
            case Constants.STATUS_MISSED:
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_missed);
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_missed));
                break;
            default:
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
                break;
        }

        // Bouton action
        if (Constants.STATUS_CONFIRMED.equals(status)) {
            if (isAdminMode) {
                holder.btnAction.setText("Détails");
            } else {
                holder.btnAction.setText("Voir QR");
                holder.btnAction.setEnabled(true);
            }
        } else {
            holder.btnAction.setText("Détails");
        }

        holder.btnAction.setOnClickListener(v -> {
            if (listener != null) listener.onActionClick(reservation);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onReservationClick(reservation);
        });
    }

    @Override
    public int getItemCount() {
        return reservationList != null ? reservationList.size() : 0;
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvService, tvInfo, tvStatus;
        Button btnAction;

        ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvResDate);
            tvService = itemView.findViewById(R.id.tvResService);
            tvInfo = itemView.findViewById(R.id.tvResMenu);
            tvStatus = itemView.findViewById(R.id.tvResStatus);
            btnAction = itemView.findViewById(R.id.btnResAction);
        }
    }
}
