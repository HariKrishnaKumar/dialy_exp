package com.example.dailyexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import org.json.*;
import java.util.*;

public class CategoryTotalsActivity extends AppCompatActivity {

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_category_totals);
        TextView tv = findViewById(R.id.tvCategoryTotals);

        String bankName = getIntent().getStringExtra("BANK_NAME");
        if (bankName == null) bankName = "Unknown Bank";
        setTitle(bankName + " - Category Totals");

        try {
            JSONObject all = ExpenseManager.load(this, bankName);
            String m = ExpenseManager.month();
            HashMap<String,Integer> map = new HashMap<>();

            Iterator<String> k = all.keys();
            while(k.hasNext()){
                String d = k.next();
                if(!d.startsWith(m)) continue;
                JSONArray a = all.getJSONArray(d);
                for(int i=0;i<a.length();i++){
                    JSONObject o=a.getJSONObject(i);
                    String c=o.optString("category", "Other");
                    map.put(c,map.getOrDefault(c,0)+o.optInt("amount", 0));
                }
            }

            StringBuilder sb=new StringBuilder("Category Totals\n\n");
            for(String c:map.keySet())
                sb.append(c).append(" : ₹").append(map.get(c)).append("\n");

            tv.setText(sb.toString());
        } catch(Exception ignored){}
    }
}