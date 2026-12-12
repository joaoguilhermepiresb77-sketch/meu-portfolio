package br.com.sgcm.util;

import br.com.sgcm.exception.DAOException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fabrica de conexoes JDBC com MariaDB. */
public final class ConexaoFactory {
    private static final Properties CONFIG = new Properties();

    static {
        File externo = new File("config.properties");
        try (InputStream in = externo.exists()
                ? new FileInputStream(externo)
                : ConexaoFactory.class.getResourceAsStream("/config.properties")) {
            if (in == null) throw new IOException("config.properties nao encontrado");
            CONFIG.load(in);
        } catch (IOException e) {
            throw new DAOException("Nao foi possivel ler o config.properties.", e);
        }
    }

    private ConexaoFactory() { }

    public static Connection getConexao() {
        String url = CONFIG.getProperty("db.url", "").trim();
        String usuario = CONFIG.getProperty("db.user", "").trim();
        String senha = CONFIG.getProperty("db.password", "");
        if (url.isEmpty() || usuario.isEmpty()) {
            throw new DAOException("Configure db.url e db.user no config.properties.",
                    new IllegalStateException("Configuracao JDBC incompleta."));
        }
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            return DriverManager.getConnection(url, usuario, senha);
        } catch (ClassNotFoundException e) {
            throw new DAOException("Driver JDBC do MariaDB nao encontrado no Maven.", e);
        } catch (SQLException e) {
            throw new DAOException("Falha na conexao MariaDB: " + e.getMessage(), e);
        }
    }

    /** Verifica a conexao e retorna o nome do banco efetivamente conectado. */
    public static String testarConexao() {
        try (Connection con = getConexao()) {
            return con.getCatalog();
        } catch (SQLException e) {
            throw new DAOException("Nao foi possivel testar a conexao MariaDB.", e);
        }
    }
}
