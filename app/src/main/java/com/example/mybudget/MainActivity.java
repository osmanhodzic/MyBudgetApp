package com.example.mybudget;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;

    private TextView imam;
    private TextView potroseno;

    private ListView listHistory;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imam = findViewById(R.id.imam);
        potroseno = findViewById(R.id.potroseno);

        Button dpare = findViewById(R.id.dpare);
        Button dtrosak = findViewById(R.id.dtrosak);
        Button historija = findViewById(R.id.historija);

        listHistory = findViewById(R.id.listHistory);

        historyList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                historyList
        );

        listHistory.setAdapter(adapter);

        listHistory.setVisibility(View.GONE);

        historija.setOnClickListener(v -> {

            if (listHistory.getVisibility() == View.GONE) {

                refreshHistory();
                listHistory.setVisibility(View.VISIBLE);

            } else {

                listHistory.setVisibility(View.GONE);
            }
        });

        db = Room.databaseBuilder(
                        getApplicationContext(),
                        AppDatabase.class,
                        "budget_db"
                )
                .allowMainThreadQueries()
                .build();

        dpare.setOnClickListener(v -> showMoneyDialog());

        dtrosak.setOnClickListener(v -> showExpenseDialog());

        refreshData();
        refreshHistory();
    }

    private void showMoneyDialog() {

        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_money, null);

        EditText etMoney = view.findViewById(R.id.etMoney);

        new AlertDialog.Builder(this)
                .setTitle("Dodaj novac")
                .setView(view)
                .setPositiveButton("Spremi", (dialog, which) -> {

                    String amountText = etMoney.getText().toString();

                    if (!amountText.isEmpty()) {

                        double amount = Double.parseDouble(amountText);

                        Transaction transaction =
                                new Transaction(
                                        "Prihod",
                                        amount,
                                        "income"
                                );

                        db.transactionDao().insert(transaction);

                        refreshData();
                        refreshHistory();
                    }
                })
                .setNegativeButton("Otkaži", null)
                .show();
    }

    private void showExpenseDialog() {

        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_expense, null);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etAmount = view.findViewById(R.id.etAmount);

        new AlertDialog.Builder(this)
                .setTitle("Dodaj trošak")
                .setView(view)
                .setPositiveButton("Spremi", (dialog, which) -> {

                    String title = etTitle.getText().toString();
                    String amountText = etAmount.getText().toString();

                    if (!title.isEmpty() && !amountText.isEmpty()) {

                        double amount = Double.parseDouble(amountText);

                        Transaction transaction =
                                new Transaction(
                                        title,
                                        amount,
                                        "expense"
                                );

                        db.transactionDao().insert(transaction);

                        refreshData();
                        refreshHistory();
                    }
                })
                .setNegativeButton("Otkaži", null)
                .show();
    }

    private void refreshData() {

        Double income = db.transactionDao().getTotalIncome();
        Double expense = db.transactionDao().getTotalExpense();

        if (income == null) income = 0.0;
        if (expense == null) expense = 0.0;

        double stanje = income - expense;

        imam.setText(String.format("%.2f KM", stanje));
        potroseno.setText(String.format("%.2f KM", expense));
    }

    private void refreshHistory() {

        List<Transaction> transactions =
                db.transactionDao().getAllTransactions();

        historyList.clear();

        for (Transaction t : transactions) {

            String znak = t.getType().equals("income") ? "+" : "-";

            historyList.add(
                    znak +
                            String.format("%.2f", t.getAmount()) +
                            " KM  -  " +
                            t.getTitle()
            );
        }

        adapter.notifyDataSetChanged();
    }
}