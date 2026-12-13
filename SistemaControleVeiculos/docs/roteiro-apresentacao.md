# Roteiro de apresentação e demonstração

## 1. Abertura (30 segundos)

"Nosso projeto é um Sistema de Controle de Veículos, uma aplicação desktop desenvolvida em Java. Ela permite cadastrar e consultar categorias, marcas, modelos, funcionários, veículos e saídas, mantendo os relacionamentos em um banco SQLite."

## 2. Justificativa tecnológica (40 segundos)

"Escolhemos Java Swing porque é uma biblioteca de interface gráfica disponível na plataforma Java, com componentes prontos para formulários, botões, tabelas, caixas de seleção e mensagens. Ela permite tratar eventos dos usuários e atende ao escopo desktop da atividade sem adicionar um framework gráfico externo. Para persistência, usamos SQLite por ser relacional, leve e armazenar os dados em arquivo. A comunicação é feita com JDBC."

## 3. Explicação da arquitetura (1 minuto)

- `model`: classes que representam Categoria, Marca, Modelo, Funcionario, Veiculo e SaidaVeiculo.
- `view`: `TelaControleVeiculos`, responsável pelos formulários, tabelas e eventos.
- `dao`: `ControleDAO`, responsável por executar operações SQL; `ConexaoFactory`, responsável por abrir conexões e preparar o banco.
- `Principal.App`: inicia o banco e abre a janela.

## 4. Explicação do banco (1 minuto)

Apresente `docs/diagrama-er.mmd`. Explique que `codigo` é a chave primária de cada tabela e que os campos `codigo_categoria`, `codigo_marca`, `codigo_modelo`, `codigo_funcionario` e `codigo_veiculo` são chaves estrangeiras. Mostre especialmente que cada modelo pertence a uma categoria e uma marca, e que a saída relaciona funcionário e veículo.

## 5. Demonstração prática (2 a 3 minutos)

1. Abra a aba Categorias e cadastre uma categoria de teste; atualize a lista.
2. Abra Marcas e cadastre uma marca de teste.
3. Abra Modelos e cadastre um modelo escolhendo categoria e marca.
4. Tente cadastrar novamente o mesmo modelo para a mesma marca/categoria e mostre a mensagem de bloqueio.
5. Abra Funcionários e cadastre um funcionário com CPF de 11 dígitos.
6. Abra Veículos, escolha categoria, marca e modelo compatíveis e cadastre uma placa de teste.
7. Abra Saídas, escolha funcionário e veículo, informe data/hora no formato `yyyy-MM-dd HH:mm:ss` e registre.
8. Selecione uma linha e demonstre uma edição disponível e uma exclusão somente em registro de teste.

> Use registros de teste e não exclua dados reais do banco durante a apresentação.

## 6. Encerramento

"O projeto demonstra interface gráfica orientada a eventos, orientação a objetos, separação entre visualização e acesso a dados, operações CRUD, validações e persistência relacional."

## Perguntas que podem ser feitas

**O que é Swing?** Uma biblioteca Java para criar interfaces gráficas desktop.

**O que é JDBC?** Uma API Java para conectar aplicações a bancos de dados por meio de drivers.

**O que é DAO?** Um padrão que separa o acesso ao banco de dados das demais partes do sistema.

**O que é chave primária?** Um campo que identifica unicamente cada registro.

**O que é chave estrangeira?** Um campo que referencia um registro de outra tabela e ajuda a manter a integridade dos relacionamentos.

**O que significa CRUD?** Inserir, consultar, atualizar e excluir registros.

**Por que validar no DAO e não somente na tela?** Porque as regras precisam continuar valendo mesmo que outro trecho do programa chame diretamente os métodos de persistência.
