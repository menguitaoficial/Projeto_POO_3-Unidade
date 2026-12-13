package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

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
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS categorias (" +
                    "codigo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome VARCHAR(60) NOT NULL UNIQUE)"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS marcas (" +
                    "codigo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome VARCHAR(60) NOT NULL UNIQUE)"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS modelos (" +
                    "codigo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome VARCHAR(60) NOT NULL, " +
                    "codigo_categoria INTEGER NOT NULL, " +
                    "codigo_marca INTEGER NOT NULL, " +
                    "FOREIGN KEY(codigo_categoria) REFERENCES categorias(codigo), " +
                    "FOREIGN KEY(codigo_marca) REFERENCES marcas(codigo))"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS funcionarios (" +
                    "codigo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome VARCHAR(60) NOT NULL, " +
                    "cpf VARCHAR(11) NOT NULL UNIQUE, " +
                    "carteira_motorista VARCHAR(20) NOT NULL)"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS veiculos (" +
                    "codigo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "placa VARCHAR(10) NOT NULL UNIQUE, " +
                    "codigo_categoria INTEGER NOT NULL, " +
                    "codigo_marca INTEGER NOT NULL, " +
                    "codigo_modelo INTEGER NOT NULL, " +
                    "FOREIGN KEY(codigo_categoria) REFERENCES categorias(codigo), " +
                    "FOREIGN KEY(codigo_marca) REFERENCES marcas(codigo), " +
                    "FOREIGN KEY(codigo_modelo) REFERENCES modelos(codigo))"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS saida_veiculos (" +
                    "codigo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "data_hora TEXT NOT NULL, " +
                    "codigo_funcionario INTEGER NOT NULL, " +
                    "codigo_veiculo INTEGER NOT NULL, " +
                    "FOREIGN KEY(codigo_funcionario) REFERENCES funcionarios(codigo), " +
                    "FOREIGN KEY(codigo_veiculo) REFERENCES veiculos(codigo))"
            );
        }

        // Compatibilidade com versões antigas do banco.
        adicionarColunaSeAusente("modelos", "codigo_categoria", "INTEGER");
        adicionarColunaSeAusente("modelos", "codigo_marca", "INTEGER");
        adicionarColunaSeAusente("saida_veiculos", "data_hora", "TEXT");

        // Recria a tabela somente se as colunas obrigatórias ainda aceitarem NULL.
        migrarModelosSeNecessario();

        // Índice que ignora diferenças de maiúsculas/minúsculas e espaços nas pontas.
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE UNIQUE INDEX IF NOT EXISTS ux_modelos_nome_marca_categoria " +
                    "ON modelos(LOWER(TRIM(nome)), codigo_marca, codigo_categoria)"
            );
        }
    }

    private static void adicionarColunaSeAusente(String tabela, String coluna, String tipo)
            throws SQLException {
        boolean existe = false;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA table_info(" + tabela + ")")) {
            while (result.next()) {
                if (coluna.equalsIgnoreCase(result.getString("name"))) {
                    existe = true;
                    break;
                }
            }
        }

        if (!existe) {
            try (Connection connection = getConnection();
                 Statement statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + tipo);
            }
        }
    }

    private static void migrarModelosSeNecessario() throws SQLException {
        try (Connection connection = getConnection()) {
            // O SQLite só permite desligar as FKs antes de iniciar a transação.
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = OFF");
            }

            connection.setAutoCommit(false);
            try {
                verificarDadosModelos(connection);

                if (colunaAceitaNulo(connection, "nome")
                        || colunaAceitaNulo(connection, "codigo_categoria")
                        || colunaAceitaNulo(connection, "codigo_marca")) {

                    try (Statement statement = connection.createStatement()) {
                        statement.executeUpdate("DROP TABLE IF EXISTS modelos_novo");
                        statement.executeUpdate(
                                "CREATE TABLE modelos_novo (" +
                                "codigo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                                "nome VARCHAR(60) NOT NULL, " +
                                "codigo_categoria INTEGER NOT NULL, " +
                                "codigo_marca INTEGER NOT NULL, " +
                                "FOREIGN KEY(codigo_categoria) REFERENCES categorias(codigo), " +
                                "FOREIGN KEY(codigo_marca) REFERENCES marcas(codigo))"
                        );
                        statement.executeUpdate(
                                "INSERT INTO modelos_novo (codigo, nome, codigo_categoria, codigo_marca) " +
                                "SELECT codigo, nome, codigo_categoria, codigo_marca FROM modelos"
                        );
                        statement.executeUpdate("DROP TABLE modelos");
                        statement.executeUpdate("ALTER TABLE modelos_novo RENAME TO modelos");
                    }
                }

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
                try (Statement statement = connection.createStatement()) {
                    statement.execute("PRAGMA foreign_keys = ON");
                }
            }
        }

        // Confirma que a migração não deixou referências quebradas.
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA foreign_key_check")) {
            if (result.next()) {
                throw new SQLException("A migração encontrou uma referência inválida na tabela "
                        + result.getString(1) + ". O banco não deve ser utilizado até verificar esse registro.");
            }
        }
    }

    private static boolean colunaAceitaNulo(Connection connection, String coluna) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA table_info(modelos)")) {
            while (result.next()) {
                if (coluna.equalsIgnoreCase(result.getString("name"))) {
                    return result.getInt("notnull") == 0;
                }
            }
        }
        throw new SQLException("A coluna obrigatória '" + coluna + "' não existe na tabela modelos.");
    }

    private static void verificarDadosModelos(Connection connection) throws SQLException {
        verificarConsultaSemResultados(connection,
                "SELECT codigo FROM modelos WHERE nome IS NULL OR TRIM(nome) = '' LIMIT 1",
                "Há modelo sem nome. A migração foi cancelada para preservar os dados.");

        verificarConsultaSemResultados(connection,
                "SELECT mo.codigo FROM modelos mo " +
                "LEFT JOIN categorias c ON c.codigo = mo.codigo_categoria " +
                "LEFT JOIN marcas m ON m.codigo = mo.codigo_marca " +
                "WHERE mo.codigo_categoria IS NULL OR mo.codigo_marca IS NULL " +
                "OR c.codigo IS NULL OR m.codigo IS NULL LIMIT 1",
                "Há modelo sem categoria/marca válida. A migração foi cancelada para preservar os dados.");

        verificarConsultaSemResultados(connection,
                "SELECT 1 FROM modelos " +
                "GROUP BY LOWER(TRIM(nome)), codigo_marca, codigo_categoria " +
                "HAVING COUNT(*) > 1 LIMIT 1",
                "Há modelos duplicados para a mesma marca e categoria. " +
                "A migração foi cancelada; nenhum registro foi apagado.");

        verificarConsultaSemResultados(connection,
                "SELECT v.codigo FROM veiculos v " +
                "JOIN modelos mo ON mo.codigo = v.codigo_modelo " +
                "WHERE v.codigo_categoria <> mo.codigo_categoria " +
                "OR v.codigo_marca <> mo.codigo_marca LIMIT 1",
                "Há veículo cuja categoria/marca não corresponde ao modelo. " +
                "A migração foi cancelada para preservar os dados.");

        verificarConsultaSemResultados(connection,
                "PRAGMA foreign_key_check",
                "O banco possui referências inválidas. A migração foi cancelada para preservar os dados.");
    }

    private static void verificarConsultaSemResultados(Connection connection, String sql, String mensagem)
            throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            if (result.next()) {
                throw new SQLException(mensagem);
            }
        }
    }
}
