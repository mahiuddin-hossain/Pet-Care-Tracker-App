package com.suitexen.fluffly.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.suitexen.fluffly.data.entity.ExpenseRecord;
import com.suitexen.fluffly.data.repository.ExpenseRepository;
import java.util.List;

public class ExpenseViewModel extends AndroidViewModel {
    private ExpenseRepository repository;

    public ExpenseViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);
    }

    public void insertExpense(ExpenseRecord record) {
        repository.insertExpense(record);
    }

    public LiveData<List<ExpenseRecord>> getExpensesByPet(int petId) {
        return repository.getExpensesByPet(petId);
    }

    public LiveData<Double> getMonthlyTotal(int petId, long startDate, long endDate) {
        return repository.getMonthlyTotal(petId, startDate, endDate);
    }
}