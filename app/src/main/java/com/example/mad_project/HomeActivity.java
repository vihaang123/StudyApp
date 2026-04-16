package com.example.mad_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    private MaterialCardView cardTasks, cardFlashcards, cardNotes;
    private android.widget.ImageButton btnLogout;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sharedPreferences = getSharedPreferences("StudyBuddyPrefs", MODE_PRIVATE);

        cardTasks = findViewById(R.id.cardTasks);
        cardFlashcards = findViewById(R.id.cardFlashcards);
        cardNotes = findViewById(R.id.cardNotes);
        btnLogout = findViewById(R.id.btnLogout);

        cardTasks.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, TaskActivity.class)));
        cardFlashcards.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, FlashcardActivity.class)));
        cardNotes.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, NotesActivity.class)));

        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
        });
    }
}
