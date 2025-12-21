package com.example.myapp.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Illness model class representing an illness record in the database.
 * 
 * This class maps to the illness_details table with the following columns:
 * - id: Primary key (auto-increment)
 * - name: Illness name (required)
 * - severity: Severity level (1-10)
 * - diagnosisDate: Date of diagnosis in ISO format (YYYY-MM-DD)
 * - imageUri: URI string pointing to the illness image
 * - category: Illness category (from dropdown selection)
 * - isChronic: Boolean indicating if the illness is chronic
 * 
 * The symptoms list holds related Symptom objects linked by illness_id foreign key.
 */
public class Illness {
    
    private long id;
    private String name;
    private int severity;
    private String diagnosisDate;  // ISO format: YYYY-MM-DD
    private String imageUri;       // URI string to image
    private String category;       // From dropdown/spinner
    private boolean isChronic;
    private List<Symptom> symptoms;
    
    /**
     * Default constructor
     */
    public Illness() {
        this.symptoms = new ArrayList<>();
    }
    
    /**
     * Constructor with all fields except id and symptoms
     */
    public Illness(String name, int severity, String diagnosisDate, String imageUri, 
                   String category, boolean isChronic) {
        this.name = name;
        this.severity = severity;
        this.diagnosisDate = diagnosisDate;
        this.imageUri = imageUri;
        this.category = category;
        this.isChronic = isChronic;
        this.symptoms = new ArrayList<>();
    }
    
    /**
     * Full constructor with all fields
     */
    public Illness(long id, String name, int severity, String diagnosisDate, String imageUri,
                   String category, boolean isChronic, List<Symptom> symptoms) {
        this.id = id;
        this.name = name;
        this.severity = severity;
        this.diagnosisDate = diagnosisDate;
        this.imageUri = imageUri;
        this.category = category;
        this.isChronic = isChronic;
        this.symptoms = symptoms != null ? symptoms : new ArrayList<>();
    }
    
    // Getters and Setters
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getSeverity() {
        return severity;
    }
    
    public void setSeverity(int severity) {
        this.severity = severity;
    }
    
    public String getDiagnosisDate() {
        return diagnosisDate;
    }
    
    public void setDiagnosisDate(String diagnosisDate) {
        this.diagnosisDate = diagnosisDate;
    }
    
    public String getImageUri() {
        return imageUri;
    }
    
    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public boolean isChronic() {
        return isChronic;
    }
    
    public void setIsChronic(boolean isChronic) {
        this.isChronic = isChronic;
    }
    
    public List<Symptom> getSymptoms() {
        return symptoms;
    }
    
    public void setSymptoms(List<Symptom> symptoms) {
        this.symptoms = symptoms != null ? symptoms : new ArrayList<>();
    }
    
    /**
     * Add a symptom to this illness's symptom list
     */
    public void addSymptom(Symptom symptom) {
        if (this.symptoms == null) {
            this.symptoms = new ArrayList<>();
        }
        this.symptoms.add(symptom);
    }
    
    /**
     * Remove a symptom from this illness's symptom list
     */
    public void removeSymptom(Symptom symptom) {
        if (this.symptoms != null) {
            this.symptoms.remove(symptom);
        }
    }
    
    @Override
    public String toString() {
        return "Illness{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", severity=" + severity +
                ", diagnosisDate='" + diagnosisDate + '\'' +
                ", category='" + category + '\'' +
                ", isChronic=" + isChronic +
                ", symptomsCount=" + (symptoms != null ? symptoms.size() : 0) +
                '}';
    }
}
