package com.example.vocomprar;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.vocomprar.api.ApiModels.ProdutoBusca;

import java.util.ArrayList;
import java.util.List;

public class SugestaoAdapter extends ArrayAdapter<ProdutoBusca> {

    private final List<ProdutoBusca> dados = new ArrayList<>();

    public SugestaoAdapter(Context context) {
        super(context, android.R.layout.simple_dropdown_item_1line);
    }

    public void setDados(@Nullable List<ProdutoBusca> novos) {
        dados.clear();
        if (novos != null) dados.addAll(novos);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return dados.size(); }

    @Nullable
    @Override
    public ProdutoBusca getItem(int position) {
        if (position < 0 || position >= dados.size()) return null;
        return dados.get(position);
    }
    @NonNull
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults r = new FilterResults();
                r.values = dados;
                r.count = dados.size();
                return r;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                notifyDataSetChanged();
            }
        };
    }
}