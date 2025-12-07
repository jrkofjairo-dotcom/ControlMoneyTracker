package com.example.controlmoneytracker;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class CategoriesActivity extends AppCompatActivity {

    EditText etCatName, etCatType, etCatIcon;
    Button btnAddCat;
    LocalDB db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        db = new LocalDB(this);

        etCatName = findViewById(R.id.etCatName);
        etCatType = findViewById(R.id.etCatType);
        etCatIcon = findViewById(R.id.etCatIcon);
        btnAddCat = findViewById(R.id.btnAddCat);

        btnAddCat.setOnClickListener(v -> {
            String name = etCatName.getText().toString().trim();
            String type = etCatType.getText().toString().trim();
            String icon = etCatIcon.getText().toString().trim();
            if (name.isEmpty() || type.isEmpty()) {
                Toast.makeText(this, "Nombre y tipo obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }
            long id = db.insertCategory(name, type, icon);
            if (id != -1) {
                Toast.makeText(this, "Categoría creada", Toast.LENGTH_SHORT).show();
                etCatName.setText("");
                etCatType.setText("");
                etCatIcon.setText("");
            } else {
                Toast.makeText(this, "Error al crear categoría", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
