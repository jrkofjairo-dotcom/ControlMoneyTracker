package com.example.controlmoneytracker;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText etId, etType, etAmount, etCategory, etDescription, etDate, etPaymentMethod;
    Button btnCreate, btnGetById, btnUpdate, btnDelete, btnCategories;
    ListView lv;

    LocalDB dbHelper;
    ArrayAdapter<String> adapter;
    ArrayList<String> listItems;
    List<Transaction> transactions;
    int selectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new LocalDB(this);

        etId = findViewById(R.id.etId);
        etType = findViewById(R.id.etType);
        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etPaymentMethod = findViewById(R.id.etPaymentMethod);

        btnCreate = findViewById(R.id.btnCreate);
        btnGetById = findViewById(R.id.btnGetById);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnCategories = findViewById(R.id.btnCategories);

        lv = findViewById(R.id.listTransactions);

        btnCreate.setOnClickListener(v -> createTransaction());
        btnGetById.setOnClickListener(v -> getById());
        btnUpdate.setOnClickListener(v -> updateTransaction());
        btnDelete.setOnClickListener(v -> deleteTransaction());
        btnCategories.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CategoriesActivity.class)));

        lv.setOnItemClickListener((parent, view, position, id) -> {
            // select from transactions list
            Transaction t = transactions.get(position);
            selectedId = t.getId();
            populateFields(t);
        });

        refreshList();
    }

    private void populateFields(Transaction t) {
        if (t == null) return;
        etId.setText(String.valueOf(t.getId()));
        etType.setText(t.getType());
        etAmount.setText(String.valueOf(t.getAmount()));
        etCategory.setText(t.getCategory());
        etDescription.setText(t.getDescription());
        etDate.setText(t.getDate());
        etPaymentMethod.setText(t.getPaymentMethod());
    }

    private boolean validateFields(boolean requireId) {
        if (requireId && TextUtils.isEmpty(etId.getText())) {
            Toast.makeText(this, "Ingresa ID", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(etType.getText()) ||
                TextUtils.isEmpty(etAmount.getText())) {
            Toast.makeText(this, "Tipo y monto son obligatorios", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void createTransaction() {
        try {
            if (!validateFields(false)) return;

            String type = etType.getText().toString().trim();
            double amount = Double.parseDouble(etAmount.getText().toString().trim());
            String category = etCategory.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String pm = etPaymentMethod.getText().toString().trim();

            Transaction t = new Transaction(type, amount, category, desc, date, pm);
            long id = dbHelper.insertTransaction(t);
            if (id != -1) {
                Toast.makeText(this, "Creado ID: " + id, Toast.LENGTH_SHORT).show();
                clearInputs();
                refreshList();
            } else {
                Toast.makeText(this, "Error al crear", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show();
        }
    }

    private void getById() {
        if (!validateFields(true)) return;
        int id = Integer.parseInt(etId.getText().toString().trim());
        Transaction t = dbHelper.getTransactionById(id);
        if (t != null) {
            populateFields(t);
            Toast.makeText(this, "Registro cargado", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No existe ID " + id, Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTransaction() {
        try {
            if (!validateFields(true)) return;
            int id = Integer.parseInt(etId.getText().toString().trim());
            String type = etType.getText().toString().trim();
            double amount = Double.parseDouble(etAmount.getText().toString().trim());
            String category = etCategory.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String pm = etPaymentMethod.getText().toString().trim();

            Transaction t = new Transaction(id, type, amount, category, desc, date, pm);
            int rows = dbHelper.updateTransaction(t);
            if (rows > 0) {
                Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show();
                clearInputs();
                refreshList();
            } else {
                Toast.makeText(this, "No se actualizó", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteTransaction() {
        if (!validateFields(true)) return;
        int id = Integer.parseInt(etId.getText().toString().trim());
        int rows = dbHelper.deleteTransaction(id);
        if (rows > 0) {
            Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show();
            clearInputs();
            refreshList();
        } else {
            Toast.makeText(this, "No existe ID " + id, Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshList() {
        transactions = dbHelper.getAllTransactions();
        listItems = new ArrayList<>();
        for (Transaction t : transactions) {
            listItems.add(t.getId() + " - " + t.getType() + " - " + t.getAmount() + " - " + t.getCategory() + " - " + t.getDescription() + " - " + t.getDate() + " - " + t.getPaymentMethod());
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listItems);
        lv.setAdapter(adapter);
    }

    private void clearInputs() {
        etId.setText("");
        etType.setText("");
        etAmount.setText("");
        etCategory.setText("");
        etDescription.setText("");
        etDate.setText("");
        etPaymentMethod.setText("");
        selectedId = -1;
    }
}


