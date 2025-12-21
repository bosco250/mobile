package com.example.myapp.network;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;

import org.json.JSONObject;

import java.util.List;

/**
 * NetworkIllnessAdapter - RecyclerView adapter for displaying illnesses from web API
 */
public class NetworkIllnessAdapter extends RecyclerView.Adapter<NetworkIllnessAdapter.ViewHolder> {

    private List<JSONObject> illnessList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(JSONObject illness);
    }

    public NetworkIllnessAdapter(List<JSONObject> illnessList, OnItemClickListener listener) {
        this.illnessList = illnessList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_network_illness, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JSONObject illness = illnessList.get(position);
        holder.bind(illness);
    }

    @Override
    public int getItemCount() {
        return illnessList != null ? illnessList.size() : 0;
    }

    public void updateList(List<JSONObject> newList) {
        this.illnessList = newList;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvName;
        private TextView tvSeverity;
        private TextView tvCategory;
        private TextView tvSymptomCount;
        private TextView tvChronic;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardNetworkIllness);
            tvName = itemView.findViewById(R.id.tvNetworkIllnessName);
            tvSeverity = itemView.findViewById(R.id.tvNetworkSeverity);
            tvCategory = itemView.findViewById(R.id.tvNetworkCategory);
            tvSymptomCount = itemView.findViewById(R.id.tvNetworkSymptomCount);
            tvChronic = itemView.findViewById(R.id.tvNetworkChronic);
        }

        void bind(JSONObject illness) {
            try {
                String name = illness.optString("name", "Unknown");
                int severity = illness.optInt("severity", 0);
                String category = illness.optString("category", "");
                int symptomCount = illness.optInt("symptom_count", 0);
                boolean isChronic = illness.optInt("is_chronic", 0) == 1;

                tvName.setText(name);
                tvSeverity.setText("Severity: " + severity + "/10");
                tvCategory.setText(category.isEmpty() ? "No Category" : category);
                tvSymptomCount.setText(symptomCount + " symptoms");
                tvChronic.setVisibility(isChronic ? View.VISIBLE : View.GONE);

                cardView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onItemClick(illness);
                    }
                });
            } catch (Exception e) {
                tvName.setText("Error loading");
            }
        }
    }
}
