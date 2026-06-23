package com.example.calculatutor;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class TemperatureActivity extends AppCompatActivity {

    private Spinner spinnerFromUnit, spinnerToUnit;
    private EditText editFromValue, editToValue;
    private LinearLayout tempSolutionArea;
    private TextView txtTempSolutionDisplay, txtTempGuideDisplay;

    private String currentInputValue = "";
    private boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature);

        spinnerFromUnit = findViewById(R.id.spinner_temp_from_unit);
        spinnerToUnit = findViewById(R.id.spinner_temp_to_unit);
        editFromValue = findViewById(R.id.edit_temp_from_value);
        editToValue = findViewById(R.id.edit_temp_to_value);
        tempSolutionArea = findViewById(R.id.temp_solution_area);
        txtTempSolutionDisplay = findViewById(R.id.txt_temp_solution_display);
        txtTempGuideDisplay = findViewById(R.id.txt_temp_guide_display);

        // 🌟 COMPLETE LOCKDOWN: Tinanggalan ng interaction parameters ang field panels
        editFromValue.setFocusable(false);
        editFromValue.setCursorVisible(false);
        editFromValue.setLongClickable(false);

        editToValue.setFocusable(false);
        editToValue.setCursorVisible(false);
        editToValue.setLongClickable(false);

        // Disable native soft keyboard pops fallback
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            editFromValue.setShowSoftInputOnFocus(false);
            editToValue.setShowSoftInputOnFocus(false);
        }

        // SPINNER DATA ATTACHMENT
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.temperature_units, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

        if (spinnerFromUnit != null) spinnerFromUnit.setAdapter(adapter);
        if (spinnerToUnit != null) {
            spinnerToUnit.setAdapter(adapter);
            spinnerToUnit.setSelection(1);
        }

        // Auto-recalculate system listener
        AdapterView.OnItemSelectedListener unitChangeListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!currentInputValue.isEmpty() && isCalculated) {
                    executeTemperatureConversion();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        spinnerFromUnit.setOnItemSelectedListener(unitChangeListener);
        spinnerToUnit.setOnItemSelectedListener(unitChangeListener);

        // 🍔 HAMBURGER SLIDING MENU NAVIGATION
        ImageButton btnMenuTemp = findViewById(R.id.btn_menu_temp);
        if (btnMenuTemp != null) {
            btnMenuTemp.setOnClickListener(v -> {
                final android.app.Dialog menuDialog = new android.app.Dialog(TemperatureActivity.this, R.style.CustomMenuDialog);
                menuDialog.setContentView(R.layout.dialog_menu);
                menuDialog.setCancelable(true);
                menuDialog.setCanceledOnTouchOutside(true);

                android.view.Window window = menuDialog.getWindow();
                if (window != null) window.setGravity(android.view.Gravity.START);

                View outsideTouchArea = menuDialog.findViewById(R.id.outside_touch_area);
                if (outsideTouchArea != null) outsideTouchArea.setOnClickListener(ov -> menuDialog.dismiss());

                LinearLayout menuBasicCalc = menuDialog.findViewById(R.id.menu_basic_calc);
                if (menuBasicCalc != null) {
                    menuBasicCalc.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(TemperatureActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    });
                }

                LinearLayout menuLength = menuDialog.findViewById(R.id.menu_length);
                if (menuLength != null) {
                    menuLength.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(TemperatureActivity.this, LengthActivity.class);
                        startActivity(intent);
                        finish();
                    });
                }

                LinearLayout menuTemp = menuDialog.findViewById(R.id.menu_temp);
                if (menuTemp != null) menuTemp.setOnClickListener(click -> menuDialog.dismiss());

                LinearLayout menuWeight = menuDialog.findViewById(R.id.menu_mass);
                if (menuWeight != null) {
                    menuWeight.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(TemperatureActivity.this, WeightActivity.class);
                        startActivity(intent);
                        finish();
                    });
                }

                menuDialog.show();
            });
        }

        setKeypadClickListener(R.id.btn_temp_0, "0");
        setKeypadClickListener(R.id.btn_temp_1, "1");
        setKeypadClickListener(R.id.btn_temp_2, "2");
        setKeypadClickListener(R.id.btn_temp_3, "3");
        setKeypadClickListener(R.id.btn_temp_4, "4");
        setKeypadClickListener(R.id.btn_temp_5, "5");
        setKeypadClickListener(R.id.btn_temp_6, "6");
        setKeypadClickListener(R.id.btn_temp_7, "7");
        setKeypadClickListener(R.id.btn_temp_8, "8");
        setKeypadClickListener(R.id.btn_temp_9, "9");
        setKeypadClickListener(R.id.btn_temp_dot, ".");

        Button btnNeg = findViewById(R.id.btn_temp_neg);
        if (btnNeg != null) {
            btnNeg.setOnClickListener(v -> {
                if (isCalculated) {
                    editToValue.setText("");
                    if (tempSolutionArea != null) tempSolutionArea.setVisibility(View.GONE);
                    isCalculated = false;
                    spinnerFromUnit.setEnabled(true);
                    spinnerToUnit.setEnabled(true);
                }

                String currentText = editFromValue.getText().toString();
                if (currentText.isEmpty() || currentText.equals("0")) {
                    currentInputValue = "-";
                    editFromValue.setText(currentInputValue);
                    return;
                }

                currentInputValue = currentText.startsWith("-") ? currentText.substring(1) : "-" + currentText;
                editFromValue.setText(currentInputValue);
            });
        }

        Button btnAC = findViewById(R.id.btn_temp_ac);
        if (btnAC != null) {
            btnAC.setOnClickListener(v -> {
                currentInputValue = "";
                isCalculated = false;
                spinnerFromUnit.setEnabled(true);
                spinnerToUnit.setEnabled(true);
                editFromValue.setText("");
                editToValue.setText("");
                if (tempSolutionArea != null) tempSolutionArea.setVisibility(View.GONE);
            });
        }

        // 🌟 UPDATED: Backspace string logic without native focus selectors dependencies
        Button btnBackspace = findViewById(R.id.btn_temp_backspace);
        if (btnBackspace != null) {
            btnBackspace.setOnClickListener(v -> {
                if (isCalculated) {
                    isCalculated = false;
                    spinnerFromUnit.setEnabled(true);
                    spinnerToUnit.setEnabled(true);
                }

                if (!currentInputValue.isEmpty()) {
                    currentInputValue = currentInputValue.substring(0, currentInputValue.length() - 1);
                    editFromValue.setText(currentInputValue);

                    if (currentInputValue.isEmpty()) {
                        editToValue.setText("");
                        if (tempSolutionArea != null) tempSolutionArea.setVisibility(View.GONE);
                    }
                }
            });
        }

        // Anti-spam Protected Equal Button
        Button btnEqual = findViewById(R.id.btn_temp_equal);
        if (btnEqual != null) {
            btnEqual.setOnClickListener(v -> {
                if (isCalculated) return;
                executeTemperatureConversion();
            });
        }

        ImageButton btnTempHistory = findViewById(R.id.btn_temp_history_launcher);
        if (btnTempHistory != null) {
            btnTempHistory.setOnClickListener(v -> {
                Intent intent = new Intent(TemperatureActivity.this, TemperatureHistoryActivity.class);
                startActivity(intent);
            });
        }

        handleHistoryIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleHistoryIntent(intent);
    }

    private void handleHistoryIntent(Intent intent) {
        if (intent != null && intent.hasExtra("equation")) {
            currentInputValue = intent.getStringExtra("equation").split(" ")[0];
            editFromValue.setText(currentInputValue);
            editToValue.setText(intent.getStringExtra("answer"));
            txtTempSolutionDisplay.setText(intent.getStringExtra("solution"));
            txtTempGuideDisplay.setText(intent.getStringExtra("guide"));
            if (tempSolutionArea != null) tempSolutionArea.setVisibility(View.VISIBLE);

            spinnerFromUnit.setEnabled(false);
            spinnerToUnit.setEnabled(false);
            isCalculated = true;
        }
    }

    // 🌟 UPDATED: Continuous numeric typing directly appending to tail string
    private void setKeypadClickListener(int buttonId, final String value) {
        Button button = findViewById(buttonId);
        if (button != null) {
            button.setOnClickListener(v -> {
                if (isCalculated) {
                    currentInputValue = "";
                    editFromValue.setText("");
                    spinnerFromUnit.setEnabled(true);
                    spinnerToUnit.setEnabled(true);
                    editToValue.setText("");
                    if (tempSolutionArea != null) tempSolutionArea.setVisibility(View.GONE);
                    isCalculated = false;
                }

                String currentText = editFromValue.getText().toString();
                if (value.equals(".") && currentText.contains(".")) return;

                currentInputValue = currentText + value;
                editFromValue.setText(currentInputValue);
            });
        }
    }

    private void executeTemperatureConversion() {
        String rawInput = editFromValue.getText().toString().trim();
        if (rawInput.isEmpty() || rawInput.equals(".") || rawInput.equals("-")) {
            Toast.makeText(this, "Please enter a valid numeric temperature value", Toast.LENGTH_SHORT).show();
            return;
        }

        currentInputValue = rawInput;

        try {
            double inputVal = Double.parseDouble(currentInputValue);
            String fromUnit = spinnerFromUnit.getSelectedItem().toString();
            String toUnit = spinnerToUnit.getSelectedItem().toString();

            double resultVal = 0;
            String cleanFrom = fromUnit.split(" ")[0];
            String cleanTo = toUnit.split(" ")[0];

            if (cleanFrom.equals(cleanTo)) {
                resultVal = inputVal;
            } else if (cleanFrom.equals("°C") && cleanTo.equals("°F")) {
                resultVal = (inputVal * 1.8) + 32.0;
            } else if (cleanFrom.equals("°F") && cleanTo.equals("°C")) {
                resultVal = (inputVal - 32.0) / 1.8;
            }

            DecimalFormat df = new DecimalFormat("#.##");
            String formattedResult = df.format(resultVal);

            editToValue.setText(formattedResult);
            isCalculated = true;

            spinnerFromUnit.setEnabled(false);
            spinnerToUnit.setEnabled(false);

            generateTemperatureTutorSheets(inputVal, resultVal, cleanFrom, cleanTo);

        } catch (Exception e) {
            Toast.makeText(this, "Conversion Error", Toast.LENGTH_SHORT).show();
        }
    }

    private void generateTemperatureTutorSheets(double input, double output, String sFrom, String sTo) {
        DecimalFormat df = new DecimalFormat("#.##");
        StringBuilder solBuilder = new StringBuilder();
        String rawEquationInput = df.format(input) + " " + sFrom + " to " + sTo;

        if (sFrom.equals(sTo)) {
            solBuilder.append(df.format(input)).append(" ").append(sFrom).append("\n= ").append(df.format(output)).append(" ").append(sTo);
        } else if (sFrom.equals("°C")) {
            String rawTop = df.format(input) + " " + sFrom + " x 1.8";
            String rawBottom = "+ 32";
            String rawResult = "= " + df.format(output) + " " + sTo;

            int maxLen = Math.max(rawTop.length(), Math.max(rawBottom.length(), rawResult.length()));
            if (maxLen < 15) maxLen = 15;

            StringBuilder dashes = new StringBuilder();
            for (int i = 0; i < maxLen + 2; i++) dashes.append("-");

            solBuilder.append(String.format("%" + maxLen + "s", rawTop)).append("\n")
                    .append(String.format("%" + maxLen + "s", rawBottom)).append("\n")
                    .append(String.format("%" + maxLen + "s", dashes.toString())).append("\n")
                    .append(String.format("%" + maxLen + "s", rawResult));
        } else {
            String rawTop = "(" + df.format(input) + " " + sFrom + " - 32)";
            String rawBottom = "÷ 1.8";
            String rawResult = "= " + df.format(output) + " " + sTo;

            int maxLen = Math.max(rawTop.length(), Math.max(rawBottom.length(), rawResult.length()));
            if (maxLen < 15) maxLen = 15;

            StringBuilder dashes = new StringBuilder();
            for (int i = 0; i < maxLen + 2; i++) dashes.append("-");

            solBuilder.append(String.format("%" + maxLen + "s", rawTop)).append("\n")
                    .append(String.format("%" + maxLen + "s", rawBottom)).append("\n")
                    .append(String.format("%" + maxLen + "s", dashes.toString())).append("\n")
                    .append(String.format("%" + maxLen + "s", rawResult));
        }
        txtTempSolutionDisplay.setText(solBuilder.toString());

        StringBuilder guideBuilder = new StringBuilder();
        guideBuilder.append("CalculaTutor Engine Announcement:\n").append("Converting ").append(sFrom).append(" ➔ ").append(sTo).append("\n\n");

        if (sFrom.equals(sTo)) {
            guideBuilder.append("  • Identical System Rule: The units are identical.\n  • Step: The value remains unchanged at ").append(df.format(output)).append(sTo);
        } else if (sFrom.equals("°C")) {
            double intermediate = input * 1.8;
            guideBuilder.append("  • Formula to Use: [ °F = (°C × 1.8) + 32 ]\n\nComputation Steps:\n")
                    .append("  • Step 1 (Multiply by 1.8): ").append(df.format(input)).append(" × 1.8 = ").append(df.format(intermediate)).append("\n")
                    .append("  • Step 2 (Add constant 32): ").append(df.format(intermediate)).append(" + 32 = ").append(df.format(output)).append("°F");
        } else {
            double intermediate = input - 32.0;
            guideBuilder.append("  • Formula to Use: [ °C = (°F − 32) ÷ 1.8 ]\n\nComputation Steps:\n")
                    .append("  • Step 1 (Subtract constant 32): ").append(df.format(input)).append(" − 32 = ").append(df.format(intermediate)).append("\n")
                    .append("  • Step 2 (Divide by scale 1.8): ").append(df.format(intermediate)).append(" ÷ 1.8 = ").append(df.format(output)).append("°C");
        }

        guideBuilder.append("\n\nFinal Calculated Result:\n  • The calculated temperature is: ").append(df.format(output)).append(" ").append(sTo);
        txtTempGuideDisplay.setText(guideBuilder.toString());
        tempSolutionArea.setVisibility(View.VISIBLE);

        saveToTemperatureHistory(rawEquationInput, df.format(output) + " " + sTo, solBuilder.toString(), guideBuilder.toString());
    }

    private void saveToTemperatureHistory(String eq, String ans, String sol, String gui) {
        SharedPreferences sharedPref = getSharedPreferences("CalculatutorTempHistory", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        int count = sharedPref.getInt("temp_history_count", 0);

        editor.putString("temp_eq_" + count, eq);
        editor.putString("temp_ans_" + count, ans);
        editor.putString("temp_sol_" + count, sol);
        editor.putString("temp_gui_" + count, gui);
        editor.putInt("temp_history_count", count + 1);
        editor.apply();
    }
}