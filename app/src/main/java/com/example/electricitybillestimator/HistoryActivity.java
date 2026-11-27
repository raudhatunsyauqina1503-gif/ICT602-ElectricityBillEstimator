package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView lvBills;
    DatabaseHelper dbHelper;
    ArrayList<String> displayList;
    ArrayList<Integer> idList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Monthly Bills");
        }

        lvBills = findViewById(R.id.lvBills);
        dbHelper = new DatabaseHelper(this);

        lvBills.setOnItemClickListener((parent, view, position, id) -> {
            int selectedRecordId = idList.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", selectedRecordId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        displayList = new ArrayList<>();
        idList = new ArrayList<>();

        Cursor cursor = dbHelper.getAllBills();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No saved bills found.", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(5);

                // Displays ONLY Month and Final Cost as required
                idList.add(id);
                displayList.add(String.format(Locale.getDefault(), "%s  —  Final Cost: RM %.2f", month, finalCost));
            }
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, displayList);
        lvBills.setAdapter(adapter);
    }
}
