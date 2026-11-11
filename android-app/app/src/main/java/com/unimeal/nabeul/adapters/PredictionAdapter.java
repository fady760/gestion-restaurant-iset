package com.unimeal.nabeul.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.models.Prediction;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.List;

/**
 * Adaptateur pour l'historique des prévisions IA.
 */
public class PredictionAdapter extends RecyclerView.Adapter<PredictionAdapter.PredictionViewHolder> {

    private final Context context;
    private List<Prediction> predictionList;

    public PredictionAdapter(Context context, List<Prediction> predictionList) {
        this.context = context;
        this.predictionList = predictionList;
    }

    public void updateData(List<Prediction> newData) {
        this.predictionList = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PredictionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_prediction, parent, false);
        return new PredictionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PredictionViewHolder holder, int position) {
        Prediction p = predictionList.get(position);
        holder.tvDate.setText(DateUtils.formatDate(p.getPredictionDate()));
        holder.tvService.setText(DateUtils.getMealServiceDisplay(p.getMealService()));
        holder.tvPredicted.setText(String.valueOf(p.getPredictedMeals()));
        holder.tvReservations.setText("Réservations : " + p.getTotalReservations());
        holder.tvModel.setText(p.getModelName() != null ? p.getModelName() : "RandomForestRegressor");
        if (p.getCreatedAt() != null) {
            holder.tvCreatedAt.setText(DateUtils.formatTimestamp(p.getCreatedAt()));
        }
        String source = p.getDataSource();
        if ("synthetic_demo".equals(source)) {
            holder.tvDataSource.setText("⚠ Données de démonstration");
            holder.tvDataSource.setVisibility(View.VISIBLE);
        } else {
            holder.tvDataSource.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return predictionList != null ? predictionList.size() : 0;
    }

    static class PredictionViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvService, tvPredicted, tvReservations, tvModel, tvCreatedAt, tvDataSource;

        PredictionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvPredDate);
            tvService = itemView.findViewById(R.id.tvPredService);
            tvPredicted = itemView.findViewById(R.id.tvPredMeals);
            tvReservations = itemView.findViewById(R.id.tvPredReservations);
            tvModel = itemView.findViewById(R.id.tvPredModel);
            tvCreatedAt = itemView.findViewById(R.id.tvPredCreatedAt);
            tvDataSource = itemView.findViewById(R.id.tvPredDataSource);
        }
    }
}
