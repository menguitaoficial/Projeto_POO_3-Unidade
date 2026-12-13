# Checklist final de entrega

## Correções incluídas nesta versão

- [x] Pesquisa das oito questões sobre GUI, AWT, Swing, JavaFX, Scene Builder e FXML, com referências e imagem de exemplo em `docs/pesquisa-interfaces-java.md`.

- [x] Diagrama ER atualizado com `codigo_categoria` e `codigo_marca` em `modelos`.
- [x] Arquivo SQL de referência do banco.
- [x] README reescrito com tecnologias, justificativa do Swing, arquitetura e execução.
- [x] Classes de domínio criadas para as seis entidades.
- [x] Operações de edição adicionadas para categorias, marcas, modelos, funcionários, placa do veículo e data/hora da saída.
- [x] Roteiro de apresentação e perguntas prováveis.
- [x] Mensagem antiga de correções substituída por aviso de documentação atualizada.

## Verificações técnicas realizadas

- [x] Compilação dos arquivos Java com `javac` (Java 21), sem erros.
- [x] Inspeção do banco SQLite incluído no projeto: seis tabelas esperadas.
- [x] Banco de exemplo: 2 categorias, 6 marcas, 7 modelos, 2 funcionários, 2 veículos e 2 saídas.
- [x] `PRAGMA foreign_key_check` no banco de exemplo não retornou problemas.
- [x] Consulta de duplicidade normalizada de modelos não encontrou duplicados no banco de exemplo.

## Testes manuais que devem ser feitos no computador da apresentação

- [ ] Abrir o projeto no IntelliJ e executar `Principal.App`.
- [ ] Testar cadastrar e editar uma categoria e uma marca.
- [ ] Testar cadastrar e editar um modelo; tentar duplicar o mesmo nome para mesma marca/categoria.
- [ ] Testar cadastrar e editar um funcionário.
- [ ] Testar cadastrar um veículo com combinações corretas; testar edição de placa.
- [ ] Registrar uma saída e testar edição da data/hora.
- [ ] Testar exclusão apenas com registros de teste.
- [ ] Fechar e reabrir o programa para confirmar persistência.

**Observação:** o ambiente de preparação não possui Maven nem o driver SQLite JDBC disponível para executar a aplicação completa. A compilação Java foi verificada; o teste de execução da interface e das operações JDBC deve ser feito no IntelliJ, depois que o Maven baixar a dependência declarada no `pom.xml`.
