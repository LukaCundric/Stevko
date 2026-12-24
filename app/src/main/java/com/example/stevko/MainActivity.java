package com.example.stevko;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private int euro = 0;
    private int navadne = 0;

    private SharedPreferences shramba;
    private TextView stevecEuro;
    private TextView stevecNavadne;
    private Button minusEuro;
    private Button minusNavadne;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Vedno svetel izgled
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Da vsebina ni skrita pod vrstico stanja in navigacijo
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets rob = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(rob.left, rob.top, rob.right, rob.bottom);
            return insets;
        });

        stevecEuro = findViewById(R.id.stevecEuro);
        stevecNavadne = findViewById(R.id.stevecNavadne);
        minusEuro = findViewById(R.id.minusEuro);
        minusNavadne = findViewById(R.id.minusNavadne);
        Button plusEuro = findViewById(R.id.plusEuro);
        Button plusNavadne = findViewById(R.id.plusNavadne);

        plusEuro.setText(napisGumba("EURO"));
        plusNavadne.setText(napisGumba("NAVADNE"));

        // Preberi shranjeni stevili
        shramba = getSharedPreferences("stevec_palet", MODE_PRIVATE);
        euro = shramba.getInt("euro", 0);
        navadne = shramba.getInt("navadne", 0);

        plusEuro.setOnClickListener(v -> {
            vibriraj(v);
            euro++;
            osvezi();
        });

        plusNavadne.setOnClickListener(v -> {
            vibriraj(v);
            navadne++;
            osvezi();
        });

        minusEuro.setOnClickListener(v -> {
            if (euro > 0) euro--;
            osvezi();
        });

        minusNavadne.setOnClickListener(v -> {
            if (navadne > 0) navadne--;
            osvezi();
        });

        findViewById(R.id.ponastavi).setOnClickListener(v -> vprasajPonastavi());

        osvezi();
    }

    // Prikaze in shrani obe stevili
    private void osvezi() {
        stevecEuro.setText(String.valueOf(euro));
        stevecNavadne.setText(String.valueOf(navadne));

        minusEuro.setEnabled(euro > 0);
        minusEuro.setAlpha(euro > 0 ? 1f : 0.4f);
        minusNavadne.setEnabled(navadne > 0);
        minusNavadne.setAlpha(navadne > 0 ? 1f : 0.4f);

        shramba.edit()
                .putInt("euro", euro)
                .putInt("navadne", navadne)
                .apply();
    }

    private void vprasajPonastavi() {
        new AlertDialog.Builder(this)
                .setTitle("Ponastavim števec?")
                .setMessage("Euro: " + euro + "\nNavadne: " + navadne
                        + "\n\nObe števili bosta 0.")
                .setPositiveButton("Ponastavi", (dialog, which) -> {
                    euro = 0;
                    navadne = 0;
                    osvezi();
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    private void vibriraj(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    // Velik "+1" in pod njim manjsi napis
    private SpannableString napisGumba(String ime) {
        SpannableString besedilo = new SpannableString("+1\n" + ime);
        besedilo.setSpan(new RelativeSizeSpan(0.4f), 3, besedilo.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return besedilo;
    }
}