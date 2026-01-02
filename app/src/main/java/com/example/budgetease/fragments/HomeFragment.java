package com.example.budgetease.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetease.R;
import com.example.budgetease.adapters.HomeAdapter;
import com.example.budgetease.models.Category;
import com.example.budgetease.models.Home;
import com.example.budgetease.models.Transaction;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    // UI Elemanları
    private TextView tvTotalBalance, tvIncome, tvExpense;
    private Button btnDaily, btnWeekly, btnMonthly;
    private RecyclerView recyclerView;

    // Veriler
    private List<Transaction> allTransactions = new ArrayList<>();
    private Map<String, String> categoryColors = new HashMap<>();

    private List<Home> homeList = new ArrayList<>();
    private HomeAdapter adapter;

    private String currentFilter = "Daily";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Bağlamalar
        tvTotalBalance = view.findViewById(R.id.tv_total_balance);
        tvIncome = view.findViewById(R.id.tv_total_income);
        tvExpense = view.findViewById(R.id.tv_total_expense);

        btnDaily = view.findViewById(R.id.btn_daily);
        btnWeekly = view.findViewById(R.id.btn_weekly);
        btnMonthly = view.findViewById(R.id.btn_monthly);

        recyclerView = view.findViewById(R.id.recycler_home);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HomeAdapter(homeList);
        recyclerView.setAdapter(adapter);

        // Verileri Çek
        fetchCategoriesAndTransactions();

        // Buton Tıklamaları
        btnDaily.setOnClickListener(v -> updateFilter("Daily"));
        btnWeekly.setOnClickListener(v -> updateFilter("Weekly"));
        btnMonthly.setOnClickListener(v -> updateFilter("Monthly"));

        // İlk açılışta buton rengini ayarla
        updateButtonStyles();

        return view;
    }

    private void fetchCategoriesAndTransactions() {
        DatabaseReference catRef = FirebaseDatabase.getInstance().getReference("categories");
        DatabaseReference transRef = FirebaseDatabase.getInstance().getReference("transactions");

        catRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categoryColors.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Category cat = data.getValue(Category.class);
                    if (cat != null) {
                        categoryColors.put(cat.getName(), cat.getColorCode());
                    }
                }
                fetchTransactions(transRef);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchTransactions(DatabaseReference transRef) {
        transRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allTransactions.clear();
                double totalInc = 0;
                double totalExp = 0;

                for (DataSnapshot data : snapshot.getChildren()) {
                    Transaction t = data.getValue(Transaction.class);
                    if (t != null) {
                        allTransactions.add(t);
                        if (t.getType().equals("Income")) totalInc += t.getAmount();
                        else totalExp += t.getAmount();
                    }
                }

                // Ekrana Yaz (Kur formatı ile)
                tvIncome.setText("+" + String.format("%.2f", totalInc) + "₺");
                tvExpense.setText("-" + String.format("%.2f", totalExp) + "₺");
                tvTotalBalance.setText(String.format("%.2f", (totalInc - totalExp)) + "₺");

                calculateReport(currentFilter);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateFilter(String filter) {
        currentFilter = filter;
        updateButtonStyles();
        calculateReport(filter);
    }

    // Buton stillerini güncelle (Görseldeki gibi sade gri/transparan)
    private void updateButtonStyles() {
        // Seçili olunca arka plan biraz koyu, değilse şeffaf
        int selectedBg = Color.parseColor("#E0E0E0"); // Seçili (Gri)
        int unselectedBg = Color.TRANSPARENT; // Seçili Değil (Şeffaf)

        int selectedText = Color.BLACK;
        int unselectedText = Color.parseColor("#757575"); // Koyu Gri Metin

        // Daily Butonu
        if (currentFilter.equals("Daily")) {
            btnDaily.setBackgroundColor(selectedBg);
            btnDaily.setTextColor(selectedText);
        } else {
            btnDaily.setBackgroundColor(unselectedBg);
            btnDaily.setTextColor(unselectedText);
        }

        // Weekly Butonu
        if (currentFilter.equals("Weekly")) {
            btnWeekly.setBackgroundColor(selectedBg);
            btnWeekly.setTextColor(selectedText);
        } else {
            btnWeekly.setBackgroundColor(unselectedBg);
            btnWeekly.setTextColor(unselectedText);
        }

        // Monthly Butonu
        if (currentFilter.equals("Monthly")) {
            btnMonthly.setBackgroundColor(selectedBg);
            btnMonthly.setTextColor(selectedText);
        } else {
            btnMonthly.setBackgroundColor(unselectedBg);
            btnMonthly.setTextColor(unselectedText);
        }
    }

    private void calculateReport(String filter) {
        homeList.clear();
        Map<String, Double> categoryTotals = new HashMap<>();

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        Calendar transDate = Calendar.getInstance();
        Calendar today = Calendar.getInstance();

        for (Transaction t : allTransactions) {
            // Sadece giderleri listeliyoruz, geliri atla
            if (t.getType().equals("Income")) continue;

            try {
                Date date = sdf.parse(t.getDate());
                if (date != null) {
                    transDate.setTime(date);
                    boolean include = false;

                    if (filter.equals("Daily")) {
                        include = (transDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) &&
                                transDate.get(Calendar.YEAR) == today.get(Calendar.YEAR));
                    }
                    else if (filter.equals("Weekly")) {
                        include = (transDate.get(Calendar.WEEK_OF_YEAR) == today.get(Calendar.WEEK_OF_YEAR) &&
                                transDate.get(Calendar.YEAR) == today.get(Calendar.YEAR));
                    }
                    else if (filter.equals("Monthly")) {
                        include = (transDate.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                                transDate.get(Calendar.YEAR) == today.get(Calendar.YEAR));
                    }

                    if (include) {
                        double currentTotal = categoryTotals.containsKey(t.getCategory()) ? categoryTotals.get(t.getCategory()) : 0;
                        categoryTotals.put(t.getCategory(), currentTotal + t.getAmount());
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            String catName = entry.getKey();
            double total = entry.getValue();
            String color = categoryColors.containsKey(catName) ? categoryColors.get(catName) : "#999999";

            homeList.add(new Home(catName, total, color));
        }

        adapter.notifyDataSetChanged();
    }
}