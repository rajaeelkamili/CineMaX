package com.example.moviesapp_elkamili;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AppwriteService {

    private static final String PROJECT_ID  = "69fe6b2900229df92b24";
    private static final String ENDPOINT    = "https://nyc.cloud.appwrite.io/v1";
    private static final String TAG         = "AppwriteService";
    private static final String PREFS_NAME  = "auth_prefs";
    private static final String KEY_LOGGED  = "is_logged_in";
    private static final String KEY_SESSION = "session_id";
    private static final String KEY_EMAIL   = "user_email";

    // ─── SESSION ──────────────────────────────────────────────────────────────

    /** Vérifier si l'utilisateur est connecté (session locale) */
    public static boolean isLoggedIn(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_LOGGED, false);
    }

    /** Récupérer l'email de l'utilisateur connecté */
    public static String getUserEmail(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_EMAIL, "");
    }

    /** Déconnexion : effacer la session locale */
    public static void logout(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().clear().apply();
    }

    // ─── AUTH ─────────────────────────────────────────────────────────────────

    public static void loginWithEmail(Context context, String email, String password,
                                      LoginCallback callback) {
        String url = ENDPOINT + "/account/sessions/email";
        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("password", password);
        } catch (Exception e) {
            callback.onError("JSON error: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> {
                    // ✅ Sauvegarder la session localement
                    String sessionId = response.optString("$id", "");
                    SharedPreferences prefs = context.getSharedPreferences(
                            PREFS_NAME, Context.MODE_PRIVATE);
                    prefs.edit()
                            .putBoolean(KEY_LOGGED, true)
                            .putString(KEY_SESSION, sessionId)
                            .putString(KEY_EMAIL, email)
                            .apply();
                    callback.onSuccess();
                },
                error -> {
                    String msg = parseError("Login failed", error);
                    Log.e(TAG, msg);
                    callback.onError(msg);
                }) {
            @Override
            public Map<String, String> getHeaders() {
                return buildHeaders();
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    public interface LoginCallback {
        void onSuccess();
        void onError(String error);
    }

    public static void registerWithEmail(Context context, String email, String password,
                                         RegisterCallback callback) {
        String url = ENDPOINT + "/account";
        JSONObject body = new JSONObject();
        try {
            body.put("userId", "unique()");
            body.put("email", email);
            body.put("password", password);
        } catch (Exception e) {
            callback.onError("JSON error: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> callback.onSuccess(),
                error -> {
                    String msg = parseError("Registration failed", error);
                    Log.e(TAG, msg);
                    callback.onError(msg);
                }) {
            @Override
            public Map<String, String> getHeaders() {
                return buildHeaders();
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    public interface RegisterCallback {
        void onSuccess();
        void onError(String error);
    }

    // ─── FAVORIS ──────────────────────────────────────────────────────────────

    public static void addFavorite(Context context, String databaseId, String collectionId,
                                   int movieId, String title, String posterUrl, String userId,
                                   FavoriteCallback callback) {
        String url = ENDPOINT + "/databases/" + databaseId
                + "/collections/" + collectionId + "/documents";
        JSONObject body = new JSONObject();
        try {
            body.put("documentId", "unique()");
            JSONObject data = new JSONObject();
            data.put("movieId", movieId);
            data.put("title", title);
            data.put("posterUrl", posterUrl != null ? posterUrl : "");
            if (userId != null) data.put("userId", userId);
            body.put("data", data);
        } catch (Exception e) {
            callback.onError("JSON error: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> callback.onSuccess(),
                error -> {
                    String msg = parseError("Add favorite failed", error);
                    Log.e(TAG, msg);
                    callback.onError(msg);
                }) {
            @Override
            public Map<String, String> getHeaders() {
                return buildHeaders();
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    public interface FavoriteCallback {
        void onSuccess();
        void onError(String error);
    }

    // ─── CHAT ─────────────────────────────────────────────────────────────────

    public static void saveChat(Context context, String databaseId, String collectionId,
                                String question, String response, long timestamp,
                                ChatCallback callback) {
        String url = ENDPOINT + "/databases/" + databaseId
                + "/collections/" + collectionId + "/documents";
        JSONObject body = new JSONObject();
        try {
            body.put("documentId", "unique()");
            JSONObject data = new JSONObject();
            data.put("question", question);
            data.put("response", response);
            data.put("timestamp", timestamp);
            body.put("data", data);
        } catch (Exception e) {
            callback.onError("JSON error: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                response1 -> callback.onSuccess(),
                error -> {
                    String msg = parseError("Save chat failed", error);
                    Log.e(TAG, msg);
                    callback.onError(msg);
                }) {
            @Override
            public Map<String, String> getHeaders() {
                return buildHeaders();
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    public interface ChatCallback {
        void onSuccess();
        void onError(String error);
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────

    private static Map<String, String> buildHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("X-Appwrite-Project", PROJECT_ID);
        headers.put("Content-Type", "application/json");
        return headers;
    }

    private static String parseError(String prefix, com.android.volley.VolleyError error) {
        if (error.networkResponse != null) {
            return prefix + " — Code " + error.networkResponse.statusCode
                    + " : " + new String(error.networkResponse.data);
        }
        return prefix + " : " + error.toString();
    }


}