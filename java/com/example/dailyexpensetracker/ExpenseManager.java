package com.example.dailyexpensetracker;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExpenseManager {

    private static String getFile(String bank) {
        return bank.replaceAll("\\s+", "_") + "_expenses.json";
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String month() {
        return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
    }

    public static void add(Context c, String bank, String date, String cat, String note, int amt) {
        try {
            JSONObject all = load(c, bank);
            JSONArray arr = all.optJSONArray(date);
            if (arr == null) arr = new JSONArray();

            JSONObject e = new JSONObject();
            e.put("id", String.valueOf(System.currentTimeMillis()));
            e.put("category", cat);
            e.put("note", note);
            e.put("amount", amt);

            arr.put(e);
            all.put(date, arr);
            save(c, bank, all);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void delete(Context c, String bank, String date, String id) {
        try {
            JSONObject all = load(c, bank);
            JSONArray arr = all.optJSONArray(date);
            if (arr == null) return;

            JSONArray n = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (!o.optString("id", "").equals(id)) {
                    n.put(o);
                }
            }
            all.put(date, n);
            save(c, bank, all);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONObject load(Context c, String bank) {
        try {
            FileInputStream fis = c.openFileInput(getFile(bank));
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            String json = sb.toString();
            return json.isEmpty() ? new JSONObject() : new JSONObject(json);
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static void save(Context c, String bank, JSONObject o) throws Exception {
        FileOutputStream fos = c.openFileOutput(getFile(bank), Context.MODE_PRIVATE);
        fos.write(o.toString().getBytes());
        fos.close();
    }
}