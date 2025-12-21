package com.example.myapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapp.models.Symptom;
import com.example.myapp.models.Illness;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLiteOpenHelper subclass for managing the Illness Management database.
 * 
 * DATABASE SCHEMA:
 * 
 * Table: illness_details
 * - id INTEGER PRIMARY KEY AUTOINCREMENT
 * - name TEXT NOT NULL
 * - severity INTEGER
 * - diagnosis_date TEXT (ISO format YYYY-MM-DD)
 * - image_uri TEXT (string URI of illness image)
 * - category TEXT (from dropdown)
 * - is_chronic INTEGER (0 or 1)
 * 
 * Table: illness_symptoms
 * - id INTEGER PRIMARY KEY AUTOINCREMENT
 * - illness_id INTEGER NOT NULL (foreign key to illness_details.id)
 * - symptom_name TEXT
 * - intensity TEXT
 * - duration INTEGER
 * - FOREIGN KEY (illness_id) REFERENCES illness_details(id) ON DELETE CASCADE
 * 
 * CRUD Methods:
 * - insertIllness(), updateIllness(), deleteIllness(), getAllIllnesses(), getIllnessById()
 * - insertSymptom(), getSymptomsForIllness(), deleteSymptomsByIllnessId()
 */
public class DBHelper extends SQLiteOpenHelper {
    
    // Database Info
    private static final String DATABASE_NAME = "illness_management.db";
    private static final int DATABASE_VERSION = 2;
    
    // Table Names
    public static final String TABLE_ILLNESSES = "illness_details";
    public static final String TABLE_SYMPTOMS = "illness_symptoms";
    
    // Illness Table Columns
    public static final String COLUMN_ILLNESS_ID = "id";
    public static final String COLUMN_ILLNESS_NAME = "name";
    public static final String COLUMN_ILLNESS_SEVERITY = "severity";
    public static final String COLUMN_ILLNESS_DIAGNOSIS_DATE = "diagnosis_date";
    public static final String COLUMN_ILLNESS_IMAGE_URI = "image_uri";
    public static final String COLUMN_ILLNESS_CATEGORY = "category";
    public static final String COLUMN_ILLNESS_IS_CHRONIC = "is_chronic";
    
    // Symptom Table Columns
    public static final String COLUMN_SYMPTOM_ID = "id";
    public static final String COLUMN_SYMPTOM_ILLNESS_ID = "illness_id";
    public static final String COLUMN_SYMPTOM_NAME = "symptom_name";
    public static final String COLUMN_SYMPTOM_INTENSITY = "intensity";
    public static final String COLUMN_SYMPTOM_DURATION = "duration";
    
    // Create Table SQL Statements
    private static final String CREATE_TABLE_ILLNESSES =
            "CREATE TABLE " + TABLE_ILLNESSES + " (" +
                    COLUMN_ILLNESS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ILLNESS_NAME + " TEXT NOT NULL, " +
                    COLUMN_ILLNESS_SEVERITY + " INTEGER, " +
                    COLUMN_ILLNESS_DIAGNOSIS_DATE + " TEXT, " +
                    COLUMN_ILLNESS_IMAGE_URI + " TEXT, " +
                    COLUMN_ILLNESS_CATEGORY + " TEXT, " +
                    COLUMN_ILLNESS_IS_CHRONIC + " INTEGER DEFAULT 0" +
                    ")";
    
    private static final String CREATE_TABLE_SYMPTOMS =
            "CREATE TABLE " + TABLE_SYMPTOMS + " (" +
                    COLUMN_SYMPTOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_SYMPTOM_ILLNESS_ID + " INTEGER NOT NULL, " +
                    COLUMN_SYMPTOM_NAME + " TEXT, " +
                    COLUMN_SYMPTOM_INTENSITY + " TEXT, " +
                    COLUMN_SYMPTOM_DURATION + " INTEGER, " +
                    "FOREIGN KEY (" + COLUMN_SYMPTOM_ILLNESS_ID + ") REFERENCES " +
                    TABLE_ILLNESSES + "(" + COLUMN_ILLNESS_ID + ") ON DELETE CASCADE" +
                    ")";
    
    // Singleton instance
    private static DBHelper instance;
    
    /**
     * Get singleton instance of DBHelper
     */
    public static synchronized DBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DBHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    /**
     * Private constructor for singleton pattern
     */
    private DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create tables
        db.execSQL(CREATE_TABLE_ILLNESSES);
        db.execSQL(CREATE_TABLE_SYMPTOMS);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SYMPTOMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ILLNESSES);
        
        // Create tables again
        onCreate(db);
    }
    
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Enable foreign key constraints
        db.setForeignKeyConstraintsEnabled(true);
    }
    
    // ==================== ILLNESS CRUD OPERATIONS ====================
    
    /**
     * Insert a new illness into the database
     * @param illness The illness to insert
     * @return The row ID of the newly inserted illness, or -1 if an error occurred
     */
    public long insertIllness(Illness illness) {
        SQLiteDatabase db = this.getWritableDatabase();
        long illnessId = -1;
        
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_ILLNESS_NAME, illness.getName());
            values.put(COLUMN_ILLNESS_SEVERITY, illness.getSeverity());
            values.put(COLUMN_ILLNESS_DIAGNOSIS_DATE, illness.getDiagnosisDate());
            values.put(COLUMN_ILLNESS_IMAGE_URI, illness.getImageUri());
            values.put(COLUMN_ILLNESS_CATEGORY, illness.getCategory());
            values.put(COLUMN_ILLNESS_IS_CHRONIC, illness.isChronic() ? 1 : 0);
            
            illnessId = db.insertOrThrow(TABLE_ILLNESSES, null, values);
            
            // Insert associated symptoms
            if (illness.getSymptoms() != null && !illness.getSymptoms().isEmpty()) {
                for (Symptom symptom : illness.getSymptoms()) {
                    symptom.setIllnessId(illnessId);
                    insertSymptomInternal(db, symptom);
                }
            }
            
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
        
        return illnessId;
    }
    
    /**
     * Update an existing illness in the database
     * @param illness The illness to update (must have valid id)
     * @return Number of rows affected
     */
    public int updateIllness(Illness illness) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = 0;
        
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_ILLNESS_NAME, illness.getName());
            values.put(COLUMN_ILLNESS_SEVERITY, illness.getSeverity());
            values.put(COLUMN_ILLNESS_DIAGNOSIS_DATE, illness.getDiagnosisDate());
            values.put(COLUMN_ILLNESS_IMAGE_URI, illness.getImageUri());
            values.put(COLUMN_ILLNESS_CATEGORY, illness.getCategory());
            values.put(COLUMN_ILLNESS_IS_CHRONIC, illness.isChronic() ? 1 : 0);
            
            rowsAffected = db.update(TABLE_ILLNESSES, values,
                    COLUMN_ILLNESS_ID + " = ?",
                    new String[]{String.valueOf(illness.getId())});
            
            // Delete old symptoms and insert new ones
            deleteSymptomsByIllnessId(illness.getId());
            
            if (illness.getSymptoms() != null && !illness.getSymptoms().isEmpty()) {
                for (Symptom symptom : illness.getSymptoms()) {
                    symptom.setIllnessId(illness.getId());
                    insertSymptomInternal(db, symptom);
                }
            }
            
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
        
        return rowsAffected;
    }
    
    /**
     * Delete an illness from the database (symptoms are deleted via CASCADE)
     * @param illnessId The ID of the illness to delete
     * @return Number of rows affected
     */
    public int deleteIllness(long illnessId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_ILLNESSES,
                COLUMN_ILLNESS_ID + " = ?",
                new String[]{String.valueOf(illnessId)});
    }
    
    /**
     * Get all illnesses from the database
     * @return List of all illnesses with their associated symptoms
     */
    public List<Illness> getAllIllnesses() {
        List<Illness> illnesses = new ArrayList<>();
        
        String query = "SELECT * FROM " + TABLE_ILLNESSES + " ORDER BY " + COLUMN_ILLNESS_NAME + " ASC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        
        try {
            if (cursor.moveToFirst()) {
                do {
                    Illness illness = cursorToIllness(cursor);
                    // Load associated symptoms
                    illness.setSymptoms(getSymptomsForIllness(illness.getId()));
                    illnesses.add(illness);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        
        return illnesses;
    }
    
    /**
     * Get a single illness by ID
     * @param illnessId The ID of the illness to retrieve
     * @return The illness with associated symptoms, or null if not found
     */
    public Illness getIllnessById(long illnessId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Illness illness = null;
        
        Cursor cursor = db.query(TABLE_ILLNESSES,
                null,
                COLUMN_ILLNESS_ID + " = ?",
                new String[]{String.valueOf(illnessId)},
                null, null, null);
        
        try {
            if (cursor.moveToFirst()) {
                illness = cursorToIllness(cursor);
                illness.setSymptoms(getSymptomsForIllness(illnessId));
            }
        } finally {
            cursor.close();
        }
        
        return illness;
    }
    
    /**
     * Convert a cursor row to an Illness object
     */
    private Illness cursorToIllness(Cursor cursor) {
        Illness illness = new Illness();
        illness.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ILLNESS_ID)));
        illness.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ILLNESS_NAME)));
        illness.setSeverity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ILLNESS_SEVERITY)));
        illness.setDiagnosisDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ILLNESS_DIAGNOSIS_DATE)));
        illness.setImageUri(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ILLNESS_IMAGE_URI)));
        illness.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ILLNESS_CATEGORY)));
        illness.setIsChronic(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ILLNESS_IS_CHRONIC)) == 1);
        return illness;
    }
    
    // ==================== SYMPTOM CRUD OPERATIONS ====================
    
    /**
     * Insert a new symptom into the database
     * @param symptom The symptom to insert
     * @return The row ID of the newly inserted symptom, or -1 if an error occurred
     */
    public long insertSymptom(Symptom symptom) {
        SQLiteDatabase db = this.getWritableDatabase();
        return insertSymptomInternal(db, symptom);
    }
    
    /**
     * Internal method to insert a symptom (used within transactions)
     */
    private long insertSymptomInternal(SQLiteDatabase db, Symptom symptom) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SYMPTOM_ILLNESS_ID, symptom.getIllnessId());
        values.put(COLUMN_SYMPTOM_NAME, symptom.getSymptomName());
        values.put(COLUMN_SYMPTOM_INTENSITY, symptom.getIntensity());
        values.put(COLUMN_SYMPTOM_DURATION, symptom.getDuration());
        
        return db.insert(TABLE_SYMPTOMS, null, values);
    }
    
    /**
     * Get all symptoms for a specific illness
     * @param illnessId The ID of the illness
     * @return List of symptoms for the illness
     */
    public List<Symptom> getSymptomsForIllness(long illnessId) {
        List<Symptom> symptoms = new ArrayList<>();
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SYMPTOMS,
                null,
                COLUMN_SYMPTOM_ILLNESS_ID + " = ?",
                new String[]{String.valueOf(illnessId)},
                null, null, COLUMN_SYMPTOM_NAME + " ASC");
        
        try {
            if (cursor.moveToFirst()) {
                do {
                    Symptom symptom = new Symptom();
                    symptom.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_SYMPTOM_ID)));
                    symptom.setIllnessId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_SYMPTOM_ILLNESS_ID)));
                    symptom.setSymptomName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SYMPTOM_NAME)));
                    symptom.setIntensity(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SYMPTOM_INTENSITY)));
                    symptom.setDuration(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SYMPTOM_DURATION)));
                    symptoms.add(symptom);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        
        return symptoms;
    }
    
    /**
     * Delete all symptoms for a specific illness
     * @param illnessId The ID of the illness
     * @return Number of rows affected
     */
    public int deleteSymptomsByIllnessId(long illnessId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_SYMPTOMS,
                COLUMN_SYMPTOM_ILLNESS_ID + " = ?",
                new String[]{String.valueOf(illnessId)});
    }
    
    /**
     * Get the count of illnesses in the database
     * @return Number of illnesses
     */
    public int getIllnessCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ILLNESSES, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}
