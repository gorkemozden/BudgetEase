package com.example.budgetease.fragments;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetease.R;
import com.example.budgetease.adapters.CategoryAdapter;
import com.example.budgetease.models.Category;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CategoriesFragment extends Fragment implements CategoryAdapter.OnCategoryClickListener {

    // Gerekli Değişkenler
    private RecyclerView recyclerView;
    private CategoryAdapter adapter;
    private List<Category> categoryList;
    private DatabaseReference databaseRef; // Firebase bağlantı noktası

    // Dialog içindeki seçilen rengi tutmak için (Varsayılan Turuncu)
    private String selectedColor = "#FF9800";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 1. Tasarımı Bağla (fragment_categories.xml)
        View view = inflater.inflate(R.layout.fragment_categories, container, false);

        // 2. Firebase Kurulumu
        // "categories" başlığı altındaki verilerle çalışacağız
        databaseRef = FirebaseDatabase.getInstance().getReference("categories");

        // 3. RecyclerView Kurulumu
        recyclerView = view.findViewById(R.id.recycler_categories);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        categoryList = new ArrayList<>();
        // Adapter'ı oluştururken "this" diyerek tıklama olaylarını bu sayfada yöneteceğimizi söylüyoruz
        adapter = new CategoryAdapter(categoryList, this);
        recyclerView.setAdapter(adapter);

        // 4. Verileri Yükle
        loadCategories();

        // 5. Ekleme Butonu (FAB)
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_category);
        fabAdd.setOnClickListener(v -> showAddOrEditDialog(null)); // null gönderiyoruz çünkü yeni ekleme yapıyoruz

        return view;
    }

    // --- GÖREV 1: Verileri Firebase'den Çekme ---
    private void loadCategories() {
        // addValueEventListener: Veritabanını canlı dinler. Değişiklik olursa anında çalışır.
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categoryList.clear(); // Listeyi temizle (üst üste eklenmesin diye)

                // Gelen verileri tek tek gez
                for (DataSnapshot data : snapshot.getChildren()) {
                    Category category = data.getValue(Category.class);
                    categoryList.add(category);
                }

                // Adapter'a haber ver: "Veri değişti, listeyi yenile!"
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load categories", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- GÖREV 2: Ekleme ve Düzenleme Dialog Penceresi ---
    private void showAddOrEditDialog(Category currentCategory) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_category, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        // Arka planı şeffaf yap (Köşeler yuvarlak görünsün diye)
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // Dialog içindeki elemanları bul
        EditText etName = dialogView.findViewById(R.id.et_category_name);
        Button btnSave = dialogView.findViewById(R.id.btn_save);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);

        // Renk Kutularını Bul ve Tıklama Olayı Ekle
        View color1 = dialogView.findViewById(R.id.color_1);
        View color2 = dialogView.findViewById(R.id.color_2);
        View color3 = dialogView.findViewById(R.id.color_3);
        View color4 = dialogView.findViewById(R.id.color_4);
        View color5 = dialogView.findViewById(R.id.color_5);

        // Basit renk seçimi mantığı (Hangi kutuya basılırsa o rengi değişkene ata)
        color1.setOnClickListener(v -> selectedColor = "#FF9800"); // Turuncu
        color2.setOnClickListener(v -> selectedColor = "#2196F3"); // Mavi
        color3.setOnClickListener(v -> selectedColor = "#4CAF50"); // Yeşil
        color4.setOnClickListener(v -> selectedColor = "#E91E63"); // Pembe
        color5.setOnClickListener(v -> selectedColor = "#9C27B0"); // Mor

        // --- DÜZENLEME MODU KONTROLÜ ---
        if (currentCategory != null) {
            // Eğer düzenleme yapıyorsak, eski verileri kutucuklara doldur
            etName.setText(currentCategory.getName());
            selectedColor = currentCategory.getColorCode();
            btnSave.setText("Update");
        } else {
            // Yeni ekleme ise varsayılan renk
            selectedColor = "#FF9800";
            btnSave.setText("Save");
        }

        // Kaydet Butonu
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                etName.setError("Name required");
                return;
            }

            if (currentCategory == null) {
                // --- YENİ EKLEME ---
                String id = databaseRef.push().getKey(); // Yeni rastgele ID oluştur
                Category newCategory = new Category(id, name, selectedColor);
                databaseRef.child(id).setValue(newCategory); // Firebase'e yaz
                Toast.makeText(getContext(), "Category Added", Toast.LENGTH_SHORT).show();
            } else {
                // --- GÜNCELLEME ---
                String id = currentCategory.getId();
                Category updatedCategory = new Category(id, name, selectedColor);
                databaseRef.child(id).setValue(updatedCategory); // Var olan ID üzerine yaz
                Toast.makeText(getContext(), "Category Updated", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    // --- GÖREV 3: Silme Dialog Penceresi ---
    private void showDeleteDialog(Category category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_delete, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        Button btnConfirm = dialogView.findViewById(R.id.btn_confirm_delete);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel_delete);

        btnConfirm.setOnClickListener(v -> {
            // Firebase'den sil
            databaseRef.child(category.getId()).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Category Deleted", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Error deleting", Toast.LENGTH_SHORT).show());
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    // Adapter'dan gelen sinyaller (Interface Metodları)
    @Override
    public void onEditClick(Category category) {
        showAddOrEditDialog(category); // Düzenleme modunda aç
    }

    @Override
    public void onDeleteClick(Category category) {
        showDeleteDialog(category); // Silme onayı aç
    }
}