package com.suitexen.fluffly.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.suitexen.fluffly.data.entity.ExpenseRecord;
import java.util.List;

@Dao
public interface ExpenseDao {
    @Insert
    void insertExpense(ExpenseRecord record);

    @Query("SELECT * FROM expense_records WHERE petId = :petId ORDER BY date DESC")
    LiveData<List<ExpenseRecord>> getExpensesByPet(int petId);

    // বর্তমান মাসের টোটাল খরচ পাওয়ার জন্য
    @Query("SELECT SUM(amount) FROM expense_records WHERE petId = :petId AND date >= :startDate AND date <= :endDate")
    LiveData<Double> getMonthlyTotal(int petId, long startDate, long endDate);

    @Query("SELECT * FROM expense_records WHERE petId = :petId ORDER BY date DESC")
    List<ExpenseRecord> getExpensesByPetSync(int petId);
}