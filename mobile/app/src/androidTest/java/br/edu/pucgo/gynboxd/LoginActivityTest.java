package br.edu.pucgo.gynboxd;

import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import android.app.Activity;
import android.app.Instrumentation;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.google.android.material.textfield.TextInputLayout;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {
    @Test public void camposVaziosExibemErrosSemAbrirInicio() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.btnEntrar).performClick();
                assertNotNull(((TextInputLayout) activity.findViewById(R.id.inputEmail)).getError());
                assertNotNull(((TextInputLayout) activity.findViewById(R.id.inputSenha)).getError());
                assertFalse(activity.isFinishing());
            });
        }
    }

    @Test public void formularioValidoNaoSimulaAutenticacao() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            scenario.onActivity(activity -> {
                ((EditText) activity.findViewById(R.id.etEmail)).setText("teste@exemplo.com");
                ((EditText) activity.findViewById(R.id.etSenha)).setText(" senha ");
                activity.findViewById(R.id.btnEntrar).performClick();
                assertNull(((TextInputLayout) activity.findViewById(R.id.inputEmail)).getError());
                assertNull(((TextInputLayout) activity.findViewById(R.id.inputSenha)).getError());
                assertEquals(View.VISIBLE, activity.findViewById(R.id.tvMensagem).getVisibility());
                assertFalse(((TextView) activity.findViewById(R.id.tvMensagem)).getText().toString().isEmpty());
                assertFalse(activity.isFinishing());
            });
        }
    }

    @Test public void rotacaoPreservaEmailMasNaoSenha() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            scenario.onActivity(activity -> {
                ((EditText) activity.findViewById(R.id.etEmail)).setText("teste@exemplo.com");
                ((EditText) activity.findViewById(R.id.etSenha)).setText("segredo-de-teste");
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                assertEquals("teste@exemplo.com", ((EditText) activity.findViewById(R.id.etEmail)).getText().toString());
                assertEquals("", ((EditText) activity.findViewById(R.id.etSenha)).getText().toString());
            });
        }
    }

    @Test public void botaoMostraEOcultaSenha() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            scenario.onActivity(activity -> {
                EditText senha = activity.findViewById(R.id.etSenha);
                TextInputLayout input = activity.findViewById(R.id.inputSenha);
                View toggle = input.findViewById(com.google.android.material.R.id.text_input_end_icon);
                assertNotNull(senha.getTransformationMethod());
                toggle.performClick();
                assertNull(senha.getTransformationMethod());
                toggle.performClick();
                assertNotNull(senha.getTransformationMethod());
            });
        }
    }

    @Test public void envioPeloTecladoMantemMensagemVisivel() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.etEmail)).perform(scrollTo(), typeText("teste@exemplo.com"));
            onView(withId(R.id.etSenha)).perform(scrollTo(), typeText("segredo"), pressImeActionButton());
            onView(withId(R.id.tvMensagem)).check(matches(isCompletelyDisplayed()));
        }
    }

    @Test public void explorarAbreInicioSemExigirCredenciais() {
        Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
        Instrumentation.ActivityMonitor monitor = instrumentation.addMonitor(MainActivity.class.getName(), null, false);
        Activity opened = null;
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            scenario.onActivity(activity -> activity.findViewById(R.id.btnExplorar).performClick());
            opened = instrumentation.waitForMonitorWithTimeout(monitor, 5000);
            assertNotNull("Visitante deve acessar a home", opened);
        } finally {
            if (opened != null) {
                Activity toClose = opened;
                instrumentation.runOnMainSync(toClose::finish);
            }
            instrumentation.removeMonitor(monitor);
        }
    }
}
