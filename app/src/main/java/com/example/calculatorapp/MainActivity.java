package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText display;
    String input = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);

        ViewGroup layout = (ViewGroup) display.getParent();
        int childCount = layout.getChildCount();

        for (int i = 0; i < childCount; i++) {
            View v = layout.getChildAt(i);

            if (v instanceof Button) {
                Button b = (Button) v;

                b.setOnClickListener(view -> handleInput(b.getText().toString()));
            }
        }
    }

    void handleInput(String value) {

        if (value.equals("C")) {
            input = "";
            display.setText("");
        }

        else if (value.equals("=")) {
            try {
                double result = eval(input);
                display.setText(String.valueOf(result));
                input = String.valueOf(result);
            } catch (Exception e) {
                display.setText("Error");
                input = "";
            }
        }

        else {
            input += value;
            display.setText(input);
        }
    }

    public double eval(final String str) {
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
                return parseExpression();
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
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {

                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;

                while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();

                x = Double.parseDouble(str.substring(startPos, this.pos));

                return x;
            }

        }.parse();
    }
}