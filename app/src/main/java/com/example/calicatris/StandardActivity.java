
package com.example.calicatris;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

public class StandardActivity extends AppCompatActivity {

    TextView display, history;
    String current = "0";
    String operation = "";
    double firstNumber = 0;
    boolean newNumber = true;

    String[] keys = {
            "AC", "±", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "⌫", "0", ".", "="
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

        display = findViewById(R.id.display);
        history = findViewById(R.id.history);

        LinearLayout keypad = findViewById(R.id.keypad);

        for (int i = 0; i < 5; i++) {

            LinearLayout row = new LinearLayout(this);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(56)
                    );

            rowParams.bottomMargin = dp(8);
            keypad.addView(row, rowParams);

            for (int j = 0; j < 4; j++) {

                String key = keys[i * 4 + j];

                Button button = new Button(this);
                button.setText(key);
                button.setTextSize(20);
                button.setAllCaps(false);
                button.setPadding(0, 0, 0, 0);
                button.setTextColor(Color.WHITE);

                int color = Color.parseColor("#222D49");

                if ("+−×÷".contains(key)) {
                    color = Color.parseColor("#453276");
                }

                if (key.equals("=")) {
                    color = Color.parseColor("#B99CFF");
                    button.setTextColor(
                            Color.parseColor("#0B1022"));
                }

                GradientDrawable bg =
                        new GradientDrawable();

                bg.setColor(color);
                bg.setCornerRadius(dp(14));
                bg.setStroke(dp(1),
                        Color.parseColor("#7259BD"));

                button.setBackgroundTintList(null);
                button.setBackground(bg);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                1
                        );

                params.setMargins(dp(3), 0, dp(3), 0);
                row.addView(button, params);

                button.setOnClickListener(v -> press(key));
            }
        }
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }

    private String format(double number) {
        if (!Double.isFinite(number)) {
            return "Error";
        }

        return BigDecimal.valueOf(number)
                .stripTrailingZeros()
                .toPlainString();
    }

    private void press(String key) {

        if (key.equals("AC")) {
            current = "0";
            operation = "";
            firstNumber = 0;
            newNumber = true;
            history.setText("");
            display.setText(current);
            return;
        }

        if (current.equals("Error")) {
            if (!key.matches("[0-9]") &&
                    !key.equals(".")) return;

            current = "0";
            operation = "";
            newNumber = true;
        }

        if (key.matches("[0-9]")) {

            if (newNumber || current.equals("0")) {
                current = key;
            } else if (current.length() < 16) {
                current += key;
            }

            newNumber = false;

        } else if (key.equals(".")) {

            if (newNumber) {
                current = "0.";
                newNumber = false;
            } else if (!current.contains(".")) {
                current += ".";
            }

        } else if (key.equals("⌫")) {

            if (!newNumber) {
                if (current.length() > 1) {
                    current = current.substring(
                            0, current.length() - 1);
                } else {
                    current = "0";
                }

                if (current.equals("-")) {
                    current = "0";
                }
            }

        } else if (key.equals("±")) {

            if (!current.equals("0")) {
                if (current.startsWith("-")) {
                    current = current.substring(1);
                } else {
                    current = "-" + current;
                }
            }

        } else if (key.equals("%")) {

            current = format(
                    Double.parseDouble(current) / 100
            );

            newNumber = false;

        } else if (key.equals("=")) {

            calculate();

        } else {

            if (!operation.isEmpty() && !newNumber) {
                calculate();
                if (current.equals("Error")) {
                    display.setText(current);
                    return;
                }
            }

            firstNumber = Double.parseDouble(current);
            operation = key;
            newNumber = true;

            history.setText(
                    format(firstNumber) + " " + operation
            );
        }

        display.setText(current);
    }

    private void calculate() {

        if (operation.isEmpty() || newNumber) {
            return;
        }

        double secondNumber =
                Double.parseDouble(current);

        double result = 0;

        switch (operation) {

            case "+":
                result = firstNumber + secondNumber;
                break;

            case "−":
                result = firstNumber - secondNumber;
                break;

            case "×":
                result = firstNumber * secondNumber;
                break;

            case "÷":
                if (secondNumber == 0) {
                    current = "Error";
                    history.setText("Division by zero");
                    operation = "";
                    newNumber = true;
                    return;
                }

                result = firstNumber / secondNumber;
                break;
        }

        history.setText(
                format(firstNumber) + " " +
                        operation + " " +
                        format(secondNumber) + " ="
        );

        current = format(result);
        operation = "";
        newNumber = true;
    }
}
