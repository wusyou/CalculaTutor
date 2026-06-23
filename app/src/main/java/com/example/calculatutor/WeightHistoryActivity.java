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

public class WeightHistoryActivity extends AppCompatActivity {

    private ArrayList<HistoryItem> historyList;
    private WeightHistoryAdapter adapter;
    private LinearLayout weightHistoryListContainer;
    private TextView txtNoHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight_history);

        weightHistoryListContainer = findViewById(R.id.weight_history_list_container);
        txtNoHistory = findViewById(R.id.txt_no_weight_history);
        historyList = new ArrayList<>();

        ImageButton btnBack = findViewById(R.id.btn_back_to_weight);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_weight_history);
        if (btnClearAll != null) {
            btnClearAll.setOnClickListener(v -> {
                SharedPreferences sharedPref = getSharedPreferences("CalculatutorWeightHistory", Context.MODE_PRIVATE);
                sharedPref.edit().clear().apply();

                Toast.makeText(WeightHistoryActivity.this, "All history cleared", Toast.LENGTH_SHORT).show();

                if (weightHistoryListContainer != null) {
                    weightHistoryListContainer.removeAllViews();
                }
                historyList.clear();
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
                if (txtNoHistory != null) {
                    txtNoHistory.setVisibility(View.VISIBLE);
                }

                // 🌟 SELYADO 1: Instant lock and fade ng button kapag pinindot ang Clear All
                v.setEnabled(false);
                v.setAlpha(0.3f);
            });
        }

        loadWeightHistory();

        adapter = new WeightHistoryAdapter(this, historyList);
        renderHistoryCards();
    }

    private void loadWeightHistory() {
        SharedPreferences sharedPref = getSharedPreferences("CalculatutorWeightHistory", Context.MODE_PRIVATE);
        int count = sharedPref.getInt("weight_history_count", 0);
        historyList.clear();

        for (int i = 0; i < count; i++) {
            String eq = sharedPref.getString("weight_eq_" + i, "");
            String ans = sharedPref.getString("weight_ans_" + i, "");
            if (!eq.isEmpty()) {
                historyList.add(new HistoryItem(i, eq, ans));
            }
        }
        Collections.reverse(historyList);

        // 🌟 SELYADO 2: I-update ang state ng button sa tuwing magbabago ang dataset
        updateClearButtonState();

        if (txtNoHistory != null) {
            if (historyList.isEmpty()) {
                txtNoHistory.setVisibility(View.VISIBLE);
            } else {
                txtNoHistory.setVisibility(View.GONE);
            }
        }
    }

    // 🌟 SELYADO 3: Centralized logic handler para sa UI representation ng lock state
    private void updateClearButtonState() {
        ImageButton btnClearAll = findViewById(R.id.btn_clear_all_weight_history);
        if (btnClearAll != null) {
            if (historyList.isEmpty()) {
                btnClearAll.setEnabled(false); // Patayin ang interaction
                btnClearAll.setAlpha(0.3f);    // 30% alpha opacity
            } else {
                btnClearAll.setEnabled(true);  // Buhayin ang click
                btnClearAll.setAlpha(1.0f);    // Full color render state
            }
        }
    }

    private void renderHistoryCards() {
        if (weightHistoryListContainer != null && adapter != null) {
            weightHistoryListContainer.removeAllViews();
            for (int i = 0; i < adapter.getCount(); i++) {
                View cardView = adapter.getView(i, null, weightHistoryListContainer);
                weightHistoryListContainer.addView(cardView);
            }
        }
    }

    private class WeightHistoryAdapter extends BaseAdapter {
        private final Context context;
        private final ArrayList<HistoryItem> items;

        public WeightHistoryAdapter(Context context, ArrayList<HistoryItem> items) {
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
                SharedPreferences sharedPref = context.getSharedPreferences("CalculatutorWeightHistory", Context.MODE_PRIVATE);
                String fullSol = sharedPref.getString("weight_sol_" + item.index, "");
                String fullGui = sharedPref.getString("weight_gui_" + item.index, "");

                Intent intent = new Intent(context, WeightActivity.class);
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
                    SharedPreferences sharedPref = getSharedPreferences("CalculatutorWeightHistory", Context.MODE_PRIVATE);
                    sharedPref.edit().remove("weight_eq_" + item.index).apply();

                    Toast.makeText(context, "Item deleted", Toast.LENGTH_SHORT).show();

                    loadWeightHistory();
                    renderHistoryCards();

                    // 🌟 SELYADO 4: Puwersahing i-sync ang button state pagkaalis ng item card view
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