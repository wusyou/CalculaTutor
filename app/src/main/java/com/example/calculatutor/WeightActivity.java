package com.example.calculatutor;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class WeightActivity extends AppCompatActivity {

    private EditText etInput;
    private EditText txtOutput;
    private Spinner spinnerFrom, spinnerTo;
    private String currentInput = "";
    private boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight);

        etInput = findViewById(R.id.et_weight_input);
        txtOutput = findViewById(R.id.txt_weight_output);
        spinnerFrom = findViewById(R.id.spinner_weight_from);
        spinnerTo = findViewById(R.id.spinner_weight_to);

        // 🌟 COMPLETE LOCKDOWN: Ginawang ganap na safe display blocks ang input/output fields
        etInput.setFocusable(false);
        etInput.setCursorVisible(false);
        etInput.setLongClickable(false);

        txtOutput.setFocusable(false);
        txtOutput.setCursorVisible(false);
        txtOutput.setLongClickable(false);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            etInput.setShowSoftInputOnFocus(false);
            txtOutput.setShowSoftInputOnFocus(false);
        }

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.weight_units, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);

        spinnerFrom.setSelection(0);
        spinnerTo.setSelection(1);

        setupKeypad();

        ImageButton btnMenu = findViewById(R.id.btn_menu_weight);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                final android.app.Dialog menuDialog = new android.app.Dialog(WeightActivity.this, R.style.CustomMenuDialog);
                menuDialog.setContentView(R.layout.dialog_menu);
                menuDialog.setCancelable(true);
                menuDialog.setCanceledOnTouchOutside(true);

                android.view.Window window = menuDialog.getWindow();
                if (window != null) window.setGravity(android.view.Gravity.START);

                View outsideTouchArea = menuDialog.findViewById(R.id.outside_touch_area);
                if (outsideTouchArea != null) outsideTouchArea.setOnClickListener(outsideView -> menuDialog.dismiss());

                LinearLayout menuBasicCalc = menuDialog.findViewById(R.id.menu_basic_calc);
                if (menuBasicCalc != null) {
                    menuBasicCalc.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(WeightActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    });
                }

                LinearLayout menuLength = menuDialog.findViewById(R.id.menu_length);
                if (menuLength != null) {
                    menuLength.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(WeightActivity.this, LengthActivity.class);
                        startActivity(intent);
                        finish();
                    });
                }

                LinearLayout menuTemp = menuDialog.findViewById(R.id.menu_temp);
                if (menuTemp != null) {
                    menuTemp.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(WeightActivity.this, TemperatureActivity.class);
                        startActivity(intent);
                        finish();
                    });
                }

                LinearLayout menuWeight = menuDialog.findViewById(R.id.menu_mass);
                if (menuWeight != null) menuWeight.setOnClickListener(click -> menuDialog.dismiss());

                menuDialog.show();
            });
        }

        ImageButton btnHistory = findViewById(R.id.btn_weight_history);
        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> {
                Intent intent = new Intent(WeightActivity.this, WeightHistoryActivity.class);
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
            currentInput = intent.getStringExtra("equation").split(" ")[0];
            etInput.setText(currentInput);
            txtOutput.setText(intent.getStringExtra("answer"));

            View solutionArea = findViewById(R.id.weight_solution_area);
            TextView txtSolution = findViewById(R.id.txt_weight_solution_display);
            TextView txtGuide = findViewById(R.id.txt_weight_guide_display);

            if (txtSolution != null) txtSolution.setText(intent.getStringExtra("solution"));
            if (txtGuide != null) txtGuide.setText(intent.getStringExtra("guide"));
            if (solutionArea != null) solutionArea.setVisibility(View.VISIBLE);

            spinnerFrom.setEnabled(false);
            spinnerTo.setEnabled(false);
            isCalculated = true;
        }
    }

    private void setupKeypad() {
        int[] buttonIds = {
                R.id.btn_w0, R.id.btn_w1, R.id.btn_w2, R.id.btn_w3, R.id.btn_w4,
                R.id.btn_w5, R.id.btn_w6, R.id.btn_w7, R.id.btn_w8, R.id.btn_w9
        };

        for (int id : buttonIds) {
            View btn = findViewById(id);
            if (btn != null) {
                btn.setOnClickListener(v -> {
                    if (isCalculated) {
                        spinnerFrom.setEnabled(true);
                        spinnerTo.setEnabled(true);
                        txtOutput.setText("");
                        View solutionArea = findViewById(R.id.weight_solution_area);
                        if (solutionArea != null) solutionArea.setVisibility(View.GONE);
                        isCalculated = false;
                        currentInput = "";
                    }
                    currentInput += ((Button) v).getText().toString();
                    etInput.setText(currentInput);
                });
            }
        }

        findViewById(R.id.btn_w_dot).setOnClickListener(v -> {
            if (isCalculated) {
                spinnerFrom.setEnabled(true);
                spinnerTo.setEnabled(true);
                txtOutput.setText("");
                View solutionArea = findViewById(R.id.weight_solution_area);
                if (solutionArea != null) solutionArea.setVisibility(View.GONE);
                isCalculated = false;
                currentInput = "";
            }
            if (!currentInput.contains(".")) {
                currentInput += ".";
                etInput.setText(currentInput);
            }
        });

        findViewById(R.id.btn_w_ac).setOnClickListener(v -> {
            currentInput = "";
            etInput.setText("");
            txtOutput.setText("");
            isCalculated = false;
            spinnerFrom.setEnabled(true);
            spinnerTo.setEnabled(true);
            View solutionArea = findViewById(R.id.weight_solution_area);
            if (solutionArea != null) solutionArea.setVisibility(View.GONE);
        });

        findViewById(R.id.btn_w_backspace).setOnClickListener(v -> {
            if (isCalculated) {
                spinnerFrom.setEnabled(true);
                spinnerTo.setEnabled(true);
                isCalculated = false;
            }
            if (currentInput.length() > 0) {
                currentInput = currentInput.substring(0, currentInput.length() - 1);
                etInput.setText(currentInput);
                if (currentInput.isEmpty()) {
                    txtOutput.setText("");
                    View solutionArea = findViewById(R.id.weight_solution_area);
                    if (solutionArea != null) solutionArea.setVisibility(View.GONE);
                }
            }
        });

        findViewById(R.id.btn_w_equals).setOnClickListener(v -> {
            if (isCalculated) return;

            if (!currentInput.isEmpty()) {
                performConversion();
                saveToHistory();
                spinnerFrom.setEnabled(false);
                spinnerTo.setEnabled(false);
            }
        });
    }

    private void performConversion() {
        if (currentInput.isEmpty() || currentInput.equals(".")) return;

        try {
            double value = Double.parseDouble(currentInput);
            String fromUnit = spinnerFrom.getSelectedItem().toString();
            String toUnit = spinnerTo.getSelectedItem().toString();

            double valueInKg = convertToKg(value, fromUnit);
            double finalResult = convertFromKg(valueInKg, toUnit);

            String formattedResult = (finalResult % 1 == 0) ? String.format("%.0f", finalResult) : String.format("%.4f", finalResult);
            txtOutput.setText(formattedResult);
            isCalculated = true;
            renderDynamicSolutionPanel(value, finalResult, fromUnit, toUnit);

        } catch (Exception e) {
            txtOutput.setText("Error");
        }
    }

    private double convertToKg(double val, String unit) {
        if (unit.contains("kg")) return val;
        if (unit.contains("mg")) return val / 1000000.0;
        return val / 1000.0;
    }

    private double convertFromKg(double kgVal, String unit) {
        if (unit.contains("kg")) return kgVal;
        if (unit.contains("mg")) return kgVal * 1000000.0;
        return kgVal * 1000.0;
    }

    private void renderDynamicSolutionPanel(double inputVal, double resultVal, String from, String to) {
        View solutionArea = findViewById(R.id.weight_solution_area);
        TextView txtSolution = findViewById(R.id.txt_weight_solution_display);
        TextView txtGuide = findViewById(R.id.txt_weight_guide_display);

        if (solutionArea == null || txtSolution == null || txtGuide == null) return;
        solutionArea.setVisibility(View.VISIBLE);

        String fromSign = from.split(" ")[0];
        String toSign = to.split(" ")[0];
        String topNumber = currentInput;
        String multiplierRaw = "";
        boolean isMultiplication = true;

        if (fromSign.equals("kg") && toSign.equals("g")) multiplierRaw = "1000";
        else if (fromSign.equals("kg") && toSign.equals("mg")) multiplierRaw = "1000000";
        else if (fromSign.equals("g") && toSign.equals("mg")) multiplierRaw = "1000";
        else if (fromSign.equals("g") && toSign.equals("kg")) { multiplierRaw = "1000"; isMultiplication = false; }
        else if (fromSign.equals("mg") && toSign.equals("kg")) { multiplierRaw = "1000000"; isMultiplication = false; }
        else if (fromSign.equals("mg") && toSign.equals("g")) { multiplierRaw = "1000"; isMultiplication = false; }

        if (!multiplierRaw.isEmpty() && isMultiplication) {
            try {
                double n1 = Double.parseDouble(topNumber);
                java.text.DecimalFormat dfValue = new java.text.DecimalFormat("#,###");
                String multiplierFormatted = dfValue.format(Long.parseLong(multiplierRaw));
                String finalAns = txtOutput.getText().toString();

                int maxLen = Math.max(topNumber.length(), multiplierFormatted.length() + 3);
                maxLen = Math.max(maxLen, finalAns.length()) + 3;

                StringBuilder solBuilder = new StringBuilder();
                solBuilder.append(String.format("%" + maxLen + "s", topNumber)).append("\n")
                        .append(String.format("%" + maxLen + "s", "X  " + multiplierFormatted)).append("\n")
                        .append(new String(new char[maxLen + 2]).replace("\0", "-")).append("\n");

                int shift = 0;
                for (int i = multiplierRaw.length() - 1; i >= 0; i--) {
                    int digit = Character.getNumericValue(multiplierRaw.charAt(i));
                    long partialProduct = (long) (n1 * digit);
                    String pProductStr = String.valueOf(partialProduct);

                    if (shift > 0) {
                        solBuilder.append(String.format("%" + (maxLen - shift) + "s", pProductStr))
                                .append(new String(new char[shift]).replace("\0", " ")).append("\n");
                    } else {
                        solBuilder.append(String.format("%" + maxLen + "s", pProductStr)).append("\n");
                    }
                    shift++;
                }

                solBuilder.append(new String(new char[maxLen + 2]).replace("\0", "-")).append("\n").append(String.format("%" + maxLen + "s", finalAns));
                txtSolution.setText(solBuilder.toString());
            } catch (Exception e) {
                txtSolution.setText(topNumber + " x " + multiplierRaw + "\n= " + txtOutput.getText().toString());
            }
        } else if (!multiplierRaw.isEmpty() && !isMultiplication) {
            txtSolution.setText(topNumber + " " + fromSign + " ÷ " + multiplierRaw + "\n= " + txtOutput.getText().toString() + " " + toSign);
        } else {
            txtSolution.setText(topNumber + " " + fromSign + "\n= " + txtOutput.getText().toString() + " " + toSign);
        }

        StringBuilder guideBuilder = new StringBuilder();
        guideBuilder.append("1. Conversion Formula Standard:\n");

        if (fromSign.equals("kg") && toSign.equals("g")) {
            guideBuilder.append("  • Formula: Multiply the mass value by 1,000.\n\n2. Step-by-Step Execution Trace:\n  • Operation: ").append(inputVal).append(" kg × 1,000 = ").append(txtOutput.getText().toString()).append(" g");
        } else if (fromSign.equals("kg") && toSign.equals("mg")) {
            guideBuilder.append("  • Formula: Multiply the mass value by 1,000,000.\n\n2. Step-by-Step Execution Trace:\n  • Operation: ").append(inputVal).append(" kg × 1,000,000 = ").append(txtOutput.getText().toString()).append(" mg");
        } else if (fromSign.equals("g") && toSign.equals("kg")) {
            guideBuilder.append("  • Formula: Divide the mass value by 1,000.\n\n2. Step-by-Step Execution Trace:\n  • Operation: ").append(inputVal).append(" g ÷ 1,000 = ").append(txtOutput.getText().toString()).append(" kg");
        } else if (fromSign.equals("g") && toSign.equals("mg")) {
            guideBuilder.append("  • Formula: Multiply the mass value by 1,000.\n\n2. Step-by-Step Execution Trace:\n  • Operation: ").append(inputVal).append(" g × 1,000 = ").append(txtOutput.getText().toString()).append(" mg");
        } else if (fromSign.equals("mg") && toSign.equals("kg")) {
            guideBuilder.append("  • Formula: Divide the mass value by 1,000,000.\n\n2. Step-by-Step Execution Trace:\n  • Operation: ").append(inputVal).append(" mg ÷ 1,000,000 = ").append(txtOutput.getText().toString()).append(" kg");
        } else if (fromSign.equals("mg") && toSign.equals("g")) {
            guideBuilder.append("  • Formula: Divide the mass value by 1,000.\n\n2. Step-by-Step Execution Trace:\n  • Operation: ").append(inputVal).append(" mg ÷ 1,000 = ").append(txtOutput.getText().toString()).append(" g");
        } else {
            guideBuilder.append("  • Identical units selected. No scaling transformation mathematical operations required.\n\n2. Step-by-Step Execution Trace:\n  • Value remains: ").append(txtOutput.getText().toString()).append(" ").append(toSign);
        }
        txtGuide.setText(guideBuilder.toString());
    }

    private void saveToHistory() {
        SharedPreferences sharedPref = getSharedPreferences("CalculatutorWeightHistory", Context.MODE_PRIVATE);
        int count = sharedPref.getInt("weight_history_count", 0);

        String fromUnitSign = spinnerFrom.getSelectedItem().toString().split(" ")[0];
        String toUnitSign = spinnerTo.getSelectedItem().toString().split(" ")[0];
        String equation = currentInput + " " + fromUnitSign;
        String answer = txtOutput.getText().toString() + " " + toUnitSign;

        TextView txtSolution = findViewById(R.id.txt_weight_solution_display);
        TextView txtGuide = findViewById(R.id.txt_weight_guide_display);

        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("weight_eq_" + count, equation);
        editor.putString("weight_ans_" + count, answer);
        if (txtSolution != null) editor.putString("weight_sol_" + count, txtSolution.getText().toString());
        if (txtGuide != null) editor.putString("weight_gui_" + count, txtGuide.getText().toString());
        editor.putInt("weight_history_count", count + 1);
        editor.apply();
    }
}