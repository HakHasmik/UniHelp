package hasmik.hakobyan.unihelp;

import static android.view.View.GONE;

import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.load.model.Model;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.ai.client.generativeai.type.GenerationConfig;
import com.google.ai.client.generativeai.type.RequestOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ChatActivity extends AppCompatActivity {
    List<Message> messages;
    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    ImageView sendButton;
    EditText messageEditText;
    ChipGroup chipGroup;
    private final String GEMINI_API_KEY = "AIzaSyDINTzKXuMoytXaOanoYkwqqM_iCdbl93s";
    private GenerativeModelFutures model;
    HorizontalScrollView suggestionsScroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.toolbar).setOnClickListener(v->finish());

        // 1. Создаем системную инструкцию
        setupGemini();suggestionsScroll = findViewById(R.id.suggestionsScroll);
        messages = new ArrayList<>();
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatAdapter = new ChatAdapter(messages);
        chatRecyclerView.setAdapter(chatAdapter);
        sendButton = findViewById(R.id.sendButton);
        messageEditText = findViewById(R.id.messageEditText);
        ChipGroup chipGroup = findViewById(R.id.chipGroup);
        setupRandomQuestions(chipGroup);




        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userText = messageEditText.getText().toString().trim();
                if (!userText.isEmpty()) {
                    messageEditText.setText("");
                    Message newMessage = new Message(userText, true); // true, потому что это человек
                    messages.add(newMessage);
                    chatAdapter.notifyItemInserted(messages.size() - 1);
                    chatRecyclerView.scrollToPosition(messages.size() - 1);
                    askGemini(userText);
                }
                if (!messages.isEmpty()){
                    suggestionsScroll.setVisibility(View.GONE);                }

            }

        });

        if (!messages.isEmpty()){
            suggestionsScroll.setVisibility(View.GONE);
        }


    }
    public void setupRandomQuestions(ChipGroup chipGroup) {
        String[] allQuestions = {
                "How do I choose the right city to live in?",
                "What should I do if I have too many interests and can't pick just one?",
                "Is it common for students to change their major during the first year?",
                "Should I choose a career based on my hobbies or my strongest school subjects?",
                "How do I manage my time effectively as a freshman?",
                "Is it better to follow a high-paying career or one that I am passionate about?",
                "What skills are most valuable in the modern job market?",
                "How do I know if a university's environment fits my personality?",
                "What are the pros and cons of studying abroad?"
        };

        // Convert to list and shuffle
        List<String> questionList = Arrays.asList(allQuestions);
        Collections.shuffle(questionList);

        // Pick the first 5 and add them as Chips
        chipGroup.removeAllViews(); // Clear old questions
        for (int i = 0; i < 3; i++) {
            Chip chip = new Chip(this);
            chip.setText(questionList.get(i));
            chip.setClickable(true);
            chip.setCheckable(false);
            chip.setChipBackgroundColorResource(R.color.light_blue);
            chip.setChipStrokeColorResource(R.color.it);
            chip.setChipStrokeWidth(2.0f);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP,22);
            float paddingPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 36, getResources().getDisplayMetrics());

            chip.setChipStartPadding(paddingPx);
            chip.setChipEndPadding(paddingPx);
            // When a user clicks a chip, it can be sent to the chat
            chip.setOnClickListener(v -> {
                String selectedQuestion = chip.getText().toString();
                Message newMessage = new Message(selectedQuestion, true); // true, потому что это человек
                messages.add(newMessage);
                chatAdapter.notifyItemInserted(messages.size() - 1);
                chatRecyclerView.scrollToPosition(messages.size() - 1);
                askGemini(selectedQuestion);
            });

            chipGroup.addView(chip);
        }
    }

    private void setupGemini() {
        // 1. Системная инструкция
        Content systemInstruction = new Content.Builder()
                .addText("You are the official AI Counselor for the 'UniHelp' app. " +
                        "Your mission is ONLY to assist students with career choices, " +
                        "university selection, and education-related advice. " +
                        "CRITICAL RULE: If a user asks a question that is NOT related to " +
                        "professions, universities, or education (for example: cooking, " +
                        "video games, general history, or homework in unrelated subjects), " +
                        "you MUST politely decline to answer. " +
                        "Response for off-topic: 'I am here to help you with your future career " +
                        "and university choices. Please ask me something related to education!'").build();

        // 2. Конфигурация (используем пустой билд, если не нужны спец. настройки)
        GenerationConfig config = new GenerationConfig.Builder()
                .build();

        // 3. ВАЖНО: Создаем пустой объект RequestOptions вместо null
        // В некоторых версиях SDK это RequestOptions(null, null) или просто new RequestOptions()
        RequestOptions requestOptions = new RequestOptions();

        // 4. Сборка модели (передаем созданный requestOptions вместо null)
        GenerativeModel baseModel = new GenerativeModel(
                "gemini-3-flash-preview",
                GEMINI_API_KEY,
                config,
                new ArrayList<>(), // Вместо null для safetySettings передаем пустой список
                requestOptions,    // Теперь это не null!
                null,              // tools
                null,              // toolConfig
                systemInstruction
        );

        model = GenerativeModelFutures.from(baseModel);
    }

    private void askGemini(String userText) {
        if (!messages.isEmpty()){
            suggestionsScroll.setVisibility(View.GONE);
        }

        Content content = new Content.Builder().addText(userText).build();
        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String botText = result.getText();

                // Обновляем UI (обязательно в основном потоке!)
                runOnUiThread(() -> {
                    messages.add(new Message(botText, false)); // false = бот
                    chatAdapter.notifyItemInserted(messages.size() - 1);
                    chatRecyclerView.scrollToPosition(messages.size() - 1);
                });
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    // This will show the EXACT reason for the error
                    Toast.makeText(ChatActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    android.util.Log.e("GEMINI_ERROR", "Details: ", t);
                });
            }
        }, ContextCompat.getMainExecutor(this));
    }
}