package model;

/** Entidade de domínio correspondente à tabela saida_veiculos do banco. */
public class SaidaVeiculo {
    private int codigo;
    private String dataHora;
    private int codigoFuncionario;
    private int codigoVeiculo;

    public SaidaVeiculo() { }

    public SaidaVeiculo(int codigo, String dataHora, int codigoFuncionario, int codigoVeiculo) {
        this.codigo = codigo;
        this.dataHora = dataHora;
        this.codigoFuncionario = codigoFuncionario;
        this.codigoVeiculo = codigoVeiculo;
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora; }

    public int getCodigoFuncionario() { return codigoFuncionario; }
    public void setCodigoFuncionario(int codigoFuncionario) { this.codigoFuncionario = codigoFuncionario; }

    public int getCodigoVeiculo() { return codigoVeiculo; }
    public void setCodigoVeiculo(int codigoVeiculo) { this.codigoVeiculo = codigoVeiculo; }
}
