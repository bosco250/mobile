package com.example.myapp.ui;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.myapp.R;
import com.example.myapp.models.Symptom;
import com.example.myapp.models.Illness;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Fragment containing the Add/Edit Illness form.
 * 
 * Features:
 * - Image picker using registerForActivityResult (modern approach)
 * - DatePickerDialog for diagnosis date selection
 * - Spinner for category selection
 * - CheckBox for chronic status
 * - Dynamic symptom input fields
 * - Form validation before saving
 * 
 * Communicates with Activity3 via OnFormSubmitListener interface.
 */
public class FragmentForm extends Fragment {

    // UI Elements
    private TextView tvFormTitle;
    private ImageView ivIllnessImage;
    private Button btnPickImage;
    private EditText etName;
    private EditText etSeverity;
    private TextView tvDiagnosisDate;
    private Button btnPickDate;
    private Spinner spinnerCategory;
    private CheckBox cbChronic;
    private LinearLayout symptomContainer;
    private Button btnAddSymptom;
    private Button btnSave;
    private Button btnCancel;

    // Symptom input fields (first symptom is in layout, additional ones are dynamic)
    private EditText etSymptomName1;
    private EditText etIntensity1;
    private EditText etDuration1;

    // Data
    private String selectedImageUri = null;
    private String selectedDiagnosisDate = null;
    private Illness editingIllness = null;
    private int editingPosition = -1;
    private List<View> additionalSymptomViews = new ArrayList<>();

    // Listener for form submission
    private OnFormSubmitListener listener;

    // Image picker launcher
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    /**
     * Interface for communicating form submission to Activity3
     */
    public interface OnFormSubmitListener {
        void onIllnessSaved(Illness illness, int position);
        void onFormCancelled();
    }

    /**
     * Create a new instance of FragmentForm for adding a new illness
     */
    public static FragmentForm newInstance() {
        return new FragmentForm();
    }

    /**
     * Create a new instance of FragmentForm for editing an existing illness
     * @param illness Illness to edit
     * @param position Position in the list
     */
    public static FragmentForm newInstance(Illness illness, int position) {
        FragmentForm fragment = new FragmentForm();
        Bundle args = new Bundle();
        args.putLong("illness_id", illness.getId());
        args.putString("illness_name", illness.getName());
        args.putInt("illness_severity", illness.getSeverity());
        args.putString("illness_diagnosis_date", illness.getDiagnosisDate());
        args.putString("illness_image_uri", illness.getImageUri());
        args.putString("illness_category", illness.getCategory());
        args.putBoolean("illness_chronic", illness.isChronic());
        args.putInt("position", position);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnFormSubmitListener) {
            listener = (OnFormSubmitListener) context;
        } else {
            throw new RuntimeException(context.toString() 
                    + " must implement OnFormSubmitListener");
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize image picker launcher
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            // Take persistent permission for the URI
                            try {
                                requireContext().getContentResolver().takePersistableUriPermission(
                                        imageUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (SecurityException e) {
                                // Some providers don't support persistent permissions
                            }
                            
                            selectedImageUri = imageUri.toString();
                            Glide.with(requireContext())
                                .load(imageUri)
                                .placeholder(R.drawable.ic_add_photo)
                                .error(R.drawable.ic_add_photo)
                                .centerCrop()
                                .into(ivIllnessImage);
                            ivIllnessImage.setPadding(0, 0, 0, 0);
                        }
                    }
                });

        // Check if we're editing an existing illness
        if (getArguments() != null) {
            editingIllness = new Illness();
            editingIllness.setId(getArguments().getLong("illness_id", 0));
            editingIllness.setName(getArguments().getString("illness_name", ""));
            editingIllness.setSeverity(getArguments().getInt("illness_severity", 0));
            editingIllness.setDiagnosisDate(getArguments().getString("illness_diagnosis_date", ""));
            editingIllness.setImageUri(getArguments().getString("illness_image_uri", ""));
            editingIllness.setCategory(getArguments().getString("illness_category", ""));
            editingIllness.setIsChronic(getArguments().getBoolean("illness_chronic", false));
            editingPosition = getArguments().getInt("position", -1);
            selectedImageUri = editingIllness.getImageUri();
            selectedDiagnosisDate = editingIllness.getDiagnosisDate();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize views
        initViews(view);
        
        // Setup category spinner
        setupCategorySpinner();
        
        // Setup click listeners
        setupClickListeners();
        
        // If editing, populate form with existing data
        if (editingIllness != null) {
            populateFormWithIllness(editingIllness);
        }
    }

    /**
     * Initialize all view references
     */
    private void initViews(View view) {
        tvFormTitle = view.findViewById(R.id.tvFormTitle);
        ivIllnessImage = view.findViewById(R.id.ivIllnessImage);
        btnPickImage = view.findViewById(R.id.btnPickImage);
        etName = view.findViewById(R.id.etName);
        etSeverity = view.findViewById(R.id.etSeverity);
        tvDiagnosisDate = view.findViewById(R.id.tvDiagnosisDate);
        btnPickDate = view.findViewById(R.id.btnPickDate);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        cbChronic = view.findViewById(R.id.cbChronic);
        symptomContainer = view.findViewById(R.id.symptomContainer);
        btnAddSymptom = view.findViewById(R.id.btnAddSymptom);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);

        // Symptom input fields (first symptom)
        etSymptomName1 = view.findViewById(R.id.etSymptomName1);
        etIntensity1 = view.findViewById(R.id.etIntensity1);
        etDuration1 = view.findViewById(R.id.etDuration1);
    }

    /**
     * Setup category dropdown spinner
     */
    private void setupCategorySpinner() {
        String[] categories = {
                getString(R.string.category_select),
                getString(R.string.category_infectious),
                getString(R.string.category_chronic),
                getString(R.string.category_autoimmune),
                getString(R.string.category_genetic),
                getString(R.string.category_mental),
                getString(R.string.category_other)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    /**
     * Setup all click listeners
     */
    private void setupClickListeners() {
        // Image picker
        btnPickImage.setOnClickListener(v -> openImagePicker());
        ivIllnessImage.setOnClickListener(v -> openImagePicker());

        // Date picker
        btnPickDate.setOnClickListener(v -> showDatePickerDialog());
        tvDiagnosisDate.setOnClickListener(v -> showDatePickerDialog());

        // Add symptom
        btnAddSymptom.setOnClickListener(v -> addSymptomInputFields());

        // Save button
        btnSave.setOnClickListener(v -> saveIllness());

        // Cancel button
        btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFormCancelled();
            }
        });
    }

    /**
     * Open image picker using Intent
     */
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        imagePickerLauncher.launch(intent);
    }

    /**
     * Show DatePickerDialog for diagnosis date selection
     */
    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        
        // If editing and diagnosis date exists, parse it
        if (selectedDiagnosisDate != null && !selectedDiagnosisDate.isEmpty()) {
            try {
                String[] parts = selectedDiagnosisDate.split("-");
                if (parts.length == 3) {
                    calendar.set(Calendar.YEAR, Integer.parseInt(parts[0]));
                    calendar.set(Calendar.MONTH, Integer.parseInt(parts[1]) - 1);
                    calendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(parts[2]));
                }
            } catch (Exception e) {
                // Use current date if parsing fails
            }
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    // Format as ISO date (YYYY-MM-DD)
                    selectedDiagnosisDate = String.format(Locale.US, "%04d-%02d-%02d", 
                            year, month + 1, dayOfMonth);
                    tvDiagnosisDate.setText(selectedDiagnosisDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // Set maximum date to today (can't be diagnosed in the future)
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    /**
     * Dynamically add symptom input fields
     */
    private void addSymptomInputFields() {
        // Create a new symptom input layout
        LinearLayout symptomLayout = new LinearLayout(requireContext());
        symptomLayout.setOrientation(LinearLayout.VERTICAL);
        symptomLayout.setBackgroundColor(getResources().getColor(R.color.surfaceColor, null));
        int padding = (int) getResources().getDimension(R.dimen.padding_small);
        symptomLayout.setPadding(padding, padding, padding, padding);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        layoutParams.bottomMargin = padding;
        symptomLayout.setLayoutParams(layoutParams);

        // Symptom name EditText
        EditText etSymptomName = new EditText(requireContext());
        etSymptomName.setHint(R.string.hint_symptom_name);
        etSymptomName.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        etSymptomName.setBackgroundResource(R.drawable.form_input_background);
        etSymptomName.setPadding(padding, padding, padding, padding);
        etSymptomName.setTextSize(getResources().getDimension(R.dimen.text_size_medium) / 
                getResources().getDisplayMetrics().scaledDensity);
        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        etParams.bottomMargin = padding;
        etSymptomName.setLayoutParams(etParams);
        etSymptomName.setTag("symptomName");

        // Intensity and Duration row
        LinearLayout rowLayout = new LinearLayout(requireContext());
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Intensity EditText
        EditText etIntensity = new EditText(requireContext());
        etIntensity.setHint(R.string.hint_intensity);
        etIntensity.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        etIntensity.setBackgroundResource(R.drawable.form_input_background);
        etIntensity.setPadding(padding, padding, padding, padding);
        LinearLayout.LayoutParams intensityParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        intensityParams.rightMargin = padding;
        etIntensity.setLayoutParams(intensityParams);
        etIntensity.setTag("intensity");

        // Duration EditText
        EditText etDuration = new EditText(requireContext());
        etDuration.setHint(R.string.hint_duration);
        etDuration.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etDuration.setBackgroundResource(R.drawable.form_input_background);
        etDuration.setPadding(padding, padding, padding, padding);
        LinearLayout.LayoutParams durationParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        etDuration.setLayoutParams(durationParams);
        etDuration.setTag("duration");

        // Add views to row
        rowLayout.addView(etIntensity);
        rowLayout.addView(etDuration);

        // Add views to symptom layout
        symptomLayout.addView(etSymptomName);
        symptomLayout.addView(rowLayout);

        // Add to container and track
        symptomContainer.addView(symptomLayout);
        additionalSymptomViews.add(symptomLayout);
    }

    /**
     * Populate form with existing illness data for editing
     */
    private void populateFormWithIllness(Illness illness) {
        // Update title
        tvFormTitle.setText(R.string.edit_illness);

        // Populate fields
        etName.setText(illness.getName());
        etSeverity.setText(String.valueOf(illness.getSeverity()));
        
        if (illness.getDiagnosisDate() != null && !illness.getDiagnosisDate().isEmpty()) {
            tvDiagnosisDate.setText(illness.getDiagnosisDate());
        }

        // Set image using Glide for reliable loading
        if (illness.getImageUri() != null && !illness.getImageUri().isEmpty()) {
            Glide.with(requireContext())
                .load(Uri.parse(illness.getImageUri()))
                .placeholder(R.drawable.ic_add_photo)
                .error(R.drawable.ic_add_photo)
                .centerCrop()
                .into(ivIllnessImage);
            ivIllnessImage.setPadding(0, 0, 0, 0);
        }

        // Set category spinner selection
        if (illness.getCategory() != null) {
            ArrayAdapter adapter = (ArrayAdapter) spinnerCategory.getAdapter();
            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i).toString().equals(illness.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }

        // Set chronic checkbox
        cbChronic.setChecked(illness.isChronic());
    }

    /**
     * Validate and save the illness
     */
    private void saveIllness() {
        // Get form values
        String name = etName.getText().toString().trim();
        String severityStr = etSeverity.getText().toString().trim();

        // Validate required fields
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(requireContext(), R.string.toast_fill_required, Toast.LENGTH_SHORT).show();
            etName.requestFocus();
            return;
        }

        // Validate severity
        int severity = 0;
        if (!TextUtils.isEmpty(severityStr)) {
            try {
                severity = Integer.parseInt(severityStr);
                if (severity < 1 || severity > 10) {
                    Toast.makeText(requireContext(), R.string.toast_invalid_severity, Toast.LENGTH_SHORT).show();
                    etSeverity.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), R.string.toast_invalid_severity, Toast.LENGTH_SHORT).show();
                etSeverity.requestFocus();
                return;
            }
        }

        // Get category (skip first item which is "Select a category")
        String category = null;
        if (spinnerCategory.getSelectedItemPosition() > 0) {
            category = spinnerCategory.getSelectedItem().toString();
        }

        // Create illness object
        Illness illness;
        if (editingIllness != null) {
            illness = editingIllness;
        } else {
            illness = new Illness();
        }

        illness.setName(name);
        illness.setSeverity(severity);
        illness.setDiagnosisDate(selectedDiagnosisDate);
        illness.setImageUri(selectedImageUri);
        illness.setCategory(category);
        illness.setIsChronic(cbChronic.isChecked());

        // Collect symptoms
        List<Symptom> symptoms = new ArrayList<>();

        // First symptom (from layout)
        String symptomName1 = etSymptomName1.getText().toString().trim();
        String intensity1 = etIntensity1.getText().toString().trim();
        String duration1Str = etDuration1.getText().toString().trim();

        if (!TextUtils.isEmpty(symptomName1)) {
            Symptom symptom = new Symptom();
            symptom.setSymptomName(symptomName1);
            symptom.setIntensity(intensity1);
            try {
                symptom.setDuration(Integer.parseInt(duration1Str));
            } catch (NumberFormatException e) {
                symptom.setDuration(0);
            }
            symptoms.add(symptom);
        }

        // Additional symptoms
        for (View symptomView : additionalSymptomViews) {
            if (symptomView instanceof LinearLayout) {
                LinearLayout symptomLayout = (LinearLayout) symptomView;
                EditText etSName = symptomLayout.findViewWithTag("symptomName");
                
                LinearLayout rowLayout = (LinearLayout) symptomLayout.getChildAt(1);
                EditText etInt = rowLayout.findViewWithTag("intensity");
                EditText etDur = rowLayout.findViewWithTag("duration");

                if (etSName != null) {
                    String sName = etSName.getText().toString().trim();
                    if (!TextUtils.isEmpty(sName)) {
                        Symptom symptom = new Symptom();
                        symptom.setSymptomName(sName);
                        if (etInt != null) {
                            symptom.setIntensity(etInt.getText().toString().trim());
                        }
                        if (etDur != null) {
                            try {
                                symptom.setDuration(Integer.parseInt(
                                        etDur.getText().toString().trim()));
                            } catch (NumberFormatException e) {
                                symptom.setDuration(0);
                            }
                        }
                        symptoms.add(symptom);
                    }
                }
            }
        }

        illness.setSymptoms(symptoms);

        // Notify listener
        if (listener != null) {
            listener.onIllnessSaved(illness, editingPosition);
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}
