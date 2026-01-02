package com.example.budgetease.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetease.R;
import com.example.budgetease.adapters.TransactionAdapter;
import com.example.budgetease.models.Transaction;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment implements TransactionAdapter.OnTransactionClickListener {

    private CalendarView calendarView;
    private TextView tvSelectedDate, tvDayTotal;
    private RecyclerView recyclerView;

    // Adapter'ımız (Transaction sayfasındaki ile aynı)
    private TransactionAdapter adapter;

    // Tüm veriler (Firebase'den gelenler)
    private List<Transaction> allTransactions = new ArrayList<>();

    // Sadece seçili günün verileri
    private List<Transaction> dailyTransactions = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        calendarView = view.findViewById(R.id.calendarView);
        tvSelectedDate = view.findViewById(R.id.tv_selected_date);
        tvDayTotal = view.findViewById(R.id.tv_day_total);
        recyclerView = view.findViewById(R.id.recycler_calendar_details);

        // Listeyi Kur
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        // Buradaki 'this', bu fragmentta tıklama olursa yine buradaki metodlar çalışsın demek
        adapter = new TransactionAdapter(dailyTransactions, this);
        recyclerView.setAdapter(adapter);

        // Verileri Çek
        fetchTransactions();

        // Takvim Tıklama Olayı
        calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            // CalendarView ayı 0'dan başlatır (Ocak=0), o yüzden month işlemleri dikkatli yapılmalı.
            // Bizim formatımız: "MMM dd, yyyy" (Nov 25, 2025)

            Calendar clickedDate = Calendar.getInstance();
            clickedDate.set(year, month, dayOfMonth);

            // Formatı Transaction modelindeki ile aynı yapıyoruz
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            String dateString = sdf.format(clickedDate.getTime());

            // Listeyi Filtrele
            filterTransactionsForDate(dateString);
        });

        return view;
    }

    private void fetchTransactions() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("transactions");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allTransactions.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Transaction t = data.getValue(Transaction.class);
                    if (t != null) {
                        allTransactions.add(t);
                    }
                }

                // Veriler ilk yüklendiğinde bugünü göster
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                String today = sdf.format(new Date());
                filterTransactionsForDate(today);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void filterTransactionsForDate(String date) {
        dailyTransactions.clear();
        double dayTotal = 0;

        for (Transaction t : allTransactions) {
            // Tarih eşleşiyor mu?
            if (t.getDate().equals(date)) {
                dailyTransactions.add(t);

                // Günlük toplamı hesapla
                if (t.getType().equals("Income")) {
                    dayTotal += t.getAmount();
                } else {
                    dayTotal -= t.getAmount();
                }
            }
        }

        // Ekranı Güncelle
        tvSelectedDate.setText(date);
        tvDayTotal.setText("Total: " + dayTotal + "₺");

        adapter.notifyDataSetChanged();
    }

    // --- TransactionAdapter Interface Metodları ---
    // (Listeden silme veya düzenleme yapmak istersek diye, şimdilik boş bırakabiliriz veya Toast mesajı verebiliriz)
    @Override
    public void onEditClick(Transaction transaction) {
        Toast.makeText(getContext(), "Go to Transactions to edit", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(Transaction transaction) {
        Toast.makeText(getContext(), "Go to Transactions to delete", Toast.LENGTH_SHORT).show();
    }
}