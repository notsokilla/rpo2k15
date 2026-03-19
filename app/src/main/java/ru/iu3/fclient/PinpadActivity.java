package ru.iu3.fclient;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class PinpadActivity extends AppCompatActivity {

    private StringBuilder pin = new StringBuilder();
    private TextView pinDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pinpad);

        pinDisplay = findViewById(R.id.pinDisplay);

        // Обработка параметров из enterPin
        TextView ta = findViewById(R.id.txtAmount);
        String amt = getIntent().getStringExtra("amount");
        if (amt != null && !amt.isEmpty()) {
            try {
                Long f = Long.valueOf(amt);
                DecimalFormat df = new DecimalFormat("#,###,###,##0.00");
                String s = df.format(f);
                ta.setText("Сумма: " + s + " коп.");
            } catch (NumberFormatException e) {
                ta.setText("Сумма: " + amt);
            }
        }

        TextView tp = findViewById(R.id.txtPtc);
        int pts = getIntent().getIntExtra("ptc", 0);
        if (pts == 2)
            tp.setText("Осталось две попытки");
        else if (pts == 1)
            tp.setText("Осталась одна попытка");
        else
            tp.setText("Попыток: " + pts);

        // Обработчики кнопок цифровой клавиатуры
        setupButton(R.id.btn0, "0");
        setupButton(R.id.btn1, "1");
        setupButton(R.id.btn2, "2");
        setupButton(R.id.btn3, "3");
        setupButton(R.id.btn4, "4");
        setupButton(R.id.btn5, "5");
        setupButton(R.id.btn6, "6");
        setupButton(R.id.btn7, "7");
        setupButton(R.id.btn8, "8");
        setupButton(R.id.btn9, "9");

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            pin.setLength(0);
            updatePinDisplay();
        });

        findViewById(R.id.btnEnter).setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("pin", pin.toString());
            setResult(RESULT_OK, result);
            finish();
        });

        findViewById(R.id.btnCancel).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void setupButton(int id, String value) {
        findViewById(id).setOnClickListener(v -> {
            if (pin.length() < 4) {
                pin.append(value);
                updatePinDisplay();
            }
        });
    }

    private void updatePinDisplay() {
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < pin.length(); i++) {
            masked.append("•");
        }
        pinDisplay.setText(masked.toString());
    }
}