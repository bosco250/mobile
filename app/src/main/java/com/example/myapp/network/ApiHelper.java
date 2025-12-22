package com.example.myapp.network;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.myapp.models.Illness;
import com.example.myapp.models.Symptom;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * ApiHelper - Centralized API helper for web server communication
 * 
 * This class provides methods to communicate with the web server's REST API
 * using Volley. Both Activity3 and NetworkActivity use this for shared database access.
 * 
 * IMPORTANT: For tethering, change BASE_URL to your PC's IP address
 * Use 10.0.2.2 for Android emulator, or your actual PC IP for physical devices
 */
public class ApiHelper {
    private static final String TAG = "ApiHelper";
    
    // CHANGE THIS to your PC's IP when using USB tethering
    // For emulator: http://10.0.2.2:3000
    // For physical device: http://YOUR_PC_IP:3000 (e.g., http://192.168.1.100:3000)
    private static String BASE_URL = "http://10.0.2.2:3000";
    
    public interface OnIllnessesLoadedListener {
        void onSuccess(List<Illness> illnesses);
        void onError(String error);
    }
    
    public interface OnIllnessLoadedListener {
        void onSuccess(Illness illness);
        void onError(String error);
    }
    
    public interface OnOperationCompleteListener {
        void onSuccess(long id);
        void onError(String error);
    }
    
    /**
     * Set the base URL for API calls
     * @param url The base URL (e.g., "http://192.168.1.100:3000")
     */
    public static void setBaseUrl(String url) {
        BASE_URL = url;
    }
    
    public static String getBaseUrl() {
        return BASE_URL;
    }
    
    /**
     * Convert image URI to Base64 data URL for web compatibility
     * @param context Application context
     * @param imageUri The content:// or file:// URI
     * @return Base64 data URL string (e.g., "data:image/jpeg;base64,...")
     */
    public static String convertImageToBase64(Context context, String imageUri) {
        if (imageUri == null || imageUri.isEmpty()) {
            return null;
        }
        
        // If already a data URL, return as is
        if (imageUri.startsWith("data:")) {
            return imageUri;
        }
        
        try {
            Uri uri = Uri.parse(imageUri);
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                return null;
            }
            
            // Decode and compress the image
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            
            if (bitmap == null) {
                return null;
            }
            
            // Scale down if too large (max 400px on longest side to keep data small)
            int maxSize = 400;
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            
            if (width > maxSize || height > maxSize) {
                float scale = Math.min((float) maxSize / width, (float) maxSize / height);
                int newWidth = Math.round(width * scale);
                int newHeight = Math.round(height * scale);
                bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
            }
            
            // Convert to Base64
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP);
            
            return "data:image/jpeg;base64," + base64String;
            
        } catch (Exception e) {
            Log.e(TAG, "Error converting image to Base64: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * GET all illnesses from web server
     */
    public static void getAllIllnesses(Context context, OnIllnessesLoadedListener listener) {
        String url = BASE_URL + "/api/illnesses";
        
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    List<Illness> illnesses = parseIllnessArray(response);
                    listener.onSuccess(illnesses);
                },
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Network error";
                    Log.e(TAG, "Error fetching illnesses: " + errorMsg);
                    listener.onError(errorMsg);
                }
        );
        
        VolleyHelper.getInstance(context).addToRequestQueue(request);
    }
    
    /**
     * GET single illness by ID
     */
    public static void getIllnessById(Context context, long id, OnIllnessLoadedListener listener) {
        String url = BASE_URL + "/api/illnesses/" + id;
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    Illness illness = parseIllnessObject(response);
                    listener.onSuccess(illness);
                },
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Network error";
                    Log.e(TAG, "Error fetching illness: " + errorMsg);
                    listener.onError(errorMsg);
                }
        );
        
        VolleyHelper.getInstance(context).addToRequestQueue(request);
    }
    
    /**
     * POST create new illness (with Base64 image conversion)
     */
    public static void createIllness(Context context, Illness illness, OnOperationCompleteListener listener) {
        String url = BASE_URL + "/api/illnesses";
        
        // Convert image to Base64 if it's a content:// URI
        String imageUri = illness.getImageUri();
        if (imageUri != null && !imageUri.startsWith("data:")) {
            String base64Image = convertImageToBase64(context, imageUri);
            illness.setImageUri(base64Image);
        }
        
        JSONObject json = illnessToJson(illness);
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                json,
                response -> {
                    try {
                        long id = response.getLong("id");
                        listener.onSuccess(id);
                    } catch (JSONException e) {
                        listener.onSuccess(-1);
                    }
                },
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Network error";
                    Log.e(TAG, "Error creating illness: " + errorMsg);
                    listener.onError(errorMsg);
                }
        );
        
        VolleyHelper.getInstance(context).addToRequestQueue(request);
    }
    
    /**
     * PUT update illness (with Base64 image conversion)
     */
    public static void updateIllness(Context context, Illness illness, OnOperationCompleteListener listener) {
        String url = BASE_URL + "/api/illnesses/" + illness.getId();
        
        // Convert image to Base64 if it's a content:// URI
        String imageUri = illness.getImageUri();
        if (imageUri != null && !imageUri.startsWith("data:")) {
            String base64Image = convertImageToBase64(context, imageUri);
            illness.setImageUri(base64Image);
        }
        
        JSONObject json = illnessToJson(illness);
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                json,
                response -> {
                    listener.onSuccess(illness.getId());
                },
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Network error";
                    Log.e(TAG, "Error updating illness: " + errorMsg);
                    listener.onError(errorMsg);
                }
        );
        
        VolleyHelper.getInstance(context).addToRequestQueue(request);
    }
    
    /**
     * DELETE illness
     */
    public static void deleteIllness(Context context, long id, OnOperationCompleteListener listener) {
        String url = BASE_URL + "/api/illnesses/" + id;
        Log.d(TAG, "DELETE illness with ID: " + id + " URL: " + url);
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Log.d(TAG, "DELETE success for ID: " + id);
                    listener.onSuccess(id);
                },
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Network error";
                    Log.e(TAG, "Error deleting illness ID " + id + ": " + errorMsg);
                    listener.onError(errorMsg);
                }
        );
        
        VolleyHelper.getInstance(context).addToRequestQueue(request);
    }
    
    // ==================== Helper Methods ====================
    
    private static List<Illness> parseIllnessArray(JSONArray array) {
        List<Illness> illnesses = new ArrayList<>();
        
        for (int i = 0; i < array.length(); i++) {
            try {
                JSONObject obj = array.getJSONObject(i);
                Illness illness = parseIllnessObject(obj);
                if (illness != null) {
                    illnesses.add(illness);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing illness: " + e.getMessage());
            }
        }
        
        return illnesses;
    }
    
    private static Illness parseIllnessObject(JSONObject obj) {
        try {
            Illness illness = new Illness();
            illness.setId(obj.optLong("id", 0));
            illness.setName(obj.optString("name", ""));
            illness.setSeverity(obj.optInt("severity", 1));
            illness.setDiagnosisDate(obj.optString("diagnosis_date", null));
            illness.setImageUri(obj.optString("image_uri", null));
            illness.setCategory(obj.optString("category", null));
            illness.setIsChronic(obj.optInt("is_chronic", 0) == 1);
            
            // Parse symptoms if present
            if (obj.has("symptoms")) {
                JSONArray symptomsArray = obj.getJSONArray("symptoms");
                List<Symptom> symptoms = new ArrayList<>();
                for (int i = 0; i < symptomsArray.length(); i++) {
                    JSONObject sympObj = symptomsArray.getJSONObject(i);
                    Symptom symptom = new Symptom();
                    symptom.setId(sympObj.optLong("id", 0));
                    symptom.setIllnessId(sympObj.optLong("illness_id", 0));
                    symptom.setSymptomName(sympObj.optString("symptom_name", ""));
                    symptom.setIntensity(sympObj.optString("intensity", ""));
                    symptom.setDuration(sympObj.optInt("duration", 0));
                    symptoms.add(symptom);
                }
                illness.setSymptoms(symptoms);
            }
            
            return illness;
        } catch (Exception e) {
            Log.e(TAG, "Error parsing illness object: " + e.getMessage());
            return null;
        }
    }
    
    private static JSONObject illnessToJson(Illness illness) {
        JSONObject json = new JSONObject();
        try {
            json.put("name", illness.getName());
            json.put("severity", illness.getSeverity());
            json.put("diagnosis_date", illness.getDiagnosisDate());
            json.put("image_uri", illness.getImageUri());
            json.put("category", illness.getCategory());
            json.put("is_chronic", illness.isChronic());
            
            // Add symptoms
            if (illness.getSymptoms() != null && !illness.getSymptoms().isEmpty()) {
                JSONArray symptomsArray = new JSONArray();
                for (Symptom symptom : illness.getSymptoms()) {
                    JSONObject sympObj = new JSONObject();
                    sympObj.put("symptom_name", symptom.getSymptomName());
                    sympObj.put("intensity", symptom.getIntensity());
                    sympObj.put("duration", symptom.getDuration());
                    symptomsArray.put(sympObj);
                }
                json.put("symptoms", symptomsArray);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error creating JSON: " + e.getMessage());
        }
        return json;
    }
}
