package com.royalcasino.app;

import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private int balance;
    private boolean bonusReceived;
    private TextView balanceText;

    private final Random random = new Random();

    private final String[] symbols = {
            "🍒", "🍋", "🍉", "🍇", "💎", "7️⃣"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        balanceText = findViewById(R.id.balanceText);

        balance = getPreferences(MODE_PRIVATE)
                .getInt("balance", 10000);

        bonusReceived = getPreferences(MODE_PRIVATE)
                .getBoolean("bonusReceived", false);

        updateBalance();

        findViewById(R.id.slotsButton).setOnClickListener(v -> openSlots());

        findViewById(R.id.rouletteButton).setOnClickListener(v ->
                Toast.makeText(this, "Рулетка скоро появится!",
                        Toast.LENGTH_SHORT).show());

        findViewById(R.id.pokerButton).setOnClickListener(v ->
                Toast.makeText(this, "Покер скоро появится!",
                        Toast.LENGTH_SHORT).show());

        Button bonusButton = findViewById(R.id.bonusButton);

        if (bonusReceived) {
            bonusButton.setText("BONUS RECEIVED");
            bonusButton.setEnabled(false);
        }

        bonusButton.setOnClickListener(v -> {
            if (!bonusReceived) {
                balance += 1000;
                bonusReceived = true;

                saveData();
                updateBalance();

                bonusButton.setText("BONUS RECEIVED");
                bonusButton.setEnabled(false);

                Toast.makeText(this, "+1000 виртуальных монет!",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveData() {
        getPreferences(MODE_PRIVATE)
                .edit()
                .putInt("balance", balance)
                .putBoolean("bonusReceived", bonusReceived)
                .apply();
    }

    private void updateBalance() {
        balanceText.setText(
                NumberFormat.getIntegerInstance(Locale.US)
                        .format(balance) + " 🪙"
        );
    }

    private void openSlots() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 20, 30, 20);
        layout.setBackgroundColor(Color.rgb(25, 29, 24));

        TextView title = new TextView(this);
        title.setText("🎰 ROYAL SLOTS");
        title.setTextColor(Color.rgb(183, 255, 57));
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 15, 0, 20);
        layout.addView(title);

        TextView reels = new TextView(this);
        reels.setText("🍒  🍋  🍉");
        reels.setTextColor(Color.WHITE);
        reels.setTextSize(38);
        reels.setGravity(Gravity.CENTER);
        reels.setPadding(0, 20, 0, 20);
        layout.addView(reels);

        TextView balanceInfo = new TextView(this);
        balanceInfo.setTextColor(Color.WHITE);
        balanceInfo.setTextSize(16);
        balanceInfo.setGravity(Gravity.CENTER);
        layout.addView(balanceInfo);

        EditText betInput = new EditText(this);
        betInput.setHint("Ставка (например, 100)");
        betInput.setInputType(2);
        betInput.setTextColor(Color.WHITE);
        betInput.setHintTextColor(Color.LTGRAY);
        betInput.setGravity(Gravity.CENTER);
        layout.addView(betInput);

        TextView result = new TextView(this);
        result.setTextColor(Color.rgb(183, 255, 57));
        result.setTextSize(17);
        result.setGravity(Gravity.CENTER);
        result.setPadding(0, 15, 0, 15);
        layout.addView(result);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(layout)
                .setNegativeButton("ЗАКРЫТЬ", null)
                .setCancelable(true)
                .create();

        Button spinButton = new Button(this);
        spinButton.setText("SPIN 🎰");
        spinButton.setTextColor(Color.BLACK);
        spinButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(183, 255, 57)));

        layout.addView(spinButton);

        spinButton.setOnClickListener(v -> {

            String input = betInput.getText().toString().trim();

            if (input.isEmpty()) {
                result.setText("Введите ставку!");
                return;
            }

            int bet;

            try {
                bet = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                result.setText("Неверная ставка!");
                return;
            }

            if (bet <= 0 || bet > balance) {
                result.setText("Недостаточно монет или неверная ставка!");
                return;
            }

            balance -= bet;

            String first = symbols[random.nextInt(symbols.length)];
            String second = symbols[random.nextInt(symbols.length)];
            String third = symbols[random.nextInt(symbols.length)];

            reels.setText(first + "  " + second + "  " + third);

            int multiplier = 0;

            if (first.equals(second) && second.equals(third)) {
                multiplier = first.equals("7️⃣") ? 10 : 8;
            } else if (first.equals(second)
                    || first.equals(third)
                    || second.equals(third)) {
                multiplier = 2;
            }

            int winnings = bet * multiplier;
            balance += winnings;

            saveData();
            updateBalance();

            balanceInfo.setText("Баланс: " + balance + " 🪙");

            if (winnings > 0) {
                result.setText("🎉 ВЫИГРЫШ: +" + winnings + " монет!");
            } else {
                result.setText("Не повезло! Попробуй ещё раз.");
            }
        });

        balanceInfo.setText("Баланс: " + balance + " 🪙");

        dialog.show();
    }
}