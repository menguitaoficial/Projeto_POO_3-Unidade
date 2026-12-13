# Relatório de testes do banco de dados

Testes executados em uma cópia temporária do banco `controle_veiculos.db`; os dados originais não foram alterados.

- [x] As seis tabelas esperadas existem.
- [x] Inserção encadeada de categoria, marca, modelo, funcionário, veículo e saída.
- [x] Consulta do registro de saída inserido.
- [x] Edição da data/hora da saída.
- [x] Exclusão do registro de saída de teste.
- [x] Bloqueio de modelo duplicado após normalização de caixa e espaços.
- [x] Rejeição de saída com funcionário inexistente (chave estrangeira inválida).
- [x] `PRAGMA foreign_key_check` sem violações.
- [x] Transação revertida e banco original preservado.

**Limite:** estes testes verificam o SQLite e as regras de integridade. A execução da interface Swing e do JDBC dentro do aplicativo ainda precisa ser feita no computador da apresentação, com o Maven baixando o driver.
