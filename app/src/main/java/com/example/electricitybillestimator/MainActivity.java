package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    RadioGroup rgRebate;
    Button btnCalculate, btnViewHistory, btnAbout;
    TextView tvTotalCharges, tvFinalCost;
    DatabaseHelper dbHelper;

    String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        rgRebate = findViewById(R.id.rgRebate);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(monthAdapter);

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void calculateAndSave() {
        String unitStr = etUnits.getText().toString().trim();

        // Input validation (Good Design Practice)
        if (unitStr.isEmpty()) {
            etUnits.setError("Please enter electricity units used (kWh)");
            etUnits.requestFocus();
            Toast.makeText(this, "Error: Electricity unit cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            Toast.makeText(this, "Error: Enter a value from 1 to 1000 kWh", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected rebate percentage from RadioGroup
        double rebatePercent = 0;
        int checkedId = rgRebate.getCheckedRadioButtonId();
        if (checkedId == R.id.rb1) rebatePercent = 1;
        else if (checkedId == R.id.rb2) rebatePercent = 2;
        else if (checkedId == R.id.rb3) rebatePercent = 3;
        else if (checkedId == R.id.rb4) rebatePercent = 4;
        else if (checkedId == R.id.rb5) rebatePercent = 5;

        // Calculate tiered block charges
        double totalCharges = calculateTariff(units);
        double finalCost = totalCharges - (totalCharges * (rebatePercent / 100.0));

        // Display formatted output on the same screen
        tvTotalCharges.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));

        // Save to SQLite database
        String selectedMonth = spinnerMonth.getSelectedItem().toString();
        boolean isInserted = dbHelper.insertBill(selectedMonth, units, totalCharges, rebatePercent, finalCost);

        if (isInserted) {
            Toast.makeText(this, "Bill calculated & saved to database!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save record.", Toast.LENGTH_SHORT).show();
        }
    }

    public static double calculateTariff(double units) {
        double total = 0;
        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
        return total;
    }
}

