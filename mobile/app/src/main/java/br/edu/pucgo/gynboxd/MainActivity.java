package br.edu.pucgo.gynboxd;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import br.edu.pucgo.gynboxd.databinding.ActivityMainBinding;
import br.edu.pucgo.gynboxd.databinding.ViewHomeStateBinding;
import br.edu.pucgo.gynboxd.home.HomeRepositories;
import br.edu.pucgo.gynboxd.home.HomeViewModel;
import br.edu.pucgo.gynboxd.home.SectionState;
import java.util.Collections;

/** Home com duas seções independentes; dados e I/O ficam no Repository. */
public class MainActivity extends BaseActivity {
    private ActivityMainBinding binding;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        aplicarBarrasDoSistema(binding.getRoot(), true);
        configurarNavegacao(binding.bottomNav, R.id.nav_inicio);

        HomeViewModel model = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return modelClass.cast(new HomeViewModel(HomeRepositories.create(getApplicationContext())));
            }
        }).get(HomeViewModel.class);

        AtividadeAdapter feed = new AtividadeAdapter(Collections.emptyList(), item ->
                startActivity(EventoDetalheActivity.criarIntent(this, item.eventoId,
                        item.titulo, String.valueOf(item.ano), EventoDetalheActivity.SEM_DATA,
                        item.nota == null ? Float.NaN : item.nota, R.drawable.capa_padrao, item.imagemUrl)));
        DestaqueAdapter destaque = new DestaqueAdapter(Collections.emptyList(), item ->
                startActivity(EventoDetalheActivity.criarIntent(this, item.id,
                        item.nome, String.valueOf(item.ano), EventoDetalheActivity.SEM_DATA,
                        Float.NaN, R.drawable.capa_padrao, item.imagemUrl)));
        binding.rvAtividades.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAtividades.setAdapter(feed);
        binding.rvDestaques.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvDestaques.setAdapter(destaque);
        binding.stateAtividades.retry.setOnClickListener(view -> model.carregarAtividades());
        binding.stateDestaques.retry.setOnClickListener(view -> model.carregarDestaques());
        model.atividades().observe(this, state -> {
            feed.setItens(state.items);
            binding.rvAtividades.setVisibility(state.items.isEmpty() ? View.GONE : View.VISIBLE);
            mostrarEstado(binding.stateAtividades, state.status,
                    R.string.home_erro_atividades, R.string.home_vazio_atividades);
        });
        model.destaques().observe(this, state -> {
            destaque.setItens(state.items);
            binding.rvDestaques.setVisibility(state.items.isEmpty() ? View.GONE : View.VISIBLE);
            mostrarEstado(binding.stateDestaques, state.status,
                    R.string.home_erro_destaques, R.string.home_vazio_destaques);
        });
        model.iniciar();
    }

    private void mostrarEstado(ViewHomeStateBinding state, SectionState.Status status, int erro, int vazio) {
        state.getRoot().setVisibility(status == SectionState.Status.CONTENT ? View.GONE : View.VISIBLE);
        state.progress.setVisibility(status == SectionState.Status.LOADING ? View.VISIBLE : View.GONE);
        boolean mensagem = status == SectionState.Status.ERROR || status == SectionState.Status.EMPTY;
        state.message.setVisibility(mensagem ? View.VISIBLE : View.GONE);
        state.retry.setVisibility(mensagem ? View.VISIBLE : View.GONE);
        if (mensagem) {
            state.message.setText(status == SectionState.Status.ERROR ? erro : vazio);
            state.retry.setText(status == SectionState.Status.ERROR ? R.string.home_retry : R.string.home_atualizar);
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
