package com.example.vocomprar;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vocomprar.api.ApiModels;
import com.example.vocomprar.api.ApiModels.*;
import com.example.vocomprar.api.ApiService;
import com.example.vocomprar.api.ListaResponse;
import com.example.vocomprar.api.RetrofitClient;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GerenciadorListaFragment extends Fragment {

    private static final int USUARIO_ID = 1; // fixo por enquanto (sem login)

    private int listaId = -1;   // -1 = lista nova (será criada ao abrir)
    private int mercadoId = -1;

    private ApiService api;
    private Spinner spinnerMercados;
    private AutoCompleteTextView editBusca;
    private TextView txtTotal, txtStatus;
    private ItemListaAdapter adapter;
    private SugestaoAdapter sugestoes;

    private final List<MercadoDto> mercados = new ArrayList<>();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable buscaPendente;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_gerenciadorlista, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        api = RetrofitClient.getApi();
        if (getArguments() != null) listaId = getArguments().getInt("listaId", -1);

        spinnerMercados = view.findViewById(R.id.spinnerMercados);
        editBusca = view.findViewById(R.id.editBuscaProduto);
        txtTotal = view.findViewById(R.id.txtValorTotal);
        txtStatus = view.findViewById(R.id.txtStatusGerenciador);
        Button btnFinalizar = view.findViewById(R.id.btnFinalizarLista);
        RecyclerView rv = view.findViewById(R.id.rvItens);

        adapter = new ItemListaAdapter(new ItemListaAdapter.Acoes() {
            @Override
            public void mais(ItemComparacao item) {
                alterarQuantidade(item, item.quantidade + 1);
            }

            @Override
            public void menos(ItemComparacao item) {
                if (item.quantidade <= 1) { // regra de negócio: mínimo 1
                    Toast.makeText(requireContext(),
                            "Quantidade mínima é 1. Use ✕ para remover.", Toast.LENGTH_SHORT).show();
                    return;
                }
                alterarQuantidade(item, item.quantidade - 1);
            }

            @Override
            public void remover(ItemComparacao item) {
                api.removerItem(listaId, item.produtoId).enqueue(aoTerminar("remover o item"));
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        configurarBusca();

        btnFinalizar.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Lista salva!", Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).popBackStack();
        });

        carregarMercados();
        if (listaId == -1) criarLista();
    }


    private void criarLista() {
        String nome = "Lista - " + new SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).format(new Date());
        api.criarLista(new ListaRequest(nome, USUARIO_ID)).enqueue(new Callback<ListaResponse>() {
            @Override
            public void onResponse(@NonNull Call<ListaResponse> call, @NonNull Response<ListaResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    listaId = response.body().getId();
                    recarregar();
                } else {
                    erro("criar a lista", response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ListaResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                txtStatus.setText("Sem conexão com a API.");
            }
        });
    }

    private void carregarMercados() {
        api.listarMercados().enqueue(new Callback<List<MercadoDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<MercadoDto>> call, @NonNull Response<List<MercadoDto>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    mercados.clear();
                    mercados.addAll(response.body());

                    ArrayAdapter<MercadoDto> a = new ArrayAdapter<>(requireContext(),
                            android.R.layout.simple_spinner_item, mercados);
                    a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerMercados.setAdapter(a);

                    spinnerMercados.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                            mercadoId = mercados.get(position).id;
                            recarregar(); // <--- DISPARA A COMPARAÇÃO E BUSCA OS ITENS DO MERCADO SELECIONADO
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) { }
                    });
                } else {
                    erro("carregar os mercados", response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<MercadoDto>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                txtStatus.setText("Sem conexão com a API.");
            }
        });
    }


    private void recarregar() {
        if (listaId == -1 || mercadoId == -1) return; // espera os dois ficarem prontos

        api.comparar(listaId, mercadoId).enqueue(new Callback<ComparacaoResponse>() {
            @Override
            public void onResponse(@NonNull Call<ComparacaoResponse> call, @NonNull Response<ComparacaoResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    ComparacaoResponse r = response.body();
                    adapter.setItens(r.itens);
                    txtTotal.setText(r.total != null ? moeda.format(r.total) : moeda.format(0));

                    if (adapter.quantidadeItens() == 0) {
                        txtStatus.setVisibility(View.VISIBLE);
                        txtStatus.setText("Lista vazia. Pesquise um produto abaixo.");
                    } else {
                        txtStatus.setVisibility(View.GONE);
                    }
                } else {
                    erro("calcular os preços", response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ComparacaoResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                txtStatus.setVisibility(View.VISIBLE);
                txtStatus.setText("Sem conexão com a API.");
            }
        });
    }

    private void alterarQuantidade(ItemComparacao item, int novaQtd) {
        api.alterarQuantidade(listaId, item.produtoId, new QuantidadeRequest(novaQtd))
                .enqueue(aoTerminar("alterar a quantidade"));
    }

    private void configurarBusca() {
        sugestoes = new SugestaoAdapter(requireContext());
        editBusca.setAdapter(sugestoes);
        editBusca.setThreshold(1);

        editBusca.setOnItemClickListener((parent, v, position, id) -> {
            Object obj = parent.getItemAtPosition(position);
            if (obj instanceof ProdutoBusca) {
                adicionar((ProdutoBusca) obj);
                editBusca.setText("");
                editBusca.dismissDropDown();
            } else {
                Toast.makeText(requireContext(), "Clique inválido", Toast.LENGTH_SHORT).show();
            }
        });

        editBusca.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                if (buscaPendente != null) handler.removeCallbacks(buscaPendente);
                String texto = s.toString().trim();
                if (texto.length() < 2) {
                    sugestoes.setDados(null);
                    return;
                }
                buscaPendente = () -> buscar(texto);
                handler.postDelayed(buscaPendente, 300);
            }
        });
    }

    private void buscar(String texto) {
        api.buscarProdutos(texto).enqueue(new Callback<List<ProdutoBusca>>() {
            @Override
            public void onResponse(@NonNull Call<List<ProdutoBusca>> call, @NonNull Response<List<ProdutoBusca>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    sugestoes.setDados(response.body());
                    if (!response.body().isEmpty() && editBusca.hasFocus() && !editBusca.isPopupShowing()) {
                        editBusca.showDropDown();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<ProdutoBusca>> call, @NonNull Throwable t) { }
        });
    }

    private void adicionar(ProdutoBusca produto) {
        if (produto == null) {
            Toast.makeText(requireContext(), "Produto nulo", Toast.LENGTH_SHORT).show();
            return;
        }
        if (listaId <= 0) {
            Toast.makeText(requireContext(), "Lista ainda não foi criada (id=" + listaId + ")",
                    Toast.LENGTH_LONG).show();
            return;
        }
        api.adicionarItem(listaId, new ItemRequest(produto.id, 1))
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> r) {
                        if (!isAdded()) return;
                        if (r.isSuccessful()) {
                            recarregar();
                        } else {
                            Toast.makeText(requireContext(), "Erro " + r.code() + " ao adicionar",
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Falha: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private Callback<Void> aoTerminar(String acao) {
        return new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) recarregar();
                else erro(acao, response.code());
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Sem conexão com a API.", Toast.LENGTH_SHORT).show();
            }
        };
    }

    private void erro(String acao, int codigo) {
        Toast.makeText(requireContext(), "Erro " + codigo + " ao " + acao, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (buscaPendente != null) handler.removeCallbacks(buscaPendente);
    }
}