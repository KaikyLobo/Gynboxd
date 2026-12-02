package br.edu.pucgo.gynboxd.data;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

class Resultado<T> implements HomeRepository.Callback<T> {
    T valor;
    DataError erro;
    int chamadas;
    private final CountDownLatch pronto = new CountDownLatch(1);

    @Override public void onSuccess(T value) {
        valor = value;
        chamadas++;
        pronto.countDown();
    }

    @Override public void onError(DataError error) {
        erro = error;
        chamadas++;
        pronto.countDown();
    }

    void aguardar() throws InterruptedException {
        assertTrue("O callback não chegou", pronto.await(5, TimeUnit.SECONDS));
        assertEquals(1, chamadas);
    }
}
