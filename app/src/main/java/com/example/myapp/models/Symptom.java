package com.example.myapp.models;

/**
 * Symptom model class representing a symptom record in the database.
 * 
 * This class maps to the illness_symptoms table with the following columns:
 * - id: Primary key (auto-increment)
 * - illness_id: Foreign key referencing illness_details.id
 * - symptom_name: Name of the symptom
 * - intensity: Intensity level (Mild/Moderate/Severe)
 * - duration: Duration in days
 */
public class Symptom {
    
    private long id;
    private long illnessId;      // Foreign key to illness_details.id
    private String symptomName;
    private String intensity;    // Mild, Moderate, Severe
    private int duration;        // Duration in days
    
    /**
     * Default constructor
     */
    public Symptom() {
    }
    
    /**
     * Constructor without id (for new symptoms)
     */
    public Symptom(long illnessId, String symptomName, String intensity, int duration) {
        this.illnessId = illnessId;
        this.symptomName = symptomName;
        this.intensity = intensity;
        this.duration = duration;
    }
    
    /**
     * Full constructor with all fields
     */
    public Symptom(long id, long illnessId, String symptomName, String intensity, int duration) {
        this.id = id;
        this.illnessId = illnessId;
        this.symptomName = symptomName;
        this.intensity = intensity;
        this.duration = duration;
    }
    
    // Getters and Setters
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getIllnessId() {
        return illnessId;
    }
    
    public void setIllnessId(long illnessId) {
        this.illnessId = illnessId;
    }
    
    public String getSymptomName() {
        return symptomName;
    }
    
    public void setSymptomName(String symptomName) {
        this.symptomName = symptomName;
    }
    
    public String getIntensity() {
        return intensity;
    }
    
    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }
    
    public int getDuration() {
        return duration;
    }
    
    public void setDuration(int duration) {
        this.duration = duration;
    }
    
    @Override
    public String toString() {
        return "Symptom{" +
                "id=" + id +
                ", illnessId=" + illnessId +
                ", symptomName='" + symptomName + '\'' +
                ", intensity='" + intensity + '\'' +
                ", duration=" + duration +
                '}';
    }
}
