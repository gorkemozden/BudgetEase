package com.example.budgetease.fragments;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetease.R;
import com.example.budgetease.adapters.TransactionAdapter;
import com.example.budgetease.models.Category;
import com.example.budgetease.models.Transaction;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.example.budgetease.utils.AppExecutors;
import android.util.Log;

public class TransactionsFragment extends Fragment implements TransactionAdapter.OnTransactionClickListener {

    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;
    private DatabaseReference transactionRef;
    private DatabaseReference categoryRef;

    // Kategorileri Spinner'da göstermek için listeye ihtiyacımız var
    private List<String> categoryNames = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transactions, container, false);

        // Firebase Referansları
        transactionRef = FirebaseDatabase.getInstance().getReference("transactions");
        categoryRef = FirebaseDatabase.getInstance().getReference("categories");

        // RecyclerView Kurulumu
        recyclerView = view.findViewById(R.id.recycler_transactions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(transactionList, this);
        recyclerView.setAdapter(adapter);

        // Verileri Yükle
        loadTransactions();
        loadCategories(); // Spinner için kategorileri önceden yükle

        // Ekleme Butonu
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_transaction);
        fabAdd.setOnClickListener(v -> showAddOrEditDialog(null));

        return view;
    }

    // --- Kategorileri Yükle (Spinner İçin) ---
    private void loadCategories() {
        categoryRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categoryNames.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Category cat = data.getValue(Category.class);
                    if (cat != null) {
                        categoryNames.add(cat.getName());
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    // --- İşlemleri Yükle (Liste İçin) ---
    private void loadTransactions() {
        transactionRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Background Thread'de işlem yap
                AppExecutors.getInstance().diskIO().execute(() -> {
                    Log.d("Threading", "Loading transactions on: " + Thread.currentThread().getName());
                    List<Transaction> tempList = new ArrayList<>();
                    for (DataSnapshot data : snapshot.getChildren()) {
                        Transaction transaction = data.getValue(Transaction.class);
                        tempList.add(transaction);
                    }
                    // Listeyi ters çevir (En yeni en üstte olsun)
                    java.util.Collections.reverse(tempList);

                    // UI Güncellemesi için Main Thread'e dön
                    AppExecutors.getInstance().mainThread().execute(() -> {
                        Log.d("Threading", "Updating UI on: " + Thread.currentThread().getName());
                        transactionList.clear();
                        transactionList.addAll(tempList);
                        adapter.notifyDataSetChanged();
                    });
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Error loading transactions", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // --- Ekleme/Düzenleme Dialogu ---
    private void showAddOrEditDialog(Transaction currentTransaction) {
        if (categoryNames.isEmpty()) {
            Toast.makeText(getContext(), "Please add a category first!", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_transaction, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // View'ları bul
        EditText etTitle = dialogView.findViewById(R.id.et_trans_title);
        EditText etAmount = dialogView.findViewById(R.id.et_trans_amount);
        Spinner spinner = dialogView.findViewById(R.id.spinner_categories);
        RadioButton rbExpense = dialogView.findViewById(R.id.rb_expense);
        RadioButton rbIncome = dialogView.findViewById(R.id.rb_income);
        Button btnSave = dialogView.findViewById(R.id.btn_save_trans);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel_trans);

        // Spinner'ı Doldur
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_dropdown_item, categoryNames);
        spinner.setAdapter(spinnerAdapter);

        // Düzenleme Modu Kontrolü
        if (currentTransaction != null) {
            etTitle.setText(currentTransaction.getTitle());
            etAmount.setText(String.valueOf(currentTransaction.getAmount()));

            if (currentTransaction.getType().equals("Income"))
                rbIncome.setChecked(true);
            else
                rbExpense.setChecked(true);

            // Kategoriyi spinnerda seçili hale getir
            int spinnerPosition = spinnerAdapter.getPosition(currentTransaction.getCategory());
            spinner.setSelection(spinnerPosition);
        }

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);
            String type = rbIncome.isChecked() ? "Income" : "Expense";
            String category = spinner.getSelectedItem().toString();

            // Tarihi otomatik alıyoruz (Bugün)
            String date = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());

            if (currentTransaction == null) {
                // Yeni Kayıt
                AppExecutors.getInstance().diskIO().execute(() -> {
                    Log.d("Threading", "Saving transaction on: " + Thread.currentThread().getName());
                    String id = transactionRef.push().getKey();
                    Transaction newTrans = new Transaction(id, title, amount, type, category, date);
                    transactionRef.child(id).setValue(newTrans);

                    AppExecutors.getInstance().mainThread().execute(
                            () -> Toast.makeText(getContext(), "Transaction Added", Toast.LENGTH_SHORT).show());
                });
            } else {
                // Güncelleme (Tarihi güncellemiyoruz, eskisi kalıyor)
                AppExecutors.getInstance().diskIO().execute(() -> {
                    Log.d("Threading", "Updating transaction on: " + Thread.currentThread().getName());
                    Transaction updatedTrans = new Transaction(currentTransaction.getId(), title, amount, type,
                            category, currentTransaction.getDate());
                    transactionRef.child(currentTransaction.getId()).setValue(updatedTrans);

                    AppExecutors.getInstance().mainThread().execute(
                            () -> Toast.makeText(getContext(), "Transaction Updated", Toast.LENGTH_SHORT).show());
                });
            }
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // --- Silme Dialogu ---
    private void showDeleteDialog(Transaction transaction) {
        // Categories kısmında oluşturduğumuz dialog_delete.xml dosyasını burada da
        // kullanabiliriz!
        // Tasarım aynı olduğu için tekrar kod yazmaya gerek yok.
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_delete, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnConfirm = dialogView.findViewById(R.id.btn_confirm_delete);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel_delete);

        btnConfirm.setOnClickListener(v -> {
            AppExecutors.getInstance().diskIO().execute(() -> {
                Log.d("Threading", "Deleting transaction on: " + Thread.currentThread().getName());
                transactionRef.child(transaction.getId()).removeValue();

                AppExecutors.getInstance().mainThread()
                        .execute(() -> Toast.makeText(getContext(), "Transaction Deleted", Toast.LENGTH_SHORT).show());
            });
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onEditClick(Transaction transaction) {
        showAddOrEditDialog(transaction);
    }

    @Override
    public void onDeleteClick(Transaction transaction) {
        showDeleteDialog(transaction);
    }
}