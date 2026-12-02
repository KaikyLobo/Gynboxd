package br.edu.pucgo.gynboxd.api.servico;

import br.edu.pucgo.gynboxd.api.dominio.Usuario;
import br.edu.pucgo.gynboxd.api.repositorio.UsuarioRepository;
import br.edu.pucgo.gynboxd.api.web.CredenciaisInvalidasException;
import br.edu.pucgo.gynboxd.api.web.RequisicaoInvalidaException;
import br.edu.pucgo.gynboxd.api.web.dto.CadastroRequisicao;
import br.edu.pucgo.gynboxd.api.web.dto.ErroResposta.CampoErro;
import br.edu.pucgo.gynboxd.api.web.dto.LoginRequisicao;
import br.edu.pucgo.gynboxd.api.web.dto.UsuarioResposta;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AutenticacaoServico {

    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AutenticacaoServico(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Cria a conta. A senha nunca e gravada em texto puro: fica so o hash
     * BCrypt, que nao pode ser revertido para a senha original.
     */
    @Transactional
    public UsuarioResposta cadastrar(CadastroRequisicao requisicao) {
        String email = requisicao.email().trim().toLowerCase();
        String apelido = requisicao.usuario().trim();

        List<CampoErro> erros = new ArrayList<>();
        if (usuarios.existsByEmail(email)) {
            erros.add(new CampoErro("email", "Já existe uma conta com este e-mail."));
        }
        if (usuarios.existsByUsuario(apelido)) {
            erros.add(new CampoErro("usuario", "Este nome de usuário já está em uso."));
        }
        if (!erros.isEmpty()) {
            throw new RequisicaoInvalidaException(erros);
        }

        Usuario novo = new Usuario();
        novo.setNome(requisicao.nome().trim());
        novo.setUsuario(apelido);
        novo.setEmail(email);
        novo.setSenhaHash(encoder.encode(requisicao.senha()));

        return paraResposta(usuarios.save(novo));
    }

    /**
     * Confere a senha contra o hash gravado. A mesma mensagem de erro vale para
     * e-mail inexistente e senha errada, para nao revelar quais e-mails existem.
     */
    @Transactional(readOnly = true)
    public UsuarioResposta autenticar(LoginRequisicao requisicao) {
        Usuario usuario = usuarios.findByEmail(requisicao.email().trim().toLowerCase())
                .orElseThrow(CredenciaisInvalidasException::new);

        if (usuario.getSenhaHash() == null
                || !encoder.matches(requisicao.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }
        return paraResposta(usuario);
    }

    private UsuarioResposta paraResposta(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getNome(),
                usuario.getUsuario(), usuario.getEmail(), usuario.getAvatarUrl());
    }
}
