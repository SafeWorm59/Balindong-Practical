package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

public class MainActivity extends AppCompatActivity {

    private ConstraintLayout layoutBasic, layoutBase, layoutUnit;
    private EditText etDisplay, etInputBase, etInputUnit;
    private TextView tvOutputBase, tvOutputUnit;
    private Spinner spinnerMode, spinnerFromBase, spinnerToBase, spinnerCategory, spinnerFromUnit, spinnerToUnit;
    private String currentExpression = "";
    private String lastResult = "";
    private String currentCategory = "Length";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // it Initializes UI views
        layoutBasic = findViewById(R.id.layout_basic);
        layoutBase = findViewById(R.id.layout_base);
        layoutUnit = findViewById(R.id.layout_unit);
        etDisplay = findViewById(R.id.et_display);
        etInputBase = findViewById(R.id.et_input_base);
        etInputUnit = findViewById(R.id.et_input_unit);
        tvOutputBase = findViewById(R.id.tv_output_base);
        tvOutputUnit = findViewById(R.id.tv_output_unit);
        spinnerMode = findViewById(R.id.spinner_mode);
        spinnerFromBase = findViewById(R.id.spinner_from_base);
        spinnerToBase = findViewById(R.id.spinner_to_base);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerFromUnit = findViewById(R.id.spinner_from_unit);
        spinnerToUnit = findViewById(R.id.spinner_to_unit);

        // it Setups mode spinners (0 = basic calculator, 1 = base number calculator, 2 = unit convertion)
        ArrayAdapter<CharSequence> modeAdapter = ArrayAdapter.createFromResource(
                this, R.array.calculators, android.R.layout.simple_spinner_item);
        modeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMode.setAdapter(modeAdapter);
        spinnerMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                layoutBasic.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
                layoutBase.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
                layoutUnit.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // it Setups basic calculator buttons
        int[] buttonIds = {R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
                R.id.btn_dot, R.id.btn_add, R.id.btn_sub, R.id.btn_mul, R.id.btn_div};
        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(v -> {
                Button button = (Button) v;
                String text = button.getText().toString();
                if (text.equals(".")) {
                    String[] parts = currentExpression.split("[+\\-*/]");
                    String lastPart = parts.length > 0 ? parts[parts.length - 1] : "";
                    if (!currentExpression.isEmpty() && !currentExpression.endsWith(".") &&
                            !lastPart.contains(".")) {
                        currentExpression += text;
                    }
                } else {
                    currentExpression += text;
                }
                etDisplay.setText(currentExpression);
            });
        }

        findViewById(R.id.btn_clear).setOnClickListener(v -> {
            currentExpression = "";
            lastResult = "";
            etDisplay.setText("");
        });

        findViewById(R.id.btn_del).setOnClickListener(v -> {
            if (!currentExpression.isEmpty()) {
                currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
                etDisplay.setText(currentExpression);
            }
        });

        findViewById(R.id.btn_eq).setOnClickListener(v -> {
            try {
                if (!currentExpression.isEmpty()) {
                    String result = evaluateExpression(currentExpression);
                    etDisplay.setText(result);
                    lastResult = result;
                    currentExpression = result;
                }
            } catch (Exception e) {
                etDisplay.setText("Error");
                currentExpression = "";
            }
        });

        // it Setups base converter spinners
        ArrayAdapter<CharSequence> baseAdapter = ArrayAdapter.createFromResource(
                this, R.array.bases, android.R.layout.simple_spinner_item);
        baseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFromBase.setAdapter(baseAdapter);
        spinnerToBase.setAdapter(baseAdapter);

        findViewById(R.id.btn_convert_base).setOnClickListener(v -> {
            try {
                String input = etInputBase.getText().toString().trim();
                if (input.isEmpty()) {
                    tvOutputBase.setText("Output: Enter a number");
                    return;
                }
                int fromBase = getBase(spinnerFromBase.getSelectedItemPosition());
                int toBase = getBase(spinnerToBase.getSelectedItemPosition());
                String result = convertBase(input, fromBase, toBase);
                tvOutputBase.setText("Output: " + result);
            } catch (NumberFormatException e) {
                tvOutputBase.setText("Output: Invalid input for selected base");
            }
        });

        // it Setups unit converter spinners
        String[] categories = {"Length", "Weight", "Temperature", "Area"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories[position];
                updateUnitSpinners();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        updateUnitSpinners();

        findViewById(R.id.btn_convert_unit).setOnClickListener(v -> {
            try {
                String input = etInputUnit.getText().toString().trim();
                if (input.isEmpty()) {
                    tvOutputUnit.setText("Output: Enter a value");
                    return;
                }
                double value = Double.parseDouble(input);
                String fromUnit = spinnerFromUnit.getSelectedItem().toString();
                String toUnit = spinnerToUnit.getSelectedItem().toString();
                double result = convertUnit(value, fromUnit, toUnit, currentCategory);
                tvOutputUnit.setText(String.format("Output: %.2f %s", result, toUnit));
            } catch (NumberFormatException e) {
                tvOutputUnit.setText("Output: Invalid input");
            }
        });
    }

    private void updateUnitSpinners() {
        int fromArray, toArray;
        switch (currentCategory) {
            case "Weight":
                fromArray = R.array.units_weight_from;
                toArray = R.array.units_weight_to;
                break;
            case "Temperature":
                fromArray = R.array.units_temp_from;
                toArray = R.array.units_temp_to;
                break;
            case "Area":
                fromArray = R.array.units_area_from;
                toArray = R.array.units_area_to;
                break;
            default: // Length
                fromArray = R.array.units_length_from;
                toArray = R.array.units_length_to;
                break;
        }
        ArrayAdapter<CharSequence> fromAdapter = ArrayAdapter.createFromResource(
                this, fromArray, android.R.layout.simple_spinner_item);
        ArrayAdapter<CharSequence> toAdapter = ArrayAdapter.createFromResource(
                this, toArray, android.R.layout.simple_spinner_item);
        fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        toAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFromUnit.setAdapter(fromAdapter);
        spinnerToUnit.setAdapter(toAdapter);
    }

    private String evaluateExpression(String expression) {
        String[] tokens = expression.split("(?<=[-+*/])|(?=[-+*/])");
        double result = Double.parseDouble(tokens[0]);
        for (int i = 1; i < tokens.length; i += 2) {
            String op = tokens[i];
            double next = Double.parseDouble(tokens[i + 1]);
            switch (op) {
                case "+": result += next; break;
                case "-": result -= next; break;
                case "*": result *= next; break;
                case "/":
                    if (next == 0) throw new ArithmeticException("Divide by zero");
                    result /= next;
                    break;
            }
        }
        return String.format("%.2f", result).replaceAll("\\.00$", "");
    }

    private int getBase(int position) {
        switch (position) {
            case 1: return 2; // Binary
            case 2: return 8; // Octal
            case 3: return 16; // Hexadecimal
            default: return 10; // Decimal
        }
    }

    private String convertBase(String input, int fromBase, int toBase) {
        long decimal = Long.parseLong(input, fromBase);
        switch (toBase) {
            case 2: return Long.toBinaryString(decimal);
            case 8: return Long.toOctalString(decimal);
            case 16: return Long.toHexString(decimal).toUpperCase();
            default: return String.valueOf(decimal);
        }
    }

    private double convertUnit(double value, String fromUnit, String toUnit, String category) {
        switch (category) {
            case "Length":
                if (fromUnit.equals("Centimeters") && toUnit.equals("Inches"))
                    return value / 2.54;
                else if (fromUnit.equals("Inches") && toUnit.equals("Centimeters"))
                    return value * 2.54;
                break;
            case "Weight":
                if (fromUnit.equals("Kilograms") && toUnit.equals("Pounds"))
                    return value * 2.20462;
                else if (fromUnit.equals("Pounds") && toUnit.equals("Kilograms"))
                    return value / 2.20462;
                break;
            case "Temperature":
                if (fromUnit.equals("Celsius") && toUnit.equals("Fahrenheit"))
                    return (value * 9 / 5) + 32;
                else if (fromUnit.equals("Fahrenheit") && toUnit.equals("Celsius"))
                    return (value - 32) * 5 / 9;
                break;
            case "Area":
                if (fromUnit.equals("Square Meters") && toUnit.equals("Square Feet"))
                    return value * 10.7639;
                else if (fromUnit.equals("Square Feet") && toUnit.equals("Square Meters"))
                    return value / 10.7639;
                break;
        }
        return value; // Same unit
    }
}
