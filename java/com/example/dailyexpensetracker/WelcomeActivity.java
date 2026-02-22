package com.example.dailyexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class WelcomeActivity extends AppCompatActivity {

    SharedPreferences prefs;
    LinearLayout container;
    EditText etBank;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_welcome);

        prefs = getSharedPreferences("BankPrefs", MODE_PRIVATE);
        container = findViewById(R.id.bankContainer);
        etBank = findViewById(R.id.etNewBank);

        findViewById(R.id.btnAddBank).setOnClickListener(v -> {
            String name = etBank.getText().toString().trim();
            if (!name.isEmpty()) {
                Set<String> banks = new HashSet<>(prefs.getStringSet("banks", new HashSet<>()));
                banks.add(name);
                prefs.edit().putStringSet("banks", banks).apply();

                etBank.setText("");
                loadBanks();
            }
        });

        loadBanks();
    }

    void loadBanks() {
        container.removeAllViews();
        Set<String> banks = prefs.getStringSet("banks", new HashSet<>());

        if (banks.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No accounts added yet.");
            container.addView(tv);
            return;
        }

        for (String bank : banks) {
            Button btn = new Button(this);
            btn.setText(bank);
            btn.setOnClickListener(v -> {
                Intent i = new Intent(this, MainActivity.class);
                i.putExtra("BANK_NAME", bank);
                startActivity(i);
            });
            container.addView(btn);
        }
    }
}