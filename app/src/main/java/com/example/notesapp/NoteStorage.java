package com.example.notesapp;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Map;

public class NoteStorage {

    public static final String STORAGE_TYPE_PREFS = "PREFS";
    public static final String STORAGE_TYPE_FILE = "FILE";

    private static final String PREFS_NAME = "notes_prefs";
    private static final String FILE_NAME = "notes_file.txt";

    // Public methods

    public static ArrayList<Note> loadNotes(Context context, String storageType) {
        if (STORAGE_TYPE_FILE.equals(storageType)) {
            return loadFromFile(context);
        } else {
            return loadFromPrefs(context);
        }
    }

    public static void saveNotes(Context context, String storageType, ArrayList<Note> notes) {
        if (STORAGE_TYPE_FILE.equals(storageType)) {
            saveToFile(context, notes);
        } else {
            saveToPrefs(context, notes);
        }
    }

    // ----- SharedPreferences -----

    private static ArrayList<Note> loadFromPrefs(Context ctx) {
        ArrayList<Note> result = new ArrayList<>();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Map<String, ?> allEntries = prefs.getAll();

        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String) {
                String name = entry.getKey();
                String content = (String) value;
                result.add(new Note(name, content));
            }
        }
        return result;
    }

    private static void saveToPrefs(Context ctx, ArrayList<Note> notes) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        for (Note note : notes) {
            editor.putString(note.getName(), note.getContent());
        }
        editor.apply();
    }

    // ----- File storage -----

    private static ArrayList<Note> loadFromFile(Context ctx) {
        ArrayList<Note> result = new ArrayList<>();
        try {
            InputStream is = ctx.openFileInput(FILE_NAME);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    String name = parts[0];
                    String content = parts[1];
                    result.add(new Note(name, content));
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            // file not created yet – ignore
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    private static void saveToFile(Context ctx, ArrayList<Note> notes) {
        try {
            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(ctx.openFileOutput(FILE_NAME, Context.MODE_PRIVATE))
            );
            for (Note note : notes) {
                String safeName = note.getName().replace("|", " ");
                String safeContent = note.getContent()
                        .replace("|", " ")
                        .replace("\n", " ");
                writer.write(safeName + "|" + safeContent);
                writer.newLine();
            }
            writer.flush();
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
