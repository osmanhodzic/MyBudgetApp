package com.example.mybudget;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    void insert(Transaction transaction);

    //metoda za dodati novca
    @Query("SELECT SUM(amount) FROM transactions WHERE type='income'")
    Double getTotalIncome();

    //metoda za troskove
    @Query("SELECT SUM(amount) FROM transactions WHERE type='expense'")
    Double getTotalExpense();

    //prikaz historije troskova
    @Query("SELECT * FROM transactions ORDER BY id DESC")
    List<Transaction> getAllTransactions();
}