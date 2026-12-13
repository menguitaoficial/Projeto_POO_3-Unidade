package model;

/** Entidade de domínio correspondente à tabela modelos do banco. */
public class Modelo {
    private int codigo;
    private String nome;
    private int codigoCategoria;
    private int codigoMarca;

    public Modelo() { }

    public Modelo(int codigo, String nome, int codigoCategoria, int codigoMarca) {
        this.codigo = codigo;
        this.nome = nome;
        this.codigoCategoria = codigoCategoria;
        this.codigoMarca = codigoMarca;
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getCodigoCategoria() { return codigoCategoria; }
    public void setCodigoCategoria(int codigoCategoria) { this.codigoCategoria = codigoCategoria; }

    public int getCodigoMarca() { return codigoMarca; }
    public void setCodigoMarca(int codigoMarca) { this.codigoMarca = codigoMarca; }
}
