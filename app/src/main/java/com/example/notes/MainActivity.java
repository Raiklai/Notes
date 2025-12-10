package com.example.notes;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ListView listViewNotes;
    private EditText etText;
    private EditText etDate;
    private EditText etMaxLength;
    private TextView tvMaxLengthInfo;
    private EditText etDateFrom;
    private EditText etDateTo;
    private TextView tvCount;
    private Button btnAdd;
    private Button btnSaveMaxLength;
    private Button btnFilter;
    private Button btnShowAll;
    private Button btnSortDateAsc;
    private Button btnSortDateDesc;
    private DBHelper dbHelper;
    private SQLiteDatabase db;
    private SimpleCursorAdapter adapter;

    private String currentOrderBy = DBHelper.COL_DATE + " DESC";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();
        initViews();
        initListView();
        loadMaxLength();
        loadAllNotes();
        setupListeners();
    }

    private void initViews() {
        listViewNotes = findViewById(R.id.listViewNotes);
        etText = findViewById(R.id.etText);
        etDate = findViewById(R.id.etDate);
        etMaxLength = findViewById(R.id.etMaxLength);
        tvMaxLengthInfo = findViewById(R.id.tvMaxLengthInfo);
        etDateFrom = findViewById(R.id.etDateFrom);
        etDateTo = findViewById(R.id.etDateTo);
        tvCount = findViewById(R.id.tvCount);
        btnAdd = findViewById(R.id.btnAdd);
        btnSaveMaxLength = findViewById(R.id.btnSaveMaxLength);
        btnFilter = findViewById(R.id.btnFilter);
        btnShowAll = findViewById(R.id.btnShowAll);
        btnSortDateAsc = findViewById(R.id.btnSortDateAsc);
        btnSortDateDesc = findViewById(R.id.btnSortDateDesc);
    }
    private void initListView() {
        String[] from = {
                DBHelper.COL_NUMBER,
                DBHelper.COL_TEXT,
                DBHelper.COL_DATE
        };
        int[] to = {
                R.id.tvNumber,
                R.id.tvText,
                R.id.tvDate
        };
        adapter = new SimpleCursorAdapter(this, R.layout.item_note,null, from, to,0);
        listViewNotes.setAdapter(adapter);
        listViewNotes.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteDialog(id);
            return true;
        });
    }
    private void showDeleteDialog(long rowId) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Удалить заметку")
                .setMessage("Вы уверены, что хотите удалить эту заметку?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    deleteNote(rowId);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
    private void deleteNote(long rowId) {
        db.delete(DBHelper.TABLE_NOTES, DBHelper.COL_ID + "=?", new String[]{String.valueOf(rowId)});
        loadAllNotes();
        Toast.makeText(this, "Заметка удалена", Toast.LENGTH_SHORT).show();
    }

    private void setupListeners() {
        btnAdd.setOnClickListener(v -> addNote());
        btnSaveMaxLength.setOnClickListener(v -> saveMaxLength());
        btnShowAll.setOnClickListener(v -> {loadAllNotes(); Toast.makeText(this, "Показаны все записи", Toast.LENGTH_SHORT).show();});
        btnFilter.setOnClickListener(v -> filterByDateInterval());
        btnSortDateAsc.setOnClickListener(v -> {currentOrderBy = DBHelper.COL_DATE + " ASC"; loadAllNotes();});
        btnSortDateDesc.setOnClickListener(v -> {currentOrderBy = DBHelper.COL_DATE + " DESC"; loadAllNotes();});
    }

    private void loadMaxLength() {
        Cursor c = db.query(
                DBHelper.TABLE_SETTINGS,
                new String[]{DBHelper.COL_MAX_LENGTH},
                DBHelper.COL_SETTING_ID + "=?",
                new String[]{"1"},
                null, null, null
        );
        int maxLen = 0;
        if (c.moveToFirst()) maxLen = c.getInt(0);
        c.close();
        if (maxLen > 0) tvMaxLengthInfo.setText("Максимальная длина: " + maxLen);
        else tvMaxLengthInfo.setText("Максимальная длина: не задана");
    }

    private int getCurrentMaxLength() {
        Cursor c = db.query(
                DBHelper.TABLE_SETTINGS,
                new String[]{DBHelper.COL_MAX_LENGTH},
                DBHelper.COL_SETTING_ID + "=?",
                new String[]{"1"},
                null, null, null
        );
        int maxLen = 0;
        if (c.moveToFirst()) maxLen = c.getInt(0);
        c.close();
        return maxLen;
    }

    private void saveMaxLength() {
        String text = etMaxLength.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            Toast.makeText(this, "Введите длину", Toast.LENGTH_SHORT).show();
            return;
        }

        int len;
        try {
            len = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректное число", Toast.LENGTH_SHORT).show();
            return;
        }

        db.execSQL("INSERT OR REPLACE INTO " + DBHelper.TABLE_SETTINGS +
                        " (" + DBHelper.COL_SETTING_ID + ", " + DBHelper.COL_MAX_LENGTH + ") VALUES (1, ?);",
                new Object[]{len});

        loadMaxLength();
        Toast.makeText(this, "Параметр сохранён", Toast.LENGTH_SHORT).show();
    }

    private void addNote() {
        String noteText = etText.getText().toString().trim();
        String noteDate = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(noteText) || TextUtils.isEmpty(noteDate)) {
            Toast.makeText(this, "Введите текст и дату", Toast.LENGTH_SHORT).show();
            return;
        }

        int maxLen = getCurrentMaxLength();
        if (maxLen > 0 && noteText.length() > maxLen) {
            Toast.makeText(this,
                    "Текст длиннее максимальной длины (" + maxLen + " символов)",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int nextNumber = getNextNumber();

        db.execSQL("INSERT INTO " + DBHelper.TABLE_NOTES +
                        " (" + DBHelper.COL_NUMBER + ", " + DBHelper.COL_TEXT + ", " + DBHelper.COL_DATE + ") " +
                        "VALUES (?, ?, ?);",
                new Object[]{nextNumber, noteText, noteDate});

        etText.setText("");
        etDate.setText("");

        loadAllNotes();
    }

    private int getNextNumber() {
        Cursor c = db.rawQuery("SELECT MAX(" + DBHelper.COL_NUMBER + ") FROM " +
                DBHelper.TABLE_NOTES, null);
        int next = 1;
        if (c.moveToFirst()) {
            int max = c.getInt(0);
            if (max > 0) next = max + 1;
        }
        c.close();
        return next;
    }

    private void loadAllNotes() {
        Cursor c = db.query(DBHelper.TABLE_NOTES, null, null, null, null, null, currentOrderBy);
        adapter.changeCursor(c);
        updateCountFromCursor(c);
    }

    private void updateCountFromCursor(Cursor c) {
        if (c != null) {
            int count = c.getCount();
            tvCount.setText("Всего записей: " + count);
        } else tvCount.setText("Всего записей: 0");
    }

    private void filterByDateInterval() {
        String from = etDateFrom.getText().toString().trim();
        String to = etDateTo.getText().toString().trim();

        if (TextUtils.isEmpty(from) || TextUtils.isEmpty(to)) {
            Toast.makeText(this, "Введите обе границы интервала", Toast.LENGTH_SHORT).show();
            return;
        }

        String selection = DBHelper.COL_DATE + " >= ? AND " + DBHelper.COL_DATE + " <= ?";
        String[] args = new String[]{from, to};

        Cursor c = db.query(DBHelper.TABLE_NOTES, null, selection, args, null, null, currentOrderBy);
        adapter.changeCursor(c);
        updateCountFromCursor(c);
        Toast.makeText(this, "Показаны записи в интервале", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Cursor c = adapter.getCursor();
        if (c != null && !c.isClosed()) c.close();
        db.close();
    }
}