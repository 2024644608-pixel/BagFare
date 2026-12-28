package com.example.bagfare;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toolbar;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity {
    LinearLayout root, body;
    EditText weight, rate;
    RadioButton business;
    TextView result;

    // Replace with your own GitHub repository link
    static final String URL = "https://github.com/2024644608-pixel/BagFare.git";
    // Toolbar colour
    final int teal = 0xff00574f;

    // Back button: from the About page, return to the calculator
    final OnBackPressedCallback back = new OnBackPressedCallback(false) {
        @Override public void handleOnBackPressed() { form(); }
    };

    int dp(int n) {
        return Math.round(getResources().getDisplayMetrics().density * n);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        getOnBackPressedDispatcher().addCallback(this, back);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        setContentView(root);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (v, i) -> {
            androidx.core.graphics.Insets b = i.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars()
                            | androidx.core.view.WindowInsetsCompat.Type.ime());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return i;
        });

        Toolbar bar = new Toolbar(new ContextThemeWrapper(
                this, android.R.style.Theme_Material));
        bar.setBackgroundColor(teal);
        bar.setTitleTextColor(-1); // white
        bar.setTitle(R.string.app_name);
        root.addView(bar);
        bar.getMenu().add("Share").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        bar.getMenu().add("About");
        bar.setOnMenuItemClickListener(m -> {
            if ("Share".contentEquals(m.getTitle())) share(); else about();
            return true;
        });

        ScrollView scroll = new ScrollView(this);
        root.addView(scroll);
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20), dp(16), dp(20), dp(20));
        scroll.addView(body);
        form();
    }

    // Show the calculator screen
    void form() {
        back.setEnabled(false);
        body.removeAllViews();
        getLayoutInflater().inflate(R.layout.form_visit, body, true);
        weight = body.findViewById(R.id.weight);
        rate = body.findViewById(R.id.rate);
        business = body.findViewById(R.id.business);
        result = body.findViewById(R.id.result);
        Button calculateButton = body.findViewById(R.id.calculateFee);
        calculateButton.setOnClickListener(view -> calculate());
    }

    // Read a number; show an error if empty or invalid
    BigDecimal read(EditText field) {
        try {
            BigDecimal n = new BigDecimal(field.getText().toString().trim());
            if (n.signum() >= 0) return n;
        } catch (NumberFormatException ignored) {
            // blank or incomplete input
        }
        field.setError("Enter zero or a positive number, e.g. 12.5");
        field.requestFocus();
        return null;
    }

    String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    void calculate() {
        result.setText("");
        BigDecimal kg = read(weight);
        if (kg == null) return;
        BigDecimal price = read(rate);
        if (price == null) return;

        BigDecimal limit = BigDecimal.valueOf(business.isChecked() ? 40 : 20);
        BigDecimal excess = kg.subtract(limit).max(BigDecimal.ZERO);
        BigDecimal fee = excess.multiply(price);
        BigDecimal total = fee.multiply(new BigDecimal("1.08"));

        result.setText("Excess weight: " + excess.stripTrailingZeros().toPlainString()
                + " kg\nExcess charge: RM " + money(fee)
                + "\nTotal payable: RM " + money(total));
    }

    TextView label(String text) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(18);
        body.addView(v);
        return v;
    }

    void about() {
        back.setEnabled(true);
        body.removeAllViews();
        label("About BagFare");
        label("An excess baggage fee estimator for ICT602.");
        label("Developer: MUHAMMAD IZWAN BIN HAMZAH");
        label("Group: YOUR GROUP");
        label("Student number: YOUR 2024644608");
        label("Programme code: CDCS240");
        label("Copyright 2026 MUHAMMAD IZWAN BIN HAMZAH");

        TextView link = label(URL);
        android.text.util.Linkify.addLinks(link, android.text.util.Linkify.WEB_URLS);
        link.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());

        Button b = new Button(this);
        b.setText("Back to calculator");
        b.setOnClickListener(v -> form());
        body.addView(b);
    }

    void share() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, URL);
        startActivity(Intent.createChooser(send, "Share BagFare"));
    }
}