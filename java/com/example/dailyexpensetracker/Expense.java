package com.example.dailyexpensetracker;

public class Expense {
    public String id, category, note;
    public int amount;

    public Expense(String id, String category, String note, int amount) {
        this.id = id;
        this.category = category;
        this.note = note;
        this.amount = amount;
    }
}
