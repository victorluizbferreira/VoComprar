package com.example.vocomprar;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.vocomprar.api.ListaResponse;
import com.example.vocomprar.api.RetrofitClient;

public class ExampleUnitTest {

    @Test
    public void verificarInstanciaRetrofit() {
        assertNotNull("A instância do ApiService não deve ser nula", RetrofitClient.getApi());
    }

    @Test
    public void verificarCamposListaResponse() {
        ListaResponse lista = new ListaResponse();
        assertNull(lista.getId());
        assertNull(lista.getNome());
    }
}