package com.iset.budgetmaster;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import com.iset.budgetmaster.database.OutcomeDatabase;

import java.util.ArrayList;

public class InvestmentsActivity extends AppCompatActivity {

    RecyclerView rv;
    TextView tvTotal;
    OutcomeDatabase db;
    ArrayList<Investment> list;
    InvestmentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_investments);

        rv = findViewById(R.id.rv_investments);
        tvTotal = findViewById(R.id.tv_total_invest);
        db = new OutcomeDatabase(this);
        list = new ArrayList<>();

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InvestmentAdapter(this, list);
        rv.setAdapter(adapter);

        loadInvestments();
    }

    private void loadInvestments() {

        // Nouvelle méthode : somme groupée par label
        Cursor c = db.getInvestmentSumByLabel();
        list.clear();

        while (c.moveToNext()) {
            String label = c.getString(0);
            double totalAmount = c.getDouble(1);

            // Pas de date ici, donc on met ""
            list.add(new Investment(totalAmount, "", label));
        }

        c.close();
        adapter.notifyDataSetChanged();

        double total = db.getTotalInvestments();
        tvTotal.setText("Total Investments: " + total + " DT");
    }
}
