package br.edu.pucgo.gynboxd.home;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;
import br.edu.pucgo.gynboxd.data.DataError;
import br.edu.pucgo.gynboxd.data.HomeRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import static org.junit.Assert.*;

public class HomeViewModelTest {
    @Rule public InstantTaskExecutorRule executor = new InstantTaskExecutorRule();

    @Test public void falhaDoFeedNaoApagaDestaquesCarregados() {
        FakeRepository repo = new FakeRepository();
        HomeViewModel model = new HomeViewModel(repo);
        model.iniciar();
        Destaque destaque = new Destaque();
        destaque.id = 42L;
        repo.destaques.get(0).onSuccess(Collections.singletonList(destaque));
        repo.atividades.get(0).onError(new DataError(DataError.Kind.HTTP, 500));
        assertEquals(SectionState.Status.ERROR, model.atividades().getValue().status);
        assertEquals(SectionState.Status.CONTENT, model.destaques().getValue().status);
        assertEquals(Long.valueOf(42), model.destaques().getValue().items.get(0).id);
    }

    @Test public void retryAntigoNaoPodeSobrescreverNovaResposta() {
        FakeRepository repo = new FakeRepository();
        HomeViewModel model = new HomeViewModel(repo);
        model.iniciar();
        model.carregarAtividades();
        Atividade nova = new Atividade();
        nova.id = 99L;
        repo.atividades.get(1).onSuccess(Collections.singletonList(nova));
        repo.atividades.get(0).onError(new DataError(DataError.Kind.NETWORK, 0));
        assertEquals(SectionState.Status.CONTENT, model.atividades().getValue().status);
        assertEquals(Long.valueOf(99), model.atividades().getValue().items.get(0).id);
    }

    @Test public void refreshComFalhaMantemOsItensDaPropriaSecao() {
        FakeRepository repo = new FakeRepository();
        HomeViewModel model = new HomeViewModel(repo);
        model.iniciar();
        Atividade item = new Atividade();
        item.id = 1L;
        repo.atividades.get(0).onSuccess(Collections.singletonList(item));
        model.carregarAtividades();
        assertEquals(1, model.atividades().getValue().items.size());
        repo.atividades.get(1).onError(new DataError(DataError.Kind.INVALID_DATA, 0));
        assertEquals(SectionState.Status.ERROR, model.atividades().getValue().status);
        assertEquals(Long.valueOf(1), model.atividades().getValue().items.get(0).id);
    }

    @Test public void rotacaoNaoReiniciaRequisicoesDoMesmoViewModel() {
        FakeRepository repo = new FakeRepository();
        HomeViewModel model = new HomeViewModel(repo);
        model.iniciar();
        repo.atividades.get(0).onSuccess(Collections.emptyList());
        model.iniciar();
        assertEquals(1, repo.atividades.size());
        assertEquals(1, repo.destaques.size());
        assertEquals(SectionState.Status.EMPTY, model.atividades().getValue().status);
    }

    @Test public void callbackAposEncerramentoNaoMudaEstado() {
        FakeRepository repo = new FakeRepository();
        HomeViewModel model = new HomeViewModel(repo);
        model.iniciar();
        model.onCleared();
        repo.atividades.get(0).onSuccess(Collections.emptyList());
        assertEquals(SectionState.Status.LOADING, model.atividades().getValue().status);
    }

    private static final class FakeRepository implements HomeRepository {
        final List<Callback<List<Atividade>>> atividades = new ArrayList<>();
        final List<Callback<List<Destaque>>> destaques = new ArrayList<>();
        @Override public Request loadAtividades(Callback<List<Atividade>> callback) {
            atividades.add(callback);
            return () -> { };
        }
        @Override public Request loadDestaques(Callback<List<Destaque>> callback) {
            destaques.add(callback);
            return () -> { };
        }
    }
}
