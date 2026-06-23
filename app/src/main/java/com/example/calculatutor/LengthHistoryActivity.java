package com.example.calculatutor;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LengthHistoryActivity extends AppCompatActivity {

    private LinearLayout lenHistoryListContainer;
    private TextView txtNoLenHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_length_history);

        lenHistoryListContainer = findViewById(R.id.len_history_list_container);
        txtNoLenHistory = findViewById(R.id.txt_no_len_history);

        // Back Navigation
        ImageButton btnBack = findViewById(R.id.btn_back_to_length);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Wipe Database Function (Clear All)
        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_len_history);
        if (btnClearAll != null) {
            btnClearAll.setOnClickListener(v -> {
                SharedPreferences sharedPref = getSharedPreferences("LengthHistory", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.clear();
                editor.apply();

                Toast.makeText(LengthHistoryActivity.this, "All history cleared", Toast.LENGTH_SHORT).show();
                displaySavedLengthHistory();
            });
        }

        displaySavedLengthHistory();
    }

    private void displaySavedLengthHistory() {
        SharedPreferences sharedPref = getSharedPreferences("LengthHistory", Context.MODE_PRIVATE);
        int historyCount = sharedPref.getInt("len_history_count", 0);

        lenHistoryListContainer.removeAllViews();
        boolean hasItems = false;

        // Render backwards (Latest computation on top)
        for (int i = historyCount - 1; i >= 0; i--) {
            final int itemIndex = i;

            final String eq = sharedPref.getString("len_eq_" + itemIndex, null);
            final String ans = sharedPref.getString("len_ans_" + itemIndex, null);
            final String sol = sharedPref.getString("len_sol_" + itemIndex, null);
            final String gui = sharedPref.getString("len_gui_" + itemIndex, null);
            final String fromUnit = sharedPref.getString("len_from_unit_" + itemIndex, null);
            final String toUnit = sharedPref.getString("len_to_unit_" + itemIndex, null);

            if (eq == null || ans == null) continue;

            hasItems = true;

            // Reuse your existing custom card list design item row layout file
            View itemView = getLayoutInflater().inflate(R.layout.history_item, null);
            TextView txtEq = itemView.findViewById(R.id.item_equation);
            TextView txtAns = itemView.findViewById(R.id.item_answer);
            ImageButton btnDeleteCard = itemView.findViewById(R.id.btn_delete_item);

            if (txtEq != null) txtEq.setText(eq);
            if (txtAns != null) txtAns.setText("= " + ans);

            // Re-load to screen data state when item body is pressed
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(LengthHistoryActivity.this, LengthActivity.class);
                intent.putExtra("len_equation", eq);
                intent.putExtra("len_answer", ans);
                intent.putExtra("len_solution", sol);
                intent.putExtra("len_guide", gui);
                intent.putExtra("len_from_unit", fromUnit);
                intent.putExtra("len_to_unit", toUnit);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);

                finish();
            });

            // Single Item Card Deletion
            if (btnDeleteCard != null) {
                btnDeleteCard.setOnClickListener(v -> {
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.remove("len_eq_" + itemIndex);
                    editor.remove("len_ans_" + itemIndex);
                    editor.remove("len_sol_" + itemIndex);
                    editor.remove("len_gui_" + itemIndex);
                    editor.remove("len_from_unit_" + itemIndex);
                    editor.remove("len_to_unit_" + itemIndex);
                    editor.apply();

                    Toast.makeText(LengthHistoryActivity.this, "Item Deleted", Toast.LENGTH_SHORT).show();
                    displaySavedLengthHistory();
                });
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 24);
            itemView.setLayoutParams(params);

            lenHistoryListContainer.addView(itemView);
        }

        // 🌟 SAKTONG LOGIC CONTROL PARA SA CLEAR ALL BUTTON
        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_len_history);
        if (btnClearAll != null) {
            if (!hasItems) {
                btnClearAll.setEnabled(false); // I-lock ang button kung walang listahan
                btnClearAll.setAlpha(0.3f);    // Gawing malabo/grayed-out (30% transparency)
            } else {
                btnClearAll.setEnabled(true);  // I-unlock kung may laman
                btnClearAll.setAlpha(1.0f);    // Ibalik sa buong kulay
            }
        }

        if (!hasItems) {
            txtNoLenHistory.setVisibility(View.VISIBLE);
        } else {
            txtNoLenHistory.setVisibility(View.GONE);
        }
    }
}