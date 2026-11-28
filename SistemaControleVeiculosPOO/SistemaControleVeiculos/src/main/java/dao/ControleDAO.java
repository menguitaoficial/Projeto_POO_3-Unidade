package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ControleDAO {

    private static final String[] TABELAS_VALIDAS = {
            "categorias", "marcas", "modelos", "funcionarios", "veiculos", "saida_veiculos"
    };

    private void validarTabela(String tabela) throws SQLException {
        for (String permitida : TABELAS_VALIDAS) {
            if (permitida.equals(tabela)) return;
        }
        throw new SQLException("Tabela não permitida: " + tabela);
    }

    public void inserirNome(String tabela, String nome) throws SQLException {
        validarTabela(tabela);
        if (!"categorias".equals(tabela) && !"marcas".equals(tabela)) {
            throw new SQLException("Use o formulário específico para cadastrar este tipo de registro.");
        }
        if (nome == null || nome.trim().isEmpty()) throw new SQLException("Informe um nome.");
        String sql = "INSERT INTO " + tabela + " (nome) VALUES (?)";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nome.trim());
            p.executeUpdate();
        }
    }

    public void inserirModelo(String nome) throws SQLException {
        if (nome == null || nome.trim().isEmpty()) throw new SQLException("Digite o nome do modelo.");
        String sql = "INSERT INTO modelos (nome) VALUES (?)";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nome.trim());
            p.executeUpdate();
        }
    }

    // Compatibilidade com chamadas antigas, caso ainda existam em outro trecho do projeto.
    public void inserirModelo(String nome, int categoria, int marca) throws SQLException {
        if (nome == null || nome.trim().isEmpty()) throw new SQLException("Digite o nome do modelo.");
        String sql = "INSERT INTO modelos (nome, codigo_categoria, codigo_marca) VALUES (?, ?, ?)";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nome.trim()); p.setInt(2, categoria); p.setInt(3, marca); p.executeUpdate();
        }
    }

    public void inserirFuncionario(String nome, String cpf, String carteira) throws SQLException {
        String cpfLimpo = cpf == null ? "" : cpf.replaceAll("\\D", "");
        if (nome == null || nome.trim().isEmpty()) throw new SQLException("Digite o nome do funcionário.");
        if (cpfLimpo.length() != 11) throw new SQLException("CPF deve conter 11 números.");
        if (carteira == null || carteira.trim().isEmpty()) throw new SQLException("Informe a carteira de motorista.");
        String sql = "INSERT INTO funcionarios (nome, cpf, carteira_motorista) VALUES (?, ?, ?)";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nome.trim());
            p.setString(2, cpfLimpo);
            p.setString(3, carteira.trim());
            p.executeUpdate();
        }
    }

    public void inserirVeiculo(String placa, int categoria, int marca, int modelo) throws SQLException {
        String placaLimpa = placa == null ? "" : placa.trim().toUpperCase().replace("-", "");
        if (placaLimpa.isEmpty()) throw new SQLException("Informe a placa do veículo.");
        if (placaLimpa.length() != 7) throw new SQLException("A placa deve conter 7 caracteres (sem hífen).");

        String sql = "INSERT INTO veiculos (placa, codigo_categoria, codigo_marca, codigo_modelo) VALUES (?, ?, ?, ?)";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, placaLimpa); p.setInt(2, categoria); p.setInt(3, marca); p.setInt(4, modelo);
            p.executeUpdate();
        }
    }

    public void registrarSaida(int funcionario, int veiculo, String dataHora) throws SQLException {
        if (dataHora == null || dataHora.trim().isEmpty()) throw new SQLException("Informe a data e a hora.");
        String sql = "INSERT INTO saida_veiculos (data_hora, codigo_funcionario, codigo_veiculo) VALUES (?, ?, ?)";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, dataHora.trim()); p.setInt(2, funcionario); p.setInt(3, veiculo);
            p.executeUpdate();
        }
    }

    public List<String[]> listar(String tabela) throws SQLException {
        validarTabela(tabela);
        List<String[]> lista = new ArrayList<>();
        String sql;
        switch (tabela) {
            case "categorias":
            case "marcas":
                sql = "SELECT codigo, nome FROM " + tabela + " ORDER BY codigo DESC";
                break;
            case "modelos":
                sql = "SELECT mo.codigo, mo.nome, COALESCE(c.nome, 'Não informado'), "
                        + "COALESCE(m.nome, 'Não informado') FROM modelos mo "
                        + "LEFT JOIN categorias c ON c.codigo=mo.codigo_categoria "
                        + "LEFT JOIN marcas m ON m.codigo=mo.codigo_marca ORDER BY mo.codigo DESC";
                break;
            case "funcionarios":
                sql = "SELECT codigo, nome, cpf, carteira_motorista FROM funcionarios ORDER BY codigo DESC";
                break;
            case "veiculos":
                sql = "SELECT v.codigo, v.placa, c.nome, m.nome, mo.nome FROM veiculos v "
                        + "JOIN categorias c ON c.codigo=v.codigo_categoria "
                        + "JOIN marcas m ON m.codigo=v.codigo_marca "
                        + "JOIN modelos mo ON mo.codigo=v.codigo_modelo ORDER BY v.codigo DESC";
                break;
            case "saida_veiculos":
                sql = "SELECT s.codigo, s.data_hora, f.nome, v.placa FROM saida_veiculos s "
                        + "JOIN funcionarios f ON f.codigo=s.codigo_funcionario "
                        + "JOIN veiculos v ON v.codigo=s.codigo_veiculo ORDER BY s.codigo DESC";
                break;
            default:
                throw new SQLException("Tabela não reconhecida.");
        }
        try (Connection c = ConexaoFactory.getConnection(); Statement st = c.createStatement(); ResultSet r = st.executeQuery(sql)) {
            while (r.next()) {
                int n = r.getMetaData().getColumnCount();
                String[] row = new String[n];
                for (int i = 1; i <= n; i++) row[i - 1] = r.getString(i);
                lista.add(row);
            }
        }
        return lista;
    }

    public List<String[]> opcoes(String tabela) throws SQLException {
        validarTabela(tabela);
        if (!"categorias".equals(tabela) && !"marcas".equals(tabela)) throw new SQLException("Tabela de opções inválida.");
        List<String[]> lista = new ArrayList<>();
        try (Connection c = ConexaoFactory.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT codigo, nome FROM " + tabela + " ORDER BY nome")) {
            while (r.next()) lista.add(new String[]{r.getString(1), r.getString(2)});
        }
        return lista;
    }

    public List<String[]> opcoesMarcasPorCategoria(int categoria) throws SQLException {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT DISTINCT m.codigo, m.nome FROM marcas m JOIN modelos mo ON mo.codigo_marca=m.codigo "
                + "WHERE mo.codigo_categoria=? ORDER BY m.nome";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, categoria);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) lista.add(new String[]{r.getString(1), r.getString(2)});
            }
        }
        return lista;
    }

    public List<String[]> opcoesModelos() throws SQLException {
        List<String[]> lista = new ArrayList<>();
        try (Connection c = ConexaoFactory.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT codigo, nome FROM modelos ORDER BY nome")) {
            while (r.next()) lista.add(new String[]{r.getString(1), r.getString(2)});
        }
        return lista;
    }

    public List<String[]> opcoesModelosPorCategoriaMarca(int categoria, int marca) throws SQLException {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT codigo, nome FROM modelos WHERE codigo_categoria=? AND codigo_marca=? ORDER BY nome";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, categoria); p.setInt(2, marca);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) lista.add(new String[]{r.getString(1), r.getString(2)});
            }
        }
        return lista;
    }

    public List<String[]> opcoesModelosPorMarca(int categoria, int marca) throws SQLException {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT MIN(codigo) AS codigo, MIN(nome) AS nome FROM modelos "
                + "WHERE codigo_categoria=? AND codigo_marca=? GROUP BY LOWER(TRIM(nome)) ORDER BY MIN(nome)";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, categoria); p.setInt(2, marca);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) lista.add(new String[]{r.getString("codigo"), r.getString("nome")});
            }
        }
        return lista;
    }

    public List<String[]> opcoesVeiculos() throws SQLException {
        List<String[]> lista = new ArrayList<>();
        try (Connection c = ConexaoFactory.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT codigo, placa FROM veiculos ORDER BY placa")) {
            while (r.next()) lista.add(new String[]{r.getString(1), r.getString(2)});
        }
        return lista;
    }

    public List<String[]> opcoesFuncionarios() throws SQLException {
        List<String[]> lista = new ArrayList<>();
        try (Connection c = ConexaoFactory.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT codigo, nome FROM funcionarios ORDER BY nome")) {
            while (r.next()) lista.add(new String[]{r.getString(1), r.getString(2)});
        }
        return lista;
    }

    public void excluir(String tabela, int codigo) throws SQLException {
        validarTabela(tabela);
        String sql = "DELETE FROM " + tabela + " WHERE codigo = ?";
        try (Connection c = ConexaoFactory.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, codigo);
            p.executeUpdate();
        }
    }
}
