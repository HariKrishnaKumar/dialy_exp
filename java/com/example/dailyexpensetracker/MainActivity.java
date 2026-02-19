package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.util.Log;

import org.json.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    String category = "Food";
    String date;

    EditText note, amt;
    TextView total, tvEmpty;
    RecyclerView rv;
    CalendarView cal;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        note = findViewById(R.id.etNote);
        amt = findViewById(R.id.etAmount);
        total = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmptyMessage);
        rv = findViewById(R.id.rvExpenses);
        cal = findViewById(R.id.calendarView);

        // 🔥 FORCE calendar to today
        Calendar calendar = Calendar.getInstance();
        cal.setDate(calendar.getTimeInMillis(), false, true);
        date = ExpenseManager.today();

        rv.setLayoutManager(new LinearLayoutManager(this));

        load();

        findViewById(R.id.btnFood).setOnClickListener(v -> category = "Food");
        findViewById(R.id.btnTravel).setOnClickListener(v -> category = "Travel");
        findViewById(R.id.btnDress).setOnClickListener(v -> category = "Dress");
        findViewById(R.id.btnOther).setOnClickListener(v -> category = "Other");

        findViewById(R.id.btnAddExpense).setOnClickListener(v -> {

            if (note.getText().toString().isEmpty()
                    || amt.getText().toString().isEmpty()) return;

            Log.d("EXPENSE_DEBUG", "Saving expense on date = " + date);

            ExpenseManager.add(
                    this,
                    date,
                    category,
                    note.getText().toString(),
                    Integer.parseInt(amt.getText().toString())
            );

            note.setText("");
            amt.setText("");

            load();
        });

        cal.setOnDateChangeListener((view, y, m, d) -> {
            date = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            Log.d("EXPENSE_DEBUG", "Date selected = " + date);
            load();
        });
    }

    void load() {
        try {
            Log.d("EXPENSE_DEBUG", "Loading expenses for date = " + date);

            JSONObject all = ExpenseManager.load(this);
            JSONArray arr = all.optJSONArray(date);

            List<Expense> list = new ArrayList<>();
            int sum = 0;

            if (arr != null && arr.length() > 0) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    list.add(new Expense(
                            o.getString("id"),
                            o.getString("category"),
                            o.getString("note"),
                            o.getInt("amount")
                    ));
                    sum += o.getInt("amount");
                }
                tvEmpty.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
            }

            total.setText("Total Spent: ₹" + sum);
            rv.setAdapter(new ExpenseAdapter(this, list, date, this::load));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
