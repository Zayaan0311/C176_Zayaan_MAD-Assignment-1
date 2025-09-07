package com.c176_zayaan.madassignment1;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import com.c176_zayaan.madassignment1.room.QueryResponseEntity;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.c176_zayaan.madassignment1.room.QueryResponseRepository;

import java.util.ArrayList;
import java.util.Locale;

import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;

    private EditText promptEditText;
    private ImageButton micButton;
    private MaterialButton submitPromptButton;
    private MaterialButton clearHistoryButton;
    private RecyclerView recyclerView;
    private QueryResponseAdapter adapter;

    private GenerativeModel generativeModel;
    private SharedPreferences sharedPreferences;

    private QueryResponseRepository repository;

    private ActivityResultLauncher<Intent> speechRecognizerLauncher;

    private QueryResponseEntity currentProcessingEntity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setContentView(R.layout.activity_main);

        promptEditText = findViewById(R.id.promptEditText);
        micButton = findViewById(R.id.micButton);
        submitPromptButton = findViewById(R.id.sendButton);
        clearHistoryButton = findViewById(R.id.clearHistoryButton);
        recyclerView = findViewById(R.id.recyclerView);

        adapter = new QueryResponseAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        generativeModel = new GenerativeModel("gemini-2.0-flash", BuildConfig.API_KEY);

        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        repository = new QueryResponseRepository(getApplication());

        String lastPrompt = sharedPreferences.getString("last_prompt", "");
        promptEditText.setText(lastPrompt);

        repository.getAllResponses().observe(this, entities -> {
            adapter.dataList.clear();
            for (QueryResponseEntity entity : entities) {
                adapter.dataList.add(new QueryResponse(entity.getQuery(), entity.getResponse()));
            }
            adapter.notifyDataSetChanged();

            if (!adapter.dataList.isEmpty()) {
                recyclerView.scrollToPosition(adapter.dataList.size() - 1);
            }
        });

        micButton.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO_PERMISSION);
            } else {
                startVoiceInput();
            }
        });

        submitPromptButton.setOnClickListener(v -> {
            String prompt = promptEditText.getText().toString().trim();
            promptEditText.setError(null);

            if (prompt.isEmpty()) {
                promptEditText.setError(getString(R.string.field_cannot_be_empty));
                return;
            }

            sharedPreferences.edit().putString("last_prompt", prompt).apply();

            currentProcessingEntity = new QueryResponseEntity(prompt, getString(R.string.processing));
            long insertedId = repository.insert(currentProcessingEntity);
            currentProcessingEntity.setId((int) insertedId);

            adapter.addItem(new QueryResponse(currentProcessingEntity.getQuery(), currentProcessingEntity.getResponse()));
            recyclerView.scrollToPosition(adapter.getItemCount() - 1);

            generativeModel.generateContent(prompt, new Continuation<>() {
                @NonNull
                @Override
                public CoroutineContext getContext() {
                    return EmptyCoroutineContext.INSTANCE;
                }

                @Override
                public void resumeWith(@NonNull Object o) {
                    GenerateContentResponse response = (GenerateContentResponse) o;
                    String responseString = response.getText();
                    assert responseString != null;
                    Log.d("Response", responseString);

                    runOnUiThread(() -> {
                        currentProcessingEntity.setResponse(responseString);
                        repository.update(currentProcessingEntity);

                        int lastIndex = adapter.getItemCount() - 1;
                        adapter.replaceItem(lastIndex, new QueryResponse(currentProcessingEntity.getQuery(), responseString));
                    });
                }
            });
        });

        clearHistoryButton.setOnClickListener(v -> showClearHistoryConfirmation());

        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            promptEditText.setText(matches.get(0));
                        }
                    }
                }
        );
    }

    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your query");

        try {
            speechRecognizerLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Speech recognition not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }

    private void showClearHistoryConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Chat History")
                .setMessage("Are you sure you want to clear the chat history? This action cannot be undone.")
                .setPositiveButton("Yes", (dialog, which) -> {
                    adapter.dataList.clear();
                    adapter.notifyDataSetChanged();
                    repository.clearAll();
                    Toast.makeText(this, "Chat history cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startVoiceInput();
            } else {
                Toast.makeText(this,
                        "Permission denied to record audio",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}
