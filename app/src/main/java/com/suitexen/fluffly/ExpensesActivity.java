package com.suitexen.fluffly;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.adapter.ExpenseCategoryAdapter;
import com.suitexen.fluffly.data.entity.ExpenseRecord;
import com.suitexen.fluffly.viewmodel.ExpenseViewModel;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExpensesActivity extends AppCompatActivity {

    private int petId;
    private ExpenseViewModel viewModel;
    private PieChart pieChart;
    private TextView tvTotalAmount, tvTopSpend;
    private RecyclerView recyclerView;
    private ExpenseCategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_expenses);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        petId = getIntent().getIntExtra("PET_ID", -1);
        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        initViews();
        setupChart();
        observeData();
    }

    private void initViews() {
        pieChart = findViewById(R.id.pieChart);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvTopSpend = findViewById(R.id.tvTopSpendCategory);
        recyclerView = findViewById(R.id.recyclerCategories);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseCategoryAdapter();
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // FIXED: Changed from fabAdd to btnAdd to match XML
        findViewById(R.id.btnAdd).setOnClickListener(v -> showAddExpenseSheet());
    }

    private void setupChart() {
        pieChart.setUsePercentValues(false);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setHoleRadius(70f);
        pieChart.setTransparentCircleRadius(75f);
        pieChart.setRotationEnabled(false);
        pieChart.setDrawEntryLabels(false);
        pieChart.setTouchEnabled(false);
    }

    private void observeData() {
        if (petId != -1) {
            viewModel.getExpensesByPet(petId).observe(this, records -> {
                if (records != null) {
                    processExpenseData(records);
                }
            });
        }
    }

    private void processExpenseData(List<ExpenseRecord> records) {
        // Get current month start and end timestamps
        Calendar currentMonth = Calendar.getInstance();
        currentMonth.set(Calendar.DAY_OF_MONTH, 1);
        currentMonth.set(Calendar.HOUR_OF_DAY, 0);
        currentMonth.set(Calendar.MINUTE, 0);
        currentMonth.set(Calendar.SECOND, 0);
        currentMonth.set(Calendar.MILLISECOND, 0);
        long currentMonthStart = currentMonth.getTimeInMillis();

        // Get previous month start and end timestamps
        Calendar previousMonth = (Calendar) currentMonth.clone();
        previousMonth.add(Calendar.MONTH, -1);
        long previousMonthStart = previousMonth.getTimeInMillis();

        // Calculate current and previous month totals
        double currentMonthTotal = 0;
        double previousMonthTotal = 0;
        Map<String, Double> categoryTotals = new HashMap<>();
        String[] categories = {"Food", "Medical", "Toys", "Gear"};

        for (ExpenseRecord r : records) {
            long recordDate = r.getDate();
            double amount = r.getAmount();

            // Current month expenses
            if (recordDate >= currentMonthStart) {
                currentMonthTotal += amount;
                categoryTotals.put(r.getCategory(),
                        categoryTotals.getOrDefault(r.getCategory(), 0.0) + amount);
            }
            // Previous month expenses
            else if (recordDate >= previousMonthStart && recordDate < currentMonthStart) {
                previousMonthTotal += amount;
            }
        }

        // Update total amount for current month
        tvTotalAmount.setText(String.format(Locale.getDefault(), "$%.2f", currentMonthTotal));

        // Update month label
        TextView tvMonthLabel = findViewById(R.id.tvMonthLabel);
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM", Locale.getDefault());
        String currentMonthName = monthFormat.format(currentMonth.getTime()).toUpperCase();
        tvMonthLabel.setText("TOTAL FOR " + currentMonthName);

        // Update comparison with previous month
        updateComparisonBadge(currentMonthTotal, previousMonthTotal);

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        List<ExpenseCategoryAdapter.CategoryData> listData = new ArrayList<>();

        Map<String, Integer> colorMap = new HashMap<>();
        colorMap.put("Food", Color.parseColor("#00E5CC"));
        colorMap.put("Medical", Color.parseColor("#00897B"));
        colorMap.put("Toys", Color.parseColor("#FFD740"));
        colorMap.put("Gear", Color.parseColor("#E040FB"));

        Map<String, Integer> iconMap = new HashMap<>();
        iconMap.put("Food", R.drawable.ic_food);
        iconMap.put("Medical", R.drawable.ic_health);
        iconMap.put("Toys", R.drawable.ic_toy);
        iconMap.put("Gear", R.drawable.ic_settings);

        String topCat = "None";
        double topVal = 0;

        for (String cat : categories) {
            double val = categoryTotals.getOrDefault(cat, 0.0);
            if (val > 0) {
                entries.add(new PieEntry((float) val, ""));
                colors.add(colorMap.get(cat));

                listData.add(new ExpenseCategoryAdapter.CategoryData(
                        cat, val, colorMap.get(cat), iconMap.get(cat), (int) currentMonthTotal));

                if (val > topVal) {
                    topVal = val;
                    topCat = cat;
                }
            }
        }

        if (entries.isEmpty()) {
            entries.add(new PieEntry(1f, ""));
            colors.add(Color.parseColor("#EEEEEE"));
            tvTopSpend.setText("None");
        } else {
            tvTopSpend.setText(topCat);
        }

        adapter.setData(listData);

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(0f);

        PieData data = new PieData(dataSet);
        data.setDrawValues(false);

        pieChart.setData(data);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void updateComparisonBadge(double currentTotal, double previousTotal) {
        LinearLayout llComparison = findViewById(R.id.llComparison);
        ImageView ivComparisonIcon = findViewById(R.id.ivComparisonIcon);
        TextView tvComparison = findViewById(R.id.tvComparison);

        // Get previous month name
        Calendar prevMonth = Calendar.getInstance();
        prevMonth.add(Calendar.MONTH, -1);
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", Locale.getDefault());
        String previousMonthName = monthFormat.format(prevMonth.getTime());

        if (previousTotal == 0) {
            // No previous month data
            llComparison.setVisibility(View.GONE);
        } else {
            llComparison.setVisibility(View.VISIBLE);

            // Calculate percentage difference
            double difference = previousTotal - currentTotal;
            double percentage = (difference / previousTotal) * 100;

            if (percentage > 0) {
                // Spending decreased (good)
                ivComparisonIcon.setImageResource(R.drawable.ic_trending_down);
                ivComparisonIcon.setColorFilter(Color.parseColor("#00897B"));
                tvComparison.setTextColor(Color.parseColor("#00897B"));
                tvComparison.setText(String.format(Locale.getDefault(),
                        "%.0f%% less than %s", Math.abs(percentage), previousMonthName));
                llComparison.setBackgroundResource(R.drawable.bg_comparison_badge);
            } else {
                // Spending increased (bad)
                ivComparisonIcon.setImageResource(R.drawable.ic_trending_up);
                ivComparisonIcon.setColorFilter(Color.parseColor("#EF5350"));
                tvComparison.setTextColor(Color.parseColor("#EF5350"));
                tvComparison.setText(String.format(Locale.getDefault(),
                        "%.0f%% more than %s", Math.abs(percentage), previousMonthName));
                llComparison.setBackgroundResource(R.drawable.bg_comparison_badge_red);
            }
        }
    }

    private String selectedCategory = "Food";
    private long selectedDate = System.currentTimeMillis();

    private void showAddExpenseSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_add_expense, null);

        View catFood = view.findViewById(R.id.catFood);
        View catMedical = view.findViewById(R.id.catMedical);
        View catToys = view.findViewById(R.id.catToys);
        View catGear = view.findViewById(R.id.catGear);

        setupCategoryItem(catFood, "Food", R.drawable.ic_food);
        setupCategoryItem(catMedical, "Medical", R.drawable.ic_health);
        setupCategoryItem(catToys, "Toys", R.drawable.ic_toy);
        setupCategoryItem(catGear, "Gear", R.drawable.ic_settings);

        View.OnClickListener catListener = v -> {
            selectedCategory = (String) v.getTag();
            updateCategorySelection(view);
        };

        catFood.setOnClickListener(catListener);
        catFood.setTag("Food");
        catMedical.setOnClickListener(catListener);
        catMedical.setTag("Medical");
        catToys.setOnClickListener(catListener);
        catToys.setTag("Toys");
        catGear.setOnClickListener(catListener);
        catGear.setTag("Gear");

        selectedCategory = "Food";
        updateCategorySelection(view);

        TextView tvDate = view.findViewById(R.id.tvDate);
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(selectedDate));

        view.findViewById(R.id.btnDate).setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(selectedDate);
            new DatePickerDialog(this, (dp, y, m, d) -> {
                c.set(y, m, d);
                selectedDate = c.getTimeInMillis();
                tvDate.setText(dateFormat.format(c.getTime()));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        EditText etAmount = view.findViewById(R.id.etAmount);
        EditText etNote = view.findViewById(R.id.etNote);

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String amtStr = etAmount.getText().toString().trim();
            if (amtStr.isEmpty()) {
                Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            ExpenseRecord record = new ExpenseRecord();
            record.setPetId(petId);
            record.setAmount(Double.parseDouble(amtStr));
            record.setCategory(selectedCategory);
            record.setDate(selectedDate);
            record.setNote(etNote.getText().toString());

            viewModel.insertExpense(record);
            sheet.dismiss();
            Toast.makeText(this, "Expense Saved", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.btnClose).setOnClickListener(v -> sheet.dismiss());

        sheet.setContentView(view);
        sheet.show();
    }

    private void setupCategoryItem(View parent, String name, int iconRes) {
        TextView tvName = parent.findViewById(R.id.name);
        ImageView ivIcon = parent.findViewById(R.id.icon);

        if (tvName != null) tvName.setText(name);
        if (ivIcon != null) ivIcon.setImageResource(iconRes);
    }

    private void updateCategorySelection(View parent) {
        updateSingleCat(parent.findViewById(R.id.catFood), "Food");
        updateSingleCat(parent.findViewById(R.id.catMedical), "Medical");
        updateSingleCat(parent.findViewById(R.id.catToys), "Toys");
        updateSingleCat(parent.findViewById(R.id.catGear), "Gear");
    }

    private void updateSingleCat(View item, String name) {
        View bg = item.findViewById(R.id.bgCircle);
        ImageView icon = item.findViewById(R.id.icon);
        TextView txt = item.findViewById(R.id.name);

        if (name.equals(selectedCategory)) {
            bg.setBackgroundResource(R.drawable.bg_circle_selected);
            icon.setColorFilter(Color.WHITE);
            txt.setTextColor(Color.BLACK);
        } else {
            bg.setBackgroundResource(R.drawable.bg_circle_unselected);
            icon.setColorFilter(Color.parseColor("#757575"));
            txt.setTextColor(Color.parseColor("#757575"));
        }
    }
}