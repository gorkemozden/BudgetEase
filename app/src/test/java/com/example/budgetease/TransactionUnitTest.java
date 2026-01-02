package com.example.budgetease;

import org.junit.Test;
import static org.junit.Assert.*;
import com.example.budgetease.models.Transaction;

public class TransactionUnitTest {

    @Test
    public void transaction_model_isCorrect() {
        // 1. HAZIRLIK (Arrange)
        // Test etmek istediğimiz senaryoyu kuruyoruz.
        // Mesela: "Kahve" adında, 50 TL'lik bir Gider (Expense) oluşturalım.
        String id = "123";
        String title = "Kahve";
        double amount = 50.0;
        String type = "Expense";
        String category = "Yemek";
        String date = "Nov 15, 2025";

        Transaction transaction = new Transaction(id, title, amount, type, category, date);

        // 2. AKSİYON (Act) - Genelde bir metod çağrılır ama model testinde getter'ları çağırırız.
        // Oluşturduğumuz objeden verileri geri isteyelim.
        double getAmount = transaction.getAmount();
        String getTitle = transaction.getTitle();
        String getType = transaction.getType();

        // 3. KONTROL (Assert)
        // Beklediğimiz değer ile gelen değer aynı mı?
        // assertEquals(Beklenen, Gelen);

        // Başlık "Kahve" mi?
        assertEquals("Kahve", getTitle);

        // Tutar 50.0 mı? (Sondaki 0.001 hata payıdır, double sayılarda zorunludur)
        assertEquals(50.0, getAmount, 0.001);

        // Tipi "Expense" mi?
        assertEquals("Expense", getType);

        // Tipi "Income" OLMAMALI (Bunu da test edebiliriz)
        assertNotEquals("Income", getType);
    }
}