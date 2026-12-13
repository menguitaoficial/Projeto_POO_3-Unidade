package model;

/** Entidade de domínio correspondente à tabela veiculos do banco. */
public class Veiculo {
    private int codigo;
    private String placa;
    private int codigoCategoria;
    private int codigoMarca;
    private int codigoModelo;

    public Veiculo() { }

    public Veiculo(int codigo, String placa, int codigoCategoria, int codigoMarca, int codigoModelo) {
        this.codigo = codigo;
        this.placa = placa;
        this.codigoCategoria = codigoCategoria;
        this.codigoMarca = codigoMarca;
        this.codigoModelo = codigoModelo;
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public int getCodigoCategoria() { return codigoCategoria; }
    public void setCodigoCategoria(int codigoCategoria) { this.codigoCategoria = codigoCategoria; }

    public int getCodigoMarca() { return codigoMarca; }
    public void setCodigoMarca(int codigoMarca) { this.codigoMarca = codigoMarca; }

    public int getCodigoModelo() { return codigoModelo; }
    public void setCodigoModelo(int codigoModelo) { this.codigoModelo = codigoModelo; }
}
