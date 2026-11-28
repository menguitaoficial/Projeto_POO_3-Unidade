package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class ConexaoFactory {

    private static final String URL = "jdbc:sqlite:controle_veiculos.db";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQLite não encontrado.", e);
        }

        Connection connection = DriverManager.getConnection(URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }

    public static void criarTabelas() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS categorias ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, nome VARCHAR(60) NOT NULL UNIQUE)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS marcas ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, nome VARCHAR(60) NOT NULL UNIQUE)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS modelos ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, nome VARCHAR(60) NOT NULL, "
                    + "codigo_categoria INTEGER, codigo_marca INTEGER, "
                    + "FOREIGN KEY(codigo_categoria) REFERENCES categorias(codigo), "
                    + "FOREIGN KEY(codigo_marca) REFERENCES marcas(codigo))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS funcionarios ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, nome VARCHAR(60) NOT NULL, "
                    + "cpf VARCHAR(11) NOT NULL UNIQUE, carteira_motorista VARCHAR(20) NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS veiculos ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, placa VARCHAR(10) NOT NULL UNIQUE, "
                    + "codigo_categoria INTEGER NOT NULL, codigo_marca INTEGER NOT NULL, codigo_modelo INTEGER NOT NULL, "
                    + "FOREIGN KEY(codigo_categoria) REFERENCES categorias(codigo), "
                    + "FOREIGN KEY(codigo_marca) REFERENCES marcas(codigo), "
                    + "FOREIGN KEY(codigo_modelo) REFERENCES modelos(codigo))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS saida_veiculos ("
                    + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, data_hora TEXT NOT NULL, "
                    + "codigo_funcionario INTEGER NOT NULL, codigo_veiculo INTEGER NOT NULL, "
                    + "FOREIGN KEY(codigo_funcionario) REFERENCES funcionarios(codigo), "
                    + "FOREIGN KEY(codigo_veiculo) REFERENCES veiculos(codigo))");
        }

        // Atualiza banco antigo sem apagar registros existentes.
        adicionarColunaSeAusente("modelos", "codigo_categoria", "INTEGER");
        adicionarColunaSeAusente("modelos", "codigo_marca", "INTEGER");
        adicionarColunaSeAusente("saida_veiculos", "data_hora", "TEXT");

        // Preenche data/hora vazia em registros antigos com data/hora atual do SQLite.
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE saida_veiculos SET data_hora = datetime('now','localtime') "
                    + "WHERE data_hora IS NULL OR TRIM(data_hora) = ''");
        }
    }

    private static void adicionarColunaSeAusente(String tabela, String coluna, String tipo) throws SQLException {
        boolean existe = false;
        try (Connection connection = getConnection(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA table_info(" + tabela + ")")) {
            while (result.next()) {
                if (coluna.equalsIgnoreCase(result.getString("name"))) {
                    existe = true;
                    break;
                }
            }
        }
        if (!existe) {
            try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + tipo);
            }
        }
    }
}
