package com.unimeal.nabeul.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.models.Feedback;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.List;

/**
 * Adaptateur pour les avis (admin).
 */
public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    private final Context context;
    private List<Feedback> feedbackList;

    public FeedbackAdapter(Context context, List<Feedback> feedbackList) {
        this.context = context;
        this.feedbackList = feedbackList;
    }

    public void updateData(List<Feedback> newData) {
        this.feedbackList = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        Feedback f = feedbackList.get(position);
        holder.tvStudentName.setText(f.getStudentName() != null ? f.getStudentName() : "Anonyme");
        holder.tvDate.setText(DateUtils.formatDate(f.getDate()) + " — " +
                DateUtils.getMealServiceDisplay(f.getMealService()));
        holder.tvCategory.setText(f.getCategory() != null ? f.getCategory() : "");
        holder.tvComment.setText(f.getComment() != null && !f.getComment().isEmpty()
                ? f.getComment() : "Aucun commentaire");
        holder.ratingBar.setRating(f.getRating());
    }

    @Override
    public int getItemCount() {
        return feedbackList != null ? feedbackList.size() : 0;
    }

    static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvDate, tvCategory, tvComment;
        RatingBar ratingBar;

        FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvFeedbackStudent);
            tvDate = itemView.findViewById(R.id.tvFeedbackDate);
            tvCategory = itemView.findViewById(R.id.tvFeedbackCategory);
            tvComment = itemView.findViewById(R.id.tvFeedbackComment);
            ratingBar = itemView.findViewById(R.id.ratingBarItem);
        }
    }
}
