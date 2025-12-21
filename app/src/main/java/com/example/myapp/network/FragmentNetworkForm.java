package com.example.myapp.network;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapp.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * FragmentNetworkForm - Form fragment for creating illness via Volley POST request
 * 
 * Features:
 * - Input fields for illness data (name, severity, category, chronic status)
 * - Volley POST request to create illness on web server
 * - JSON object/array handling for request body
 * - Callback to notify parent activity of success/failure
 */
public class FragmentNetworkForm extends Fragment {

    private static final String TAG = "FragmentNetworkForm";
    private static final String ARG_BASE_URL = "base_url";

    // UI Elements
    private TextView tvFormTitle;
    private EditText etName;
    private EditText etSeverity;
    private EditText etDiagnosisDate;
    private Spinner spinnerCategory;
    private CheckBox cbChronic;
    private EditText etSymptomName;
    private EditText etSymptomIntensity;
    private Button btnSave;
    private Button btnCancel;

    // Data
    private String baseUrl;
    private OnNetworkFormListener listener;

    /**
     * Interface for communicating with parent activity
     */
    public interface OnNetworkFormListener {
        void onIllnessCreated(JSONObject response);
        void onFormCancelled();
        void onError(String error);
    }

    public static FragmentNetworkForm newInstance(String baseUrl) {
        FragmentNetworkForm fragment = new FragmentNetworkForm();
        Bundle args = new Bundle();
        args.putString(ARG_BASE_URL, baseUrl);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnNetworkFormListener) {
            listener = (OnNetworkFormListener) context;
        } else {
            throw new RuntimeException(context + " must implement OnNetworkFormListener");
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            baseUrl = getArguments().getString(ARG_BASE_URL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_network_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initViews(view);
        setupSpinner();
        setupButtons();
    }

    private void initViews(View view) {
        tvFormTitle = view.findViewById(R.id.tvNetworkFormTitle);
        etName = view.findViewById(R.id.etNetworkName);
        etSeverity = view.findViewById(R.id.etNetworkSeverity);
        etDiagnosisDate = view.findViewById(R.id.etNetworkDiagnosisDate);
        spinnerCategory = view.findViewById(R.id.spinnerNetworkCategory);
        cbChronic = view.findViewById(R.id.cbNetworkChronic);
        etSymptomName = view.findViewById(R.id.etNetworkSymptomName);
        etSymptomIntensity = view.findViewById(R.id.etNetworkSymptomIntensity);
        btnSave = view.findViewById(R.id.btnNetworkSave);
        btnCancel = view.findViewById(R.id.btnNetworkCancel);
    }

    private void setupSpinner() {
        String[] categories = {
                "Select Category",
                "Infectious Disease",
                "Chronic Condition",
                "Autoimmune",
                "Genetic Disorder",
                "Mental Health",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> submitForm());
        btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFormCancelled();
            }
        });
    }

    /**
     * Submit form data via Volley POST request (JsonObjectRequest)
     */
    private void submitForm() {
        String name = etName.getText().toString().trim();
        
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter illness name", Toast.LENGTH_SHORT).show();
            etName.requestFocus();
            return;
        }

        // Build JSON request body
        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("name", name);
            
            // Severity
            String severityStr = etSeverity.getText().toString().trim();
            int severity = severityStr.isEmpty() ? 5 : Integer.parseInt(severityStr);
            requestBody.put("severity", Math.min(10, Math.max(1, severity)));
            
            // Diagnosis date
            String diagnosisDate = etDiagnosisDate.getText().toString().trim();
            if (!diagnosisDate.isEmpty()) {
                requestBody.put("diagnosis_date", diagnosisDate);
            }
            
            // Category
            if (spinnerCategory.getSelectedItemPosition() > 0) {
                requestBody.put("category", spinnerCategory.getSelectedItem().toString());
            }
            
            // Chronic
            requestBody.put("is_chronic", cbChronic.isChecked());
            
            // Symptoms (as JSONArray)
            String symptomName = etSymptomName.getText().toString().trim();
            if (!symptomName.isEmpty()) {
                JSONArray symptoms = new JSONArray();
                JSONObject symptom = new JSONObject();
                symptom.put("symptom_name", symptomName);
                symptom.put("intensity", etSymptomIntensity.getText().toString().trim());
                symptoms.put(symptom);
                requestBody.put("symptoms", symptoms);
            }
            
        } catch (JSONException e) {
            Log.e(TAG, "Error building JSON: " + e.getMessage());
            if (listener != null) {
                listener.onError("Error building request");
            }
            return;
        }

        // Make POST request
        String url = baseUrl + "/api/illnesses";
        Log.d(TAG, "POST to: " + url);
        Log.d(TAG, "Body: " + requestBody);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                requestBody,
                response -> {
                    Log.d(TAG, "Success: " + response);
                    if (listener != null) {
                        listener.onIllnessCreated(response);
                    }
                },
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Network error";
                    Log.e(TAG, "Error: " + errorMsg);
                    if (listener != null) {
                        listener.onError(errorMsg);
                    }
                }
        );

        VolleyHelper.getInstance(requireContext()).addToRequestQueue(request);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}
