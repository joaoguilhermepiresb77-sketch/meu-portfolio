package br.com.sgcm.service;

import br.com.sgcm.dao.AtendenteDAO;
import br.com.sgcm.dao.UsuarioDAO;
import br.com.sgcm.exception.AutenticacaoException;
import br.com.sgcm.exception.ValidacaoException;
import br.com.sgcm.model.Atendente;
import br.com.sgcm.model.Perfil;
import br.com.sgcm.model.Usuario;
import br.com.sgcm.util.Sessao;
import br.com.sgcm.util.Validadores;
import java.util.HashMap;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

/** Login seguro: senha com BCrypt, mensagem de erro genérica e bloqueio após tentativas erradas. */
public class AutenticacaoService {

    private static final int MAX_TENTATIVAS = 3;
    private static final long BLOQUEIO_MS = 30_000; // 30 segundos

    // Controle em memória (static para valer mesmo se a tela de login for recriada)
    private static final Map<String, Integer> TENTATIVAS = new HashMap<>();
    private static final Map<String, Long> BLOQUEADOS_ATE = new HashMap<>();

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final AtendenteDAO atendenteDAO = new AtendenteDAO();

    public Usuario autenticar(String login, String senha) {
        if (Validadores.vazio(login) || senha == null || senha.isEmpty()) {
            throw new AutenticacaoException("Informe o usuário e a senha.");
        }
        String chave = login.trim().toLowerCase();

        Long ate = BLOQUEADOS_ATE.get(chave);
        if (ate != null) {
            long restante = (ate - System.currentTimeMillis() + 999) / 1000;
            if (restante > 0) {
                throw new AutenticacaoException("Muitas tentativas erradas. Aguarde " + restante + " segundo(s).");
            }
            BLOQUEADOS_ATE.remove(chave);
        }

        Usuario usuario = usuarioDAO.buscarPorLogin(login.trim());
        if (usuario == null || !usuario.isAtivo() || !senhaConfere(senha, usuario.getSenhaHash())) {
            int falhas = TENTATIVAS.merge(chave, 1, Integer::sum);
            if (falhas >= MAX_TENTATIVAS) {
                TENTATIVAS.remove(chave);
                BLOQUEADOS_ATE.put(chave, System.currentTimeMillis() + BLOQUEIO_MS);
            }
            // Mensagem genérica: não revela se foi o usuário ou a senha que errou
            throw new AutenticacaoException("Usuário ou senha inválidos.");
        }

        TENTATIVAS.remove(chave);
        String nome = usuario.getNome();
        if (usuario.getIdAtendente() != null) {
            Atendente a = atendenteDAO.buscarPorId(usuario.getIdAtendente());
            if (a != null) nome = a.getNome();
        }
        Sessao.iniciar(usuario, nome);
        return usuario;
    }

    private boolean senhaConfere(String senha, String hash) {
        if (hash == null) return false;
        // O SQL enviado semeia inicialmente a senha "1234" em texto puro.
        // Mantem compatibilidade com esses registros; novos cadastros usam BCrypt.
        if (!hash.startsWith("$2a$") && !hash.startsWith("$2b$") && !hash.startsWith("$2y$")) {
            return senha.equals(hash);
        }
        try {
            return BCrypt.checkpw(senha, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static String gerarHash(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new ValidacaoException("A senha deve ter pelo menos 6 caracteres.");
        }
        return BCrypt.hashpw(senha, BCrypt.gensalt(10));
    }

    /** Se o banco estiver sem nenhum usuário, cria o administrador padrão (admin / admin123). */
    public void garantirAdminPadrao() {
        if (usuarioDAO.contar() == 0) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador do Sistema");
            admin.setLogin("admin");
            admin.setSenhaHash(gerarHash("admin123"));
            admin.setPerfil(Perfil.ADMIN);
            usuarioDAO.inserir(admin);
        }
    }
}
