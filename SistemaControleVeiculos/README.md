# Sistema de Controle de Veículos

Aplicação desktop desenvolvida em Java, com interface gráfica Swing e persistência em banco de dados SQLite.

## Objetivo

Permitir o gerenciamento de categorias, marcas, modelos, funcionários, veículos e saídas de veículos, mantendo os relacionamentos entre os registros por meio de chaves estrangeiras.

## Pesquisa da atividade

As respostas às oito questões sobre GUI, AWT, Swing, JavaFX, Scene Builder e FXML estão em [`docs/pesquisa-interfaces-java.md`](docs/pesquisa-interfaces-java.md).

## Tecnologias e justificativa

- **Java 21:** linguagem orientada a objetos utilizada na disciplina.
- **Java Swing:** escolhido por fazer parte da plataforma Java, oferecer componentes prontos (JFrame, JPanel, JButton, JTextField, JComboBox, JTable e JOptionPane), trabalhar com eventos e não exigir um runtime gráfico adicional para este projeto. Atende ao escopo de uma aplicação desktop acadêmica.
- **SQLite:** banco relacional em arquivo, simples de distribuir e adequado ao porte do projeto.
- **JDBC / SQLite JDBC:** camada de comunicação entre Java e SQLite.
- **Maven:** gerenciamento da dependência do driver SQLite.

## Funcionalidades

- Cadastro, consulta, edição e exclusão de categorias e marcas.
- Cadastro, consulta, edição e exclusão de modelos, sempre vinculados a uma categoria e uma marca.
- Cadastro, consulta, edição e exclusão de funcionários.
- Cadastro, consulta, edição da placa e exclusão de veículos.
- Registro, consulta, edição da data/hora e exclusão de saídas.
- Validação de campos obrigatórios, CPF e placa.
- Bloqueio de modelos repetidos para a mesma marca e categoria, ignorando diferenças de caixa e espaços nas verificações do DAO e no índice do banco.
- Verificação da correspondência entre modelo, marca e categoria ao cadastrar veículo.
- Chaves estrangeiras habilitadas nas conexões SQLite.

## Organização do código

```text
src/main/java/
├── Principal/
│   └── App.java                 # Inicialização do banco e da interface
├── dao/
│   ├── ConexaoFactory.java      # Conexão JDBC e preparação/migração do banco
│   └── ControleDAO.java         # Operações de persistência e consultas
├── model/
│   ├── Categoria.java
│   ├── Marca.java
│   ├── Modelo.java
│   ├── Funcionario.java
│   ├── Veiculo.java
│   └── SaidaVeiculo.java        # Classes de domínio/entidades
└── view/
    └── TelaControleVeiculos.java # Interface Swing e tratamento de eventos
```

### Responsabilidades

- **model:** representa as entidades e seus atributos.
- **dao:** concentra SQL, conexão e operações de persistência; a interface não deve executar SQL diretamente.
- **view:** apresenta os formulários e tabelas e encaminha ações para o DAO.
- **Principal.App:** ponto de entrada; prepara o banco e abre a janela.

## Modelo relacional

O diagrama editável em Mermaid está em `docs/diagrama-er.mmd`. O SQL de referência está em `docs/schema.sql`.

Relacionamentos principais:

- Uma categoria pode classificar vários modelos e veículos.
- Uma marca pode identificar vários modelos e veículos.
- Um modelo pertence a uma categoria e a uma marca; um modelo pode estar associado a vários veículos.
- Um funcionário pode registrar várias saídas.
- Um veículo pode aparecer em várias saídas.

## Como executar

1. Abra a pasta `SistemaControleVeiculos` no IntelliJ IDEA como projeto Maven.
2. Aguarde o Maven baixar `org.xerial:sqlite-jdbc` definido no `pom.xml`.
3. Localize `src/main/java/Principal/App.java`.
4. Execute `App.main()`.
5. O arquivo `controle_veiculos.db` é criado/aberto no diretório de trabalho da aplicação.

> Faça uma cópia de segurança de `controle_veiculos.db` antes de testar migrações ou alterações estruturais. Não apague o banco para resolver erros: preserve os dados e investigue a mensagem apresentada.

## Operações CRUD

CRUD significa Create (inserir), Read (consultar), Update (atualizar) e Delete (excluir). As abas oferecem os botões de cadastro/consulta/exclusão e ações de edição adequadas aos campos de cada entidade. Em veículos, a edição disponibilizada nesta versão altera a placa; os vínculos categoria/marca/modelo são mantidos para não quebrar a integridade referencial.

## Tratamento de erros

As operações de banco utilizam `SQLException` e blocos `try/catch` na interface para apresentar mensagens ao usuário. Os comandos SQL que recebem dados utilizam `PreparedStatement`.

## Limitações conhecidas / pontos de validação antes da entrega

- O SQLite não implementa autenticação de usuários; o banco é um arquivo local.
- A placa é validada pelo tamanho de sete caracteres após remoção de hífen e espaços; não é uma validação completa de todos os padrões oficiais de placa.
- A edição de veículo altera somente a placa; categoria, marca e modelo permanecem vinculados.
- As classes `model` representam o domínio. A interface/DAO ainda utiliza arrays de texto nas tabelas Swing para montar as linhas apresentadas.
- Execute os testes manuais descritos em `docs/roteiro-apresentacao.md` no mesmo computador em que fará a demonstração.
