package com.example.darkcalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;

public class UnitConverterActivity extends AppCompatActivity {
    Spinner spCategory, spFrom, spTo;
    EditText etInput;
    TextView tvOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter);

        spCategory = findViewById(R.id.spCategory);
        spFrom = findViewById(R.id.spFrom);
        spTo = findViewById(R.id.spTo);
        etInput = findViewById(R.id.etInput);
        tvOutput = findViewById(R.id.tvOutput);

        String[] categories = {"Area", "Length", "Temperature", "Volume", "Mass"};
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));

        Button btnConvert = findViewById(R.id.btnConvert);
        btnConvert.setOnClickListener(v -> {
            try {
                double input = Double.parseDouble(etInput.getText().toString());
                double result = input * 4046.86; // Example: acres → m²
                tvOutput.setText(String.valueOf(result));
            } catch (Exception e) {
                tvOutput.setText("Invalid");
            }
        });
    }
}
