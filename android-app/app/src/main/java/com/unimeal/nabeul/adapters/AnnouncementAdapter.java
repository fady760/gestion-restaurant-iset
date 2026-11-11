package com.unimeal.nabeul.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.models.Announcement;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.List;

/**
 * Adaptateur pour les annonces du tableau de bord étudiant.
 */
public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.AnnouncementViewHolder> {

    private final Context context;
    private List<Announcement> announcements;

    public AnnouncementAdapter(Context context, List<Announcement> announcements) {
        this.context = context;
        this.announcements = announcements;
    }

    public void updateData(List<Announcement> newData) {
        this.announcements = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AnnouncementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_announcement, parent, false);
        return new AnnouncementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnnouncementViewHolder holder, int position) {
        Announcement announcement = announcements.get(position);
        holder.tvTitle.setText(announcement.getTitle());
        holder.tvBody.setText(announcement.getBodyPreview());
        if (announcement.getCreatedAt() != null) {
            holder.tvDate.setText(DateUtils.formatTimestamp(announcement.getCreatedAt()));
        }
    }

    @Override
    public int getItemCount() {
        return announcements != null ? announcements.size() : 0;
    }

    static class AnnouncementViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvBody, tvDate;

        AnnouncementViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAnnouncementTitle);
            tvBody = itemView.findViewById(R.id.tvAnnouncementBody);
            tvDate = itemView.findViewById(R.id.tvAnnouncementDate);
        }
    }
}
