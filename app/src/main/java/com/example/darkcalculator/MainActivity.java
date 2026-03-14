package com.example.darkcalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.content.Intent;
import android.util.Log;

public class MainActivity extends AppCompatActivity {

    TextView tvExpression, tvResult;
    String expression = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        // Make sure IDs in XML match these ids
        int[] buttons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnPlus, R.id.btnMinus,
                R.id.btnMultiply, R.id.btnDivide, R.id.btnDot, R.id.btnPercent, R.id.btnBrackets
        };

        for (int id : buttons) {
            View view = findViewById(id);
            if (view != null) view.setOnClickListener(this::onButtonClick);
            else Log.w("MainActivity", "Missing view id in layout: " + id);
        }

        View btnC = findViewById(R.id.btnC);
        if (btnC != null) btnC.setOnClickListener(v -> {
            expression = "";
            tvExpression.setText("");
            tvResult.setText("");
        });

        View btnEqual = findViewById(R.id.btnEqual);
        if (btnEqual != null) btnEqual.setOnClickListener(v -> calculate());

        View btnHistory = findViewById(R.id.btnHistory);
        if (btnHistory != null) btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        View btnConverter = findViewById(R.id.btnConverter);
        if (btnConverter != null) btnConverter.setOnClickListener(v ->
                startActivity(new Intent(this, UnitConverterActivity.class)));
    }

    private void onButtonClick(View v) {
        if (!(v instanceof Button)) return;
        Button b = (Button) v;
        // append the button text to expression
        expression += b.getText().toString();
        tvExpression.setText(expression);
    }

    private void calculate() {
        try {
            if (expression == null || expression.trim().isEmpty()) {
                tvResult.setText("Error: empty");
                return;
            }

            // Normalize various unicode operator characters to ascii ops
            String normalized = expression
                    // multiply signs: × (U+00D7) and × variant
                    .replace("\u00D7", "*")
                    .replace("×", "*")
                    // divide signs: ÷ (U+00F7)
                    .replace("\u00F7", "/")
                    .replace("÷", "/")
                    // minus signs: unicode minus U+2212 and others -> ascii '-'
                    .replace("\u2212", "-")
                    .replace("−", "-")
                    // remove any non-breaking spaces
                    .replace("\u00A0", "")
                    // trim
                    .trim();

            // handle percent so "50%" becomes "(50/100)" — safer than simple replace
            // This finds digits followed by % and replaces with (digits/100)
            normalized = normalized.replaceAll("(\\d+(?:\\.\\d+)?)%", "($1/100)");

            // If expression ends with an operator, remove it (or show error)
            if (normalized.matches(".*[+\\-*/]$")) {
                // you can either remove trailing operator:
                normalized = normalized.replaceAll("[+\\-*/]+$", "");
                // or show error:
                // tvResult.setText("Error: ends with operator"); return;
            }

            // Final defensive empty-check
            if (normalized.isEmpty()) {
                tvResult.setText("Error");
                return;
            }

            double result = eval(normalized);
            // remove trailing .0 for integer results
            String resultStr = (result == (long) result) ? String.format("%d", (long) result) : String.format("%s", result);

            tvResult.setText("=" + resultStr);
            HistoryActivity.addToHistory(expression + " = " + resultStr);

        } catch (Exception e) {
            // show the exception message so you can debug (also logcat)
            tvResult.setText("Error");
            Log.e("MainActivity", "calculate error: " + e.getMessage(), e);
        }
    }

    // Custom eval() parser — supports +, -, *, /, parentheses and decimals
    public static double eval(final String str) {
        return new Object() {
            int pos = -1, ch;
            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }
            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) {
                        double denom = parseFactor();
                        if (denom == 0) throw new ArithmeticException("Division by zero");
                        x /= denom;
                    } else return x;
                }
            }
            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    if (!eat(')')) throw new RuntimeException("Missing ')'");
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    String num = str.substring(startPos, this.pos);
                    x = Double.parseDouble(num);
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }
                return x;
            }
        }.parse();
    }
}











//package com.example.darkcalculator;
//
//import androidx.appcompat.app.AppCompatActivity;
//import android.os.Bundle;
//import android.widget.*;
//import android.view.View;
//import android.content.Intent;
//
//public class MainActivity extends AppCompatActivity {
//
//    TextView tvExpression, tvResult;
//    String expression = "";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_main);
//
//        tvExpression = findViewById(R.id.tvExpression);
//        tvResult = findViewById(R.id.tvResult);
//
//        int[] buttons = {
//                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5,
//                R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnPlus, R.id.btnMinus,
//                R.id.btnMultiply, R.id.btnDivide, R.id.btnDot, R.id.btnPercent, R.id.btnBrackets
//        };
//
//        for (int id : buttons) {
//            findViewById(id).setOnClickListener(this::onButtonClick);
//        }
//
//        findViewById(R.id.btnC).setOnClickListener(v -> {
//            expression = "";
//            tvExpression.setText("");
//            tvResult.setText("");
//        });
//
//        findViewById(R.id.btnEqual).setOnClickListener(v -> calculate());
//
//        findViewById(R.id.btnHistory).setOnClickListener(v ->
//                startActivity(new Intent(this, HistoryActivity.class)));
//
//        findViewById(R.id.btnConverter).setOnClickListener(v ->
//                startActivity(new Intent(this, UnitConverterActivity.class)));
//    }
//
//    private void onButtonClick(View v) {
//        Button b = (Button) v;
//        expression += b.getText().toString();
//        tvExpression.setText(expression);
//    }
//
//    private void calculate() {
//        try {
//            // Replace UI symbols with valid math operators
//            String finalExpression = expression
//                    .replaceAll("×", "*")
//                    .replaceAll("÷", "/")
//                    .replaceAll("%", "/100");
//
//            double result = eval(finalExpression);
//            tvResult.setText("=" + result);
//            HistoryActivity.addToHistory(expression + " = " + result);
//        } catch (Exception e) {
//            tvResult.setText("Error");
//        }
//    }
//
//    // ✅ Custom eval() parser — supports +, -, *, /, parentheses
//    public static double eval(final String str) {
//        return new Object() {
//            int pos = -1, ch;
//
//            void nextChar() {
//                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
//            }
//
//            boolean eat(int charToEat) {
//                while (ch == ' ') nextChar();
//                if (ch == charToEat) {
//                    nextChar();
//                    return true;
//                }
//                return false;
//            }
//
//            double parse() {
//                nextChar();
//                double x = parseExpression();
//                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char) ch);
//                return x;
//            }
//
//            double parseExpression() {
//                double x = parseTerm();
//                for (;;) {
//                    if (eat('+')) x += parseTerm();
//                    else if (eat('-')) x -= parseTerm();
//                    else return x;
//                }
//            }
//
//            double parseTerm() {
//                double x = parseFactor();
//                for (;;) {
//                    if (eat('*')) x *= parseFactor();
//                    else if (eat('/')) x /= parseFactor();
//                    else return x;
//                }
//            }
//
//            double parseFactor() {
//                if (eat('+')) return parseFactor(); // unary plus
//                if (eat('-')) return -parseFactor(); // unary minus
//
//                double x;
//                int startPos = this.pos;
//                if (eat('(')) { // parentheses
//                    x = parseExpression();
//                    eat(')');
//                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
//                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
//                    x = Double.parseDouble(str.substring(startPos, this.pos));
//                } else {
//                    throw new RuntimeException("Unexpected: " + (char) ch);
//                }
//
//                return x;
//            }
//        }.parse();
//    }
//}
