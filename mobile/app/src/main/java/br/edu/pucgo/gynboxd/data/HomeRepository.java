package br.edu.pucgo.gynboxd.data;

import java.util.List;

import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;

public interface HomeRepository {
    interface Callback<T> {
        void onSuccess(T value);
        void onError(DataError error);
    }

    interface Request {
        void cancel();
    }

    Request loadAtividades(Callback<List<Atividade>> callback);
    Request loadDestaques(Callback<List<Destaque>> callback);
}
