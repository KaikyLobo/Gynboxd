package br.edu.pucgo.gynboxd.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;
import br.edu.pucgo.gynboxd.data.DataError;
import br.edu.pucgo.gynboxd.data.HomeRepository;
import java.util.List;

public final class HomeViewModel extends ViewModel {
    private final HomeRepository repository;
    private final MutableLiveData<SectionState<Atividade>> atividades = new MutableLiveData<>(SectionState.initial());
    private final MutableLiveData<SectionState<Destaque>> destaques = new MutableLiveData<>(SectionState.initial());
    private HomeRepository.Request atividadeRequest;
    private HomeRepository.Request destaqueRequest;
    private int atividadeVersion;
    private int destaqueVersion;
    private boolean iniciado;
    private boolean encerrado;

    public HomeViewModel(HomeRepository repository) { this.repository = repository; }
    public LiveData<SectionState<Atividade>> atividades() { return atividades; }
    public LiveData<SectionState<Destaque>> destaques() { return destaques; }

    public void iniciar() {
        if (iniciado) return;
        iniciado = true;
        carregarAtividades();
        carregarDestaques();
    }

    public void carregarAtividades() {
        if (encerrado) return;
        if (atividadeRequest != null) atividadeRequest.cancel();
        int version = ++atividadeVersion;
        atividades.setValue(atividades.getValue().loading());
        atividadeRequest = repository.loadAtividades(new HomeRepository.Callback<List<Atividade>>() {
            @Override public void onSuccess(List<Atividade> value) {
                if (!encerrado && version == atividadeVersion) atividades.setValue(atividades.getValue().success(value));
            }
            @Override public void onError(DataError error) {
                if (!encerrado && version == atividadeVersion) atividades.setValue(atividades.getValue().failure());
            }
        });
    }

    public void carregarDestaques() {
        if (encerrado) return;
        if (destaqueRequest != null) destaqueRequest.cancel();
        int version = ++destaqueVersion;
        destaques.setValue(destaques.getValue().loading());
        destaqueRequest = repository.loadDestaques(new HomeRepository.Callback<List<Destaque>>() {
            @Override public void onSuccess(List<Destaque> value) {
                if (!encerrado && version == destaqueVersion) destaques.setValue(destaques.getValue().success(value));
            }
            @Override public void onError(DataError error) {
                if (!encerrado && version == destaqueVersion) destaques.setValue(destaques.getValue().failure());
            }
        });
    }

    @Override protected void onCleared() {
        encerrado = true;
        if (atividadeRequest != null) atividadeRequest.cancel();
        if (destaqueRequest != null) destaqueRequest.cancel();
    }
}
