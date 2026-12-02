package br.edu.pucgo.gynboxd;

import java.util.regex.Pattern;

final class LoginValidator {
    enum EmailError { NONE, REQUIRED, INVALID }
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+$");

    private LoginValidator() { }

    static EmailError emailError(String email) {
        if (email == null || email.trim().isEmpty()) return EmailError.REQUIRED;
        return EMAIL.matcher(email.trim()).matches() ? EmailError.NONE : EmailError.INVALID;
    }

    static boolean passwordMissing(String password) {
        // A política de senha será definida pela API. Não remover espaços da senha.
        return password == null || password.isEmpty();
    }
}
