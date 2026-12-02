package br.edu.pucgo.gynboxd.data;

import com.google.gson.stream.MalformedJsonException;

import java.io.EOFException;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Function;

import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;
import br.edu.pucgo.gynboxd.api.ApiService;
import retrofit2.Call;
import retrofit2.Response;

public final class RemoteHomeRepository implements HomeRepository {
    private final ApiService service;
    private final Executor callbacks;

    public RemoteHomeRepository(ApiService service, Executor callbacks) {
        this.service = service;
        this.callbacks = callbacks;
    }

    @Override public Request loadAtividades(Callback<List<Atividade>> callback) {
        return load(service.getAtividades(0, 20), page -> page.conteudo, callback);
    }

    @Override public Request loadDestaques(Callback<List<Destaque>> callback) {
        return load(service.getDestaques(10), page -> page.conteudo, callback);
    }

    private <P, T> Request load(Call<P> call, Function<P, List<T>> content, Callback<List<T>> callback) {
        PendingRequest<List<T>> request = new PendingRequest<>(callback, callbacks);
        call.enqueue(new retrofit2.Callback<P>() {
            @Override public void onResponse(Call<P> source, Response<P> response) {
                if (!response.isSuccessful()) {
                    if (response.errorBody() != null) response.errorBody().close();
                    request.error(DataError.Kind.HTTP, response.code());
                    return;
                }
                P page = response.body();
                List<T> items = page == null ? null : content.apply(page);
                if (items == null) {
                    request.error(DataError.Kind.INVALID_DATA, 0);
                } else {
                    request.success(items);
                }
            }

            @Override public void onFailure(Call<P> source, Throwable error) {
                boolean network = error instanceof IOException
                        && !(error instanceof MalformedJsonException) && !(error instanceof EOFException);
                request.error(network ? DataError.Kind.NETWORK : DataError.Kind.INVALID_DATA, 0);
            }
        });
        return () -> {
            request.cancel();
            call.cancel();
        };
    }
}
