package com.example.vocomprar;

import java.util.List;

public class ComparacaoService {

    public static class ItemSimples {
        public final Double precoUnitario; // null se estiver em falta no mercado
        public final int quantidade;

        public ItemSimples(Double precoUnitario, int quantidade) {
            this.precoUnitario = precoUnitario;
            this.quantidade = quantidade;
        }
    }

    public static class ResumoCalculo {
        public final double total;
        public final int itensFaltando;

        public ResumoCalculo(double total, int itensFaltando) {
            this.total = total;
            this.itensFaltando = itensFaltando;
        }
    }

    public ResumoCalculo calcularResumoLista(List<ItemSimples> itens) {
        if (itens == null) {
            throw new IllegalArgumentException("A lista de itens não pode ser nula.");
        }

        double total = 0.0;
        int faltando = 0;

        for (ItemSimples item : itens) {
            if (item.quantidade <= 0) {
                throw new IllegalArgumentException("A quantidade do item deve ser maior que zero.");
            }
            if (item.precoUnitario != null && item.precoUnitario < 0) {
                throw new IllegalArgumentException("O preço unitário não pode ser negativo.");
            }

            if (item.precoUnitario != null) {
                total += item.precoUnitario * item.quantidade;
            } else {
                faltando++;
            }
        }

        return new ResumoCalculo(total, faltando);
    }
}