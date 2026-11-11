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
import com.unimeal.nabeul.models.Menu;
import com.unimeal.nabeul.utils.Constants;
import com.unimeal.nabeul.utils.DateUtils;

import java.util.List;

/**
 * Adaptateur RecyclerView pour afficher les cartes de menu.
 */
public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    public interface OnMenuClickListener {
        void onMenuClick(Menu menu);
        void onReserveClick(Menu menu);
        void onDeleteMenu(Menu menu);
    }

    private final Context context;
    private List<Menu> menuList;
    private final OnMenuClickListener listener;
    private final boolean isAdminMode;

    public MenuAdapter(Context context, List<Menu> menuList,
                       OnMenuClickListener listener, boolean isAdminMode) {
        this.context = context;
        this.menuList = menuList;
        this.listener = listener;
        this.isAdminMode = isAdminMode;
    }

    public void updateData(List<Menu> newData) {
        this.menuList = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_menu_card, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        Menu menu = menuList.get(position);

        // Service
        String serviceDisplay = DateUtils.getMealServiceDisplay(menu.getMealService());
        holder.tvService.setText(serviceDisplay);
        holder.tvDate.setText(DateUtils.formatDate(menu.getDate()));

        // Plats
        holder.tvStarter.setText(menu.getStarter() != null ? menu.getStarter() : "-");
        holder.tvMain.setText(menu.getMainCourse() != null ? menu.getMainCourse() : "-");
        holder.tvSide.setText(menu.getSideDish() != null ? menu.getSideDish() : "-");
        holder.tvDessert.setText(menu.getDessert() != null ? menu.getDessert() : "-");

        // Capacité
        int available = menu.getCapacity() - menu.getReservedCount();
        holder.tvCapacity.setText(available + "/" + menu.getCapacity() + " places disponibles");

        // Statut
        boolean isFull = menu.isFull();
        boolean isPublished = menu.isPublished();
        if (!isPublished) {
            holder.tvStatus.setText("Brouillon");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_missed);
        } else if (isFull) {
            holder.tvStatus.setText("Complet");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
        } else {
            holder.tvStatus.setText("Disponible");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
        }

        // Bouton action
        if (isAdminMode) {
            holder.btnAction.setText("Modifier");
            holder.btnAction.setOnClickListener(v -> {
                if (listener != null) listener.onMenuClick(menu);
            });
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteMenu(menu);
            });
        } else {
            holder.btnAction.setText("Réserver");
            holder.btnAction.setEnabled(isPublished && !isFull);
            holder.btnAction.setAlpha(isPublished && !isFull ? 1f : 0.5f);
            holder.btnAction.setOnClickListener(v -> {
                if (listener != null) listener.onReserveClick(menu);
            });
            holder.btnDelete.setVisibility(View.GONE);
        }

        // Clic sur la carte
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onMenuClick(menu);
        });
    }

    @Override
    public int getItemCount() {
        return menuList != null ? menuList.size() : 0;
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        TextView tvService, tvDate, tvStatus, tvStarter, tvMain, tvSide, tvDessert, tvCapacity;
        Button btnAction, btnDelete;

        MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            tvService = itemView.findViewById(R.id.tvMenuCardService);
            tvDate = itemView.findViewById(R.id.tvMenuCardDate);
            tvStatus = itemView.findViewById(R.id.chipMenuCardStatus);
            tvStarter = itemView.findViewById(R.id.tvMenuCardStarter);
            tvMain = itemView.findViewById(R.id.tvMenuCardMain);
            tvSide = itemView.findViewById(R.id.tvMenuCardSide);
            tvDessert = itemView.findViewById(R.id.tvMenuCardDessert);
            tvCapacity = itemView.findViewById(R.id.tvMenuCardCapacity);
            btnAction = itemView.findViewById(R.id.btnMenuCardReserve);
            btnDelete = itemView.findViewById(R.id.btnMenuCardDelete);
        }
    }
}
