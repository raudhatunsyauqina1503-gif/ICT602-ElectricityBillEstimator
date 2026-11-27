package com.example.electricitybillestimator;


import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText etDetailUnits, etDetailRebate;
    TextView tvDetailTotal, tvDetailFinal;
    Button btnUpdate, btnDelete;
    DatabaseHelper dbHelper;
    int billId;

    String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
        }

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        etDetailRebate = findViewById(R.id.etDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerDetailMonth.setAdapter(adapter);

        loadRecordDetails();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadRecordDetails() {
        Cursor cursor = dbHelper.getBillById(billId);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            double units = cursor.getDouble(2);
            double total = cursor.getDouble(3);
            double rebate = cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            int monthIndex = Arrays.asList(months).indexOf(month);
            if (monthIndex >= 0) spinnerDetailMonth.setSelection(monthIndex);

            etDetailUnits.setText(String.valueOf(units));
            etDetailRebate.setText(String.valueOf(rebate));
            tvDetailTotal.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", total));
            tvDetailFinal.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));
        }
        cursor.close();
    }

    private void updateRecord() {
        String unitStr = etDetailUnits.getText().toString().trim();
        String rebateStr = etDetailRebate.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etDetailUnits.setError("Enter kWh (1 - 1000)");
            return;
        }
        if (rebateStr.isEmpty()) {
            etDetailRebate.setError("Enter rebate (0 - 5)");
            return;
        }

        double units = Double.parseDouble(unitStr);
        double rebate = Double.parseDouble(rebateStr);

        if (units < 1 || units > 1000) {
            etDetailUnits.setError("Must be between 1 and 1000");
            return;
        }
        if (rebate < 0 || rebate > 5) {
            etDetailRebate.setError("Must be between 0% and 5%");
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();
        double totalCharges = MainActivity.calculateTariff(units);
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));

        boolean updated = dbHelper.updateBill(billId, month, units, totalCharges, rebate, finalCost);
        if (updated) {
            tvDetailTotal.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
            tvDetailFinal.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));
            Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Update failed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteBill(billId)) {
                        Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                        finish(); // Returns to HistoryActivity
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
