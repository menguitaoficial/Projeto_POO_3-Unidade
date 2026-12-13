package model;

/** Entidade de domínio correspondente à tabela funcionarios do banco. */
public class Funcionario {
    private int codigo;
    private String nome;
    private String cpf;
    private String carteiraMotorista;

    public Funcionario() { }

    public Funcionario(int codigo, String nome, String cpf, String carteiraMotorista) {
        this.codigo = codigo;
        this.nome = nome;
        this.cpf = cpf;
        this.carteiraMotorista = carteiraMotorista;
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getCarteiraMotorista() { return carteiraMotorista; }
    public void setCarteiraMotorista(String carteiraMotorista) { this.carteiraMotorista = carteiraMotorista; }
}
