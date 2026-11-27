package com.example.vocomprar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.TextView;

import com.example.vocomprar.api.ListaResponse;
import com.example.vocomprar.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private static final int USUARIO_ID = 1; // fixo por enquanto

    private final List<ListaResponse> listas = new ArrayList<>();
    private ListaAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rvListas);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ListaAdapter(listas, lista -> {
            Bundle args = new Bundle();
            args.putInt("listaId", lista.getId());
            Navigation.findNavController(view).navigate(R.id.gerenciadorListaFragment, args);
        });
        rv.setAdapter(adapter);

        View.OnClickListener novaLista = v ->
                Navigation.findNavController(view).navigate(R.id.gerenciadorListaFragment);
        view.findViewById(R.id.textView5).setOnClickListener(novaLista);
        view.findViewById(R.id.imageView2).setOnClickListener(novaLista);

        carregarListas();
    }

    private void carregarListas() {
        TextView status = requireView().findViewById(R.id.txtStatus);
        status.setVisibility(View.VISIBLE);
        status.setText("Carregando...");

        RetrofitClient.getApi().listarListas(USUARIO_ID).enqueue(new Callback<List<ListaResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<ListaResponse>> call,
                                   @NonNull Response<List<ListaResponse>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    List<ListaResponse> todas = new ArrayList<>(response.body());
                    todas.sort((a, b) -> b.getId() - a.getId());
                    listas.clear();
                    listas.addAll(todas.subList(0, Math.min(5, todas.size())));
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
                status.setText("Sem conexão com a API: " + t.getMessage());
            }
        });
    }
}