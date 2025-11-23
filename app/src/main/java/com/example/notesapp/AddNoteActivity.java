package com.example.notesapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AddNoteActivity extends AppCompatActivity {

    private EditText editTextName;
    private EditText editTextContent;
    private String storageType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        storageType = getIntent().getStringExtra("storageType");
        if (storageType == null) {
            storageType = NoteStorage.STORAGE_TYPE_PREFS;
        }

        editTextName = findViewById(R.id.editTextNoteName);
        editTextContent = findViewById(R.id.editTextNoteContent);
        Button buttonSave = findViewById(R.id.buttonSaveNote);

        buttonSave.setOnClickListener(v -> saveNote());
    }

    private void saveNote() {
        String name = editTextName.getText().toString().trim();
        String content = editTextContent.getText().toString().trim();

        if (name.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<Note> notes = NoteStorage.loadNotes(this, storageType);
        notes.add(new Note(name, content));
        NoteStorage.saveNotes(this, storageType, notes);

        Toast.makeText(this, getString(R.string.toast_note_saved), Toast.LENGTH_SHORT).show();
        finish();
    }
}
