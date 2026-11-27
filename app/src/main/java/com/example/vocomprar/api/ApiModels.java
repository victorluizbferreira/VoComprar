package com.example.vocomprar.api;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;
import java.util.List;

public class ApiModels {

    public static class MercadoDto {
        public int id;
        public String nome;
        public String endereco;
        public String unidade; // a API não tem: fica null
        public String logo;    // a API não tem: fica null

        @Override
        public String toString() {
            return unidade == null || unidade.isEmpty() ? nome : nome + " - " + unidade;
        }
    }

    public static class ItemComparacao {
        public int produtoId;
        @SerializedName("produtoNome")
        public String nome;
        public String marca;   // a API não manda: null
        public String imagem;  // a API não manda: null
        public int quantidade;
        public BigDecimal precoUnitario; // null = mercado não vende
        public BigDecimal subtotal;
        public boolean disponivel;
    }

    public static class ComparacaoResponse {
        public int mercadoId;
        public String mercadoNome;
        public BigDecimal total;
        public int itensFaltando;
        public List<ItemComparacao> itens;
    }

    public static class ProdutoBusca {
        public int id;
        public String nome;
        public String marca;
        public String categoria;
        public String imagem; // a API não tem: null

        @Override
        public String toString() {
            return marca == null || marca.isEmpty() ? nome : nome + " - " + marca;
        }
    }

    public static class ItemListaResponse {
        public int id;
        @SerializedName("qtdItem")
        public int quantidade;
        public ProdutoBusca produto;
    }

    public static class ListaRequest {
        public String nome;
        public int usuarioId;
        public ListaRequest(String nome, int usuarioId) { this.nome = nome; this.usuarioId = usuarioId; }
    }

    public static class ItemRequest {
        public int produtoId;
        public int quantidade;
        public ItemRequest(int produtoId, int quantidade) { this.produtoId = produtoId; this.quantidade = quantidade; }
    }

    public static class QuantidadeRequest {
        public int quantidade;
        public QuantidadeRequest(int quantidade) { this.quantidade = quantidade; }
    }
}