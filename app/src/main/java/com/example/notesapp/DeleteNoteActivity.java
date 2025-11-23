package com.example.notesapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class DeleteNoteActivity extends AppCompatActivity {

    private ListView listViewDelete;
    private Button buttonDelete;
    private final ArrayList<Note> notes = new ArrayList<>();
    private ArrayAdapter<Note> adapter;
    private String storageType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_note);

        storageType = getIntent().getStringExtra("storageType");
        if (storageType == null) {
            storageType = NoteStorage.STORAGE_TYPE_PREFS;
        }

        listViewDelete = findViewById(R.id.listViewDeleteNotes);
        buttonDelete = findViewById(R.id.buttonDeleteNote);

        notes.addAll(NoteStorage.loadNotes(this, storageType));

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_single_choice,
                notes
        );
        listViewDelete.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        listViewDelete.setAdapter(adapter);

        buttonDelete.setOnClickListener(v -> deleteSelectedNote());
    }

    private void deleteSelectedNote() {
        int position = listViewDelete.getCheckedItemPosition();
        if (position == ListView.INVALID_POSITION) {
            Toast.makeText(this, getString(R.string.toast_select_note), Toast.LENGTH_SHORT).show();
            return;
        }

        notes.remove(position);
        NoteStorage.saveNotes(this, storageType, notes);
        adapter.notifyDataSetChanged();

        Toast.makeText(this, getString(R.string.toast_note_deleted), Toast.LENGTH_SHORT).show();
        finish();
    }
}
