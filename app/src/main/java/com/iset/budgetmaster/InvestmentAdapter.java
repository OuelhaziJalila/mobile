package com.iset.budgetmaster;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class InvestmentAdapter extends RecyclerView.Adapter<InvestmentAdapter.InvestViewHolder> {

    Context context;
    ArrayList<Investment> list;

    public InvestmentAdapter(Context context, ArrayList<Investment> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public InvestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.investment_item, parent, false);
        return new InvestViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull InvestViewHolder holder, int pos) {
        Investment inv = list.get(pos);

        holder.amount.setText(inv.amount + " DT");
        holder.date.setText(inv.date);
        holder.label.setText(inv.label);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class InvestViewHolder extends RecyclerView.ViewHolder {
        TextView amount, date, label;

        public InvestViewHolder(@NonNull View v) {
            super(v);
            amount = v.findViewById(R.id.item_amount);
            date = v.findViewById(R.id.item_date);
            label = v.findViewById(R.id.item_label);
        }
    }
}
