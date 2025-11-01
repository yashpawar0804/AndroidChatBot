package com.example.chatbot;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout.LayoutParams;

import org.json.JSONObject;

import java.io.*;
import java.net.*;

public class MainActivity extends AppCompatActivity {

    private EditText userInput;
    private Button sendBtn;
    private LinearLayout chatLayout;
    private ScrollView scrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userInput = findViewById(R.id.userInput);
        sendBtn = findViewById(R.id.sendBtn);
        chatLayout = findViewById(R.id.chatLayout);
        scrollView = findViewById(R.id.scrollView);

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String query = userInput.getText().toString().trim();
                if (!query.isEmpty()) {
                    addMessage(query, true);  // show user message
                    userInput.setText("");
                    new Thread(() -> sendMessageToBackend(query)).start();
                }
            }
        });
    }

    // Function to display messages
    private void addMessage(String message, boolean isUser) {
        runOnUiThread(() -> {
            TextView textView = new TextView(MainActivity.this);
            textView.setText(message);
            textView.setTextSize(16);
            textView.setPadding(20, 10, 20, 10);
            textView.setTextColor(Color.BLACK);

            LayoutParams params = new LayoutParams(
                    LayoutParams.WRAP_CONTENT,
                    LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 10, 0, 10);

            if (isUser) {
                textView.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
                params.gravity = Gravity.END;
            } else {
                textView.setBackgroundResource(android.R.drawable.dialog_holo_dark_frame);
                params.gravity = Gravity.START;
            }

            textView.setLayoutParams(params);
            chatLayout.addView(textView);

            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
        });
    }

    // Function to send query to backend
    private void sendMessageToBackend(String query) {
        try {
            // For emulator: use 10.0.2.2 — for real device: replace with your PC IP (e.g. 192.168.1.100)
            URL url = new URL("http://10.0.2.2:5000/chat");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            JSONObject jsonInput = new JSONObject();
            jsonInput.put("query", query);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "utf-8"));
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }

            JSONObject jsonResponse = new JSONObject(response.toString());
            String botReply = jsonResponse.getString("response");

            addMessage(botReply, false);  // show bot reply

        } catch (Exception e) {
            e.printStackTrace();
            addMessage("Error: " + e.getMessage(), false);
        }
    }
}
