package com.example.myapp.network;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapp.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * NetworkActivity - Activity that demonstrates Volley integration with web API
 * 
 * Features:
 * - RecyclerView displaying illnesses from web server
 * - FloatingActionButton to add new illness via Fragment
 * - Volley GET request to fetch illness list (JsonArrayRequest)
 * - Volley POST request to create new illness (JsonObjectRequest)
 * - Real-time sync with web application
 * 
 * IMPORTANT: For tethering, replace BASE_URL with your PC's IP address
 * Example: http://192.168.x.x:3000
 */
public class NetworkActivity extends AppCompatActivity 
        implements FragmentNetworkForm.OnNetworkFormListener {

    private static final String TAG = "NetworkActivity";
    
    // IMPORTANT: Change this to your PC's IP address when using tethering
    // Find your IP using 'ipconfig' command on Windows
    // For emulator use: http://10.0.2.2:3000
    private static final String BASE_URL = "http://10.0.2.2:3000";
    
    // UI Elements
    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private LinearLayout emptyStateContainer;
    private FrameLayout fragmentContainer;
    private FloatingActionButton fabAdd;
    private TextView tvTotalCount;
    private TextView tvChronicCount;
    
    // Data
    private NetworkIllnessAdapter adapter;
    private List<JSONObject> illnessList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network);
        
        initViews();
        setupToolbar();
        setupRecyclerView();
        setupButtons();
        
        // Load data from web server
        fetchIllnesses();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerView = findViewById(R.id.recyclerNetwork);
        emptyStateContainer = findViewById(R.id.emptyStateContainer);
        fragmentContainer = findViewById(R.id.fragment_container);
        fabAdd = findViewById(R.id.fabAddNetwork);
        tvTotalCount = findViewById(R.id.tvTotalNetwork);
        tvChronicCount = findViewById(R.id.tvChronicNetwork);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Network Illnesses");
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NetworkIllnessAdapter(illnessList, this::onIllnessClick);
        recyclerView.setAdapter(adapter);
    }

    private void setupButtons() {
        fabAdd.setOnClickListener(v -> showAddForm());
    }

    /**
     * Fetch all illnesses from web server using Volley GET request (JsonArrayRequest)
     */
    private void fetchIllnesses() {
        String url = BASE_URL + "/api/illnesses";
        
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    Log.d(TAG, "Received " + response.length() + " illnesses");
                    parseIllnessResponse(response);
                },
                error -> {
                    Log.e(TAG, "Error fetching illnesses: " + error.getMessage());
                    String message = "Network Error: Make sure server is running at " + BASE_URL;
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    showEmptyState();
                }
        );
        
        VolleyHelper.getInstance(this).addToRequestQueue(request);
    }

    private void parseIllnessResponse(JSONArray response) {
        illnessList.clear();
        
        try {
            for (int i = 0; i < response.length(); i++) {
                illnessList.add(response.getJSONObject(i));
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing JSON: " + e.getMessage());
        }
        
        adapter.updateList(illnessList);
        updateUI();
    }

    private void updateUI() {
        if (illnessList.isEmpty()) {
            showEmptyState();
        } else {
            emptyStateContainer.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        updateStats();
    }

    private void showEmptyState() {
        emptyStateContainer.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
    }

    private void updateStats() {
        int total = illnessList.size();
        int chronic = 0;
        
        for (JSONObject illness : illnessList) {
            try {
                if (illness.optInt("is_chronic", 0) == 1) {
                    chronic++;
                }
            } catch (Exception e) {
                // Ignore
            }
        }
        
        tvTotalCount.setText(String.valueOf(total));
        tvChronicCount.setText(String.valueOf(chronic));
    }

    private void onIllnessClick(JSONObject illness) {
        try {
            String name = illness.getString("name");
            int severity = illness.optInt("severity", 0);
            String category = illness.optString("category", "N/A");
            
            String details = "Name: " + name + "\n" +
                           "Severity: " + severity + "/10\n" +
                           "Category: " + category;
            
            Toast.makeText(this, details, Toast.LENGTH_LONG).show();
        } catch (JSONException e) {
            Log.e(TAG, "Error showing illness details: " + e.getMessage());
        }
    }

    private void showAddForm() {
        fragmentContainer.setVisibility(View.VISIBLE);
        fabAdd.hide();
        
        FragmentNetworkForm fragment = FragmentNetworkForm.newInstance(BASE_URL);
        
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

    private void hideForm() {
        fragmentContainer.setVisibility(View.GONE);
        fabAdd.show();
        
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        }
    }

    // ==================== FragmentNetworkForm.OnNetworkFormListener ====================

    @Override
    public void onIllnessCreated(JSONObject response) {
        Toast.makeText(this, "Illness created successfully!", Toast.LENGTH_SHORT).show();
        hideForm();
        // Refresh the list from server
        fetchIllnesses();
    }

    @Override
    public void onFormCancelled() {
        hideForm();
    }

    @Override
    public void onError(String error) {
        Toast.makeText(this, "Error: " + error, Toast.LENGTH_SHORT).show();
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
            hideForm();
        } else {
            super.onBackPressed();
        }
    }
}
