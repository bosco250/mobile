package com.example.myapp.network;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * VolleyHelper - Singleton class for managing Volley RequestQueue
 * 
 * This provides a single RequestQueue instance for the entire application,
 * which is more efficient than creating a new queue for each request.
 */
public class VolleyHelper {
    private static VolleyHelper instance;
    private RequestQueue requestQueue;
    private static Context context;

    private VolleyHelper(Context ctx) {
        context = ctx.getApplicationContext();
        requestQueue = getRequestQueue();
    }

    /**
     * Get the singleton instance of VolleyHelper
     * @param context Application context
     * @return VolleyHelper instance
     */
    public static synchronized VolleyHelper getInstance(Context context) {
        if (instance == null) {
            instance = new VolleyHelper(context);
        }
        return instance;
    }

    /**
     * Get the RequestQueue, creating it if necessary
     * @return RequestQueue instance
     */
    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            requestQueue = Volley.newRequestQueue(context);
        }
        return requestQueue;
    }

    /**
     * Add a request to the queue
     * @param req The request to add
     * @param <T> The type of the request
     */
    public <T> void addToRequestQueue(Request<T> req) {
        getRequestQueue().add(req);
    }

    /**
     * Cancel all pending requests with the given tag
     * @param tag The tag to cancel
     */
    public void cancelRequests(Object tag) {
        if (requestQueue != null) {
            requestQueue.cancelAll(tag);
        }
    }
}
