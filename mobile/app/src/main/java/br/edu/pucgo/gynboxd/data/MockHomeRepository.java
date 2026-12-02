package br.edu.pucgo.gynboxd.data;

import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Function;

import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;
import br.edu.pucgo.gynboxd.RespostaAtividades;
import br.edu.pucgo.gynboxd.RespostaDestaques;

public final class MockHomeRepository implements HomeRepository {
    public interface JsonSource {
        Reader open(String name) throws IOException;
    }

    private final JsonSource source;
    private final Executor worker;
    private final Executor callbacks;

    public MockHomeRepository(JsonSource source, Executor worker, Executor callbacks) {
        this.source = source;
        this.worker = worker;
        this.callbacks = callbacks;
    }

    @Override public Request loadAtividades(Callback<List<Atividade>> callback) {
        return load("atividades.json", RespostaAtividades.class, page -> page.conteudo, callback);
    }

    @Override public Request loadDestaques(Callback<List<Destaque>> callback) {
        return load("destaques.json", RespostaDestaques.class, page -> page.conteudo, callback);
    }

    private <P, T> Request load(String name, Class<P> type, Function<P, List<T>> content,
                                Callback<List<T>> callback) {
        PendingRequest<List<T>> request = new PendingRequest<>(callback, callbacks);
        worker.execute(() -> {
            if (request.isFinished()) return;
            P page;
            try (Reader reader = source.open(name)) {
                page = ApiJson.GSON.fromJson(reader, type);
            } catch (IOException | JsonParseException e) {
                request.error(DataError.Kind.INVALID_DATA, 0);
                return;
            }
            if (page == null) {
                request.error(DataError.Kind.INVALID_DATA, 0);
            } else {
                request.success(content.apply(page));
            }
        });
        return request;
    }
}
