package com.iset.budgetmaster;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.iset.budgetmaster.database.OutcomeDatabase;
import java.util.ArrayList;
import java.util.Calendar;

public class AddTransactionActivity extends AppCompatActivity {

    EditText etAmount, etDate;
    AutoCompleteTextView etCategory, etLabel;
    Button btnAdd, btnViewInvestments;
    TextView tvTotal;
    OutcomeDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        db = new OutcomeDatabase(this);

        etAmount = findViewById(R.id.et_amount);
        etCategory = findViewById(R.id.et_category);
        etLabel = findViewById(R.id.et_label);
        etDate = findViewById(R.id.et_date);
        btnAdd = findViewById(R.id.btn_add);
        tvTotal = findViewById(R.id.tv_total);
        btnViewInvestments = findViewById(R.id.btn_view_investments);

        // ----------- Category AutoCompleteTextView -----------
        String[] categories = getResources().getStringArray(R.array.categories);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        etCategory.setAdapter(catAdapter);
        etCategory.setThreshold(1);

        // ----------- Label AutoCompleteTextView -----------
        ArrayAdapter<String> labelAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line,
                new ArrayList<>());
        etLabel.setAdapter(labelAdapter);
        etLabel.setThreshold(0);

        // Affiche la liste dès que l'utilisateur clique sur Label
        etLabel.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                showLabelDropdown();
            }
        });

        // Met à jour la liste si Category change
        etCategory.setOnItemClickListener((parent, view, position, id) -> showLabelDropdown());

        // Date picker
        etDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(
                    AddTransactionActivity.this,
                    (view, y, m, d) -> etDate.setText(y + "-" + (m + 1) + "-" + d),
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            );
            dp.show();
        });

        updateTotal();

        // Add Transaction
        btnAdd.setOnClickListener(v -> addTransaction());

        btnViewInvestments.setOnClickListener(v -> startActivity(new Intent(this, InvestmentsActivity.class)));
    }

    private void addTransaction() {
        String a = etAmount.getText().toString().trim();
        String cat = etCategory.getText().toString().trim();
        String label = etLabel.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (a.isEmpty() || cat.isEmpty()) {
            Toast.makeText(this, "Amount & Category required", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(a);
        boolean ok = db.insertOutcome(amount, cat, date, label);

        if (cat.equalsIgnoreCase("Investments")) {
            db.insertInvestment(amount, date, label);
        }

        if (ok) {
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            etAmount.setText("");
            etCategory.setText("");
            etLabel.setText("");
            etDate.setText("");
            updateTotal();
        }
    }

    private void updateTotal() {
        double total = db.getTotalOutcome();
        tvTotal.setText("Total: " + total + " DT");
    }

    private void showLabelDropdown() {
        String cat = etCategory.getText().toString().trim();
        ArrayList<String> labelsList = new ArrayList<>();

        // Affiche la liste uniquement si Category = Investments
        if (cat.equalsIgnoreCase("Investments")) {
            Cursor c = db.getAllInvestmentLabelsCursor();
            while (c.moveToNext()) labelsList.add(c.getString(0));
            c.close();
        } else {
            // Sinon n’affiche rien
            etLabel.dismissDropDown();
            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, labelsList);
        etLabel.setAdapter(adapter);
        etLabel.showDropDown();

        // Mettre à jour le total automatiquement si on choisit un label
        etLabel.setOnItemClickListener((parent, view, position, id) -> updateTotal());
    }
}
