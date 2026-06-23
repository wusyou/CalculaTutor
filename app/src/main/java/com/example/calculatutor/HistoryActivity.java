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

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout historyListContainer;
    private TextView txtNoHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyListContainer = findViewById(R.id.history_list_container);
        txtNoHistory = findViewById(R.id.txt_no_history);

        // Back Navigation Click Listener
        ImageButton btnBack = findViewById(R.id.btn_back_to_main);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // 🔥 LOGIC 1: DELETE ALL (CLEAR ALL HISTORY)
        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_history);
        if (btnClearAll != null) {
            btnClearAll.setOnClickListener(v -> {
                SharedPreferences sharedPref = getSharedPreferences("CalculatutorHistory", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();

                // Burahin ang buong database file ng calculations
                editor.clear();
                editor.apply();

                Toast.makeText(HistoryActivity.this, "All history cleared", Toast.LENGTH_SHORT).show();

                // I-refresh agad ang UI para maging blangko na ang listahan at lumabas ang placeholder text
                displaySavedHistory();
            });
        }

        displaySavedHistory();
    }

    private void displaySavedHistory() {
        SharedPreferences sharedPref = getSharedPreferences("CalculatutorHistory", Context.MODE_PRIVATE);
        int historyCount = sharedPref.getInt("history_count", 0);

        historyListContainer.removeAllViews();
        boolean hasItems = false;

        // I-render ang items sa reverse sequence (pinakabago sa itaas)
        for (int i = historyCount - 1; i >= 0; i--) {
            final int itemIndex = i;

            final String eq = sharedPref.getString("eq_" + itemIndex, null);
            final String ans = sharedPref.getString("ans_" + itemIndex, null);
            final String sol = sharedPref.getString("sol_" + itemIndex, null);
            final String gui = sharedPref.getString("gui_" + itemIndex, null);

            // Laktawan ang mga records na single-deleted na dati
            if (eq == null || ans == null) continue;

            hasItems = true;

            // I-inflate ang custom card row component natin
            View itemView = getLayoutInflater().inflate(R.layout.history_item, null);
            TextView txtEq = itemView.findViewById(R.id.item_equation);
            TextView txtAns = itemView.findViewById(R.id.item_answer);
            ImageButton btnDeleteCard = itemView.findViewById(R.id.btn_delete_item);

            if (txtEq != null) txtEq.setText(eq);
            if (txtAns != null) txtAns.setText("= " + ans);

            // Ibalik ang math sheet kapag pinindot ang card body
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
                intent.putExtra("equation", eq);
                intent.putExtra("answer", ans);
                intent.putExtra("solution", sol);
                intent.putExtra("guide", gui);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });

            // 🔥 LOGIC 2: ONE-BY-ONE DELETE (Card-specific deletion control)
            if (btnDeleteCard != null) {
                btnDeleteCard.setOnClickListener(v -> {
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.remove("eq_" + itemIndex);
                    editor.remove("ans_" + itemIndex);
                    editor.remove("sol_" + itemIndex);
                    editor.remove("gui_" + itemIndex);
                    editor.apply();

                    Toast.makeText(HistoryActivity.this, "Item Deleted", Toast.LENGTH_SHORT).show();

                    // I-refresh lang ang active item layouts
                    displaySavedHistory();
                });
            }

            // Tamang padding distance para hindi siksikan ang mga box cards
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 24);
            itemView.setLayoutParams(params);

            historyListContainer.addView(itemView);
        }

        // 🌟 SAKTONG DAGDAG: LOCKDOWN CONTROL PARA SA CLEAR ALL BUTTON
        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_history);
        if (btnClearAll != null) {
            if (!hasItems) {
                btnClearAll.setEnabled(false); // I-disable ang click kung blangko
                btnClearAll.setAlpha(0.3f);    // Gawing malabo/grayed-out (30% opacity)
            } else {
                btnClearAll.setEnabled(true);  // I-enable kung may active cards
                btnClearAll.setAlpha(1.0f);    // Ibalik sa buong kulay (100% opacity)
            }
        }

        // 🔥 LOGIC 3: TOGGLE STATUS TEXT ("Walang History")
        if (!hasItems) {
            txtNoHistory.setVisibility(View.VISIBLE);
        } else {
            txtNoHistory.setVisibility(View.GONE);
        }
    }
}