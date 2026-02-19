package com.example.dailyexpensetracker;

import android.app.AlertDialog;
import android.content.Context;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.Holder> {

    Context c;
    List<Expense> list;
    String date;
    Runnable refresh;

    public ExpenseAdapter(Context c, List<Expense> l, String d, Runnable r) {
        this.c = c; list = l; date = d; refresh = r;
    }

    public Holder onCreateViewHolder(ViewGroup p, int v) {
        return new Holder(LayoutInflater.from(c)
                .inflate(R.layout.item_expense, p, false));
    }

    public void onBindViewHolder(Holder h, int i) {
        Expense e = list.get(i);
        h.tv.setText(e.category + " - " + e.note + " ₹" + e.amount);

        h.del.setOnClickListener(v -> {
            ExpenseManager.delete(c, date, e.id);
            refresh.run();
        });

        h.edit.setOnClickListener(v -> {
            EditText in = new EditText(c);
            in.setText(String.valueOf(e.amount));

            new AlertDialog.Builder(c)
                    .setTitle("Edit Amount")
                    .setView(in)
                    .setPositiveButton("Save", (d,w)->{
                        ExpenseManager.delete(c, date, e.id);
                        ExpenseManager.add(c, date, e.category, e.note,
                                Integer.parseInt(in.getText().toString()));
                        refresh.run();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    public int getItemCount() { return list.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tv; Button edit, del;
        Holder(View v) {
            super(v);
            tv = v.findViewById(R.id.tvInfo);
            edit = v.findViewById(R.id.btnEdit);
            del = v.findViewById(R.id.btnDelete);
        }
    }
}
