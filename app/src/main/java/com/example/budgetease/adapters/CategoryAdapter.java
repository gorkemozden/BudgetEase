package com.example.budgetease.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetease.R;
import com.example.budgetease.models.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<Category> categoryList;
    private OnCategoryClickListener listener; // Fragment ile konuşacak elçimiz

    // 1. Haberleşme Hattını Tanımlıyoruz (Interface)
    // Fragment bu metodları kendi içinde dolduracak.
    public interface OnCategoryClickListener {
        void onEditClick(Category category);   // "Düzenleye basıldı" sinyali
        void onDeleteClick(Category category); // "Sile basıldı" sinyali
    }

    // 2. Constructor (Yapıcı Metod)
    // Adapter oluşturulurken bize Listeyi ve Dinleyiciyi (Fragment'ı) ver diyoruz.
    public CategoryAdapter(List<Category> categoryList, OnCategoryClickListener listener) {
        this.categoryList = categoryList;
        this.listener = listener;
    }

    // 3. Tasarımı Şişirme (Inflate)
    // item_category.xml dosyasını Java koduna çevirir.
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    // 4. Veriyi Bağlama (Binding) - ASIL İŞ BURADA
    // Her bir satır için çalışır. Veriyi alır, tasarımdaki yerlerine yazar.
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category currentCategory = categoryList.get(position);

        // İsmi yaz
        holder.textName.setText(currentCategory.getName());

        // Rengi ayarla (String kodu, Renge çeviriyoruz)
        try {
            holder.viewColor.setCardBackgroundColor(Color.parseColor(currentCategory.getColorCode()));
        } catch (Exception e) {
            // Eğer renk kodu hatalıysa varsayılan gri yap (Uygulama çökmesin)
            holder.viewColor.setCardBackgroundColor(Color.GRAY);
        }

        // Tıklama Olayları
        // Düzenle ikonuna basılınca:
        holder.btnEdit.setOnClickListener(v -> {
            listener.onEditClick(currentCategory); // Fragment'a haber ver
        });

        // Sil ikonuna basılınca:
        holder.btnDelete.setOnClickListener(v -> {
            listener.onDeleteClick(currentCategory); // Fragment'a haber ver
        });
    }

    // 5. Liste Boyutu
    // Listede kaç eleman var? Ona göre o kadar kutucuk oluşturur.
    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    // 6. ViewHolder Sınıfı
    // XML'deki görünümleri (TextView, ImageView) Java değişkenleriyle eşleştirir.
    public static class CategoryViewHolder extends RecyclerView.ViewHolder {

        TextView textName;
        CardView viewColor;
        ImageView btnEdit, btnDelete;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);

            textName = itemView.findViewById(R.id.text_category_name);
            viewColor = itemView.findViewById(R.id.view_category_color);
            btnEdit = itemView.findViewById(R.id.btn_edit_category);
            btnDelete = itemView.findViewById(R.id.btn_delete_category);
        }
    }
}