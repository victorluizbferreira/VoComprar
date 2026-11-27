package com.example.vocomprar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vocomprar.api.ListaResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ListaAdapter extends RecyclerView.Adapter<ListaAdapter.VH> {

    public interface OnListaClick {
        void onClick(ListaResponse lista);
    }
    public interface Acoes {
        void renomear(ListaResponse lista);
        void excluir(ListaResponse lista);
    }

    private Acoes acoes;


    private final List<ListaResponse> listas;
    private final OnListaClick listener;
    private final DateTimeFormatter formato =
            DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR"));

    public ListaAdapter(List<ListaResponse> listas, OnListaClick listener) {
        this.listas = listas;
        this.listener = listener;
    }

    public ListaAdapter(List<ListaResponse> listas, OnListaClick listener, Acoes acoes) {
        this(listas, listener);
        this.acoes = acoes;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lista, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ListaResponse lista = listas.get(position);

        String texto = lista.getNome() != null ? lista.getNome() : "Lista sem nome";
        if (lista.getDataCriacao() != null) {
            try {
                texto += " - " + LocalDateTime.parse(lista.getDataCriacao()).format(formato);
            } catch (Exception ignored) {
                // data em formato inesperado: mostra só o nome
            }
        }
        h.txt.setText(texto);
        h.itemView.setOnClickListener(v -> listener.onClick(lista));
        int vis = acoes != null ? View.VISIBLE : View.GONE;
        h.btnEditar.setVisibility(vis);
        h.btnExcluir.setVisibility(vis);
        if (acoes != null) {
            h.btnEditar.setOnClickListener(v -> acoes.renomear(lista));
            h.btnExcluir.setOnClickListener(v -> acoes.excluir(lista));
        }
    }

    @Override
    public int getItemCount() {
        return listas.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txt;
        View btnEditar, btnExcluir;

        VH(@NonNull View v) {
            super(v);
            txt = v.findViewById(R.id.txtItemLista);
            btnEditar = v.findViewById(R.id.btnEditarLista);
            btnExcluir = v.findViewById(R.id.btnExcluirLista);
        }
    }
}