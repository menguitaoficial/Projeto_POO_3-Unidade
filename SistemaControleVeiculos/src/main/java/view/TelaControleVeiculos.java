package view;

import dao.ControleDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class TelaControleVeiculos extends JFrame {
    private final ControleDAO dao = new ControleDAO();
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);

    public TelaControleVeiculos() {
        setTitle("Sistema de Controle de Veículos");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Categorias", tabNome("categorias", "Categoria"));
        abas.addTab("Marcas", tabNome("marcas", "Marca"));
        abas.addTab("Modelos", tabModelos());
        abas.addTab("Funcionários", tabFuncionarios());
        abas.addTab("Veículos", tabVeiculos());
        abas.addTab("Saídas", tabSaidas());
        add(abas);
    }

    // Categorias e marcas
    private JPanel tabNome(String tabelaDb, String rotulo) {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nome = new JTextField(24);
        formulario.add(new JLabel(rotulo + ":")); formulario.add(nome);
        painel.add(formulario, BorderLayout.NORTH);
        DefaultTableModel modelo = criarModelo(new String[]{"Código", rotulo});
        JTable tabela = new JTable(modelo);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel botoes = criarBotoes();
        painel.add(botoes, BorderLayout.SOUTH);
        JButton salvar = (JButton) botoes.getComponent(0);
        JButton limpar = (JButton) botoes.getComponent(1);
        JButton excluir = (JButton) botoes.getComponent(2);
        JButton atualizar = (JButton) botoes.getComponent(3);
        JButton editar = new JButton("Editar"); botoes.add(editar);
        salvar.addActionListener(e -> {
            try { dao.inserirNome(tabelaDb, nome.getText()); nome.setText(""); atualizarTabela(modelo, tabelaDb); }
            catch (Exception ex) { mostrarErro(ex); }
        });
        editar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) { mostrarErro(new IllegalArgumentException("Selecione um registro para editar.")); return; }
            int codigo = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
            String atual = tabela.getValueAt(linha, 1).toString();
            String novo = JOptionPane.showInputDialog(this, "Novo nome:", atual);
            if (novo != null) try { dao.atualizarNome(tabelaDb, codigo, novo); atualizarTabela(modelo, tabelaDb); }
            catch (Exception ex) { mostrarErro(ex); }
        });
        limpar.addActionListener(e -> { nome.setText(""); tabela.clearSelection(); });
        excluir.addActionListener(e -> excluirSelecionado(tabela, modelo, tabelaDb));
        atualizar.addActionListener(e -> atualizarTabela(modelo, tabelaDb));
        atualizarTabela(modelo, tabelaDb);
        return painel;
    }

    // Modelos: cadastrar, selecionar e editar modelos vinculados à categoria e à marca
    private JPanel tabModelos() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nome = new JTextField(18);
        JComboBox<Item> categoria = carregarCombo("categorias");
        JComboBox<Item> marca = new JComboBox<>();

        formulario.add(new JLabel("Modelo:")); formulario.add(nome);
        formulario.add(new JLabel("Categoria:")); formulario.add(categoria);
        formulario.add(new JLabel("Marca:")); formulario.add(marca);
        painel.add(formulario, BorderLayout.NORTH);

        DefaultTableModel modelo = criarModelo(new String[]{"Código", "Modelo", "Categoria", "Marca"});
        JTable tabela = new JTable(modelo);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel botoes = criarBotoes();
        painel.add(botoes, BorderLayout.SOUTH);
        JButton salvar = (JButton) botoes.getComponent(0);
        JButton limpar = (JButton) botoes.getComponent(1);
        JButton excluir = (JButton) botoes.getComponent(2);
        JButton atualizar = (JButton) botoes.getComponent(3);
        JButton editar = new JButton("Editar");
        botoes.add(editar);

        final int[] codigoEmEdicao = {-1};

        categoria.addActionListener(e -> {
            Item cat = (Item) categoria.getSelectedItem();
            if (cat != null) recarregarCombo(marca, "marcas");
            else marca.removeAllItems();
        });
        categoria.setSelectedIndex(-1);

        Runnable limparFormulario = () -> {
            nome.setText("");
            categoria.setSelectedIndex(-1);
            marca.removeAllItems();
            tabela.clearSelection();
            codigoEmEdicao[0] = -1;
            salvar.setText("Salvar");
        };

        salvar.addActionListener(e -> {
            try {
                Item cat = (Item) categoria.getSelectedItem();
                Item marc = (Item) marca.getSelectedItem();
                if (nome.getText().trim().isEmpty())
                    throw new IllegalArgumentException("Digite o nome do modelo.");
                if (cat == null || marc == null)
                    throw new IllegalArgumentException("Selecione categoria e marca.");

                int codigoCategoria = Integer.parseInt(cat.codigo);
                int codigoMarca = Integer.parseInt(marc.codigo);

                if (codigoEmEdicao[0] == -1) {
                    dao.inserirModelo(nome.getText(), codigoCategoria, codigoMarca);
                    JOptionPane.showMessageDialog(this, "Modelo cadastrado com sucesso!");
                } else {
                    dao.atualizarModelo(codigoEmEdicao[0], nome.getText(), codigoCategoria, codigoMarca);
                    JOptionPane.showMessageDialog(this, "Modelo atualizado com sucesso!");
                }

                atualizarTabela(modelo, "modelos");
                limparFormulario.run();
            } catch (Exception ex) {
                mostrarErro(ex);
            }
        });

        editar.addActionListener(e -> {
            int linhaSelecionada = tabela.getSelectedRow();
            if (linhaSelecionada < 0) {
                mostrarErro(new IllegalArgumentException("Selecione um modelo na tabela para editar."));
                return;
            }

            int linha = tabela.convertRowIndexToModel(linhaSelecionada);
            codigoEmEdicao[0] = Integer.parseInt(modelo.getValueAt(linha, 0).toString());
            nome.setText(modelo.getValueAt(linha, 1).toString());

            String nomeCategoria = modelo.getValueAt(linha, 2).toString();
            String nomeMarca = modelo.getValueAt(linha, 3).toString();
            selecionarItemPorNome(categoria, nomeCategoria);
            selecionarItemPorNome(marca, nomeMarca);

            salvar.setText("Atualizar");
            nome.requestFocusInWindow();
        });

        limpar.addActionListener(e -> limparFormulario.run());
        excluir.addActionListener(e -> {
            excluirSelecionado(tabela, modelo, "modelos");
            if (codigoEmEdicao[0] != -1) limparFormulario.run();
        });
        atualizar.addActionListener(e -> {
            recarregarCombo(categoria, "categorias");
            categoria.setSelectedIndex(-1);
            marca.removeAllItems();
            atualizarTabela(modelo, "modelos");
            limparFormulario.run();
        });

        atualizarTabela(modelo, "modelos");
        return painel;
    }

    private void selecionarItemPorNome(JComboBox<Item> combo, String nomeProcurado) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Item item = combo.getItemAt(i);
            if (item.nome.equals(nomeProcurado)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(-1);
    }

    // Funcionários
    private JPanel tabFuncionarios() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nome = new JTextField(15), cpf = new JTextField(11), carteira = new JTextField(12);
        formulario.add(new JLabel("Nome:")); formulario.add(nome);
        formulario.add(new JLabel("CPF (11 dígitos):")); formulario.add(cpf);
        formulario.add(new JLabel("Carteira motorista:")); formulario.add(carteira);
        painel.add(formulario, BorderLayout.NORTH);
        DefaultTableModel modelo = criarModelo(new String[]{"Código", "Nome", "CPF", "Carteira motorista"});
        JTable tabela = new JTable(modelo); painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel botoes = criarBotoes(); painel.add(botoes, BorderLayout.SOUTH);
        JButton salvar = (JButton) botoes.getComponent(0), limpar = (JButton) botoes.getComponent(1),
                excluir = (JButton) botoes.getComponent(2), atualizar = (JButton) botoes.getComponent(3);
        JButton editar = new JButton("Editar"); botoes.add(editar);
        editar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) { mostrarErro(new IllegalArgumentException("Selecione um funcionário para editar.")); return; }
            int codigo = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
            JTextField n = new JTextField(tabela.getValueAt(linha, 1).toString());
            JTextField c = new JTextField(tabela.getValueAt(linha, 2).toString());
            JTextField car = new JTextField(tabela.getValueAt(linha, 3).toString());
            JPanel form = new JPanel(new GridLayout(0,1)); form.add(new JLabel("Nome")); form.add(n);
            form.add(new JLabel("CPF (11 dígitos)")); form.add(c); form.add(new JLabel("Carteira")); form.add(car);
            if (JOptionPane.showConfirmDialog(this, form, "Editar funcionário", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION)
                try { dao.atualizarFuncionario(codigo, n.getText(), c.getText(), car.getText()); atualizarTabela(modelo, "funcionarios"); }
                catch (Exception ex) { mostrarErro(ex); }
        });
        salvar.addActionListener(e -> {
            try { dao.inserirFuncionario(nome.getText(), cpf.getText(), carteira.getText());
                nome.setText(""); cpf.setText(""); carteira.setText(""); atualizarTabela(modelo, "funcionarios");
            } catch (Exception ex) { mostrarErro(ex); }
        });
        limpar.addActionListener(e -> { nome.setText(""); cpf.setText(""); carteira.setText(""); tabela.clearSelection(); });
        excluir.addActionListener(e -> excluirSelecionado(tabela, modelo, "funcionarios"));
        atualizar.addActionListener(e -> atualizarTabela(modelo, "funcionarios"));
        atualizarTabela(modelo, "funcionarios");
        return painel;
    }

    // Veículos: modelos filtrados por categoria e marca selecionadas
    private JPanel tabVeiculos() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField placa = new JTextField(9);
        JComboBox<Item> categoria = carregarCombo("categorias"), marca = new JComboBox<>(), modeloCombo = new JComboBox<>();
        formulario.add(new JLabel("Placa:")); formulario.add(placa);
        formulario.add(new JLabel("Categoria:")); formulario.add(categoria);
        formulario.add(new JLabel("Marca:")); formulario.add(marca);
        formulario.add(new JLabel("Modelo:")); formulario.add(modeloCombo);
        painel.add(formulario, BorderLayout.NORTH);
        categoria.addActionListener(e -> {
            Item cat = (Item) categoria.getSelectedItem();
            recarregarMarcasPorCategoria(marca, cat);
            modeloCombo.removeAllItems();
        });
        marca.addActionListener(e -> {
            Item cat = (Item) categoria.getSelectedItem(), marc = (Item) marca.getSelectedItem();
            recarregarModelosPorCategoriaMarca(modeloCombo, cat, marc);
        });
        DefaultTableModel modeloTabela = criarModelo(new String[]{"Código", "Placa", "Categoria", "Marca", "Modelo"});
        JTable tabela = new JTable(modeloTabela); painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel botoes = criarBotoes(); painel.add(botoes, BorderLayout.SOUTH);
        JButton salvar = (JButton) botoes.getComponent(0), limpar = (JButton) botoes.getComponent(1),
                excluir = (JButton) botoes.getComponent(2), atualizar = (JButton) botoes.getComponent(3);
        JButton editar = new JButton("Editar placa"); botoes.add(editar);
        editar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) { mostrarErro(new IllegalArgumentException("Selecione um veículo para editar.")); return; }
            int codigo = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
            String placaAtual = tabela.getValueAt(linha, 1).toString();
            String nova = JOptionPane.showInputDialog(this, "Nova placa:", placaAtual);
            if (nova != null) try { dao.atualizarPlacaVeiculo(codigo, nova); atualizarTabela(modeloTabela, "veiculos"); }
            catch (Exception ex) { mostrarErro(ex); }
        });
        salvar.addActionListener(e -> {
            try {
                Item cat = (Item) categoria.getSelectedItem(), marc = (Item) marca.getSelectedItem(), mod = (Item) modeloCombo.getSelectedItem();
                if (cat == null || marc == null || mod == null) throw new IllegalArgumentException("Selecione categoria, marca e modelo.");
                dao.inserirVeiculo(placa.getText(), Integer.parseInt(cat.codigo), Integer.parseInt(marc.codigo), Integer.parseInt(mod.codigo));
                placa.setText(""); atualizarTabela(modeloTabela, "veiculos");
            } catch (Exception ex) { mostrarErro(ex); }
        });
        limpar.addActionListener(e -> { placa.setText(""); categoria.setSelectedIndex(-1); marca.removeAllItems(); modeloCombo.removeAllItems(); tabela.clearSelection(); });
        excluir.addActionListener(e -> excluirSelecionado(tabela, modeloTabela, "veiculos"));
        atualizar.addActionListener(e -> { recarregarCombo(categoria, "categorias"); marca.removeAllItems(); modeloCombo.removeAllItems(); atualizarTabela(modeloTabela, "veiculos"); });
        atualizarTabela(modeloTabela, "veiculos");
        return painel;
    }

    // Saídas
    private JPanel tabSaidas() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<Item> funcionario = carregarFuncionarios(), veiculo = carregarVeiculos();
        JTextField dataHora = new JTextField(19);
        dataHora.setToolTipText("Formato: yyyy-MM-dd HH:mm:ss (ex.: 2026-11-28 10:30:00)");
        formulario.add(new JLabel("Data/Hora:")); formulario.add(dataHora);
        formulario.add(new JLabel("Funcionário:")); formulario.add(funcionario);
        formulario.add(new JLabel("Veículos:")); formulario.add(veiculo);
        painel.add(formulario, BorderLayout.NORTH);
        DefaultTableModel modelo = criarModelo(new String[]{"Código", "Data/Hora", "Funcionário", "Veículos"});
        JTable tabela = new JTable(modelo); painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel botoes = criarBotoes(); painel.add(botoes, BorderLayout.SOUTH);
        JButton salvar = (JButton) botoes.getComponent(0), limpar = (JButton) botoes.getComponent(1),
                excluir = (JButton) botoes.getComponent(2), atualizar = (JButton) botoes.getComponent(3);
        JButton editar = new JButton("Editar data/hora"); botoes.add(editar);
        editar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha < 0) { mostrarErro(new IllegalArgumentException("Selecione uma saída para editar.")); return; }
            int codigo = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
            String atual = tabela.getValueAt(linha, 1).toString();
            String nova = JOptionPane.showInputDialog(this, "Nova data/hora (yyyy-MM-dd HH:mm:ss):", atual);
            if (nova != null) try { LocalDateTime.parse(nova.trim(), FORMATO_DATA_HORA); dao.atualizarSaida(codigo, nova); atualizarTabela(modelo, "saida_veiculos"); }
            catch (Exception ex) { mostrarErro(ex); }
        });
        salvar.addActionListener(e -> {
            try {
                Item func = (Item) funcionario.getSelectedItem(), veic = (Item) veiculo.getSelectedItem();
                if (func == null || veic == null) throw new IllegalArgumentException("Selecione funcionário e veículo.");
                String texto = dataHora.getText().trim();
                if (texto.isEmpty()) throw new IllegalArgumentException("Digite data e hora da saída.");
                try { LocalDateTime.parse(texto, FORMATO_DATA_HORA); }
                catch (DateTimeParseException ex) { throw new IllegalArgumentException("Data inválida. Use yyyy-MM-dd HH:mm:ss (ex.: 2026-11-28 10:30:00)."); }
                dao.registrarSaida(Integer.parseInt(func.codigo), Integer.parseInt(veic.codigo), texto);
                dataHora.setText(""); atualizarTabela(modelo, "saida_veiculos"); JOptionPane.showMessageDialog(this, "Saída registrada com sucesso!");
            } catch (Exception ex) { mostrarErro(ex); }
        });
        limpar.addActionListener(e -> { dataHora.setText(""); funcionario.setSelectedIndex(-1); veiculo.setSelectedIndex(-1); tabela.clearSelection(); });
        excluir.addActionListener(e -> excluirSelecionado(tabela, modelo, "saida_veiculos"));
        atualizar.addActionListener(e -> { recarregarFuncionarios(funcionario); recarregarVeiculos(veiculo); atualizarTabela(modelo, "saida_veiculos"); });
        atualizarTabela(modelo, "saida_veiculos");
        return painel;
    }

    // Botões padronizados para todas as abas
    private JPanel criarBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        painel.add(new JButton("Salvar")); painel.add(new JButton("Limpar"));
        painel.add(new JButton("Excluir")); painel.add(new JButton("Atualizar lista"));
        return painel;
    }

    private JComboBox<Item> carregarCombo(String tabela) {
        JComboBox<Item> combo = new JComboBox<>();
        try { for (String[] d : dao.opcoes(tabela)) combo.addItem(new Item(d[0], d[1])); }
        catch (SQLException ex) { mostrarErro(ex); }
        return combo;
    }
    private JComboBox<Item> carregarModelos() { JComboBox<Item> c = new JComboBox<>(); recarregarModelos(c); return c; }
    private void recarregarModelos(JComboBox<Item> c) { c.removeAllItems(); try { for (String[] d : dao.opcoesModelos()) c.addItem(new Item(d[0], d[1])); } catch (Exception ex) { mostrarErro(ex); } }
    private void recarregarMarcasPorCategoria(JComboBox<Item> combo, Item categoria) {
        combo.removeAllItems(); if (categoria == null) return;
        try { for (String[] d : dao.opcoesMarcasPorCategoria(Integer.parseInt(categoria.codigo))) combo.addItem(new Item(d[0], d[1])); }
        catch (Exception ex) { mostrarErro(ex); }
    }
    private void recarregarModelosPorCategoriaMarca(JComboBox<Item> combo, Item categoria, Item marca) {
        combo.removeAllItems(); if (categoria == null || marca == null) return;
        try { for (String[] d : dao.opcoesModelosPorCategoriaMarca(Integer.parseInt(categoria.codigo), Integer.parseInt(marca.codigo))) combo.addItem(new Item(d[0], d[1])); }
        catch (Exception ex) { mostrarErro(ex); }
    }
    private void recarregarCombo(JComboBox<Item> c, String tabela) { c.removeAllItems(); try { for (String[] d : dao.opcoes(tabela)) c.addItem(new Item(d[0], d[1])); } catch (Exception ex) { mostrarErro(ex); } }
    private JComboBox<Item> carregarFuncionarios() { JComboBox<Item> c = new JComboBox<>(); recarregarFuncionarios(c); return c; }
    private void recarregarFuncionarios(JComboBox<Item> c) { c.removeAllItems(); try { for (String[] d : dao.opcoesFuncionarios()) c.addItem(new Item(d[0], d[1])); } catch (Exception ex) { mostrarErro(ex); } }
    private JComboBox<Item> carregarVeiculos() { JComboBox<Item> c = new JComboBox<>(); recarregarVeiculos(c); return c; }
    private void recarregarVeiculos(JComboBox<Item> c) { c.removeAllItems(); try { for (String[] d : dao.opcoesVeiculos()) c.addItem(new Item(d[0], d[1])); } catch (Exception ex) { mostrarErro(ex); } }

    private DefaultTableModel criarModelo(String[] colunas) {
        return new DefaultTableModel(colunas, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
    }
    private void atualizarTabela(DefaultTableModel modelo, String tabela) {
        try { modelo.setRowCount(0); for (String[] linha : dao.listar(tabela)) modelo.addRow(linha); }
        catch (Exception ex) { mostrarErro(ex); }
    }
    private void excluirSelecionado(JTable tabela, DefaultTableModel modelo, String nomeTabela) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { mostrarErro(new IllegalArgumentException("Selecione um registro na tabela para excluir.")); return; }
        int codigo = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
        int resposta = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir o registro selecionado?", "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) try { dao.excluir(nomeTabela, codigo); atualizarTabela(modelo, nomeTabela); JOptionPane.showMessageDialog(this, "Registro excluído com sucesso!"); }
        catch (Exception ex) { mostrarErro(ex); }
    }
    private void mostrarErro(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage() == null ? ex.toString() : ex.getMessage(), "Aviso / Erro", JOptionPane.ERROR_MESSAGE); }
    private static class Item { final String codigo, nome; Item(String codigo, String nome) { this.codigo = codigo; this.nome = nome; } @Override public String toString() { return nome; } }
}
