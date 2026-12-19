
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

public class ScientificActivity extends AppCompatActivity {

    private TextView expressionView, resultView;
    private String expression = "";
    private boolean resultShown = false;

    private final String[] keys = {
            "sin", "cos", "tan", "√",
            "log", "ln", "x²", "xʸ",
            "(", ")", "π", "e",
            "AC", "⌫", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "±", "0", ".", "="
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scientific);

        expressionView = findViewById(R.id.scientificExpression);
        resultView = findViewById(R.id.scientificResult);

        LinearLayout keypad = findViewById(R.id.scientificKeypad);

        for (int i = 0; i < 8; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(60)
                    );
            rowParams.bottomMargin = dp(6);
            keypad.addView(row, rowParams);

            for (int j = 0; j < 4; j++) {
                String key = keys[i * 4 + j];

                Button button = new Button(this);
                button.setText(key);
                button.setTextSize(18);
                button.setAllCaps(false);
                button.setPadding(0, 0, 0, 0);

                int color = Color.parseColor("#222D49");

                if (key.equals("sin") || key.equals("cos") ||
                        key.equals("tan") || key.equals("√") ||
                        key.equals("log") || key.equals("ln") ||
                        key.equals("x²") || key.equals("xʸ") ||
                        key.equals("π") || key.equals("e")) {

                    color = Color.parseColor("#453276");
                }

                if (key.equals("=")) {
                    color = Color.parseColor("#B99CFF");
                    button.setTextColor(Color.parseColor("#0B1022"));
                } else {
                    button.setTextColor(Color.WHITE);
                }

                GradientDrawable background =
                        new GradientDrawable();

                background.setColor(color);
                background.setCornerRadius(dp(14));
                background.setStroke(
                        dp(1),
                        Color.parseColor("#7259BD")
                );

                button.setBackgroundTintList(null);
                button.setBackground(background);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                0, dp(54), 1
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

    private String format(double value) {
        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString();
    }

    private void updateDisplay() {
        expressionView.setText(
                expression.isEmpty() ? "0" : expression
        );
        resultView.setText("");
    }

    private void press(String key) {

        if (key.equals("AC")) {
            expression = "";
            resultShown = false;
            expressionView.setText("0");
            resultView.setText("0");
            return;
        }

        if (key.equals("⌫")) {
            if (resultShown) resultShown = false;

            if (!expression.isEmpty()) {
                expression = expression.substring(
                        0, expression.length() - 1
                );
            }
            updateDisplay();
            return;
        }

        if (key.equals("=")) {
            calculate();
            return;
        }

        if (key.equals("±")) {
            if (!expression.isEmpty()) {
                if (expression.startsWith("−(") &&
                        expression.endsWith(")")) {
                    expression = expression.substring(
                            2, expression.length() - 1
                    );
                } else {
                    expression = "−(" + expression + ")";
                }
                resultShown = false;
                updateDisplay();
            }
            return;
        }

        if (resultShown) {
            if (key.matches("[0-9]") || key.equals(".") ||
                    key.equals("(") || key.equals("π") ||
                    key.equals("e") || key.equals("√") ||
                    key.equals("sin") || key.equals("cos") ||
                    key.equals("tan") || key.equals("log") ||
                    key.equals("ln")) {
                expression = "";
            }
            resultShown = false;
        }

        String token = key;

        switch (key) {
            case "sin":
            case "cos":
            case "tan":
            case "log":
            case "ln":
                token = key + "(";
                break;
            case "√":
                token = "√(";
                break;
            case "x²":
                token = "^2";
                break;
            case "xʸ":
                token = "^";
                break;
        }

        if (key.equals(".")) {
            int p = expression.length() - 1;

            while (p >= 0 &&
                    (Character.isDigit(expression.charAt(p))
                            || expression.charAt(p) == '.')) {
                p--;
            }

            String lastNumber = expression.substring(p + 1);

            if (lastNumber.contains(".")) return;

            if (lastNumber.isEmpty()) {
                token = "0.";
            }
        }

        if (expression.isEmpty()) {
            if (key.equals("+") || key.equals("×") ||
                    key.equals("÷") || key.equals("xʸ") ||
                    key.equals("x²") || key.equals(")") ||
                    key.equals("%")) {
                return;
            }
        }

        if (!expression.isEmpty()) {
            char last = expression.charAt(expression.length() - 1);

            boolean compound =
                    token.endsWith("(") ||
                            token.equals("π") ||
                            token.equals("e");

            boolean digit =
                    Character.isDigit(token.charAt(0));

            boolean previousValue =
                    Character.isDigit(last) ||
                            last == ')' || last == 'π' ||
                            last == 'e' || last == '%';

            if ((compound && previousValue) ||
                    (digit && (last == ')' ||
                            last == 'π' || last == 'e' ||
                            last == '%'))) {
                expression += "×";
            }
        }

        expression += token;
        updateDisplay();
    }

    private void calculate() {
        if (expression.isEmpty()) return;

        try {
            double value = new Parser(expression).parse();

            if (!Double.isFinite(value)) {
                throw new ArithmeticException();
            }

            String answer = format(value);

            expressionView.setText(expression + " =");
            resultView.setText(answer);

            expression = answer;
            resultShown = true;

        } catch (RuntimeException exception) {
            resultView.setText("Error");
        }
    }

    private static class Parser {

        private final String text;
        private int pos = 0;

        Parser(String text) {
            this.text = text;
        }

        double parse() {
            double value = parseExpression();

            if (pos != text.length()) {
                throw new IllegalArgumentException();
            }

            return value;
        }

        private boolean match(String token) {
            if (text.startsWith(token, pos)) {
                pos += token.length();
                return true;
            }
            return false;
        }

        private double parseExpression() {
            double value = parseTerm();

            while (true) {
                if (match("+")) {
                    value += parseTerm();
                } else if (match("−") || match("-")) {
                    value -= parseTerm();
                } else {
                    return value;
                }
            }
        }

        private double parseTerm() {
            double value = parseUnary();

            while (true) {
                if (match("×")) {
                    value *= parseUnary();
                } else if (match("÷")) {
                    double divisor = parseUnary();

                    if (divisor == 0) {
                        throw new ArithmeticException();
                    }

                    value /= divisor;
                } else {
                    return value;
                }
            }
        }

        private double parseUnary() {
            if (match("+")) return parseUnary();
            if (match("−") || match("-")) {
                return -parseUnary();
            }
            return parsePower();
        }

        private double parsePower() {
            double value = parsePrimary();

            while (match("%")) {
                value /= 100.0;
            }

            if (match("^")) {
                value = Math.pow(value, parseUnary());
            }

            return value;
        }

        private double parsePrimary() {
            if (match("(")) {
                double value = parseExpression();

                if (!match(")")) {
                    throw new IllegalArgumentException();
                }

                return value;
            }

            if (match("sin")) {
                return Math.sin(
                        Math.toRadians(parseUnary())
                );
            }

            if (match("cos")) {
                return Math.cos(
                        Math.toRadians(parseUnary())
                );
            }

            if (match("tan")) {
                double angle = Math.toRadians(parseUnary());

                if (Math.abs(Math.cos(angle)) < 1e-12) {
                    throw new ArithmeticException();
                }

                return Math.tan(angle);
            }

            if (match("log")) {
                return Math.log10(parseUnary());
            }

            if (match("ln")) {
                return Math.log(parseUnary());
            }

            if (match("√")) {
                return Math.sqrt(parseUnary());
            }

            if (match("π")) return Math.PI;
            if (match("e")) return Math.E;

            int start = pos;

            while (pos < text.length() &&
                    (Character.isDigit(text.charAt(pos)) ||
                            text.charAt(pos) == '.')) {
                pos++;
            }

            if (start == pos) {
                throw new IllegalArgumentException();
            }

            return Double.parseDouble(
                    text.substring(start, pos)
            );
        }
    }
}
