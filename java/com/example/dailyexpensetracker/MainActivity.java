package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    String category = "Food";
    String date;
    String bankName;

    EditText note, amt;
    TextView total, tvEmpty;
    RecyclerView rv;
    Button btnDate;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        bankName = getIntent().getStringExtra("BANK_NAME");
        if (bankName == null) bankName = "Unknown Bank";
        setTitle(bankName + " Expenses");

        note = findViewById(R.id.etNote);
        amt = findViewById(R.id.etAmount);
        total = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmptyMessage);
        rv = findViewById(R.id.rvExpenses);
        btnDate = findViewById(R.id.btnDate);

        date = ExpenseManager.today();
        btnDate.setText(date);

        rv.setLayoutManager(new LinearLayoutManager(this));

        load();

        findViewById(R.id.btnFood).setOnClickListener(v -> category = "Food");
        findViewById(R.id.btnTravel).setOnClickListener(v -> category = "Travel");
        findViewById(R.id.btnDress).setOnClickListener(v -> category = "Dress");
        findViewById(R.id.btnOther).setOnClickListener(v -> category = "Other");

        findViewById(R.id.btnAddExpense).setOnClickListener(v -> {
            if (note.getText().toString().isEmpty() || amt.getText().toString().isEmpty()) return;

            ExpenseManager.add(
                    this, bankName, date, category,
                    note.getText().toString(),
                    Integer.parseInt(amt.getText().toString())
            );

            note.setText("");
            amt.setText("");
            load();
        });

        btnDate.setOnClickListener(v -> {
            String[] parts = date.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1;
            int day = Integer.parseInt(parts[2]);

            new DatePickerDialog(this, (view, y, m, d) -> {
                date = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                btnDate.setText(date);
                load();
            }, year, month, day).show();
        });
    }

    void load() {
        try {
            JSONObject all = ExpenseManager.load(this, bankName);
            JSONArray arr = all.optJSONArray(date);

            List<Expense> list = new ArrayList<>();
            int sum = 0;

            if (arr != null && arr.length() > 0) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    String id = o.optString("id", String.valueOf(System.currentTimeMillis()));
                    String cat = o.optString("category", "Other");
                    String n = o.optString("note", "");
                    int amount = o.optInt("amount", 0);

                    list.add(new Expense(id, cat, n, amount));
                    sum += amount;
                }
                tvEmpty.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
            }

            total.setText("Total Spent: ₹" + sum);

            if (rv.getAdapter() == null) {
                rv.setAdapter(new ExpenseAdapter(this, bankName, list, date, this::load));
            } else {
                ((ExpenseAdapter) rv.getAdapter()).updateData(list, date);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_monthly) {
            Intent intent = new Intent(this, MonthlySummaryActivity.class);
            intent.putExtra("BANK_NAME", bankName);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_category) {
            Intent intent = new Intent(this, CategoryTotalsActivity.class);
            intent.putExtra("BANK_NAME", bankName);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}