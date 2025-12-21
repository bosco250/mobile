package com.example.myapp.ui;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.models.Illness;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying Illness items with premium design.
 * 
 * Features:
 * - ViewHolder pattern for efficient view recycling
 * - Item click handling for showing illness details
 * - Dynamic list updates when illnesses are added/edited/deleted
 * - Displays illness image with border, name, severity badge, category badge
 * - Chronic indicator star
 * - Symptom count with icon
 * - Diagnosis date display
 * 
 * Uses callback interface to communicate with Activity3 for edit/delete actions.
 */
public class IllnessAdapter extends RecyclerView.Adapter<IllnessAdapter.IllnessViewHolder> {

    private List<Illness> illnessList;
    private OnIllnessClickListener listener;

    /**
     * Interface for handling illness item clicks and actions
     */
    public interface OnIllnessClickListener {
        void onIllnessClick(Illness illness, int position);
        void onEditClick(Illness illness, int position);
        void onDeleteClick(Illness illness, int position);
    }

    /**
     * Constructor for IllnessAdapter
     * @param illnessList Initial list of illnesses
     * @param listener Click listener for illness actions
     */
    public IllnessAdapter(List<Illness> illnessList, OnIllnessClickListener listener) {
        this.illnessList = illnessList != null ? illnessList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public IllnessViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_illness, parent, false);
        return new IllnessViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IllnessViewHolder holder, int position) {
        Illness illness = illnessList.get(position);
        holder.bind(illness, position);
    }

    @Override
    public int getItemCount() {
        return illnessList != null ? illnessList.size() : 0;
    }

    /**
     * Update the entire illness list
     * @param newList New list of illnesses
     */
    public void updateList(List<Illness> newList) {
        this.illnessList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * Add a new illness to the list
     * @param illness Illness to add
     */
    public void addIllness(Illness illness) {
        illnessList.add(illness);
        notifyItemInserted(illnessList.size() - 1);
    }

    /**
     * Update an illness at a specific position
     * @param position Position to update
     * @param illness Updated illness data
     */
    public void updateIllness(int position, Illness illness) {
        if (position >= 0 && position < illnessList.size()) {
            illnessList.set(position, illness);
            notifyItemChanged(position);
        }
    }

    /**
     * Remove an illness at a specific position
     * @param position Position to remove
     */
    public void removeIllness(int position) {
        if (position >= 0 && position < illnessList.size()) {
            illnessList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, illnessList.size());
        }
    }

    /**
     * Get illness at a specific position
     * @param position Position to get
     * @return Illness at the position
     */
    public Illness getIllness(int position) {
        if (position >= 0 && position < illnessList.size()) {
            return illnessList.get(position);
        }
        return null;
    }

    /**
     * ViewHolder class for Illness items with premium design
     */
    class IllnessViewHolder extends RecyclerView.ViewHolder {

        private CardView cardIllness;
        private ImageView ivIllnessImage;
        private ImageView ivChronicStar;
        private TextView tvIllnessName;
        private TextView tvIllnessSeverity;
        private TextView tvIllnessCategory;
        private TextView tvSymptomCount;
        private TextView tvDiagnosisDate;

        public IllnessViewHolder(@NonNull View itemView) {
            super(itemView);
            
            // Initialize views
            cardIllness = itemView.findViewById(R.id.cardIllness);
            ivIllnessImage = itemView.findViewById(R.id.ivIllnessImage);
            ivChronicStar = itemView.findViewById(R.id.ivChronicStar);
            tvIllnessName = itemView.findViewById(R.id.tvIllnessName);
            tvIllnessSeverity = itemView.findViewById(R.id.tvIllnessSeverity);
            tvIllnessCategory = itemView.findViewById(R.id.tvIllnessCategory);
            tvSymptomCount = itemView.findViewById(R.id.tvSymptomCount);
            tvDiagnosisDate = itemView.findViewById(R.id.tvDiagnosisDate);
        }

        /**
         * Bind illness data to the views with enhanced design
         * @param illness Illness data to display
         * @param position Position in the list
         */
        public void bind(Illness illness, int position) {
            // Set illness name
            tvIllnessName.setText(illness.getName());

            // Set severity with compact format
            String severityText = illness.getSeverity() + "/10";
            tvIllnessSeverity.setText(severityText);

            // Set category badge
            if (illness.getCategory() != null && !illness.getCategory().isEmpty()) {
                tvIllnessCategory.setText(illness.getCategory());
                tvIllnessCategory.setVisibility(View.VISIBLE);
            } else {
                tvIllnessCategory.setVisibility(View.GONE);
            }

            // Set symptom count
            int symptomCount = illness.getSymptoms() != null ? 
                    illness.getSymptoms().size() : 0;
            String symptomText = symptomCount + " " + 
                    itemView.getContext().getString(R.string.symptoms_count);
            tvSymptomCount.setText(symptomText);

            // Set diagnosis date
            if (illness.getDiagnosisDate() != null && !illness.getDiagnosisDate().isEmpty()) {
                tvDiagnosisDate.setText(illness.getDiagnosisDate());
                tvDiagnosisDate.setVisibility(View.VISIBLE);
            } else {
                tvDiagnosisDate.setVisibility(View.INVISIBLE);
            }

            // Set chronic star visibility
            if (illness.isChronic()) {
                ivChronicStar.setVisibility(View.VISIBLE);
            } else {
                ivChronicStar.setVisibility(View.GONE);
            }

            // Set illness image
            if (illness.getImageUri() != null && !illness.getImageUri().isEmpty()) {
                try {
                    Uri imageUri = Uri.parse(illness.getImageUri());
                    ivIllnessImage.setImageURI(imageUri);
                    ivIllnessImage.setPadding(0, 0, 0, 0);
                    ivIllnessImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } catch (Exception e) {
                    // If image loading fails, use default icon
                    setDefaultImage();
                }
            } else {
                // Use default person icon
                setDefaultImage();
            }

            // Set click listener for the card with ripple effect
            cardIllness.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onIllnessClick(illness, position);
                }
            });

            // Add subtle scale animation on click
            cardIllness.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(100).start();
                        break;
                    case android.view.MotionEvent.ACTION_UP:
                    case android.view.MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            });
        }

        /**
         * Set default image with proper styling
         */
        private void setDefaultImage() {
            ivIllnessImage.setImageResource(R.drawable.ic_person);
            int padding = (int) itemView.getContext().getResources()
                    .getDimension(R.dimen.padding_small);
            ivIllnessImage.setPadding(padding, padding, padding, padding);
            ivIllnessImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        }
    }
}
