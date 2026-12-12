package br.com.sgcm.util;

import br.com.sgcm.model.Perfil;
import br.com.sgcm.model.Usuario;

/** Guarda quem está logado no sistema. */
public final class Sessao {

    private static Usuario usuario;
    private static String nomeExibicao = "";

    private Sessao() { }

    public static void iniciar(Usuario u, String nome) { usuario = u; nomeExibicao = nome; }
    public static void encerrar() { usuario = null; nomeExibicao = ""; }
    public static Usuario getUsuario() { return usuario; }
    public static String getNomeExibicao() { return nomeExibicao; }
    public static boolean isAdmin() { return usuario != null && usuario.getPerfil() == Perfil.ADMIN; }
}
