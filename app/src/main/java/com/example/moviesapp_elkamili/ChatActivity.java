package com.example.moviesapp_elkamili;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatActivity extends AppCompatActivity {

    private static final String OPENROUTER_API_KEY = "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";
    private static final String OPENROUTER_URL     = "https://openrouter.ai/api/v1/chat/completions";
    private static final String MODEL              = "openai/gpt-oss-120b:free";
    private static final String TAG                = "ChatActivity";

    private RecyclerView      chatRecyclerView;
    private ChatAdapter       chatAdapter;
    private EditText          etMessage;
    private Button            btnSend;
    private final List<ChatMessage> messageList = new ArrayList<>();
    // BUG FIX : executor déclaré en champ pour pouvoir le fermer dans onDestroy
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        etMessage        = findViewById(R.id.etMessage);
        btnSend          = findViewById(R.id.btnSend);
        requestQueue     = Volley.newRequestQueue(this);

        chatAdapter = new ChatAdapter(messageList);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);

        addMessage("CineBot AI", getString(R.string.cinebot_welcome));

        btnSend.setOnClickListener(v -> sendMessage());

        // Envoi aussi via le bouton "Envoyer" du clavier
        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    private void sendMessage() {
        String question = etMessage.getText().toString().trim();
        if (question.isEmpty()) return;
        addMessage(getString(R.string.sender_you), question);
        etMessage.setText("");
        btnSend.setEnabled(false);
        addMessage("CineBot AI", getString(R.string.thinking));
        askChatbot(question);
    }

    private void addMessage(String sender, String text) {
        runOnUiThread(() -> {
            messageList.add(new ChatMessage(sender, text));
            chatAdapter.notifyItemInserted(messageList.size() - 1);
            chatRecyclerView.scrollToPosition(messageList.size() - 1);
        });
    }

    private void replaceLastMessage(String sender, String text) {
        runOnUiThread(() -> {
            if (!messageList.isEmpty()) {
                messageList.set(messageList.size() - 1, new ChatMessage(sender, text));
                chatAdapter.notifyItemChanged(messageList.size() - 1);
            }
        });
    }

    private void askChatbot(String question) {
        executor.execute(() -> {
            try {
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", MODEL);

                JSONArray messagesArray = new JSONArray();
                messagesArray.put(new JSONObject()
                        .put("role", "system")
                        .put("content", "You are CineBot, a cinema expert assistant. Answer concisely and passionately about movies, actors, directors and genres. IMPORTANT: reply in plain text only, NO Markdown, no asterisks, no tables. Use emojis instead."));
                messagesArray.put(new JSONObject()
                        .put("role", "user")
                        .put("content", question));

                requestBody.put("messages", messagesArray);
                requestBody.put("max_tokens", 500);

                JsonObjectRequest request = new JsonObjectRequest(
                        Request.Method.POST, OPENROUTER_URL, requestBody,
                        response -> {
                            try {
                                JSONArray choices = response.getJSONArray("choices");
                                String reply = choices.getJSONObject(0)
                                        .getJSONObject("message")
                                        .getString("content");
                                replaceLastMessage("CineBot AI", cleanMarkdown(reply));
                                saveToHistory(question, reply);
                            } catch (Exception e) {
                                replaceLastMessage("CineBot AI", "❌ Error reading the response.");
                                Log.e(TAG, "Parsing error", e);
                            }
                            runOnUiThread(() -> btnSend.setEnabled(true));
                        },
                        error -> {
                            String msg = "❌ ";
                            if (error.networkResponse != null) {
                                msg += "Error " + error.networkResponse.statusCode;
                                Log.e(TAG, msg + " : " + new String(error.networkResponse.data));
                            } else {
                                msg += "No internet connection.";
                            }
                            replaceLastMessage("Assistant", msg);
                            runOnUiThread(() -> btnSend.setEnabled(true));
                        }
                ) {
                    @Override
                    public Map<String, String> getHeaders() {
                        Map<String, String> headers = new HashMap<>();
                        headers.put("Content-Type", "application/json");
                        headers.put("Authorization", "Bearer " + OPENROUTER_API_KEY);
                        headers.put("HTTP-Referer", "https://moviesapp.elkamili.app");
                        headers.put("X-Title", "MoviesApp ELKAMILI");
                        return headers;
                    }
                };

                request.setRetryPolicy(new DefaultRetryPolicy(
                        20000,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

                requestQueue.add(request);

            } catch (Exception e) {
                replaceLastMessage("Assistant", "❌ Error: " + e.getMessage());
                runOnUiThread(() -> btnSend.setEnabled(true));
                Log.e(TAG, "Exception", e);
            }
        });
    }

    private void saveToHistory(String question, String response) {
        AppwriteService.saveChat(this, "moviesappdb", "chats",
                question, response, System.currentTimeMillis(),
                new AppwriteService.ChatCallback() {
                    @Override public void onSuccess() { Log.d(TAG, "Chat saved"); }
                    @Override public void onError(String error) { Log.e(TAG, error); }
                });
    }

    private String cleanMarkdown(String text) {
        return text
                .replaceAll("\\*\\*(.+?)\\*\\*", "$1")   // **gras** → gras
                .replaceAll("\\*(.+?)\\*", "$1")           // *italique* → italique
                .replaceAll("^\\|.+\\|$", "")              // lignes de tableau
                .replaceAll("-{3,}", "")                    // --- séparateurs
                .replaceAll("#{1,6}\\s", "")               // ## titres
                .replaceAll("`(.+?)`", "$1")               // `code`
                .replaceAll("\\n{3,}", "\n\n")             // trop de sauts de ligne
                .trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // BUG FIX : fermeture propre de l'executor pour éviter la fuite mémoire
        if (!executor.isShutdown()) executor.shutdown();
        if (requestQueue != null)  requestQueue.cancelAll(TAG);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.wrap(newBase));
    }

}
