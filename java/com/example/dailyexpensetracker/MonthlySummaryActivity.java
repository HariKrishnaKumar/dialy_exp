package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Iterator;

public class MonthlySummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_summary);

        TextView tv = findViewById(R.id.tvSummary);

        String bankName = getIntent().getStringExtra("BANK_NAME");
        if (bankName == null) bankName = "Unknown Bank";
        setTitle(bankName + " - Monthly Summary");

        try {
            JSONObject all = ExpenseManager.load(this, bankName);
            String month = ExpenseManager.month();
            int sum = 0;

            Iterator<String> keys = all.keys();
            while (keys.hasNext()) {
                String date = keys.next();
                if (date.startsWith(month)) {
                    JSONArray arr = all.getJSONArray(date);
                    for (int i = 0; i < arr.length(); i++) {
                        sum += arr.getJSONObject(i).optInt("amount", 0);
                    }
                }
            }

            tv.setText("Total spent this month: ₹" + sum);

        } catch (Exception e) {
            e.printStackTrace();
            tv.setText("No data available");
        }
    }
}