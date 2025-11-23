package com.example.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerStorage;
    private ListView listViewNotes;
    private Button buttonAddNote;
    private Button buttonDeleteNote;

    private final ArrayList<Note> notes = new ArrayList<>();
    private ArrayAdapter<Note> adapter;

    private String currentStorageType = NoteStorage.STORAGE_TYPE_PREFS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerStorage = findViewById(R.id.spinnerStorage);
        listViewNotes = findViewById(R.id.listViewNotes);
        buttonAddNote = findViewById(R.id.buttonAddNote);
        buttonDeleteNote = findViewById(R.id.buttonDeleteNote);

        // Spinner for storage type
        ArrayAdapter<CharSequence> storageAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.storage_types,
                android.R.layout.simple_spinner_item
        );
        storageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStorage.setAdapter(storageAdapter);

        spinnerStorage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    currentStorageType = NoteStorage.STORAGE_TYPE_PREFS;
                } else {
                    currentStorageType = NoteStorage.STORAGE_TYPE_FILE;
                }
                loadNotes();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, notes);
        listViewNotes.setAdapter(adapter);

        listViewNotes.setOnItemClickListener((parent, view, position, id) -> {
            Note note = notes.get(position);
            Toast.makeText(MainActivity.this,
                    note.getName() + ": " + note.getContent(),
                    Toast.LENGTH_SHORT).show();
        });

        // Buttons do the same as menu items (for safety)
        buttonAddNote.setOnClickListener(v -> openAddNote());
        buttonDeleteNote.setOnClickListener(v -> openDeleteNote());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        notes.clear();
        notes.addAll(NoteStorage.loadNotes(this, currentStorageType));
        adapter.notifyDataSetChanged();
    }

    private void openAddNote() {
        Intent intent = new Intent(this, AddNoteActivity.class);
        intent.putExtra("storageType", currentStorageType);
        startActivity(intent);
    }

    private void openDeleteNote() {
        // Optional: if no notes, show toast instead of opening screen
        if (notes.isEmpty()) {
            Toast.makeText(this,
                    "No notes to delete.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, DeleteNoteActivity.class);
        intent.putExtra("storageType", currentStorageType);
        startActivity(intent);
    }

    // Options menu (for assignment requirement)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    // Handle menu selection
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_add_note) {
            openAddNote();
            return true;
        } else if (id == R.id.menu_delete_note) {
            openDeleteNote();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
