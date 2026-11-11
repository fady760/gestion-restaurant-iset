package com.unimeal.nabeul.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.unimeal.nabeul.R;
import com.unimeal.nabeul.models.User;

import java.util.List;

/**
 * Adaptateur pour la liste des étudiants (admin).
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentClickListener {
        void onStudentClick(User student);
        void onToggleActive(User student);
        void onDeleteStudent(User student);
    }

    private final Context context;
    private List<User> studentList;
    private final OnStudentClickListener listener;

    public StudentAdapter(Context context, List<User> studentList, OnStudentClickListener listener) {
        this.context = context;
        this.studentList = studentList;
        this.listener = listener;
    }

    public void updateData(List<User> newData) {
        this.studentList = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        User student = studentList.get(position);
        holder.tvName.setText(student.getFullName());
        holder.tvEmail.setText(student.getEmail());
        holder.tvStudentId.setText("N° " + student.getStudentId());

        if (student.isActive()) {
            holder.tvStatus.setText("Actif");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
            holder.btnToggle.setText("Désactiver");
        } else {
            holder.tvStatus.setText("Inactif");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
            holder.btnToggle.setText("Activer");
        }

        holder.btnToggle.setOnClickListener(v -> {
            if (listener != null) listener.onToggleActive(student);
        });
        holder.btnDeleteStudent.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteStudent(student);
        });
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onStudentClick(student);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onDeleteStudent(student);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return studentList != null ? studentList.size() : 0;
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvStudentId, tvStatus;
        Button btnToggle, btnDeleteStudent;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvStudentId = itemView.findViewById(R.id.tvStudentId);
            tvStatus = itemView.findViewById(R.id.tvStudentStatus);
            btnToggle = itemView.findViewById(R.id.btnToggleStudent);
            btnDeleteStudent = itemView.findViewById(R.id.btnDeleteStudent);
        }
    }
}
