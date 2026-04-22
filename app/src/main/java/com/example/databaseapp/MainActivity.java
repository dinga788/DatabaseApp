package com.example.databaseapp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private EditText editKey, editValue;
    private Button btnInsert, btnSelect, btnUpdate, btnDelete;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editKey = findViewById(R.id.editTextKey);
        editValue = findViewById(R.id.editTextValue);
        btnInsert = findViewById(R.id.buttonInsert);
        btnSelect = findViewById(R.id.buttonSelect);
        btnUpdate = findViewById(R.id.buttonUpdate);
        btnDelete = findViewById(R.id.buttonDelete);

        dbHelper = new DatabaseHelper(this);
        try {
            dbHelper.createDataBase();
        } catch (IOException e) {
            e.printStackTrace();
        }
        database = dbHelper.openDataBase();

        btnInsert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertData();
            }
        });

        btnSelect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectData();
            }
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateData();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });
    }

    private void insertData() {
        String key = editKey.getText().toString().trim();
        String value = editValue.getText().toString().trim();

        if (key.isEmpty()) {
            showDialog("Ошибка", "Введите ключ", android.R.drawable.ic_dialog_alert);
            return;
        }

        Cursor cursor = database.query("key_value", null, "key = ?", new String[]{key}, null, null, null);
        if (cursor.getCount() > 0) {
            showDialog("Ошибка", "Ключ уже существует!", android.R.drawable.ic_dialog_alert);
            cursor.close();
            return;
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("key", key);
        cv.put("value", value);
        long result = database.insert("key_value", null, cv);
        if (result != -1) {
            Toast.makeText(this, "Добавлено: " + key, Toast.LENGTH_SHORT).show();
        }
    }

    private void selectData() {
        String key = editKey.getText().toString().trim();
        Cursor cursor = database.query("key_value", null, "key = ?", new String[]{key}, null, null, null);
        if (cursor.moveToFirst()) {
            String value = cursor.getString(cursor.getColumnIndexOrThrow("value"));
            editValue.setText(value);
        } else {
            editValue.setText("");
            showDialog("Ошибка", "Ключ не найден!", android.R.drawable.ic_dialog_alert);
        }
        cursor.close();
    }

    private void updateData() {
        String key = editKey.getText().toString().trim();
        String newValue = editValue.getText().toString().trim();

        Cursor cursor = database.query("key_value", null, "key = ?", new String[]{key}, null, null, null);
        if (cursor.getCount() == 0) {
            showDialog("Ошибка", "Ключ не найден!", android.R.drawable.ic_dialog_alert);
            cursor.close();
            return;
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("value", newValue);
        int rows = database.update("key_value", cv, "key = ?", new String[]{key});
        if (rows > 0) {
            showDialog("Успех", "Значение обновлено", android.R.drawable.ic_dialog_info);
        }
    }

    private void confirmDelete() {
        final String key = editKey.getText().toString().trim();

        Cursor cursor = database.query("key_value", null, "key = ?", new String[]{key}, null, null, null);
        if (cursor.getCount() == 0) {
            showDialog("Ошибка", "Ключ не найден!", android.R.drawable.ic_dialog_alert);
            cursor.close();
            return;
        }
        cursor.close();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Подтверждение");
        builder.setMessage("Удалить запись с ключом '" + key + "'?");
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton("Да", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int rows = database.delete("key_value", "key = ?", new String[]{key});
                if (rows > 0) {
                    editValue.setText("");
                    showDialog("Успех", "Запись удалена", android.R.drawable.ic_dialog_info);
                }
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showDialog(String title, String message, int icon) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setIcon(icon);
        builder.setPositiveButton("OK", null);
        builder.show();
    }
}