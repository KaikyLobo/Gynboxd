package br.edu.pucgo.gynboxd;

import org.junit.Test;
import static org.junit.Assert.*;

public class LoginValidatorTest {
    @Test public void exigeEmailMesmoQuandoHaEspacos() {
        assertEquals(LoginValidator.EmailError.REQUIRED, LoginValidator.emailError("   "));
        assertEquals(LoginValidator.EmailError.REQUIRED, LoginValidator.emailError(null));
    }

    @Test public void rejeitaEmailSemDominioOuComEspacosInternos() {
        for (String email : new String[]{"usuario", "usuario@", "@exemplo.com", "nome @exemplo.com", "nome@exemplo"}) {
            assertEquals(email, LoginValidator.EmailError.INVALID, LoginValidator.emailError(email));
        }
    }

    @Test public void aceitaEmailValidoComEspacosExternos() {
        assertEquals(LoginValidator.EmailError.NONE, LoginValidator.emailError("  nome.sobrenome+role@exemplo.com.br  "));
    }

    @Test public void exigeSenhaSemImporPoliticaDoBackend() {
        assertTrue(LoginValidator.passwordMissing(null));
        assertTrue(LoginValidator.passwordMissing(""));
        assertFalse(LoginValidator.passwordMissing("a"));
        assertFalse(LoginValidator.passwordMissing(" senha com espaços "));
    }
}
