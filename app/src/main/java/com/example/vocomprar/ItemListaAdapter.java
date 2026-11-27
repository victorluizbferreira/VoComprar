package com.example.vocomprar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.vocomprar.api.ApiModels.ItemComparacao;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItemListaAdapter extends RecyclerView.Adapter<ItemListaAdapter.VH> {

    public interface Acoes {
        void mais(ItemComparacao item);
        void menos(ItemComparacao item);
        void remover(ItemComparacao item);
    }

    private final List<ItemComparacao> itens = new ArrayList<>();
    private final Acoes acoes;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    public ItemListaAdapter(Acoes acoes) {
        this.acoes = acoes;
    }

    public void setItens(List<ItemComparacao> novos) {
        itens.clear();
        if (novos != null) itens.addAll(novos);
        notifyDataSetChanged();
    }

    public int quantidadeItens() {
        return itens.size();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gerenciador, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ItemComparacao item = itens.get(position);

        h.txtNome.setText(item.nome);
        h.txtQtd.setText(String.valueOf(item.quantidade));

        if (item.precoUnitario == null) {
            h.txtPreco.setText("Indisponível");
            h.txtPreco.setTextColor(0xFF9E9E9E);
        } else {
            h.txtPreco.setText(moeda.format(item.subtotal));
            h.txtPreco.setTextColor(0xFF2E7D32);
        }

        Glide.with(h.imgProduto)
                .load(item.imagem)
                .placeholder(R.drawable.ic_lista)
                .error(R.drawable.ic_lista)
                .into(h.imgProduto);

        h.btnMais.setOnClickListener(v -> acoes.mais(item));
        h.btnMenos.setOnClickListener(v -> acoes.menos(item));
        h.btnRemover.setOnClickListener(v -> acoes.remover(item));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView btnMenos, btnMais, btnRemover, txtQtd, txtNome, txtPreco;
        ImageView imgProduto;

        VH(@NonNull View v) {
            super(v);
            btnMenos = v.findViewById(R.id.btnMenos);
            btnMais = v.findViewById(R.id.btnMais);
            btnRemover = v.findViewById(R.id.btnRemover);
            txtQtd = v.findViewById(R.id.txtQtd);
            txtNome = v.findViewById(R.id.txtNomeProduto);
            txtPreco = v.findViewById(R.id.txtPrecoItem);
            imgProduto = v.findViewById(R.id.imgProduto);
        }
    }
}