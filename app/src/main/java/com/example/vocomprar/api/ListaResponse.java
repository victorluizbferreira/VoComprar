package com.example.vocomprar.api;

public class ListaResponse {
    private int id;
    private String nome;
    private String dataCriacao; // ISO, ex.: "2026-11-25T14:30:00"

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDataCriacao() { return dataCriacao; }
}