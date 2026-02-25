package com.example.helpingdeaf;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ChatbotActivity extends AppCompatActivity {

    private EditText     etMessage;
    private Button       btnSend;
    private RecyclerView recyclerChat;

    private ChatAdapter       adapter;
    private List<ChatMessage> chatList;

    private final OkHttpClient client = new OkHttpClient();

    // ⚠️ MOVE ALL KEYS TO BuildConfig / secrets.properties BEFORE RELEASE
    private static final String GROQ_API_KEY  = "";
    private static final String GROQ_URL      = "https://api.groq.com/openai/v1/chat/completions";

    // Paste your keys here after completing the setup steps
    private static final String GOOGLE_API_KEY = "";   // from console.cloud.google.com
    private static final String GOOGLE_CX      = ""; // from programmablesearchengine.google.com

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        etMessage    = findViewById(R.id.etMessage);
        btnSend      = findViewById(R.id.btnSend);
        recyclerChat = findViewById(R.id.recyclerChat);

        chatList = new ArrayList<>();
        adapter  = new ChatAdapter(chatList);

        recyclerChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerChat.setAdapter(adapter);

        btnSend.setOnClickListener(v -> {
            String question = etMessage.getText().toString().trim();
            if (question.isEmpty()) return;

            chatList.add(new ChatMessage(question, ChatMessage.TYPE_USER));
            adapter.notifyItemInserted(chatList.size() - 1);
            recyclerChat.scrollToPosition(chatList.size() - 1);

            etMessage.setText("");
            sendToGroq(question);
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Detect if user is asking for a medicine image
    // ─────────────────────────────────────────────────────────────────────────
    private boolean isImageRequest(String message) {
        String lower = message.toLowerCase();

        boolean asksForVisual =
                lower.contains("image")    || lower.contains("photo")   ||
                        lower.contains("picture")  || lower.contains("show")    ||
                        lower.contains("look like")|| lower.contains("what does");

        boolean refersMedicine =
                lower.contains("medicine") || lower.contains("tablet")  ||
                        lower.contains("capsule")  || lower.contains("pill")    ||
                        lower.contains("drug")     || lower.contains("syrup")   ||
                        lower.contains("injection")|| lower.contains("cream")   ||
                        lower.contains("ointment") || lower.contains("drops");

        return asksForVisual && refersMedicine;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 1 — Ask Groq to extract just the medicine name from the message
    // ─────────────────────────────────────────────────────────────────────────
    private void extractMedicineNameAndFetchImage(String userMessage) {
        try {
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content",
                    "Extract only the medicine or drug name from the user message. " +
                            "Reply with ONLY the medicine name, nothing else — no extra words, no punctuation. " +
                            "Example: if user says 'show me image of paracetamol tablet', reply: paracetamol. " +
                            "If no medicine name is found, reply: unknown."
            );

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);

            JSONArray messages = new JSONArray();
            messages.put(systemMsg);
            messages.put(userMsg);

            JSONObject requestJson = new JSONObject();
            requestJson.put("model", "llama-3.3-70b-versatile");
            requestJson.put("messages", messages);
            requestJson.put("temperature", 0.0);
            requestJson.put("max_tokens", 20);

            RequestBody body = RequestBody.create(
                    requestJson.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(GROQ_URL)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + GROQ_API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> addBotMessage(
                            "Could not fetch medicine image. Network error."));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful() || response.body() == null) {
                        runOnUiThread(() -> addBotMessage("Could not identify medicine name."));
                        return;
                    }
                    try {
                        JSONObject obj = new JSONObject(response.body().string());
                        String medicineName = obj.getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content")
                                .trim()
                                .toLowerCase();

                        if (medicineName.equals("unknown") || medicineName.isEmpty()) {
                            runOnUiThread(() -> addBotMessage(
                                    "I couldn't find a medicine name in your message. " +
                                            "Please mention the medicine name clearly."));
                        } else {
                            fetchMedicineImage(medicineName);
                        }
                    } catch (Exception e) {
                        runOnUiThread(() -> addBotMessage("Error identifying medicine name."));
                    }
                }
            });

        } catch (Exception e) {
            addBotMessage("Unexpected error while processing your image request.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Step 2 — Fetch medicine image URL via Google Custom Search API
    //           imageUrl  → loaded into the ImageView via Glide
    //           imageLink → opened in browser when user taps image or link
    // ─────────────────────────────────────────────────────────────────────────
    private void fetchMedicineImage(String medicineName) {
        String query = (medicineName + " medicine tablet").replace(" ", "+");
        String url   = "https://www.googleapis.com/customsearch/v1"
                + "?key="        + GOOGLE_API_KEY
                + "&cx="         + GOOGLE_CX
                + "&q="          + query
                + "&searchType=image"
                + "&num=1"
                + "&safe=active"
                + "&imgType=photo";

        Request request = new Request.Builder().url(url).get().build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> addBotMessage(
                        "Could not fetch image for " + medicineName + ". Network error."));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful() || response.body() == null) {
                    runOnUiThread(() -> addBotMessage(
                            "Image not found for: " + medicineName + "."));
                    return;
                }
                try {
                    JSONObject obj = new JSONObject(response.body().string());

                    if (!obj.has("items")) {
                        runOnUiThread(() -> addBotMessage(
                                "No image found for: " + medicineName +
                                        ". Try using the full medicine name."));
                        return;
                    }

                    JSONObject item = obj.getJSONArray("items").getJSONObject(0);

                    // Direct image URL (shown inside the chat bubble via Glide)
                    String imageUrl  = item.getString("link");

                    // Source page URL (opened in browser when user taps "View full image")
                    String imageLink = item.optString("image", "")
                            .isEmpty()
                            ? imageUrl
                            : item.getJSONObject("image")
                            .optString("contextLink", imageUrl);

                    String caption = "Here is an image of " + medicineName + ". " +
                            "Tap the image or link below to view it in full. " +
                            "See a doctor for personal advice.";

                    runOnUiThread(() -> {
                        chatList.add(new ChatMessage(
                                caption, ChatMessage.TYPE_BOT, imageUrl, imageLink));
                        adapter.notifyItemInserted(chatList.size() - 1);
                        recyclerChat.scrollToPosition(chatList.size() - 1);
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> addBotMessage(
                            "Error loading image for: " + medicineName + "."));
                }
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Regular text query — sent to Groq for a short plain-text answer
    // ─────────────────────────────────────────────────────────────────────────
    private void sendToGroq(String userMessage) {

        // Intercept image requests before calling Groq for text
        if (isImageRequest(userMessage)) {
            extractMedicineNameAndFetchImage(userMessage);
            return;
        }

        try {
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content",
                    "You are a medical information assistant. " +
                            "Provide general educational information only. " +
                            "Do not diagnose, prescribe, or replace a doctor. " +
                            "IMPORTANT: Keep ALL responses under 3 sentences. " +
                            "Use plain text only — no bullet points, no markdown, no bold text, no headers. " +
                            "Only include the single most important piece of information. " +
                            "If medically relevant, end with: 'See a doctor for personal advice.'"
            );

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);

            JSONArray messages = new JSONArray();
            messages.put(systemMsg);
            messages.put(userMsg);

            JSONObject requestJson = new JSONObject();
            requestJson.put("model", "llama-3.3-70b-versatile");
            requestJson.put("messages", messages);
            requestJson.put("temperature", 0.3);
            requestJson.put("max_tokens", 150);

            RequestBody body = RequestBody.create(
                    requestJson.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(GROQ_URL)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + GROQ_API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> addBotMessage("Network error. Please try again."));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = response.body() != null
                            ? response.body().string() : "";

                    if (!response.isSuccessful()) {
                        runOnUiThread(() -> addBotMessage("API error occurred."));
                        return;
                    }

                    try {
                        JSONObject obj = new JSONObject(responseBody);
                        String rawReply = obj.getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content");

                        // Strip markdown formatting
                        String reply = rawReply
                                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                                .replaceAll("\\*(.*?)\\*", "$1")
                                .replaceAll("#{1,6}\\s?", "")
                                .replaceAll("[-•]\\s", "")
                                .replaceAll("\\n{2,}", "\n")
                                .trim();

                        runOnUiThread(() -> addBotMessage(reply));

                    } catch (Exception e) {
                        runOnUiThread(() -> addBotMessage("Error reading response."));
                    }
                }
            });

        } catch (Exception e) {
            addBotMessage("Unexpected error occurred.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helper — add a plain bot text message (no image)
    // ─────────────────────────────────────────────────────────────────────────
    private void addBotMessage(String message) {
        chatList.add(new ChatMessage(message, ChatMessage.TYPE_BOT));
        adapter.notifyItemInserted(chatList.size() - 1);
        recyclerChat.scrollToPosition(chatList.size() - 1);
    }
}