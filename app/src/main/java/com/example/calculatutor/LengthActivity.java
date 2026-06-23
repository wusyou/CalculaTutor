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

public class LengthActivity extends AppCompatActivity {

    private Spinner spinnerFromUnit, spinnerToUnit;
    private EditText editFromValue, editToValue;
    private LinearLayout lenSolutionArea;
    private TextView txtLenSolutionDisplay, txtLenGuideDisplay;

    private String currentInputValue = "";
    private boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_length);

        // INITIALIZE UI COMPONENTS
        spinnerFromUnit = findViewById(R.id.spinner_from_unit);
        spinnerToUnit = findViewById(R.id.spinner_to_unit);
        editFromValue = findViewById(R.id.edit_from_value);
        editToValue = findViewById(R.id.edit_to_value);
        lenSolutionArea = findViewById(R.id.len_solution_area);
        txtLenSolutionDisplay = findViewById(R.id.txt_len_solution_display);
        txtLenGuideDisplay = findViewById(R.id.txt_len_guide_display);

        // 🌟 COMPLETE LOCKDOWN: Ginawang ganap na display boards na lang ang EditTexts
        editFromValue.setFocusable(false);
        editFromValue.setCursorVisible(false);
        editFromValue.setLongClickable(false);

        editToValue.setFocusable(false);
        editToValue.setCursorVisible(false);
        editToValue.setLongClickable(false);

        // Native soft keyboards guard fallback
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            editFromValue.setShowSoftInputOnFocus(false);
            editToValue.setShowSoftInputOnFocus(false);
        }

        // CUSTOM SPINNER ADAPTER ATTACHMENT
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.length_units, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

        if (spinnerFromUnit != null) spinnerFromUnit.setAdapter(adapter);
        if (spinnerToUnit != null) {
            spinnerToUnit.setAdapter(adapter);
            spinnerToUnit.setSelection(1); // Default to cm (Index 1) on load!
        }

        // Auto-recalculate system listener
        AdapterView.OnItemSelectedListener unitChangeListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!currentInputValue.isEmpty() && isCalculated) {
                    executeLengthConversion();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
        spinnerFromUnit.setOnItemSelectedListener(unitChangeListener);
        spinnerToUnit.setOnItemSelectedListener(unitChangeListener);

        // 🍔 HAMBURGER MENU ENGINE
        ImageButton btnMenuLength = findViewById(R.id.btn_menu_length);
        if (btnMenuLength != null) {
            btnMenuLength.setOnClickListener(v -> {
                final android.app.Dialog menuDialog = new android.app.Dialog(LengthActivity.this, R.style.CustomMenuDialog);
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
                        Intent intent = new Intent(LengthActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    });
                }

                LinearLayout menuLength = menuDialog.findViewById(R.id.menu_length);
                if (menuLength != null) menuLength.setOnClickListener(click -> menuDialog.dismiss());

                LinearLayout menuTemp = menuDialog.findViewById(R.id.menu_temp);
                if (menuTemp != null) {
                    menuTemp.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(LengthActivity.this, TemperatureActivity.class);
                        startActivity(intent);
                        finish();
                    });
                }

                LinearLayout menuWeight = menuDialog.findViewById(R.id.menu_mass);
                if (menuWeight != null) {
                    menuWeight.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(LengthActivity.this, WeightActivity.class);
                        startActivity(intent);
                        finish();
                    });
                }

                menuDialog.show();
            });
        }

        // BINDING CUSTOM NUMERIC KEYPAD BUTTONS
        setKeypadClickListener(R.id.btn_len_0, "0");
        setKeypadClickListener(R.id.btn_len_1, "1");
        setKeypadClickListener(R.id.btn_len_2, "2");
        setKeypadClickListener(R.id.btn_len_3, "3");
        setKeypadClickListener(R.id.btn_len_4, "4");
        setKeypadClickListener(R.id.btn_len_5, "5");
        setKeypadClickListener(R.id.btn_len_6, "6");
        setKeypadClickListener(R.id.btn_len_7, "7");
        setKeypadClickListener(R.id.btn_len_8, "8");
        setKeypadClickListener(R.id.btn_len_9, "9");
        setKeypadClickListener(R.id.btn_len_dot, ".");

        // AC Button Logic
        Button btnAC = findViewById(R.id.btn_len_ac);
        if (btnAC != null) {
            btnAC.setOnClickListener(v -> {
                currentInputValue = "";
                isCalculated = false;
                editFromValue.setText("");
                editToValue.setText("");
                spinnerFromUnit.setEnabled(true);
                spinnerToUnit.setEnabled(true);
                if (lenSolutionArea != null) lenSolutionArea.setVisibility(View.GONE);
            });
        }

        // 🌟 UPDATED: Backspace string logic without cursor tracking bounds
        Button btnBackspace = findViewById(R.id.btn_len_backspace);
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
                        if (lenSolutionArea != null) lenSolutionArea.setVisibility(View.GONE);
                    }
                }
            });
        }

        // Anti-spam Protected Equal Trigger
        Button btnEqual = findViewById(R.id.btn_len_equal);
        if (btnEqual != null) {
            btnEqual.setOnClickListener(v -> {
                if (isCalculated) return;
                executeLengthConversion();
            });
        }

        // History Launcher Trigger Button
        ImageButton btnHistoryLauncher = findViewById(R.id.btn_length_history_launcher);
        if (btnHistoryLauncher != null) {
            btnHistoryLauncher.setOnClickListener(v ->
                    startActivity(new Intent(LengthActivity.this, LengthHistoryActivity.class))
            );
        }

        handleLengthHistoryIntent(getIntent());
    }

    // 🌟 UPDATED: Continuous styling append directly to string tail end safely
    private void setKeypadClickListener(int buttonId, final String value) {
        Button button = findViewById(buttonId);
        if (button != null) {
            button.setOnClickListener(v -> {
                if (isCalculated) {
                    currentInputValue = "";
                    editFromValue.setText("");
                    editToValue.setText("");
                    if (lenSolutionArea != null) lenSolutionArea.setVisibility(View.GONE);
                    isCalculated = false;
                    spinnerFromUnit.setEnabled(true);
                    spinnerToUnit.setEnabled(true);
                }

                String currentText = editFromValue.getText().toString();
                if (value.equals(".") && currentText.contains(".")) return;

                currentInputValue = currentText + value;
                editFromValue.setText(currentInputValue);
            });
        }
    }

    private void executeLengthConversion() {
        if (currentInputValue.isEmpty() || currentInputValue.equals(".")) {
            Toast.makeText(this, "Please enter a valid numeric value", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double inputVal = Double.parseDouble(currentInputValue);
            String fromUnit = spinnerFromUnit.getSelectedItem().toString();
            String toUnit = spinnerToUnit.getSelectedItem().toString();

            double valueInMeters = 0;
            switch (fromUnit) {
                case "m (meter)": valueInMeters = inputVal; break;
                case "cm (centimeter)": valueInMeters = inputVal / 100.0; break;
                case "ft (feet)": valueInMeters = inputVal * 0.3048; break;
                case "in (inches)": valueInMeters = inputVal * 0.0254; break;
            }

            double resultVal = 0;
            switch (toUnit) {
                case "m (meter)": resultVal = valueInMeters; break;
                case "cm (centimeter)": resultVal = valueInMeters * 100.0; break;
                case "ft (feet)": resultVal = valueInMeters / 0.3048; break;
                case "in (inches)": resultVal = valueInMeters / 0.0254; break;
            }

            DecimalFormat displayDf = new DecimalFormat("#.####");
            String formattedResult = displayDf.format(resultVal);

            editToValue.setText(formattedResult);
            isCalculated = true;

            spinnerFromUnit.setEnabled(false);
            spinnerToUnit.setEnabled(false);

            generateLengthTutorSheets(inputVal, resultVal, fromUnit, toUnit);

            saveToLengthHistory(
                    currentInputValue + " " + fromUnit.split(" ")[0],
                    formattedResult + " " + toUnit.split(" ")[0],
                    txtLenSolutionDisplay.getText().toString(),
                    txtLenGuideDisplay.getText().toString(),
                    fromUnit,
                    toUnit
            );

        } catch (Exception e) {
            Toast.makeText(this, "Conversion Error", Toast.LENGTH_SHORT).show();
        }
    }

    private void generateLengthTutorSheets(double input, double output, String from, String to) {
        DecimalFormat df = new DecimalFormat("#.####");
        String sFrom = from.split(" ")[0];
        String sTo = to.split(" ")[0];
        StringBuilder solBuilder = new StringBuilder();

        if (sFrom.equals(sTo)) {
            solBuilder.append(df.format(input)).append(" ").append(sFrom).append(" X 1\n= ").append(df.format(output)).append(" ").append(sTo);
        } else {
            double factorDisplay = 1;
            boolean isMultiply = true;

            if (sFrom.equals("m") && sTo.equals("cm")) { factorDisplay = 100; isMultiply = true; }
            else if (sFrom.equals("m") && sTo.equals("ft")) { factorDisplay = 3.2808; isMultiply = true; }
            else if (sFrom.equals("m") && sTo.equals("in")) { factorDisplay = 39.3701; isMultiply = true; }
            else if (sFrom.equals("cm") && sTo.equals("m")) { factorDisplay = 100; isMultiply = false; }
            else if (sFrom.equals("cm") && sTo.equals("ft")) { factorDisplay = 30.48; isMultiply = false; }
            else if (sFrom.equals("cm") && sTo.equals("in")) { factorDisplay = 2.54; isMultiply = false; }
            else if (sFrom.equals("ft") && sTo.equals("m")) { factorDisplay = 0.3048; isMultiply = true; }
            else if (sFrom.equals("ft") && sTo.equals("cm")) { factorDisplay = 30.48; isMultiply = true; }
            else if (sFrom.equals("ft") && sTo.equals("in")) { factorDisplay = 12; isMultiply = true; }
            else if (sFrom.equals("in") && sTo.equals("m")) { factorDisplay = 0.0254; isMultiply = true; }
            else if (sFrom.equals("in") && sTo.equals("cm")) { factorDisplay = 2.54; isMultiply = true; }
            else if (sFrom.equals("in") && sTo.equals("ft")) { factorDisplay = 12; isMultiply = false; }

            String operatorSign = isMultiply ? "X " : "÷ ";
            String strTop = df.format(input);
            String strFactor = df.format(factorDisplay);
            String strResult = "= " + df.format(output) + " " + sTo;

            int maxLen = Math.max(strTop.length(), Math.max(strFactor.length() + 2, strResult.length()));
            if (maxLen < 14) maxLen = 14;

            solBuilder.append(String.format("%" + maxLen + "s", strTop + " " + sFrom)).append("\n")
                    .append(String.format("%" + maxLen + "s", operatorSign + strFactor)).append("\n");

            StringBuilder dash1 = new StringBuilder();
            for (int i = 0; i < maxLen; i++) dash1.append("-");
            solBuilder.append(String.format("%" + maxLen + "s", dash1.toString())).append("\n");

            if (isMultiply && !strFactor.contains(".")) {
                int shiftSpace = 0;
                for (int i = strFactor.length() - 1; i >= 0; i--) {
                    int digit = Character.getNumericValue(strFactor.charAt(i));
                    double partialProduct = input * digit;
                    StringBuilder spacePadding = new StringBuilder();
                    for (int s = 0; s < shiftSpace; s++) spacePadding.append(" ");
                    solBuilder.append(String.format("%" + maxLen + "s", df.format(partialProduct) + spacePadding.toString())).append("\n");
                    shiftSpace++;
                }
                solBuilder.append(String.format("%" + maxLen + "s", dash1.toString())).append("\n");
            } else if (!isMultiply) {
                solBuilder.append(String.format("%" + maxLen + "s", strTop + " / " + strFactor)).append("\n")
                        .append(String.format("%" + maxLen + "s", dash1.toString())).append("\n");
            }
            solBuilder.append(String.format("%" + maxLen + "s", strResult));
        }
        txtLenSolutionDisplay.setText(solBuilder.toString());

        StringBuilder guideBuilder = new StringBuilder();
        guideBuilder.append("📐 Length Conversion Tutor Activated:\n").append("Converting ").append(from).append(" ➔ ").append(to).append("\n\n1. Core Unit Equivalent Standard Factoring:\n");

        if (sFrom.equals(sTo)) {
            guideBuilder.append("  • Notice: Source and target dimensions match identically.\n  • Factor Formula: Identity conversion multiplier remains 1.\n\n2. Step-by-Step Resolution Trace:\n  • Execution: ").append(df.format(input)).append(" x 1 = ").append(df.format(output)).append(" ").append(sTo);
        } else {
            String formulaText = "";
            double conversionFactor = 0;
            boolean processFlag = true;

            if (sFrom.equals("m") && sTo.equals("cm")) { formulaText = "1 m = 100 cm"; conversionFactor = 100; }
            else if (sFrom.equals("m") && sTo.equals("ft")) { formulaText = "1 m ≈ 3.2808 ft"; conversionFactor = 3.2808399; }
            else if (sFrom.equals("m") && sTo.equals("in")) { formulaText = "1 m ≈ 39.3701 in"; conversionFactor = 39.3700787; }
            else if (sFrom.equals("cm") && sTo.equals("m")) { formulaText = "1 cm = 1 / 100 m"; conversionFactor = 100; processFlag = false; }
            else if (sFrom.equals("cm") && sTo.equals("ft")) { formulaText = "1 cm ≈ 1 / 30.48 ft"; conversionFactor = 30.48; processFlag = false; }
            else if (sFrom.equals("cm") && sTo.equals("in")) { formulaText = "1 cm ≈ 1 / 2.54 in"; conversionFactor = 2.54; processFlag = false; }
            else if (sFrom.equals("ft") && sTo.equals("m")) { formulaText = "1 ft = 0.3048 m"; conversionFactor = 0.3048; }
            else if (sFrom.equals("ft") && sTo.equals("cm")) { formulaText = "1 ft = 30.48 cm"; conversionFactor = 30.48; }
            else if (sFrom.equals("ft") && sTo.equals("in")) { formulaText = "1 ft = 12 in"; conversionFactor = 12; }
            else if (sFrom.equals("in") && sTo.equals("m")) { formulaText = "1 in = 0.0254 m"; conversionFactor = 0.0254; }
            else if (sFrom.equals("in") && sTo.equals("cm")) { formulaText = "1 in = 2.54 cm"; conversionFactor = 2.54; }
            else if (sFrom.equals("in") && sTo.equals("ft")) { formulaText = "1 in = 1 / 12 ft"; conversionFactor = 12; processFlag = false; }

            guideBuilder.append("  • Constant Reference Standard Rule: [ ").append(formulaText).append(" ]\n\n2. Step-by-Step Resolution Trace:\n");
            if (processFlag) {
                guideBuilder.append("  • Action: Larger unit to smaller conversion -> Multiply input by standard scale factor matrix.\n  • Step 1: Compute value -> ").append(df.format(input)).append(" x ").append(df.format(conversionFactor)).append("\n  • Step 2: Extract result -> ").append(df.format(output)).append(" ").append(sTo);
            } else {
                guideBuilder.append("  • Action: Smaller unit to larger conversion -> Divide input by standard scale factor matrix.\n  • Step 1: Compute value -> ").append(df.format(input)).append(" ÷ ").append(df.format(conversionFactor)).append("\n  • Step 2: Extract result -> ").append(df.format(output)).append(" ").append(sTo);
            }
        }
        guideBuilder.append("\n\n3. Final Output Summary:\n  • Accumulated localized dimension length evaluates cleanly to: ").append(df.format(output)).append(" ").append(sTo);
        txtLenGuideDisplay.setText(guideBuilder.toString());
        lenSolutionArea.setVisibility(View.VISIBLE);
    }

    private void saveToLengthHistory(String eq, String ans, String sol, String gui, String fromU, String toU) {
        SharedPreferences sharedPref = getSharedPreferences("LengthHistory", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        int historyCount = sharedPref.getInt("len_history_count", 0);

        editor.putString("len_eq_" + historyCount, eq);
        editor.putString("len_ans_" + historyCount, ans);
        editor.putString("len_sol_" + historyCount, sol);
        editor.putString("len_gui_" + historyCount, gui);
        editor.putString("len_from_unit_" + historyCount, fromU);
        editor.putString("len_to_unit_" + historyCount, toU);
        editor.putInt("len_history_count", historyCount + 1);
        editor.apply();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleLengthHistoryIntent(intent);
    }

    private void handleLengthHistoryIntent(Intent intent) {
        if (intent != null && intent.hasExtra("len_equation")) {
            currentInputValue = intent.getStringExtra("len_equation").split(" ")[0];
            editFromValue.setText(currentInputValue);
            editToValue.setText(intent.getStringExtra("len_answer").split(" ")[0]);
            txtLenSolutionDisplay.setText(intent.getStringExtra("len_solution"));
            txtLenGuideDisplay.setText(intent.getStringExtra("len_guide"));

            String fromUnitStr = intent.getStringExtra("len_from_unit");
            String toUnitStr = intent.getStringExtra("len_to_unit");

            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerFromUnit.getAdapter();
            if (adapter != null) {
                spinnerFromUnit.setSelection(adapter.getPosition(fromUnitStr));
                spinnerToUnit.setSelection(adapter.getPosition(toUnitStr));
            }

            spinnerFromUnit.setEnabled(false);
            spinnerToUnit.setEnabled(false);
            lenSolutionArea.setVisibility(View.VISIBLE);
            isCalculated = true;
        }
    }
}