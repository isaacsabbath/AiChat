package com.example.aichat;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.Firebase;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    EditText message;
    Button button;
    ChatAdapter adapter;
    List<ChatMessage> chatMessages;

    GenerativeModelFutures model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        GenerativeModel ai = FirebaseAI.getInstance(GenerativeBackend.googleAI())
                .generativeModel("gemini-3-flash-preview");
        model = GenerativeModelFutures.from(ai);

        message = findViewById(R.id.message);
        button = findViewById(R.id.btn_send);
        recyclerView = findViewById(R.id.rv_chat);

        chatMessages = new ArrayList<>();
        adapter = new ChatAdapter(chatMessages);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userprompt = message.getText().toString();
                if(!userprompt.isEmpty()){
                    sendMessage(userprompt);
                }
            }
        });
    }

    private void sendMessage(String userprompt) {
        chatMessages.add(new ChatMessage(userprompt, true));
        adapter.notifyItemInserted(chatMessages.size()-1);
        recyclerView.scrollToPosition(chatMessages.size()-1);
        message.setText("");

        Content content = new Content.Builder().addText(userprompt).build();
        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String resultText = result.getText();

                runOnUiThread(() -> {
                    chatMessages.add(new ChatMessage(resultText, false));
                    adapter.notifyItemInserted(chatMessages.size()-1);
                    recyclerView.scrollToPosition(chatMessages.size()-1);
                });
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    chatMessages.add(new ChatMessage("Error: " + t.getMessage(), false));
                    adapter.notifyItemInserted(chatMessages.size()-1);
                });
            }
        }, this.getMainExecutor());
    }
}
