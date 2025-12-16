package com.example.budgetease.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetease.R;
import com.example.budgetease.models.Transaction;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactionList;
    private OnTransactionClickListener listener;

    public interface OnTransactionClickListener {
        void onEditClick(Transaction transaction);
        void onDeleteClick(Transaction transaction);
    }

    public TransactionAdapter(List<Transaction> transactionList, OnTransactionClickListener listener) {
        this.transactionList = transactionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction current = transactionList.get(position);

        holder.textTitle.setText(current.getTitle());
        holder.textCategory.setText(current.getCategory());
        holder.textDate.setText(current.getDate());

        // Renk ve İşaret Ayarlaması
        if ("Income".equals(current.getType())) {
            holder.textAmount.setText("+" + current.getAmount() + "₺");
            holder.textAmount.setTextColor(Color.parseColor("#4CAF50")); // Yeşil
            holder.textCategory.setBackgroundColor(Color.parseColor("#E8F5E9")); // Açık yeşil arka plan
        } else {
            holder.textAmount.setText("-" + current.getAmount() + "₺");
            holder.textAmount.setTextColor(Color.parseColor("#F44336")); // Kırmızı
            holder.textCategory.setBackgroundColor(Color.parseColor("#FFEBEE")); // Açık kırmızı arka plan
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(current));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(current));
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textCategory, textAmount, textDate;
        ImageView btnEdit, btnDelete;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.text_trans_title);
            textCategory = itemView.findViewById(R.id.text_trans_category);
            textAmount = itemView.findViewById(R.id.text_trans_amount);
            textDate = itemView.findViewById(R.id.text_trans_date);
            btnEdit = itemView.findViewById(R.id.btn_edit_trans);
            btnDelete = itemView.findViewById(R.id.btn_delete_trans);
        }
    }
}