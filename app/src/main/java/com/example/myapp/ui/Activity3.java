package com.example.myapp.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.models.Symptom;
import com.example.myapp.models.Illness;
import com.example.myapp.network.ApiHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity3 - Illness Management Screen (Web API Version)
 * 
 * ================================================================================
 * UPDATED: Now uses Web API via ApiHelper for SHARED DATABASE
 * ================================================================================
 * 
 * This activity connects to the web server's API to share data between
 * the mobile app and web application. All CRUD operations go through
 * the web API at localhost:3000.
 * 
 * For tethering: Update ApiHelper.BASE_URL to your PC's IP address
 * 
 * Features:
 * - RecyclerView displaying illness list from WEB SERVER
 * - Full CRUD operations via Volley HTTP requests
 * - Real-time sync with web application
 * - Same data visible on both web and mobile
 */
public class Activity3 extends AppCompatActivity 
        implements FragmentForm.OnFormSubmitListener, IllnessAdapter.OnIllnessClickListener {

    // UI Elements
    private Toolbar toolbar;
    private RecyclerView recyclerIllnesses;
    private LinearLayout emptyStateContainer;
    private FrameLayout fragmentContainer;
    private FloatingActionButton fabAddIllness;
    private Button btnAddFirstIllness;
    
    // Stats UI
    private TextView tvTotalIllnesses;
    private TextView tvChronicIllnesses;

    // Data
    private IllnessAdapter illnessAdapter;
    private List<Illness> illnessList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity3);

        // Initialize views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup RecyclerView with animation
        setupRecyclerView();

        // Setup FAB and empty state button
        setupButtons();

        // Load illnesses from WEB SERVER
        loadIllnessesFromServer();
    }

    /**
     * Initialize all view references
     */
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerIllnesses = findViewById(R.id.recyclerIllnesses);
        emptyStateContainer = findViewById(R.id.emptyStateContainer);
        fragmentContainer = findViewById(R.id.fragment_container);
        fabAddIllness = findViewById(R.id.fabAddIllness);
        btnAddFirstIllness = findViewById(R.id.btnAddFirstIllness);
        
        // Stats views
        tvTotalIllnesses = findViewById(R.id.tvTotalIllnesses);
        tvChronicIllnesses = findViewById(R.id.tvChronicIllnesses);
    }

    /**
     * Setup toolbar with title and back navigation
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.activity3_title);
        }
    }

    /**
     * Setup RecyclerView with adapter, layout manager, and animation
     */
    private void setupRecyclerView() {
        recyclerIllnesses.setLayoutManager(new LinearLayoutManager(this));
        illnessAdapter = new IllnessAdapter(null, this);
        recyclerIllnesses.setAdapter(illnessAdapter);
        
        // Apply layout animation
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(
                this, R.anim.layout_animation_fall_down);
        recyclerIllnesses.setLayoutAnimation(animation);
    }

    /**
     * Setup FAB and empty state button click listeners
     */
    private void setupButtons() {
        fabAddIllness.setOnClickListener(v -> showAddIllnessForm());
        btnAddFirstIllness.setOnClickListener(v -> showAddIllnessForm());
        
        // Animate FAB on entry
        fabAddIllness.hide();
        fabAddIllness.postDelayed(() -> fabAddIllness.show(), 500);
    }

    /**
     * Load illnesses from WEB SERVER using ApiHelper (Volley)
     */
    private void loadIllnessesFromServer() {
        ApiHelper.getAllIllnesses(this, new ApiHelper.OnIllnessesLoadedListener() {
            @Override
            public void onSuccess(List<Illness> illnesses) {
                illnessList = illnesses;
                
                // If server is empty, create sample data
                if (illnessList.isEmpty()) {
                    createSampleData();
                } else {
                    illnessAdapter.updateList(illnessList);
                    updateUI();
                    recyclerIllnesses.scheduleLayoutAnimation();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(Activity3.this, 
                        "Server Error: " + error + "\nMake sure web server is running!", 
                        Toast.LENGTH_LONG).show();
                
                // Show empty state on error
                illnessList = new ArrayList<>();
                updateUI();
            }
        });
    }

    /**
     * Reload illnesses from server
     */
    private void loadIllnesses() {
        loadIllnessesFromServer();
    }

    /**
     * Update all UI elements (empty state, stats)
     */
    private void updateUI() {
        updateEmptyState();
        updateStats();
    }

    /**
     * Update empty state visibility based on illness count
     */
    private void updateEmptyState() {
        if (illnessList == null || illnessList.isEmpty()) {
            emptyStateContainer.setVisibility(View.VISIBLE);
            recyclerIllnesses.setVisibility(View.GONE);
        } else {
            emptyStateContainer.setVisibility(View.GONE);
            recyclerIllnesses.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Update stats header with current data
     */
    private void updateStats() {
        int totalIllnesses = illnessList != null ? illnessList.size() : 0;
        int chronicCount = 0;
        
        if (illnessList != null) {
            for (Illness illness : illnessList) {
                if (illness.isChronic()) {
                    chronicCount++;
                }
            }
        }
        
        tvTotalIllnesses.setText(String.valueOf(totalIllnesses));
        tvChronicIllnesses.setText(String.valueOf(chronicCount));
    }

    /**
     * Create sample data on WEB SERVER if empty
     */
    private void createSampleData() {
        Toast.makeText(this, "Creating sample data on server...", Toast.LENGTH_SHORT).show();
        
        // Sample Illness 1
        Illness illness1 = new Illness();
        illness1.setName("Common Cold");
        illness1.setSeverity(3);
        illness1.setDiagnosisDate("2024-01-15");
        illness1.setCategory(getString(R.string.category_infectious));
        illness1.setIsChronic(false);
        
        List<Symptom> symptoms1 = new ArrayList<>();
        symptoms1.add(new Symptom(0, 0, getString(R.string.sample_symptom_cough), "Moderate", 5));
        symptoms1.add(new Symptom(0, 0, getString(R.string.sample_symptom_fever), "Mild", 3));
        illness1.setSymptoms(symptoms1);
        
        // Sample Illness 2
        Illness illness2 = new Illness();
        illness2.setName("Migraine");
        illness2.setSeverity(7);
        illness2.setDiagnosisDate("2023-06-22");
        illness2.setCategory(getString(R.string.category_chronic));
        illness2.setIsChronic(true);
        
        List<Symptom> symptoms2 = new ArrayList<>();
        symptoms2.add(new Symptom(0, 0, getString(R.string.sample_symptom_headache), "Severe", 2));
        illness2.setSymptoms(symptoms2);

        // Sample Illness 3
        Illness illness3 = new Illness();
        illness3.setName("Type 2 Diabetes");
        illness3.setSeverity(6);
        illness3.setDiagnosisDate("2022-03-10");
        illness3.setCategory(getString(R.string.category_chronic));
        illness3.setIsChronic(true);
        
        List<Symptom> symptoms3 = new ArrayList<>();
        symptoms3.add(new Symptom(0, 0, "Increased Thirst", "Moderate", 30));
        illness3.setSymptoms(symptoms3);

        // Sample Illness 4
        Illness illness4 = new Illness();
        illness4.setName("Seasonal Allergies");
        illness4.setSeverity(4);
        illness4.setDiagnosisDate("2024-04-01");
        illness4.setCategory(getString(R.string.category_autoimmune));
        illness4.setIsChronic(true);
        
        // Sample Illness 5
        Illness illness5 = new Illness();
        illness5.setName("Influenza");
        illness5.setSeverity(5);
        illness5.setDiagnosisDate("2024-02-20");
        illness5.setCategory(getString(R.string.category_infectious));
        illness5.setIsChronic(false);
        
        List<Symptom> symptoms5 = new ArrayList<>();
        symptoms5.add(new Symptom(0, 0, getString(R.string.sample_symptom_fever), "Severe", 5));
        illness5.setSymptoms(symptoms5);

        // Send all to server
        createIllnessOnServer(illness1);
        createIllnessOnServer(illness2);
        createIllnessOnServer(illness3);
        createIllnessOnServer(illness4);
        createIllnessOnServer(illness5);
        
        // Reload after a short delay to get all data
        recyclerIllnesses.postDelayed(this::loadIllnessesFromServer, 2000);
    }
    
    /**
     * Create a single illness on the web server
     */
    private void createIllnessOnServer(Illness illness) {
        ApiHelper.createIllness(this, illness, new ApiHelper.OnOperationCompleteListener() {
            @Override
            public void onSuccess(long id) {
                // Illness created successfully
            }

            @Override
            public void onError(String error) {
                // Log error but don't show toast for sample data
            }
        });
    }

    /**
     * Show the add illness form fragment with animation
     */
    private void showAddIllnessForm() {
        FragmentForm fragment = FragmentForm.newInstance();
        showFormFragment(fragment);
    }

    /**
     * Show the edit illness form fragment with animation
     */
    private void showEditIllnessForm(Illness illness, int position) {
        // Load full illness details from server
        ApiHelper.getIllnessById(this, illness.getId(), new ApiHelper.OnIllnessLoadedListener() {
            @Override
            public void onSuccess(Illness fullIllness) {
                FragmentForm fragment = FragmentForm.newInstance(fullIllness, position);
                showFormFragment(fragment);
            }

            @Override
            public void onError(String error) {
                // Fallback to local data
                FragmentForm fragment = FragmentForm.newInstance(illness, position);
                showFormFragment(fragment);
            }
        });
    }

    /**
     * Display the form fragment with slide animation
     */
    private void showFormFragment(FragmentForm fragment) {
        fragmentContainer.setVisibility(View.VISIBLE);
        fabAddIllness.hide();
        
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_right,
                        R.anim.slide_in_right,
                        R.anim.slide_out_right)
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    /**
     * Hide the form fragment with animation
     */
    private void hideFormFragment() {
        fragmentContainer.setVisibility(View.GONE);
        fabAddIllness.show();
        
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        }
    }

    // ==================== IllnessAdapter.OnIllnessClickListener ====================

    @Override
    public void onIllnessClick(Illness illness, int position) {
        showIllnessDetailsDialog(illness, position);
    }

    @Override
    public void onEditClick(Illness illness, int position) {
        showEditIllnessForm(illness, position);
    }

    @Override
    public void onDeleteClick(Illness illness, int position) {
        showDeleteConfirmationDialog(illness, position);
    }

    /**
     * Show illness details in an AlertDialog with Edit/Delete options
     */
    private void showIllnessDetailsDialog(Illness illness, int position) {
        StringBuilder details = new StringBuilder();
        details.append("📝 ").append(getString(R.string.label_name)).append(": ")
                .append(illness.getName()).append("\n\n");
        details.append("⚠️ ").append(getString(R.string.label_severity)).append(": ")
                .append(illness.getSeverity()).append("/10").append("\n\n");
        
        if (illness.getDiagnosisDate() != null && !illness.getDiagnosisDate().isEmpty()) {
            details.append("📅 ").append(getString(R.string.label_diagnosis_date)).append(": ")
                    .append(illness.getDiagnosisDate()).append("\n\n");
        }
        
        if (illness.getCategory() != null && !illness.getCategory().isEmpty()) {
            details.append("🏷️ ").append(getString(R.string.label_category)).append(": ")
                    .append(illness.getCategory()).append("\n\n");
        }
        
        details.append("⭐ ").append(getString(R.string.label_chronic)).append(": ")
                .append(illness.isChronic() ? 
                        getString(R.string.chronic_yes) : 
                        getString(R.string.chronic_no))
                .append("\n\n");

        if (illness.getSymptoms() != null && !illness.getSymptoms().isEmpty()) {
            details.append("🩺 ").append(getString(R.string.label_symptoms)).append(":\n");
            for (Symptom symptom : illness.getSymptoms()) {
                details.append("   • ").append(symptom.getSymptomName());
                if (symptom.getIntensity() != null && !symptom.getIntensity().isEmpty()) {
                    details.append(" (").append(symptom.getIntensity()).append(")");
                }
                details.append("\n");
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("📋 " + getString(R.string.illness_details))
                .setMessage(details.toString())
                .setPositiveButton(R.string.btn_edit, (dialog, which) -> {
                    showEditIllnessForm(illness, position);
                })
                .setNegativeButton(R.string.btn_delete, (dialog, which) -> {
                    showDeleteConfirmationDialog(illness, position);
                })
                .setNeutralButton(R.string.btn_cancel, null)
                .show();
    }

    /**
     * Show delete confirmation dialog
     */
    private void showDeleteConfirmationDialog(Illness illness, int position) {
        new AlertDialog.Builder(this)
                .setTitle("⚠️ " + getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message))
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                    deleteIllness(illness, position);
                })
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }

    /**
     * Delete an illness from WEB SERVER and refresh list
     */
    private void deleteIllness(Illness illness, int position) {
        ApiHelper.deleteIllness(this, illness.getId(), new ApiHelper.OnOperationCompleteListener() {
            @Override
            public void onSuccess(long id) {
                Toast.makeText(Activity3.this, R.string.toast_illness_deleted, Toast.LENGTH_SHORT).show();
                // Reload from server to ensure proper sync (fixes position mismatch issues)
                loadIllnessesFromServer();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(Activity3.this, "Delete failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==================== FragmentForm.OnFormSubmitListener ====================

    @Override
    public void onIllnessSaved(Illness illness, int position) {
        if (position == -1) {
            // New illness - create on WEB SERVER
            ApiHelper.createIllness(this, illness, new ApiHelper.OnOperationCompleteListener() {
                @Override
                public void onSuccess(long id) {
                    illness.setId(id);
                    Toast.makeText(Activity3.this, R.string.toast_illness_saved, Toast.LENGTH_SHORT).show();
                    loadIllnessesFromServer();
                    hideFormFragment();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(Activity3.this, "Save failed: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Existing illness - update on WEB SERVER
            ApiHelper.updateIllness(this, illness, new ApiHelper.OnOperationCompleteListener() {
                @Override
                public void onSuccess(long id) {
                    Toast.makeText(Activity3.this, R.string.toast_illness_updated, Toast.LENGTH_SHORT).show();
                    loadIllnessesFromServer();
                    hideFormFragment();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(Activity3.this, "Update failed: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onFormCancelled() {
        hideFormFragment();
    }

    // ==================== Navigation ====================

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (fragmentContainer.getVisibility() == View.VISIBLE) {
            hideFormFragment();
        } else {
            super.onBackPressed();
        }
    }
}
