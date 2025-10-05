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

    private EditText etDisplay, etInputBase, etInputUnit;
    private TextView tvOutputBase, tvOutputUnit;
    private Spinner spinnerMode, spinnerFromBase, spinnerCategory, spinnerFromUnit, spinnerToUnit;
    private ConstraintLayout layoutBasic, layoutBase, layoutUnit;

    private String currentInput = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerMode = findViewById(R.id.spinner_mode);
        layoutBasic = findViewById(R.id.layout_basic);
        layoutBase = findViewById(R.id.layout_base);
        layoutUnit = findViewById(R.id.layout_unit);

        // Setup mode selector
        ArrayAdapter<CharSequence> modeAdapter = ArrayAdapter.createFromResource(this,
                R.array.calculators, android.R.layout.simple_spinner_item);
        modeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMode.setAdapter(modeAdapter);

        spinnerMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                layoutBasic.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
                layoutBase.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
                layoutUnit.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        setupBasicCalculator();
        setupBaseCalculator();
        setupUnitConverter();
    }

    // BASIC CALCULATOR
    private void setupBasicCalculator() {
        etDisplay = findViewById(R.id.et_display);
        int[] buttonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
                R.id.btn_add, R.id.btn_sub, R.id.btn_mul, R.id.btn_div,
                R.id.btn_dot, R.id.btn_clear, R.id.btn_del, R.id.btn_eq
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            String text = b.getText().toString();

            switch (text) {
                case "AC":
                    currentInput = "";
                    break;
                case "←":
                    if (!currentInput.isEmpty()) currentInput = currentInput.substring(0, currentInput.length() - 1);
                    break;
                case "=":
                    try {
                        currentInput = evaluateExpression(currentInput);
                    } catch (Exception e) {
                        currentInput = "Error";
                    }
                    break;
                default:
                    currentInput += text;
                    break;
            }
            etDisplay.setText(currentInput);
        };

        for (int id : buttonIds)
            findViewById(id).setOnClickListener(listener);
    }

    private String evaluateExpression(String expr) {
        try {
            org.mozilla.javascript.Context rhino = org.mozilla.javascript.Context.enter();
            rhino.setOptimizationLevel(-1); // Needed for Android
            org.mozilla.javascript.Scriptable scope = rhino.initStandardObjects();
            Object result = rhino.evaluateString(scope, expr, "JavaScript", 1, null);
            return result.toString();
        } catch (Exception e) {
            return "Error";
        } finally {
            org.mozilla.javascript.Context.exit();
        }
    }


    // BASE NUMBER CONVERTER
    private void setupBaseCalculator() {
        etInputBase = findViewById(R.id.et_input_base);
        spinnerFromBase = findViewById(R.id.spinner_from_base);
        tvOutputBase = findViewById(R.id.tv_output_base);
        Button btnConvertBase = findViewById(R.id.btn_convert_base);

        ArrayAdapter<CharSequence> baseAdapter = ArrayAdapter.createFromResource(this,
                R.array.bases, android.R.layout.simple_spinner_item);
        baseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFromBase.setAdapter(baseAdapter);

        btnConvertBase.setOnClickListener(v -> {
            try {
                String input = etInputBase.getText().toString().trim();
                if (input.isEmpty()) {
                    tvOutputBase.setText("Please enter a number");
                    return;
                }

                int fromBase = getBaseFromSelection(spinnerFromBase.getSelectedItemPosition());
                int decimalValue = Integer.parseInt(input, fromBase);

                String output =
                        "Decimal: " + decimalValue + "\n" +
                                "Binary: " + Integer.toBinaryString(decimalValue) + "\n" +
                                "Octal: " + Integer.toOctalString(decimalValue) + "\n" +
                                "Hexadecimal: " + Integer.toHexString(decimalValue).toUpperCase();

                tvOutputBase.setText(output);
            } catch (Exception e) {
                tvOutputBase.setText("Invalid input for the selected base.");
            }
        });
    }

    private int getBaseFromSelection(int position) {
        switch (position) {
            case 1: return 2;
            case 2: return 8;
            case 3: return 16;
            default: return 10;
        }
    }

    // UNIT CONVERTER
    private void setupUnitConverter() {
        etInputUnit = findViewById(R.id.et_input_unit);
        tvOutputUnit = findViewById(R.id.tv_output_unit);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerFromUnit = findViewById(R.id.spinner_from_unit);
        spinnerToUnit = findViewById(R.id.spinner_to_unit);
        Button btnConvertUnit = findViewById(R.id.btn_convert_unit);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Length", "Weight", "Temperature", "Area"});
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                updateUnitSpinners(pos);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnConvertUnit.setOnClickListener(v -> {
            try {
                double input = Double.parseDouble(etInputUnit.getText().toString());
                String result = convertUnits(spinnerCategory.getSelectedItemPosition(),
                        spinnerFromUnit.getSelectedItem().toString(),
                        spinnerToUnit.getSelectedItem().toString(),
                        input);
                tvOutputUnit.setText("Output: " + result);
            } catch (Exception e) {
                tvOutputUnit.setText("Invalid input.");
            }
        });
    }

    private void updateUnitSpinners(int category) {
        int fromArray, toArray;
        switch (category) {
            case 1:
                fromArray = R.array.units_weight_from; toArray = R.array.units_weight_to; break;
            case 2:
                fromArray = R.array.units_temp_from; toArray = R.array.units_temp_to; break;
            case 3:
                fromArray = R.array.units_area_from; toArray = R.array.units_area_to; break;
            default:
                fromArray = R.array.units_length_from; toArray = R.array.units_length_to; break;
        }

        ArrayAdapter<CharSequence> fromAdapter = ArrayAdapter.createFromResource(this,
                fromArray, android.R.layout.simple_spinner_item);
        ArrayAdapter<CharSequence> toAdapter = ArrayAdapter.createFromResource(this,
                toArray, android.R.layout.simple_spinner_item);

        fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        toAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerFromUnit.setAdapter(fromAdapter);
        spinnerToUnit.setAdapter(toAdapter);
    }

    private String convertUnits(int category, String from, String to, double value) {
        double result = value;
        switch (category) {
            case 0: // Length
                if (from.equals("Centimeters") && to.equals("Inches")) result = value / 2.54;
                else if (from.equals("Inches") && to.equals("Centimeters")) result = value * 2.54;
                break;
            case 1: // Weight
                if (from.equals("Kilograms") && to.equals("Pounds")) result = value * 2.20462;
                else if (from.equals("Pounds") && to.equals("Kilograms")) result = value / 2.20462;
                break;
            case 2: // Temperature
                if (from.equals("Celsius") && to.equals("Fahrenheit")) result = (value * 9 / 5) + 32;
                else if (from.equals("Fahrenheit") && to.equals("Celsius")) result = (value - 32) * 5 / 9;
                break;
            case 3: // Area
                if (from.equals("Square Meters") && to.equals("Square Feet")) result = value * 10.7639;
                else if (from.equals("Square Feet") && to.equals("Square Meters")) result = value / 10.7639;
                break;
        }
        return String.valueOf(result);
    }
}
