package com.example.budgetease.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.budgetease.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ProfileFragment extends Fragment {

    private TextView tvName;
    private CardView cardProfile, cardContactUs, cardLogout;

    // Verileri kaydetmek için anahtar kelime
    private static final String PREFS_NAME = "BudgetEasePrefs";
    private static final String KEY_USER_NAME = "UserName";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // UI Elemanları
        tvName = view.findViewById(R.id.tv_user_name);
        cardProfile = view.findViewById(R.id.card_profile_info);
        cardContactUs = view.findViewById(R.id.card_contact_us);
        cardLogout = view.findViewById(R.id.card_logout);

        // Kayıtlı ismi yükle
        loadUserData();

        // 1. İsim Değiştirme
        cardProfile.setOnClickListener(v -> showEditNameDialog());

        // 2. Contact Us (Mesaj Gönderme)
        cardContactUs.setOnClickListener(v -> showContactUsDialog());

        // 3. Logout
        cardLogout.setOnClickListener(v -> showLogoutConfirmation());

        return view;
    }

    private void loadUserData() {
        SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedName = prefs.getString(KEY_USER_NAME, "Student User");
        tvName.setText(savedName);
    }

    private void showEditNameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Update Name");

        final EditText input = new EditText(getContext());
        input.setHint("Enter your name");
        input.setText(tvName.getText().toString());
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                tvName.setText(newName);

                // İsmi Hafızaya Kaydet
                SharedPreferences prefs = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putString(KEY_USER_NAME, newName).apply();

                Toast.makeText(getContext(), "Name updated!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showContactUsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Contact Us");
        builder.setMessage("Send us your feedback or report a bug.");

        final EditText input = new EditText(getContext());
        input.setHint("Type your message here...");
        input.setMinLines(3); // Biraz daha büyük kutu olsun
        builder.setView(input);

        builder.setPositiveButton("Send", (dialog, which) -> {
            String message = input.getText().toString().trim();
            if (!message.isEmpty()) {
                sendFeedbackToFirebase(message);
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void sendFeedbackToFirebase(String message) {
        // Firebase'de "feedback" adında yeni bir tabloya yazıyoruz
        DatabaseReference feedbackRef = FirebaseDatabase.getInstance().getReference("feedback");

        // Push: Benzersiz bir ID ile ekler (üst üste yazmaz)
        String feedbackId = feedbackRef.push().getKey();
        if (feedbackId != null) {
            feedbackRef.child(feedbackId).setValue(message)
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Message sent! Thank you.", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to send message.", Toast.LENGTH_SHORT).show());
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(getContext())
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                    getActivity().finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}