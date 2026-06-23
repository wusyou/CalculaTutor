package com.example.calculatutor;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;

public class TemperatureHistoryActivity extends AppCompatActivity {

    private ArrayList<HistoryItem> historyList;
    private TempHistoryAdapter adapter;
    private LinearLayout lenHistoryListContainer;
    private TextView txtNoHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature_history);

        lenHistoryListContainer = findViewById(R.id.len_history_list_container);
        txtNoHistory = findViewById(R.id.txt_no_len_history);
        historyList = new ArrayList<>();

        ImageButton btnBack = findViewById(R.id.btn_back_to_length);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_len_history);
        if (btnClearAll != null) {
            btnClearAll.setOnClickListener(v -> {
                SharedPreferences sharedPref = getSharedPreferences("CalculatutorTempHistory", Context.MODE_PRIVATE);
                sharedPref.edit().clear().apply();

                Toast.makeText(TemperatureHistoryActivity.this, "All history cleared", Toast.LENGTH_SHORT).show();

                if (lenHistoryListContainer != null) {
                    lenHistoryListContainer.removeAllViews();
                }
                historyList.clear();
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
                if (txtNoHistory != null) {
                    txtNoHistory.setVisibility(View.VISIBLE);
                }

                // 🌟 SELYADO 1: I-disable at i-fade agad ang button pagkapindot ng Clear All
                v.setEnabled(false);
                v.setAlpha(0.3f);
            });
        }

        loadTemperatureHistory();

        adapter = new TempHistoryAdapter(this, historyList);
        renderHistoryCards();
    }

    private void loadTemperatureHistory() {
        SharedPreferences sharedPref = getSharedPreferences("CalculatutorTempHistory", Context.MODE_PRIVATE);
        int count = sharedPref.getInt("temp_history_count", 0);
        historyList.clear();

        for (int i = 0; i < count; i++) {
            String eq = sharedPref.getString("temp_eq_" + i, "");
            String ans = sharedPref.getString("temp_ans_" + i, "");
            if (!eq.isEmpty()) {
                historyList.add(new HistoryItem(i, eq, ans));
            }
        }
        Collections.reverse(historyList);

        // Update ang state ng Clear All Button sa tuwing magbabago ang database entries list
        updateClearButtonState();

        if (txtNoHistory != null) {
            if (historyList.isEmpty()) {
                txtNoHistory.setVisibility(View.VISIBLE);
            } else {
                txtNoHistory.setVisibility(View.GONE);
            }
        }
    }

    // 🌟 SELYADO 2: Gumawa ng iisang centralized method para sa state handling ng button
    private void updateClearButtonState() {
        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_len_history);
        if (btnClearAll != null) {
            if (historyList.isEmpty()) {
                btnClearAll.setEnabled(false); // Patayin ang clicks
                btnClearAll.setAlpha(0.3f);    // Gawing grayed-out layout representation
            } else {
                btnClearAll.setEnabled(true);  // Buhayin ang click controls
                btnClearAll.setAlpha(1.0f);    // Solid black render opacity state
            }
        }
    }

    private void renderHistoryCards() {
        if (lenHistoryListContainer != null && adapter != null) {
            lenHistoryListContainer.removeAllViews();
            for (int i = 0; i < adapter.getCount(); i++) {
                View cardView = adapter.getView(i, null, lenHistoryListContainer);
                lenHistoryListContainer.addView(cardView);
            }
        }
    }

    private class TempHistoryAdapter extends BaseAdapter {
        private final Context context;
        private final ArrayList<HistoryItem> items;

        public TempHistoryAdapter(Context context, ArrayList<HistoryItem> items) {
            this.context = context;
            this.items = items;
        }

        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int position) { return items.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.history_item, parent, false);
            }

            TextView txtEq = convertView.findViewById(R.id.item_equation);
            TextView txtAns = convertView.findViewById(R.id.item_answer);
            ImageButton btnDelete = convertView.findViewById(R.id.btn_delete_item);

            HistoryItem item = items.get(position);
            if (txtEq != null) txtEq.setText(item.equation);
            if (txtAns != null) txtAns.setText("= " + item.answer);

            convertView.setOnClickListener(v -> {
                SharedPreferences sharedPref = context.getSharedPreferences("CalculatutorTempHistory", Context.MODE_PRIVATE);
                String fullSol = sharedPref.getString("temp_sol_" + item.index, "");
                String fullGui = sharedPref.getString("temp_gui_" + item.index, "");

                Intent intent = new Intent(context, TemperatureActivity.class);
                intent.putExtra("equation", item.equation);
                intent.putExtra("answer", item.answer);
                intent.putExtra("solution", fullSol);
                intent.putExtra("guide", fullGui);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                context.startActivity(intent);
                finish();
            });

            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> {
                    SharedPreferences sharedPref = getSharedPreferences("CalculatutorTempHistory", Context.MODE_PRIVATE);
                    sharedPref.edit().remove("temp_eq_" + item.index).apply();

                    Toast.makeText(context, "Item deleted", Toast.LENGTH_SHORT).show();

                    loadTemperatureHistory();
                    renderHistoryCards();

                    // 🌟 SELYADO 3: Puwersahing i-update ang button state pagkabura ng card row
                    updateClearButtonState();
                });
            }

            return convertView;
        }
    }

    private static class HistoryItem {
        int index;
        String equation;
        String answer;

        HistoryItem(int index, String eq, String ans) {
            this.index = index;
            this.equation = eq;
            this.answer = ans;
        }
    }
}