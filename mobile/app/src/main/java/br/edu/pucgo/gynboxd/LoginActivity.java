package br.edu.pucgo.gynboxd;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.autofill.AutofillManager;
import android.view.inputmethod.EditorInfo;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import br.edu.pucgo.gynboxd.databinding.ActivityLoginBinding;

/** Login visual. Autenticação e sessão serão integradas à API em uma etapa posterior. */
public class LoginActivity extends BaseActivity {
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        binding.etSenha.setSaveFromParentEnabled(false);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));
            return insets;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());
        binding.btnEntrar.setOnClickListener(view -> enviarFormulario());
        binding.btnExplorar.setOnClickListener(view -> {
            AutofillManager autofill = getSystemService(AutofillManager.class);
            if (autofill != null) autofill.cancel();
            binding.etSenha.setText("");
            abrirInicio();
        });
        binding.etSenha.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            enviarFormulario();
            return true;
        });
    }

    private void enviarFormulario() {
        String email = binding.etEmail.getText() == null ? "" : binding.etEmail.getText().toString().trim();
        String senha = binding.etSenha.getText() == null ? "" : binding.etSenha.getText().toString();
        LoginValidator.EmailError emailError = LoginValidator.emailError(email);
        boolean senhaVazia = LoginValidator.passwordMissing(senha);
        binding.inputEmail.setError(emailError == LoginValidator.EmailError.REQUIRED
                ? getString(R.string.login_email_obrigatorio)
                : emailError == LoginValidator.EmailError.INVALID ? getString(R.string.login_email_invalido) : null);
        binding.inputSenha.setError(senhaVazia ? getString(R.string.login_senha_obrigatoria) : null);
        binding.tvMensagem.setVisibility(View.GONE);
        if (emailError != LoginValidator.EmailError.NONE) {
            binding.etEmail.requestFocus();
            return;
        }
        if (senhaVazia) {
            binding.etSenha.requestFocus();
            return;
        }
        if (ViewCompat.getWindowInsetsController(binding.getRoot()) != null) {
            ViewCompat.getWindowInsetsController(binding.getRoot()).hide(WindowInsetsCompat.Type.ime());
        }
        autenticar(email, senha);
    }

    /**
     * Ponto de integração do Kevin: chamar a API de credenciais aqui, fora da thread
     * principal. Apenas após sucesso real chamar abrirInicio() na thread principal.
     * Em caso de falha, usar mostrarMensagem(). Não registrar nem persistir a senha.
     */
    protected void autenticar(String email, String senha) {
        mostrarMensagem(getString(R.string.login_acesso_em_breve));
    }

    protected void mostrarMensagem(String mensagem) {
        binding.tvMensagem.setText(mensagem);
        binding.tvMensagem.setVisibility(View.VISIBLE);
        binding.tvMensagem.post(() -> {
            if (binding == null) return;
            View mensagemView = binding.tvMensagem;
            mensagemView.requestRectangleOnScreen(
                    new Rect(0, 0, mensagemView.getWidth(), mensagemView.getHeight()), false);
        });
    }

    protected void abrirInicio() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
