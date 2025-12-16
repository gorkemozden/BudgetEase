package com.example.budgetease; // Senin paket ismin neyse o kalacak

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;

import com.example.budgetease.fragments.CalendarFragment;
import com.example.budgetease.fragments.CategoriesFragment;
import com.example.budgetease.fragments.HomeFragment;
import com.example.budgetease.fragments.ProfileFragment;
import com.example.budgetease.fragments.TransactionsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Uygulama ilk açıldığında HomeFragment görünsün
        replaceFragment(new HomeFragment());

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                replaceFragment(new HomeFragment());
            }
            else if (itemId == R.id.nav_transactions) {
                replaceFragment(new TransactionsFragment());
            }
            else if (itemId == R.id.nav_calendar) {
                replaceFragment(new CalendarFragment());
            }
            else if (itemId == R.id.nav_categories) {
                replaceFragment(new CategoriesFragment());
            }
            else if (itemId == R.id.nav_profile) {
                replaceFragment(new ProfileFragment());
            }

            return true;
        });
    }

    // Fragment değiştirme fonksiyonu
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }
}