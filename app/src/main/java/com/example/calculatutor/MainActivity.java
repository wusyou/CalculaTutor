package com.example.calculatutor;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText displayScreen;
    private LinearLayout solutionArea;
    private TextView txtSolutionDisplay;
    private TextView txtGuideDisplay;

    private String currentInput = "";
    private String lastAnswer = "";
    private boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        displayScreen = findViewById(R.id.display_screen);
        solutionArea = findViewById(R.id.solution_area);
        txtSolutionDisplay = findViewById(R.id.txt_solution_display);
        txtGuideDisplay = findViewById(R.id.txt_guide_display);

        // COMPLETE LOCKDOWN: Read-only display box setup
        displayScreen.setFocusable(false);
        displayScreen.setCursorVisible(false);
        displayScreen.setLongClickable(false);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            displayScreen.setShowSoftInputOnFocus(false);
        }

        displayScreen.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (isCalculated) {
                    isCalculated = false;
                }
            }
            return false;
        });

        handleHistoryIntent(getIntent());

        // Numbers Click Listeners
        setNumberClickListener(R.id.btn_0, "0");
        setNumberClickListener(R.id.btn_1, "1");
        setNumberClickListener(R.id.btn_2, "2");
        setNumberClickListener(R.id.btn_3, "3");
        setNumberClickListener(R.id.btn_4, "4");
        setNumberClickListener(R.id.btn_5, "5");
        setNumberClickListener(R.id.btn_6, "6");
        setNumberClickListener(R.id.btn_7, "7");
        setNumberClickListener(R.id.btn_8, "8");
        setNumberClickListener(R.id.btn_9, "9");
        setNumberClickListener(R.id.btn_dot, ".");
        setNumberClickListener(R.id.btn_open_paren, "(");
        setNumberClickListener(R.id.btn_close_paren, ")");

        // Operators Click Listeners
        findViewById(R.id.btn_multiply).setOnClickListener(v -> insertAtCursorOrAppend(" X ", true));
        findViewById(R.id.btn_divide).setOnClickListener(v -> insertAtCursorOrAppend(" ÷ ", true));
        findViewById(R.id.btn_plus).setOnClickListener(v -> insertAtCursorOrAppend(" + ", true));
        findViewById(R.id.btn_minus).setOnClickListener(v -> insertAtCursorOrAppend(" - ", true));

        // SAFETY CHECK: Exponent button verification against preceding square root
        findViewById(R.id.btn_exponent).setOnClickListener(v -> {
            if (!currentInput.isEmpty() && currentInput.endsWith("√")) {
                Toast.makeText(this, "Math Syntax Error: Cannot place exponent directly after √", Toast.LENGTH_SHORT).show();
                return;
            }
            insertAtCursorOrAppend(" ^ ", true);
        });

        findViewById(R.id.btn_percentage).setOnClickListener(v -> appendPercentage());
        findViewById(R.id.btn_sqrt).setOnClickListener(v -> appendSqrt());
        findViewById(R.id.btn_plus_minus).setOnClickListener(v -> togglePlusMinus());

        Button btnAC = findViewById(R.id.btn_ac);
        if (btnAC != null) {
            btnAC.setOnClickListener(v -> {
                currentInput = "";
                lastAnswer = "";
                isCalculated = false;
                displayScreen.setText("");
                if (solutionArea != null) solutionArea.setVisibility(View.GONE);
            });
        }

        Button btnBackspace = findViewById(R.id.btn_backspace);
        if (btnBackspace != null) {
            btnBackspace.setOnClickListener(v -> {
                if (isCalculated) {
                    displayScreen.setText(currentInput);
                    isCalculated = false;
                    return;
                }

                if (!currentInput.isEmpty()) {
                    StringBuilder sb = new StringBuilder(currentInput);
                    int len = sb.length();

                    if (len >= 3 && currentInput.endsWith(" ")) {
                        sb.delete(len - 3, len);
                    } else {
                        sb.deleteCharAt(len - 1);
                    }

                    currentInput = sb.toString();
                    displayScreen.setText(currentInput);

                    if (currentInput.isEmpty() && solutionArea != null) {
                        solutionArea.setVisibility(View.GONE);
                    }
                }
            });
        }

        Button btnEqual = findViewById(R.id.btn_equal);
        if (btnEqual != null) {
            btnEqual.setOnClickListener(v -> {
                if (isCalculated) return;
                generateDynamicSolution();
            });
        }

        ImageButton btnHistoryLauncher = findViewById(R.id.btn_history_launcher);
        if (btnHistoryLauncher != null) {
            btnHistoryLauncher.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        }

        ImageButton btnMenu = findViewById(R.id.btn_menu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                final android.app.Dialog menuDialog = new android.app.Dialog(MainActivity.this, R.style.CustomMenuDialog);
                menuDialog.setContentView(R.layout.dialog_menu);
                menuDialog.setCancelable(true);
                menuDialog.setCanceledOnTouchOutside(true);

                android.view.Window window = menuDialog.getWindow();
                if (window != null) {
                    window.setGravity(android.view.Gravity.START);
                }

                View outsideTouchArea = menuDialog.findViewById(R.id.outside_touch_area);
                if (outsideTouchArea != null) {
                    outsideTouchArea.setOnClickListener(outsideView -> menuDialog.dismiss());
                }

                LinearLayout menuBasicCalc = menuDialog.findViewById(R.id.menu_basic_calc);
                if (menuBasicCalc != null) {
                    menuBasicCalc.setOnClickListener(click -> menuDialog.dismiss());
                }

                LinearLayout menuLength = menuDialog.findViewById(R.id.menu_length);
                if (menuLength != null) {
                    menuLength.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(MainActivity.this, LengthActivity.class);
                        startActivity(intent);
                    });
                }

                LinearLayout menuTemp = menuDialog.findViewById(R.id.menu_temp);
                if (menuTemp != null) {
                    menuTemp.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(v.getContext(), TemperatureActivity.class);
                        startActivity(intent);
                    });
                }

                LinearLayout menuWeight = menuDialog.findViewById(R.id.menu_mass);
                if (menuWeight != null) {
                    menuWeight.setOnClickListener(click -> {
                        menuDialog.dismiss();
                        Intent intent = new Intent(MainActivity.this, WeightActivity.class);
                        startActivity(intent);
                    });
                }

                menuDialog.show();
            });
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleHistoryIntent(intent);
    }

    private void insertAtCursorOrAppend(String value, boolean isOperator) {
        if (isCalculated) {
            if (isOperator && !lastAnswer.isEmpty()) {
                currentInput = lastAnswer.replace(",", "");
                displayScreen.setText(currentInput);
            } else {
                currentInput = "";
                displayScreen.setText("");
            }
            isCalculated = false;
        }

        if (isOperator && (currentInput.isEmpty() || currentInput.endsWith(" "))) {
            return;
        }

        currentInput = currentInput + value;
        displayScreen.setText(currentInput);
    }

    private void appendPercentage() {
        if (isCalculated) return;

        if (currentInput.isEmpty() || currentInput.endsWith(" ") || currentInput.endsWith("(")) {
            Toast.makeText(this, "Math Syntax Error: Percentage requires a preceding number", Toast.LENGTH_SHORT).show();
            return;
        }

        insertAtCursorOrAppend("%", false);
    }

    private void appendSqrt() {
        if (isCalculated) {
            currentInput = "";
            displayScreen.setText("");
            isCalculated = false;
        }

        if (!currentInput.isEmpty()) {
            if (currentInput.endsWith(" ^ ")) {
                Toast.makeText(this, "Math Syntax Error: Cannot place √ directly after an exponent", Toast.LENGTH_SHORT).show();
                return;
            }

            char lastChar = currentInput.charAt(currentInput.length() - 1);
            if (Character.isDigit(lastChar) || lastChar == ')' || lastChar == '%') {
                Toast.makeText(this, "Math Syntax Error: Place an operator before √", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        insertAtCursorOrAppend("√", false);
    }

    private void togglePlusMinus() {
        if (currentInput.isEmpty() || isCalculated) return;

        String[] parts = currentInput.split(" ");
        if (parts.length > 0) {
            String lastPart = parts[parts.length - 1];
            if (!lastPart.isEmpty() && Character.isDigit(lastPart.charAt(0))) {
                currentInput = currentInput.substring(0, currentInput.length() - lastPart.length()) + "(-" + lastPart + ")";
            }
            displayScreen.setText(currentInput);
        }
    }

    private void generateDynamicSolution() {
        if (currentInput.isEmpty()) return;

        String validationInput = currentInput.trim();
        if (validationInput.endsWith("√") || validationInput.endsWith("+") || validationInput.endsWith("-")
                || validationInput.endsWith("X") || validationInput.endsWith("÷") || validationInput.endsWith("^")) {
            Toast.makeText(this, "Math Syntax Error: Incomplete expression block", Toast.LENGTH_SHORT).show();
            return;
        }

        currentInput = currentInput.replaceAll("(\\d+)\\s*\\(", "$1 X (");
        currentInput = currentInput.replaceAll("\\)\\s*(\\d+)", ") X $1");
        currentInput = currentInput.replaceAll("\\)\\s*\\(", ") X (");

        if (currentInput.contains("%")) {
            for (int i = 0; i < currentInput.length(); i++) {
                if (currentInput.charAt(i) == '%') {
                    if (i == 0) {
                        Toast.makeText(this, "Math Syntax Error", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    char leftChar = currentInput.charAt(i - 1);
                    if (leftChar == ' ' || leftChar == '(' || leftChar == '+' || leftChar == '-' || leftChar == 'X' || leftChar == '÷' || leftChar == '^' || leftChar == '√') {
                        Toast.makeText(this, "Math Syntax Error", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (i < currentInput.length() - 1) {
                        char rightChar = currentInput.charAt(i + 1);
                        if (rightChar == '(' || Character.isDigit(rightChar)) {
                            Toast.makeText(this, "Math Syntax Error", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                }
            }
        }

        if (currentInput.endsWith("%") && !currentInput.contains(" + ") && !currentInput.contains(" - ")
                && !currentInput.contains(" X ") && !currentInput.contains(" ÷ ") && !currentInput.contains(" ^ ")) {
            executeSinglePercentage();
            return;
        }

        if (currentInput.startsWith("√") && !currentInput.contains(" + ") && !currentInput.contains(" - ")
                && !currentInput.contains(" X ") && !currentInput.contains(" ÷ ") && !currentInput.contains(" ^ ")) {
            executeSingleSqrt();
            return;
        }

        if (currentInput.matches("^-?\\d+(\\.\\d+)?$")) {
            executeSingleNumber();
            return;
        }

        try {
            int operatorCount = 0;
            String cleanForCount = currentInput.replace("(-", "(");
            int startIdx = cleanForCount.startsWith("-") ? 1 : 0;

            for (int i = startIdx; i < cleanForCount.length(); i++) {
                char c = cleanForCount.charAt(i);
                if (c == '+' || c == 'X' || c == '÷' || c == '^' || c == '√') operatorCount++;
                if (c == '-' && i > 0 && cleanForCount.charAt(i - 1) == ' ') operatorCount++;
            }

            if (operatorCount == 1) {
                if (currentInput.contains(" X ")) executeSingleMultiplication();
                else if (currentInput.contains(" + ")) executeSingleAddition();
                else if (currentInput.contains(" - ")) executeSingleSubtraction();
                else if (currentInput.contains(" ÷ ")) executeSingleDivision();
                else if (currentInput.contains(" ^ ")) executeSingleExponent();
            } else {
                executeComplexPemdas();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Math Syntax Error", Toast.LENGTH_SHORT).show();
        }
    }

    private void executeSingleNumber() {
        try {
            double value = Double.parseDouble(currentInput);
            lastAnswer = (value == (long) value) ? String.format("%d", (long) value) : String.format("%.2f", value);
            displayScreen.setText(currentInput + "\n= " + lastAnswer);
            isCalculated = true;

            StringBuilder solBuilder = new StringBuilder();
            StringBuilder guideBuilder = new StringBuilder();
            solBuilder.append(currentInput).append("\n= ").append(lastAnswer);

            guideBuilder.append("1. Single Constant Value Detected:\n")
                    .append("  • The expression consists of an isolated number: ").append(lastAnswer).append(".");

            txtSolutionDisplay.setText(solBuilder.toString());
            txtGuideDisplay.setText(guideBuilder.toString());
            solutionArea.setVisibility(View.VISIBLE);
        } catch (Exception e) {}
    }

    private double parsePercentValue(String token) {
        String clean = token.replace("(", "").replace(")", "").trim();
        if (clean.endsWith("%")) {
            double val = Double.parseDouble(clean.replace("%", ""));
            return val / 100.0;
        }
        return Double.parseDouble(clean);
    }

    private void executeSinglePercentage() {
        try {
            double rawValue = Double.parseDouble(currentInput.replace("%", "").trim());
            double finalResult = rawValue / 100.0;

            java.text.DecimalFormat df = new java.text.DecimalFormat("#.####");
            lastAnswer = df.format(finalResult);
            displayScreen.setText(currentInput + "\n= " + lastAnswer);
            isCalculated = true;

            StringBuilder solBuilder = new StringBuilder();
            StringBuilder guideBuilder = new StringBuilder();
            solBuilder.append(currentInput).append("\n= ").append(lastAnswer);

            guideBuilder.append("1. Percentage Core Definition:\n")
                    .append("  • The percentage symbol (%) explicitly stands for 'divided by 100'.\n\n")
                    .append("2. Step-by-Step Mathematical Sequence:\n")
                    .append("  • Step 1: Isolate the raw input number value ➔ ").append(df.format(rawValue)).append("\n")
                    .append("  • Step 2: Divide the isolated value by 100:\n")
                    .append("    ➔ Execution: ").append(df.format(rawValue)).append(" ÷ 100 = ").append(lastAnswer);

            txtSolutionDisplay.setText(solBuilder.toString());
            txtGuideDisplay.setText(guideBuilder.toString());
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(currentInput, lastAnswer, solBuilder.toString(), guideBuilder.toString());
        } catch (Exception e) {}
    }

    private void executeSingleAddition() {
        String[] parts = currentInput.split(" \\+ ");
        if (parts.length == 2) {
            String p1 = parts[0].trim();
            String p2 = parts[1].trim();

            if (p1.matches("^\\d+$") && p2.matches("^\\d+$")) {
                long n1 = Long.parseLong(p1);
                long n2 = Long.parseLong(p2);
                long finalResult = n1 + n2;

                java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
                lastAnswer = df.format(finalResult);
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                StringBuilder solBuilder = new StringBuilder();
                StringBuilder guideBuilder = new StringBuilder();

                int maxLen = Math.max(p1.length(), p2.length()) + 2;
                solBuilder.append(String.format("%" + maxLen + "s", p1)).append("\n")
                        .append(String.format("%" + maxLen + "s", "+  " + p2)).append("\n")
                        .append(new String(new char[maxLen + 2]).replace("\0", "-")).append("\n")
                        .append(String.format("%" + maxLen + "s", lastAnswer));

                guideBuilder.append("1. Vertical Column Alignment:\n")
                        .append("  • Top Value: ").append(p1).append("\n")
                        .append("  • Bottom Value: ").append(p2).append("\n\n")
                        .append("2. Step-by-Step Addition Trace (Right to Left):\n");

                int len1 = p1.length(), len2 = p2.length();
                int maxDigits = Math.max(len1, len2);
                int carry = 0, stepCounter = 1;

                for (int i = 0; i < maxDigits; i++) {
                    int d1 = (i < len1) ? Character.getNumericValue(p1.charAt(len1 - 1 - i)) : 0;
                    int d2 = (i < len2) ? Character.getNumericValue(p2.charAt(len2 - 1 - i)) : 0;
                    int sum = d1 + d2 + carry;
                    int currentCarry = carry;
                    carry = sum / 10;
                    int writeDigit = sum % 10;

                    guideBuilder.append("  • Step ").append(stepCounter).append(" (Column from Right): Adding ").append(d1).append(" + ").append(d2)
                            .append(currentCarry > 0 ? " + " + currentCarry + " (carried over)" : "").append(" = ").append(sum).append("\n")
                            .append("    ➔ Write down ").append(writeDigit).append(" in the sum space.\n")
                            .append(carry > 0 ? "    ➔ Sum exceeds 9! Carry over '1' to the next left column.\n\n" : "    ➔ Sum is 9 or less. No carry required.\n\n");
                    stepCounter++;
                }
                if (carry > 0) {
                    guideBuilder.append("  • Step ").append(stepCounter).append(" (Final Position):\n    ➔ Bring down the remaining carried over 1 to the leftmost position.\n\n");
                }
                guideBuilder.append("3. Final Output Summary:\n  • The total sum equals: ").append(lastAnswer);

                txtSolutionDisplay.setText(solBuilder.toString());
                txtGuideDisplay.setText(guideBuilder.toString());
            } else {
                double num1 = parsePercentValue(p1);
                double num2 = parsePercentValue(p2);
                double finalResult = num1 + num2;
                java.text.DecimalFormat df = new java.text.DecimalFormat("#.####");
                lastAnswer = (finalResult == (long) finalResult) ? String.format("%d", (long) finalResult) : df.format(finalResult);
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                txtSolutionDisplay.setText(currentInput + "\n= " + lastAnswer);
                txtGuideDisplay.setText("1. Fractional/Decimal Conversion Complete:\n  • Operation: " + df.format(num1) + " + " + df.format(num2) + " = " + lastAnswer);
            }
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(currentInput, lastAnswer, txtSolutionDisplay.getText().toString(), txtGuideDisplay.getText().toString());
        }
    }

    private void executeSingleSubtraction() {
        String[] parts = currentInput.split(" - ");
        if (parts.length == 2) {
            String p1 = parts[0].trim();
            String p2 = parts[1].trim();

            if (p1.matches("^\\d+$") && p2.matches("^\\d+$")) {
                long n1 = Long.parseLong(p1);
                long n2 = Long.parseLong(p2);
                long finalResult = n1 - n2;

                java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
                lastAnswer = df.format(finalResult);
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                StringBuilder solBuilder = new StringBuilder();
                StringBuilder guideBuilder = new StringBuilder();

                int maxLen = Math.max(p1.length(), p2.length()) + 2;
                solBuilder.append(String.format("%" + maxLen + "s", p1)).append("\n")
                        .append(String.format("%" + maxLen + "s", "-  " + p2)).append("\n")
                        .append(new String(new char[maxLen + 2]).replace("\0", "-")).append("\n")
                        .append(String.format("%" + maxLen + "s", lastAnswer));

                guideBuilder.append("1. Vertical Layout Alignment:\n")
                        .append("  • Top Number (Minuend): ").append(p1).append("\n")
                        .append("  • Bottom Number (Subtrahend): ").append(p2).append("\n\n")
                        .append("2. Step-by-Step Subtraction Trace (Right to Left):\n");

                int len1 = p1.length(), len2 = p2.length();
                int[] topDigits = new int[len1];
                for (int i = 0; i < len1; i++) topDigits[i] = Character.getNumericValue(p1.charAt(i));

                int maxDigits = Math.max(len1, len2);
                int stepCounter = 1;

                for (int i = 0; i < maxDigits; i++) {
                    int idx1 = len1 - 1 - i;
                    int idx2 = len2 - 1 - i;
                    if (idx1 < 0) break;

                    int d1 = topDigits[idx1];
                    int d2 = (idx2 >= 0) ? Character.getNumericValue(p2.charAt(idx2)) : 0;
                    guideBuilder.append("  • Step ").append(stepCounter).append(" (Column from Right): Evaluating ").append(d1).append(" - ").append(d2).append("\n");

                    if (d1 < d2) {
                        guideBuilder.append("    ➔ Notice: Top digit ").append(d1).append(" is smaller than bottom digit ").append(d2).append(". Borrowing required!\n");
                        int j = idx1 - 1;
                        while (j >= 0 && topDigits[j] == 0) {
                            guideBuilder.append("    ➔ Scanning left: Column index position ").append(j).append(" has 0. Transforming 0 to 9 to cascade borrow value.\n");
                            topDigits[j] = 9;
                            j--;
                        }
                        if (j >= 0) {
                            int originalValue = topDigits[j];
                            topDigits[j]--;
                            guideBuilder.append("    ➔ Left column index position ").append(j).append(" (value ").append(originalValue).append(") decreases by 1 and becomes ").append(topDigits[j]).append(".\n");
                        }
                        int oldD1 = d1;
                        topDigits[idx1] += 10;
                        guideBuilder.append("    ➔ Current top digit ").append(oldD1).append(" gains 10 to become ").append(topDigits[idx1]).append(".\n")
                                .append("    ➔ Calculation: ").append(topDigits[idx1]).append(" - ").append(d2).append(" = ").append(topDigits[idx1] - d2).append("\n\n");
                    } else {
                        guideBuilder.append("    ➔ Calculation: ").append(d1).append(" - ").append(d2).append(" = ").append(d1 - d2).append(" (No borrowing needed).\n\n");
                    }
                    stepCounter++;
                }
                guideBuilder.append("3. Final Output:\n  • The net vertical difference matches: ").append(lastAnswer);
                txtSolutionDisplay.setText(solBuilder.toString());
                txtGuideDisplay.setText(guideBuilder.toString());
            } else {
                double num1 = parsePercentValue(p1);
                double num2 = parsePercentValue(p2);
                double finalResult = num1 - num2;
                java.text.DecimalFormat df = new java.text.DecimalFormat("#.####");
                lastAnswer = (finalResult == (long) finalResult) ? String.format("%d", (long) finalResult) : df.format(finalResult);
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                txtSolutionDisplay.setText(currentInput + "\n= " + lastAnswer);
                txtGuideDisplay.setText("1. Decimal/Percent Conversion Sequence Complete:\n  • Operation: " + df.format(num1) + " - " + df.format(num2) + " = " + lastAnswer);
            }
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(currentInput, lastAnswer, txtSolutionDisplay.getText().toString(), txtGuideDisplay.getText().toString());
        }
    }

    private void executeSingleMultiplication() {
        String[] parts = currentInput.split(" X ");
        if (parts.length == 2) {
            String p1 = parts[0].trim();
            String p2 = parts[1].trim();

            if (p1.matches("^\\d+$") && p2.matches("^\\d+$")) {
                long n1 = Long.parseLong(p1);
                long n2 = Long.parseLong(p2);
                long finalResult = n1 * n2;

                java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
                lastAnswer = df.format(finalResult);
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                StringBuilder solBuilder = new StringBuilder();
                StringBuilder guideBuilder = new StringBuilder();

                int maxLen = Math.max(p1.length(), p2.length()) + 5;
                solBuilder.append(String.format("%" + maxLen + "s", p1)).append("\n")
                        .append(String.format("%" + maxLen + "s", "X  " + p2)).append("\n")
                        .append(new String(new char[maxLen + 2]).replace("\0", "-")).append("\n");

                guideBuilder.append("1. Configuration Components:\n")
                        .append("  • Multiplicand (Top): ").append(p1).append("\n")
                        .append("  • Multiplier (Bottom): ").append(p2).append("\n\n")
                        .append("2. Step-by-Step Multiplication Logic Trace:\n");

                if (p2.length() == 1) {
                    solBuilder.append(String.format("%" + maxLen + "s", lastAnswer));
                    guideBuilder.append("  • Step 1: Multiply multiplier digit ").append(p2).append(" by ").append(p1).append(" directly.\n")
                            .append("    ➔ ").append(p2).append(" x ").append(p1).append(" = ").append(lastAnswer);
                } else {
                    int shift = 0;
                    for (int i = p2.length() - 1; i >= 0; i--) {
                        int digit = Character.getNumericValue(p2.charAt(i));
                        long pProduct = n1 * digit;
                        String formattedPProduct = String.valueOf(pProduct);

                        if (shift > 0) {
                            solBuilder.append(String.format("%" + (maxLen - shift) + "s", formattedPProduct))
                                    .append(new String(new char[shift]).replace("\0", " ")).append("\n");
                            guideBuilder.append("  • Step ").append(shift + 1).append(": Take multiplier digit '").append(digit).append("'.\n")
                                    .append("    ➔ Multiply ").append(digit).append(" x ").append(p1).append(" = ").append(df.format(pProduct)).append("\n")
                                    .append("    ➔ Shift left by ").append(shift).append(" position(s).\n\n");
                        } else {
                            solBuilder.append(String.format("%" + maxLen + "s", formattedPProduct)).append("\n");
                            guideBuilder.append("  • Step 1: Take the rightmost multiplier digit '").append(digit).append("'.\n")
                                    .append("    ➔ Multiply ").append(digit).append(" x ").append(p1).append(" = ").append(df.format(pProduct)).append(".\n\n");
                        }
                        shift++;
                    }
                    solBuilder.append(new String(new char[maxLen + 2]).replace("\0", "-")).append("\n")
                            .append(String.format("%" + maxLen + "s", lastAnswer));
                    guideBuilder.append("3. Final Summation of Structural Layers:\n  • Vertically accumulate all partial products:\n    ➔ Total Accumulated Product = ").append(lastAnswer);
                }
                txtSolutionDisplay.setText(solBuilder.toString());
                txtGuideDisplay.setText(guideBuilder.toString());
            } else {
                double num1 = parsePercentValue(p1);
                double num2 = parsePercentValue(p2);
                double finalResult = num1 * num2;
                java.text.DecimalFormat df = new java.text.DecimalFormat("#.####");
                lastAnswer = (finalResult == (long) finalResult) ? String.format("%d", (long) finalResult) : df.format(finalResult);
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                txtSolutionDisplay.setText(currentInput + "\n= " + lastAnswer);
                txtGuideDisplay.setText("1. Component Pre-conversion Matrix:\n  • Result: " + df.format(num1) + " x " + df.format(num2) + " = " + lastAnswer);
            }
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(currentInput, lastAnswer, txtSolutionDisplay.getText().toString(), txtGuideDisplay.getText().toString());
        }
    }

    private void executeSingleDivision() {
        String[] parts = currentInput.split(" ÷ ");
        if (parts.length == 2) {
            String p1 = parts[0].trim();
            String p2 = parts[1].trim();

            if (p1.matches("^\\d+$") && p2.matches("^\\d+$")) {
                long dividend = Long.parseLong(p1);
                long divisor = Long.parseLong(p2);

                if (divisor == 0) {
                    Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show();
                    return;
                }

                long quotient = dividend / divisor;
                long remainder = dividend % divisor;
                java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
                lastAnswer = df.format(quotient) + (remainder > 0 ? " R " + remainder : "");
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                StringBuilder solBuilder = new StringBuilder();
                StringBuilder guideBuilder = new StringBuilder();

                solBuilder.append("    ").append(quotient).append(remainder > 0 ? " R " + remainder : "").append("\n")
                        .append("  ").append(new String(new char[p1.length() + 4]).replace("\0", "-")).append("\n")
                        .append(divisor).append(" | ").append(p1);

                guideBuilder.append("1. Long Division Structural Setup:\n")
                        .append("  • Divisor (Outside): ").append(divisor).append("\n")
                        .append("  • Dividend (Inside): ").append(p1).append("\n\n")
                        .append("2. Step-by-Step Long Division Trace Loop:\n");

                long currentSubDividend = 0;
                for (int i = 0; i < p1.length(); i++) {
                    int currentDigit = Character.getNumericValue(p1.charAt(i));
                    currentSubDividend = (currentSubDividend * 10) + currentDigit;
                    guideBuilder.append("  • Step ").append(i + 1).append(": Bring down digit '").append(currentDigit).append("'.\n")
                            .append("    ➔ New working value: ").append(currentSubDividend).append("\n");

                    if (currentSubDividend < divisor) {
                        guideBuilder.append("    ➔ Check: ").append(currentSubDividend).append(" is smaller than divisor ").append(divisor).append(".\n")
                                .append("    ➔ Write '0' in quotient position.\n\n");
                    } else {
                        long partialQuotient = currentSubDividend / divisor;
                        long multiplyBack = partialQuotient * divisor;
                        long oldSubDividend = currentSubDividend;
                        currentSubDividend = currentSubDividend % divisor;
                        guideBuilder.append("    ➔ Divide: ").append(oldSubDividend).append(" ÷ ").append(divisor).append(" = ").append(partialQuotient).append("\n")
                                .append("    ➔ Multiply back: ").append(partialQuotient).append(" x ").append(divisor).append(" = ").append(multiplyBack).append("\n")
                                .append("    ➔ Subtract to get remainder: ").append(oldSubDividend).append(" - ").append(multiplyBack).append(" = ").append(currentSubDividend).append("\n\n");
                    }
                }
                guideBuilder.append("3. Final Output Breakdown:\n  • Total Quotient: ").append(df.format(quotient)).append("\n  • Leftover Remainder: ").append(remainder);
                txtSolutionDisplay.setText(solBuilder.toString());
                txtGuideDisplay.setText(guideBuilder.toString());
            } else {
                double num1 = parsePercentValue(p1);
                double num2 = parsePercentValue(p2);
                if (num2 == 0) return;
                double finalResult = num1 / num2;
                java.text.DecimalFormat df = new java.text.DecimalFormat("#.####");
                lastAnswer = (finalResult == (long) finalResult) ? String.format("%d", (long) finalResult) : df.format(finalResult);
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                txtSolutionDisplay.setText(currentInput + "\n= " + lastAnswer);
                txtGuideDisplay.setText("1. Fraction Resolution Complete:\n  • Division evaluation: " + df.format(num1) + " ÷ " + df.format(num2) + " = " + lastAnswer);
            }
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(currentInput, lastAnswer, txtSolutionDisplay.getText().toString(), txtGuideDisplay.getText().toString());
        }
    }

    private void executeSingleExponent() {
        String[] parts = currentInput.split(" \\^ ");
        if (parts.length == 2) {
            double baseNum = Double.parseDouble(parts[0].trim());
            double exponentNum = Double.parseDouble(parts[1].trim());
            double rawResult = Math.pow(baseNum, exponentNum);

            if (Double.isInfinite(rawResult)) {
                lastAnswer = "Infinity";
                displayScreen.setText(currentInput + "\n= " + lastAnswer);
                isCalculated = true;

                StringBuilder solBuilder = new StringBuilder();
                StringBuilder guideBuilder = new StringBuilder();

                solBuilder.append(parts[0].trim()).append("^").append(parts[1].trim())
                        .append("\n= ").append(lastAnswer);

                guideBuilder.append("1. Exponential Component Identification:\n")
                        .append("  • Base Value: ").append(parts[0].trim()).append("\n")
                        .append("  • Exponent Power: ").append(parts[1].trim()).append("\n\n")
                        .append("2. Output Analysis:\n")
                        .append("  • Notice: The calculated value grows exponentially and exceeds the framework's arithmetic storage limits.\n")
                        .append("  • Result: Evaluated as positive infinity.");

                txtSolutionDisplay.setText(solBuilder.toString());
                txtGuideDisplay.setText(guideBuilder.toString());
                solutionArea.setVisibility(View.VISIBLE);
                saveToHistory(currentInput, lastAnswer, solBuilder.toString(), guideBuilder.toString());
                return;
            }

            lastAnswer = (rawResult == (long) rawResult) ? String.format("%,d", (long) rawResult) : String.format("%.4f", rawResult);

            displayScreen.setText(currentInput + "\n= " + lastAnswer);
            isCalculated = true;

            StringBuilder solBuilder = new StringBuilder();
            StringBuilder guideBuilder = new StringBuilder();
            java.text.DecimalFormat df = new java.text.DecimalFormat("#.##");

            guideBuilder.append("1. Exponential Component Identification:\n")
                    .append("  • Base Value (Number to multiply): ").append(df.format(baseNum)).append("\n")
                    .append("  • Exponent Power (Number of times): ").append(df.format(exponentNum)).append("\n\n")
                    .append("2. Step-by-Step Multiplication Chain Guide:\n");

            if (exponentNum == (long) exponentNum && exponentNum > 0) {
                int expInt = (int) exponentNum;
                StringBuilder expansionStr = new StringBuilder();
                for (int i = 0; i < expInt; i++) {
                    expansionStr.append(df.format(baseNum));
                    if (i < expInt - 1) expansionStr.append(" x ");
                }
                solBuilder.append(df.format(baseNum)).append("^").append(expInt)
                        .append("\n= ").append(expansionStr.toString())
                        .append("\n= ").append(lastAnswer);

                double currentProduct = baseNum;
                guideBuilder.append("  • Step 1: Start with the initial base value ➔ ").append(df.format(baseNum)).append("\n");

                for (int i = 2; i <= expInt; i++) {
                    double nextProduct = currentProduct * baseNum;
                    guideBuilder.append("  • Step ").append(i).append(" (Multiply by Base): ")
                            .append(df.format(currentProduct)).append(" x ").append(df.format(baseNum))
                            .append(" = ").append(df.format(nextProduct)).append("\n");
                    currentProduct = nextProduct;
                }
            } else {
                solBuilder.append(df.format(baseNum)).append("^").append(df.format(exponentNum)).append("\n= ").append(lastAnswer);
                guideBuilder.append("  • Notice: Fractional/decimal exponent detected. Evaluating power resolution layers dynamically to resolve the output value.");
            }

            guideBuilder.append("\n3. Final Output Result Summary:\n")
                    .append("  • ").append(currentInput).append(" evaluates cleanly to ").append(lastAnswer).append(".");

            txtSolutionDisplay.setText(solBuilder.toString());
            txtGuideDisplay.setText(guideBuilder.toString());
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(currentInput, lastAnswer, solBuilder.toString(), guideBuilder.toString());
        }
    }

    private void executeSingleSqrt() {
        String numStr = currentInput.replace("√", "").trim();
        if (!numStr.isEmpty()) {
            double number = Double.parseDouble(numStr);

            if (number < 0) {
                Toast.makeText(this, "Square root of negative number is undefined", Toast.LENGTH_SHORT).show();
                return;
            }

            double rawResult = Math.sqrt(number);
            lastAnswer = (rawResult == (long) rawResult) ? String.format("%,d", (long) rawResult) : String.format("%.2f", rawResult);

            displayScreen.setText(currentInput + "\n= " + lastAnswer);
            isCalculated = true;

            StringBuilder solBuilder = new StringBuilder();
            StringBuilder guideBuilder = new StringBuilder();
            solBuilder.append("√").append(numStr).append("\n= ").append(lastAnswer);

            guideBuilder.append("1. Radical Component Isolation:\n")
                    .append("  • Radical Symbol: √\n")
                    .append("  • Radicand (Inner Value): ").append(numStr).append("\n\n")
                    .append("2. Step-by-Step Radical Factoring Trace:\n")
                    .append("  • Goal: Discover a specific number which, when multiplied squarely by itself, yields exactly ").append(numStr).append(".\n");

            if (rawResult == (long) rawResult) {
                guideBuilder.append("  • Perfect Square Verified: \n")
                        .append("    ➔ Evaluation: ").append(lastAnswer).append(" x ").append(lastAnswer).append(" = ").append(numStr).append(".\n");
            } else {
                guideBuilder.append("  • Non-Perfect Square Verified:\n")
                        .append("    ➔ Approximating root extraction value to 2 decimal places.\n")
                        .append("    ➔ Verification: ").append(lastAnswer).append(" x ").append(lastAnswer).append(" ≈ ").append(numStr).append(".\n");
            }

            guideBuilder.append("\n3. Final Output Summary:\n")
                    .append("  • The extracted principal square root equals ").append(lastAnswer).append(".");

            txtSolutionDisplay.setText(solBuilder.toString());
            txtGuideDisplay.setText(guideBuilder.toString());
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(currentInput, lastAnswer, solBuilder.toString(), guideBuilder.toString());
        }
    }

    private void executeComplexPemdas() {
        String expression = currentInput;
        StringBuilder guideBuilder = new StringBuilder();
        guideBuilder.append("🧠 PEMDAS Order of Operations Activated:\n")
                .append("Original Expression: ").append(expression).append("\n\n")
                .append("1. Order of Precedence Evaluation Sequence:\n")
                .append("   • ( ) Parentheses ➔ √ / xʸ (Roots & Exponents) ➔ X / ÷ (Multiplication & Division) ➔ + / - (Addition & Subtraction)\n\n");

        int step = 1;

        // 🌟 PHASE 1: PARENTHESIS ENGINE WITH COMPLIANT LIVE LOGS
        String workingExpr = expression;
        while (workingExpr.contains("(") && workingExpr.contains(")")) {
            int closeParenIdx = workingExpr.indexOf(")");
            int openParenIdx = workingExpr.lastIndexOf("(", closeParenIdx);

            if (openParenIdx == -1 || closeParenIdx == -1) break;

            String subExpr = workingExpr.substring(openParenIdx + 1, closeParenIdx).trim();
            String cleanSubExpr = subExpr.replace(" X ", " * ")
                    .replace(" ÷ ", " / ")
                    .replace(" ^ ", " ^ ")
                    .replace("√", " √ ");

            java.util.Stack<Double> subValues = new java.util.Stack<>();
            java.util.Stack<String> subOperators = new java.util.Stack<>();
            String[] subTokens = cleanSubExpr.split("(?<=[+\\-*/^()√%])|(?=[+\\-*/^()√%])|\\s+");
            boolean isNeg = false;

            for (String t : subTokens) {
                String token = t.trim();
                if (token.isEmpty()) continue;

                if (token.matches("\\d+(\\.\\d+)?")) {
                    double val = Double.parseDouble(token);
                    subValues.push(isNeg ? -val : val);
                    isNeg = false;
                } else if (token.matches("[+\\-*/^√]")) {
                    // 🌟 Gagamit na ng executeStackWithLiveLog para maisulat sa guide kahit nasa loob ng parenthesis!
                    while (!subOperators.isEmpty() && hasPrecedence(token, subOperators.peek())) {
                        executeStackWithLiveLog(subValues, subOperators, guideBuilder, step++);
                    }
                    subOperators.push(token);
                }
            }
            while (!subOperators.isEmpty()) {
                executeStackWithLiveLog(subValues, subOperators, guideBuilder, step++);
            }

            if (!subValues.isEmpty()) {
                double subResult = subValues.pop();
                workingExpr = workingExpr.substring(0, openParenIdx) + " " + formatGuideNum(subResult) + " " + workingExpr.substring(closeParenIdx + 1);
            } else {
                break;
            }
        }

        // PHASE 2: CENTRALIZED ARRAY ENGINE FOR EXPONENTS (^) AND SQUARE ROOTS (√) OUTSIDE PARENTHESIS
        String cleanExpr = workingExpr.replace(" X ", " * ")
                .replace(" ÷ ", " / ")
                .replace(" ^ ", " ^ ")
                .replace("√", " √ ");

        java.util.Stack<Double> values = new java.util.Stack<>();
        java.util.Stack<String> operators = new java.util.Stack<>();
        String[] tokens = cleanExpr.trim().split("(?<=[+\\-*/^()√%])|(?=[+\\-*/^()√%])|\\s+");

        java.util.ArrayList<String> phase2Tokens = new java.util.ArrayList<>();
        for(String token : tokens) {
            if(!token.trim().isEmpty()) phase2Tokens.add(token.trim());
        }

        while (phase2Tokens.contains("^") || phase2Tokens.contains("√")) {
            int targetIdx = -1;
            int idxPow = phase2Tokens.indexOf("^");
            int idxSqrt = phase2Tokens.indexOf("√");

            if (idxPow != -1 && idxSqrt != -1) {
                targetIdx = Math.min(idxPow, idxSqrt);
            } else {
                targetIdx = (idxPow != -1) ? idxPow : idxSqrt;
            }

            String op = phase2Tokens.get(targetIdx);
            if (op.equals("√")) {
                double val = Double.parseDouble(phase2Tokens.get(targetIdx + 1));
                double res = Math.sqrt(val);
                guideBuilder.append("   Step ").append(step++).append(": Calculate Square Root ➔ √")
                        .append(formatGuideNum(val)).append(" = ").append(formatGuideNum(res)).append("\n");

                phase2Tokens.set(targetIdx, String.valueOf(res));
                phase2Tokens.remove(targetIdx + 1);
            } else if (op.equals("^")) {
                double base = Double.parseDouble(phase2Tokens.get(targetIdx - 1));
                double power = Double.parseDouble(phase2Tokens.get(targetIdx + 1));
                double res = Math.pow(base, power);

                guideBuilder.append("   Step ").append(step++).append(": Execute operation ➔ ")
                        .append(formatGuideNum(base)).append(" ^ ").append(formatGuideNum(power)).append(" = ").append(formatGuideNum(res)).append("\n");

                phase2Tokens.set(targetIdx - 1, String.valueOf(res));
                phase2Tokens.remove(targetIdx);
                phase2Tokens.remove(targetIdx);
            }
        }

        // PHASE 3: FINAL EVALUATION FOR MULTIPLY, DIVIDE, ADD, MINUS
        boolean isNegativeNext = false;
        for (int i = 0; i < phase2Tokens.size(); i++) {
            String token = phase2Tokens.get(i);

            if (token.equals("-")) {
                if (i == 0 || phase2Tokens.get(i - 1).matches("[+\\-*/]")) {
                    isNegativeNext = true;
                    continue;
                }
            }

            if (token.matches("-?\\d+(\\.\\d+)?") || token.contains("E")) {
                double value = Double.parseDouble(token);
                if (isNegativeNext) {
                    value = -value;
                    isNegativeNext = false;
                }
                values.push(value);
            } else if (token.equals("%")) {
                if (!values.isEmpty()) {
                    double val = values.pop();
                    double result = val / 100.0;
                    values.push(result);
                    guideBuilder.append("   Step ").append(step++).append(": Convert percentage ➔ ").append(formatGuideNum(val)).append("% = ").append(formatGuideNum(result)).append("\n");
                }
            } else if (token.matches("[+\\-*/]")) {
                while (!operators.isEmpty() && hasPrecedence(token, operators.peek())) {
                    executeStackWithLiveLog(values, operators, guideBuilder, step++);
                }
                operators.push(token);
            }
        }

        while (!operators.isEmpty()) {
            executeStackWithLiveLog(values, operators, guideBuilder, step++);
        }

        if (!values.isEmpty()) {
            double rawResult = values.pop();

            if (Double.isInfinite(rawResult) && expression.contains("÷")) {
                lastAnswer = "Cannot divide by zero";
            } else if (Double.isInfinite(rawResult)) {
                lastAnswer = "Infinity";
            } else {
                lastAnswer = (rawResult == (long) rawResult) ? String.format("%,d", (long) rawResult) : String.format("%.4f", rawResult);
            }

            if (lastAnswer.equals("-0")) lastAnswer = "0";

            displayScreen.setText(expression + "\n= " + lastAnswer);
            isCalculated = true;

            String solutionText = expression + "\n= " + lastAnswer;
            txtSolutionDisplay.setText(solutionText);
            txtGuideDisplay.setText(guideBuilder.toString());
            solutionArea.setVisibility(View.VISIBLE);
            saveToHistory(expression, lastAnswer, solutionText, guideBuilder.toString());
        }
    }

    private void executeStackWithLiveLog(java.util.Stack<Double> values, java.util.Stack<String> operators, StringBuilder guide, int stepNum) {
        if (operators.isEmpty()) return;
        String op = operators.pop();

        if (values.size() < 2) return;
        double b = values.pop();
        double a = values.pop();
        double res = 0;

        String displayOp = op;
        switch (op) {
            case "+": res = a + b; break;
            case "-": res = a - b; break;
            case "*": res = a * b; displayOp = "X"; break;
            case "/":
                displayOp = "÷";
                if (b == 0) {
                    guide.append("   Step ").append(stepNum).append(": Execute operation ➔ ")
                            .append(formatGuideNum(a)).append(" ÷ 0 = Undefined (Cannot divide by zero)\n");
                    values.push(Double.POSITIVE_INFINITY);
                    return;
                }
                res = a / b;
                break;
            case "^": res = Math.pow(a, b); break;
        }
        values.push(res);

        guide.append("   Step ").append(stepNum).append(": Execute operation ➔ ")
                .append(formatGuideNum(a)).append(" ").append(displayOp).append(" ").append(formatGuideNum(b))
                .append(" = ").append(formatGuideNum(res)).append("\n");
    }

    // 🌟 MATALAS NA PRECEDENCE WEIGHT TUNER: Tinitiyak na ang stack engine ay sumusunod sa tunay na PEMDAS hierarchy weights
    private int getOperatorWeight(String op) {
        if (op.equals("^") || op.equals("√")) return 3;
        if (op.equals("*") || op.equals("/") || op.equals("X") || op.equals("÷")) return 2;
        if (op.equals("+") || op.equals("-")) return 1;
        return 0;
    }

    private boolean hasPrecedence(String op1, String op2) {
        if (op2.equals("(") || op2.equals(")")) return false;
        return getOperatorWeight(op2) >= getOperatorWeight(op1);
    }

    private void saveToHistory(String eq, String ans, String sol, String gui) {
        SharedPreferences sharedPref = getSharedPreferences("CalculatutorHistory", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        int historyCount = sharedPref.getInt("history_count", 0);
        editor.putString("eq_" + historyCount, eq);
        editor.putString("ans_" + historyCount, ans);
        editor.putString("sol_" + historyCount, sol);
        editor.putString("gui_" + historyCount, gui);
        editor.putInt("history_count", historyCount + 1);
        editor.apply();
    }

    private void handleHistoryIntent(Intent intent) {
        if (intent != null && intent.hasExtra("equation")) {
            currentInput = intent.getStringExtra("equation");
            lastAnswer = intent.getStringExtra("answer");

            displayScreen.setText(currentInput + "\n= " + lastAnswer);
            txtSolutionDisplay.setText(intent.getStringExtra("solution"));
            txtGuideDisplay.setText(intent.getStringExtra("guide"));
            solutionArea.setVisibility(View.VISIBLE);
            isCalculated = true;
        }
    }

    private void setNumberClickListener(int buttonId, final String value) {
        Button button = findViewById(buttonId);
        if (button != null) button.setOnClickListener(v -> insertAtCursorOrAppend(value, false));
    }

    private String formatGuideNum(double num) {
        if (Double.isInfinite(num)) return "Infinity";
        return (num == (long) num) ? String.format("%d", (long) num) : String.format("%.2f", num);
    }
}