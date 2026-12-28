package com.noteku.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int COLOR_BACKGROUND = Color.rgb(244, 245, 249);
    private static final int COLOR_PRIMARY = Color.rgb(91, 78, 190);
    private static final int COLOR_TEXT = Color.rgb(35, 38, 48);
    private static final int COLOR_MUTED = Color.rgb(117, 122, 136);

    private NotesDatabase database;
    private final ArrayList<Note> notes = new ArrayList<Note>();
    private NotesAdapter adapter;
    private EditText searchInput;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        database = new NotesDatabase(this);
        buildScreen();
        loadNotes("");
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BACKGROUND);
        root.setPadding(dp(18), dp(18), dp(18), dp(8));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);

        TextView appTitle = new TextView(this);
        appTitle.setText("Noteku");
        appTitle.setTextColor(COLOR_TEXT);
        appTitle.setTextSize(28);
        appTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        TextView subtitle = new TextView(this);
        subtitle.setText("Catatan sederhana, tersimpan di perangkat");
        subtitle.setTextColor(COLOR_MUTED);
        subtitle.setTextSize(12);

        titles.addView(appTitle);
        titles.addView(subtitle);

        TextView addButton = new TextView(this);
        addButton.setText("+ Catatan");
        addButton.setTextColor(Color.WHITE);
        addButton.setTextSize(14);
        addButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        addButton.setGravity(Gravity.CENTER);
        addButton.setPadding(dp(15), dp(11), dp(15), dp(11));
        addButton.setBackground(roundBackground(COLOR_PRIMARY, dp(12), 0));
        addButton.setContentDescription("Buat catatan baru");
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showNoteDialog(null);
            }
        });

        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        header.addView(addButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(header);

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(15);
        searchInput.setTextColor(COLOR_TEXT);
        searchInput.setHintTextColor(COLOR_MUTED);
        searchInput.setHint("Cari catatan...");
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setPadding(dp(14), dp(10), dp(14), dp(10));
        searchInput.setBackground(roundBackground(Color.WHITE, dp(12), Color.rgb(229, 231, 238)));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        searchParams.topMargin = dp(18);
        searchParams.bottomMargin = dp(12);
        root.addView(searchInput, searchParams);

        FrameLayout listFrame = new FrameLayout(this);
        LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);

        ListView listView = new ListView(this);
        listView.setDivider(null);
        listView.setDividerHeight(dp(8));
        listView.setSelector(android.R.color.transparent);
        listView.setCacheColorHint(Color.TRANSPARENT);
        adapter = new NotesAdapter();
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < notes.size()) {
                showNoteDialog(notes.get(position));
            }
        });
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < notes.size()) {
                confirmDelete(notes.get(position));
            }
            return true;
        });

        emptyView = new TextView(this);
        emptyView.setText("Belum ada catatan.\nTekan + Catatan untuk mulai.");
        emptyView.setTextColor(COLOR_MUTED);
        emptyView.setTextSize(15);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(dp(24), dp(24), dp(24), dp(24));

        listFrame.addView(listView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        listFrame.addView(emptyView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        listView.setEmptyView(emptyView);
        root.addView(listFrame, frameParams);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadNotes(s == null ? "" : s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        setContentView(root);
    }

    private void loadNotes(String query) {
        notes.clear();
        notes.addAll(database.getNotes(query));
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (emptyView != null && query != null && query.trim().length() > 0) {
            emptyView.setText("Tidak ada catatan yang cocok.");
        } else if (emptyView != null) {
            emptyView.setText("Belum ada catatan.\nTekan + Catatan untuk mulai.");
        }
    }

    private void showNoteDialog(final Note note) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(4), dp(8), dp(4), dp(4));

        final EditText titleInput = new EditText(this);
        titleInput.setSingleLine(true);
        titleInput.setTextSize(16);
        titleInput.setHint("Judul");
        titleInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        form.addView(titleInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        final EditText contentInput = new EditText(this);
        contentInput.setTextSize(15);
        contentInput.setGravity(Gravity.TOP);
        contentInput.setHint("Tulis catatan di sini...");
        contentInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        contentInput.setMinLines(6);
        contentInput.setSingleLine(false);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(170));
        contentParams.topMargin = dp(8);
        form.addView(contentInput, contentParams);

        if (note != null) {
            titleInput.setText(note.title);
            contentInput.setText(note.content);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(note == null ? "Catatan baru" : "Edit catatan")
                .setView(form)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", null);

        if (note != null) {
            builder.setNeutralButton("Hapus", null);
        }

        final AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            Button saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            saveButton.setOnClickListener(v -> {
                String title = titleInput.getText().toString().trim();
                String content = contentInput.getText().toString().trim();

                if (title.length() == 0 && content.length() == 0) {
                    Toast.makeText(MainActivity.this,
                            "Isi judul atau catatan terlebih dahulu.", Toast.LENGTH_SHORT).show();
                    return;
                }

                database.saveNote(note == null ? -1 : note.id, title, content);
                String currentQuery = searchInput == null ? "" : searchInput.getText().toString();
                loadNotes(currentQuery);
                dialog.dismiss();
            });

            if (note != null) {
                Button deleteButton = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
                deleteButton.setOnClickListener(v -> {
                    dialog.dismiss();
                    confirmDelete(note);
                });
            }
        });
        dialog.getWindow();
        dialog.show();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
    }

    private void confirmDelete(final Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus catatan?")
                .setMessage("Catatan ini akan dihapus dari perangkat.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {
                    database.deleteNote(note.id);
                    String currentQuery = searchInput == null ? "" : searchInput.getText().toString();
                    loadNotes(currentQuery);
                    Toast.makeText(MainActivity.this, "Catatan dihapus.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private GradientDrawable roundBackground(int color, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeColor != 0) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class Note {
        final long id;
        final String title;
        final String content;
        final long updatedAt;

        Note(long id, String title, String content, long updatedAt) {
            this.id = id;
            this.title = title == null ? "" : title;
            this.content = content == null ? "" : content;
            this.updatedAt = updatedAt;
        }
    }

    private class NotesAdapter extends BaseAdapter {
        @Override public int getCount() { return notes.size(); }
        @Override public Object getItem(int position) { return notes.get(position); }
        @Override public long getItemId(int position) { return notes.get(position).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            RowHolder holder;
            LinearLayout wrapper;
            if (convertView == null) {
                wrapper = new LinearLayout(MainActivity.this);
                wrapper.setOrientation(LinearLayout.VERTICAL);
                wrapper.setPadding(dp(2), dp(2), dp(2), dp(2));

                LinearLayout card = new LinearLayout(MainActivity.this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(16), dp(13), dp(16), dp(13));
                card.setBackground(roundBackground(Color.WHITE, dp(12), Color.rgb(232, 234, 241)));

                TextView titleView = new TextView(MainActivity.this);
                titleView.setTextColor(COLOR_TEXT);
                titleView.setTextSize(16);
                titleView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                titleView.setMaxLines(1);

                TextView contentView = new TextView(MainActivity.this);
                contentView.setTextColor(COLOR_MUTED);
                contentView.setTextSize(13);
                contentView.setMaxLines(2);

                TextView dateView = new TextView(MainActivity.this);
                dateView.setTextColor(COLOR_MUTED);
                dateView.setTextSize(11);
                dateView.setGravity(Gravity.RIGHT);

                card.addView(titleView);
                card.addView(contentView, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dateParams.topMargin = dp(7);
                card.addView(dateView, dateParams);
                wrapper.addView(card);
                holder = new RowHolder(titleView, contentView, dateView);
                wrapper.setTag(holder);
            } else {
                wrapper = (LinearLayout) convertView;
                holder = (RowHolder) wrapper.getTag();
            }

            Note note = notes.get(position);
            holder.title.setText(note.title.length() == 0 ? "Tanpa judul" : note.title);
            holder.content.setText(note.content);
            holder.date.setText(new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                    .format(new Date(note.updatedAt)));
            return wrapper;
        }
    }

    private static class RowHolder {
        final TextView title;
        final TextView content;
        final TextView date;

        RowHolder(TextView title, TextView content, TextView date) {
            this.title = title;
            this.content = content;
            this.date = date;
        }
    }

    private static class NotesDatabase extends SQLiteOpenHelper {
        private static final String DATABASE_NAME = "noteku.db";
        private static final int DATABASE_VERSION = 1;

        NotesDatabase(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE notes ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "title TEXT NOT NULL, "
                    + "content TEXT NOT NULL, "
                    + "updated_at INTEGER NOT NULL)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // Future database migrations belong here.
        }

        synchronized ArrayList<Note> getNotes(String query) {
            ArrayList<Note> result = new ArrayList<Note>();
            SQLiteDatabase db = getReadableDatabase();
            Cursor cursor;
            String trimmed = query == null ? "" : query.trim();
            if (trimmed.length() == 0) {
                cursor = db.query("notes",
                        new String[]{"id", "title", "content", "updated_at"},
                        null, null, null, null, "updated_at DESC");
            } else {
                String pattern = "%" + trimmed + "%";
                cursor = db.query("notes",
                        new String[]{"id", "title", "content", "updated_at"},
                        "title LIKE ? OR content LIKE ?",
                        new String[]{pattern, pattern}, null, null, "updated_at DESC");
            }

            try {
                while (cursor.moveToNext()) {
                    result.add(new Note(
                            cursor.getLong(0),
                            cursor.getString(1),
                            cursor.getString(2),
                            cursor.getLong(3)));
                }
            } finally {
                cursor.close();
            }
            return result;
        }

        synchronized void saveNote(long id, String title, String content) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", title);
            values.put("content", content);
            values.put("updated_at", System.currentTimeMillis());

            if (id < 0) {
                db.insert("notes", null, values);
            } else {
                db.update("notes", values, "id = ?", new String[]{String.valueOf(id)});
            }
        }

        synchronized void deleteNote(long id) {
            getWritableDatabase().delete("notes", "id = ?", new String[]{String.valueOf(id)});
        }
    }
}
