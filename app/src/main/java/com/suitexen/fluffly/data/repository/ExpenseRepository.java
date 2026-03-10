package com.suitexen.fluffly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.suitexen.fluffly.data.dao.ExpenseDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.ExpenseRecord;
import java.util.List;

public class ExpenseRepository {
    private ExpenseDao expenseDao;

    public ExpenseRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        expenseDao = db.expenseDao();
    }

    public void insertExpense(ExpenseRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> expenseDao.insertExpense(record));
    }

    public LiveData<List<ExpenseRecord>> getExpensesByPet(int petId) {
        return expenseDao.getExpensesByPet(petId);
    }

    public LiveData<Double> getMonthlyTotal(int petId, long startDate, long endDate) {
        return expenseDao.getMonthlyTotal(petId, startDate, endDate);
    }
}