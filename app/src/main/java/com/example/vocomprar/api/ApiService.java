package com.example.vocomprar.api;

import com.example.vocomprar.api.ApiModels.*;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("listas/listar")
    Call<List<ListaResponse>> listarListas(@Query("usuarioId") int usuarioId);

    @POST("listas/criar")
    Call<ListaResponse> criarLista(@Body ListaRequest request);

    @PUT("listas/{id}")
    Call<ListaResponse> renomearLista(@Path("id") int id, @Body ListaRequest request);

    @DELETE("listas/{id}")
    Call<Void> excluirLista(@Path("id") int id);

    @GET("mercados/listar")
    Call<List<MercadoDto>> listarMercados();

    @GET("listas/{listaId}/comparacao/{mercadoId}")
    Call<ComparacaoResponse> comparar(@Path("listaId") int listaId,
                                      @Path("mercadoId") int mercadoId);

    @GET("produtos/buscar")
    Call<List<ProdutoBusca>> buscarProdutos(@Query("nome") String nome);

    // opcional: itens da lista (sem preço)
    @GET("listas/{listaId}/itens")
    Call<List<ItemListaResponse>> listarItens(@Path("listaId") int listaId);

    @POST("listas/{listaId}/itens")
    Call<Void> adicionarItem(@Path("listaId") int listaId, @Body ItemRequest request);

    @PUT("listas/{listaId}/itens/{produtoId}")
    Call<Void> alterarQuantidade(@Path("listaId") int listaId,
                                 @Path("produtoId") int produtoId,
                                 @Body QuantidadeRequest request);

    @DELETE("listas/{listaId}/itens/{produtoId}")
    Call<Void> removerItem(@Path("listaId") int listaId, @Path("produtoId") int produtoId);
}