package com.example.mad_project;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class NotesActivity extends AppCompatActivity {

    private TextInputEditText etNoteTitle, etNoteContent;
    private MaterialButton btnAddNote;
    private RecyclerView rvNotes;
    private DatabaseHelper dbHelper;
    private List<Note> noteList;
    private NoteAdapter noteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        dbHelper = new DatabaseHelper(this);
        noteList = new ArrayList<>();

        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteContent = findViewById(R.id.etNoteContent);
        btnAddNote = findViewById(R.id.btnAddNote);
        rvNotes = findViewById(R.id.rvNotes);

        btnAddNote.setOnClickListener(v -> {
            String title = etNoteTitle.getText().toString().trim();
            String content = etNoteContent.getText().toString().trim();

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addNote(title, content);
                etNoteTitle.setText("");
                etNoteContent.setText("");
                loadNotes();
            }
        });

        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        loadNotes();
    }

    private void loadNotes() {
        noteList.clear();
        Cursor cursor = dbHelper.getNotes();
        if (cursor.moveToFirst()) {
            do {
                noteList.add(new Note(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE_CONTENT))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        noteAdapter = new NoteAdapter(noteList, note -> {
            dbHelper.deleteNote(note.getId());
            loadNotes();
        });
        rvNotes.setAdapter(noteAdapter);
    }
}
