package br.edu.pucgo.gynboxd.home;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

public class SectionStateTest {
    @Test public void erroDeAtualizacaoPreservaConteudoAnterior() {
        SectionState<String> state = SectionState.<String>initial().success(Arrays.asList("um", "dois"));
        SectionState<String> error = state.loading().failure();
        assertEquals(SectionState.Status.ERROR, error.status);
        assertEquals(Arrays.asList("um", "dois"), error.items);
        assertEquals(SectionState.Status.CONTENT, state.status);
    }

    @Test public void vazioSoDepoisDeRespostaDeSucesso() {
        assertEquals(SectionState.Status.LOADING, SectionState.initial().status);
        assertEquals(SectionState.Status.EMPTY, SectionState.initial().success(Collections.emptyList()).status);
        assertEquals(SectionState.Status.ERROR, SectionState.initial().failure().status);
    }

    @Test public void seçõesSaoIndependentes() {
        SectionState<String> feed = SectionState.<String>initial().success(Collections.singletonList("feed"));
        SectionState<String> destaques = SectionState.<String>initial().failure();
        assertEquals(SectionState.Status.CONTENT, feed.status);
        assertEquals(Collections.singletonList("feed"), feed.items);
        assertEquals(SectionState.Status.ERROR, destaques.status);
    }
}
