package br.edu.pucgo.gynboxd.data;

import com.google.gson.Gson;

import org.junit.Test;

import br.edu.pucgo.gynboxd.Atividade;

import static org.junit.Assert.*;

public class ModelosTeste {
    @Test public void notaAusenteContinuaNulaENotaFracionariaMantemMeiaEstrela() {
        Gson gson = new Gson();
        assertNull(gson.fromJson("{\"nota\":null}", Atividade.class).nota);
        assertEquals(4.5f, gson.fromJson("{\"nota\":4.5}", Atividade.class).nota, 0f);
    }
}
