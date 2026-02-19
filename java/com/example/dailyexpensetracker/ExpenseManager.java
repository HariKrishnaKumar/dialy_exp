package com.example.dailyexpensetracker;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExpenseManager {

    private static final String FILE = "expenses.json";

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String month() {
        return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
    }

    public static void add(Context c, String date, String cat, String note, int amt) {
        try {
            JSONObject all = load(c);
            JSONArray arr = all.optJSONArray(date);
            if (arr == null) arr = new JSONArray();

            JSONObject e = new JSONObject();
            e.put("id", String.valueOf(System.currentTimeMillis()));
            e.put("category", cat);
            e.put("note", note);
            e.put("amount", amt);

            arr.put(e);
            all.put(date, arr);
            save(c, all);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void delete(Context c, String date, String id) {
        try {
            JSONObject all = load(c);
            JSONArray arr = all.optJSONArray(date);
            if (arr == null) return;

            JSONArray n = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (!o.getString("id").equals(id)) n.put(o);
            }
            all.put(date, n);
            save(c, all);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONObject load(Context c) {
        try {
            FileInputStream fis = c.openFileInput(FILE);
            byte[] b = new byte[fis.available()];
            fis.read(b);
            fis.close();
            return new JSONObject(new String(b));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static void save(Context c, JSONObject o) throws Exception {
        FileOutputStream fos = c.openFileOutput(FILE, Context.MODE_PRIVATE);
        fos.write(o.toString().getBytes());
        fos.close();
    }
}
