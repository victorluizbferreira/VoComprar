package com.example.vocomprar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.vocomprar.api.ApiModels.ListaRequest;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vocomprar.api.ListaResponse;
import com.example.vocomprar.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ListaFragment extends Fragment {

    private static final int USUARIO_ID = 1; // fixo por enquanto (sem login)

    private final List<ListaResponse> listas = new ArrayList<>();
    private ListaAdapter adapter;
    private TextView status;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_lista, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        status = view.findViewById(R.id.txtStatusMinhasListas);

        RecyclerView rv = view.findViewById(R.id.rvMinhasListas);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new ListaAdapter(listas, lista -> {
            Bundle args = new Bundle();
            args.putInt("listaId", lista.getId());
            Navigation.findNavController(view).navigate(R.id.gerenciadorListaFragment, args);
        }, new ListaAdapter.Acoes() {
            @Override public void renomear(ListaResponse lista) { dialogRenomear(lista); }
            @Override public void excluir(ListaResponse lista) { dialogExcluir(lista); }
        });
        rv.setAdapter(adapter);

        View.OnClickListener novaLista = v ->
                Navigation.findNavController(view).navigate(R.id.gerenciadorListaFragment);
        view.findViewById(R.id.txtNovaLista).setOnClickListener(novaLista);
        view.findViewById(R.id.imgNovaLista).setOnClickListener(novaLista);

        carregarTodasListas();
    }

    private void dialogRenomear(ListaResponse lista) {
        EditText campo = new EditText(requireContext());
        campo.setText(lista.getNome());
        new AlertDialog.Builder(requireContext())
                .setTitle("Renomear lista")
                .setView(campo)
                .setPositiveButton("Salvar", (d, w) -> {
                    String nome = campo.getText().toString().trim();
                    if (nome.isEmpty()) return;
                    RetrofitClient.getApi()
                            .renomearLista(lista.getId(), new ListaRequest(nome, USUARIO_ID))
                            .enqueue(new Callback<ListaResponse>() {
                                @Override public void onResponse(@NonNull Call<ListaResponse> c, @NonNull Response<ListaResponse> r) {
                                    if (!isAdded()) return;
                                    if (r.isSuccessful()) carregarTodasListas();
                                    else Toast.makeText(requireContext(), "Erro " + r.code(), Toast.LENGTH_SHORT).show();
                                }
                                @Override public void onFailure(@NonNull Call<ListaResponse> c, @NonNull Throwable t) {
                                    if (!isAdded()) return;
                                    Toast.makeText(requireContext(), "Sem conexão", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void dialogExcluir(ListaResponse lista) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Excluir lista?")
                .setMessage("\"" + lista.getNome() + "\" e seus itens serão apagados.")
                .setPositiveButton("Excluir", (d, w) ->
                        RetrofitClient.getApi().excluirLista(lista.getId()).enqueue(new Callback<Void>() {
                            @Override public void onResponse(@NonNull Call<Void> c, @NonNull Response<Void> r) {
                                if (!isAdded()) return;
                                if (r.isSuccessful()) carregarTodasListas();
                                else Toast.makeText(requireContext(), "Erro " + r.code(), Toast.LENGTH_SHORT).show();
                            }
                            @Override public void onFailure(@NonNull Call<Void> c, @NonNull Throwable t) {
                                if (!isAdded()) return;
                                Toast.makeText(requireContext(), "Sem conexão", Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void carregarTodasListas() {
        status.setVisibility(View.VISIBLE);
        status.setText("Carregando...");

        RetrofitClient.getApi().listarListas(USUARIO_ID).enqueue(new Callback<List<ListaResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<ListaResponse>> call,
                                   @NonNull Response<List<ListaResponse>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    List<ListaResponse> todas = new ArrayList<>(response.body());
                    todas.sort((a, b) -> b.getId() - a.getId()); // mais nova primeiro

                    listas.clear();
                    listas.addAll(todas);
                    adapter.notifyDataSetChanged();

                    if (listas.isEmpty()) {
                        status.setText("Você ainda não tem nenhuma lista.");
                    } else {
                        status.setVisibility(View.GONE);
                    }
                } else {
                    status.setText("Erro " + response.code() + " ao buscar as listas.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<ListaResponse>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                status.setText("Sem conexão com a API.");
            }
        });
    }
}