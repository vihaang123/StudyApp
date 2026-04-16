package com.example.mad_project;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class FlashcardActivity extends AppCompatActivity {

    private TextInputEditText etQuestion, etAnswer;
    private MaterialButton btnAddCard, btnPrev, btnNext;
    private MaterialCardView cvFlashcard;
    private TextView tvCardContent;
    private DatabaseHelper dbHelper;
    private List<Flashcard> flashcardList;
    private int currentIndex = -1;
    private boolean isShowingQuestion = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard);

        dbHelper = new DatabaseHelper(this);
        flashcardList = new ArrayList<>();

        etQuestion = findViewById(R.id.etQuestion);
        etAnswer = findViewById(R.id.etAnswer);
        btnAddCard = findViewById(R.id.btnAddCard);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        cvFlashcard = findViewById(R.id.cvFlashcard);
        tvCardContent = findViewById(R.id.tvCardContent);

        loadFlashcards();

        btnAddCard.setOnClickListener(v -> {
            String q = etQuestion.getText().toString().trim();
            String a = etAnswer.getText().toString().trim();
            if (q.isEmpty() || a.isEmpty()) {
                Toast.makeText(this, "Enter both question and answer", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addFlashcard(q, a);
                etQuestion.setText("");
                etAnswer.setText("");
                loadFlashcards();
            }
        });

        cvFlashcard.setOnClickListener(v -> {
            if (currentIndex != -1) {
                isShowingQuestion = !isShowingQuestion;
                updateCardDisplay();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentIndex < flashcardList.size() - 1) {
                currentIndex++;
                isShowingQuestion = true;
                updateCardDisplay();
            }
        });

        btnPrev.setOnClickListener(v -> {
            if (currentIndex > 0) {
                currentIndex--;
                isShowingQuestion = true;
                updateCardDisplay();
            }
        });
    }

    private void loadFlashcards() {
        flashcardList.clear();
        Cursor cursor = dbHelper.getFlashcards();
        if (cursor.moveToFirst()) {
            do {
                flashcardList.add(new Flashcard(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CARD_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CARD_QUESTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CARD_ANSWER))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        if (!flashcardList.isEmpty()) {
            if (currentIndex == -1) currentIndex = 0;
            updateCardDisplay();
        } else {
            tvCardContent.setText("Add a flashcard to begin!");
        }
    }

    private void updateCardDisplay() {
        if (currentIndex >= 0 && currentIndex < flashcardList.size()) {
            Flashcard current = flashcardList.get(currentIndex);
            tvCardContent.setText(isShowingQuestion ? current.getQuestion() : current.getAnswer());
        }
    }
}
