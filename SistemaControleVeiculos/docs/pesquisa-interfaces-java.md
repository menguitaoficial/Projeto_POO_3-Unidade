# Pesquisa: Interfaces Gráficas em Java

## 1. O que é uma API de interface gráfica em Java?

Uma API (Interface de Programação de Aplicações) de interface gráfica reúne classes, interfaces e métodos que permitem construir a parte visual de um programa. Por meio dela, o desenvolvedor cria janelas, botões, campos de texto, tabelas, menus e trata as ações do usuário, como cliques e seleção de itens.

A API fornece componentes prontos para serem instanciados e configurados no código. Por exemplo, no Swing, `JButton` representa um botão e `JTextField` representa um campo de texto.

## 2. Quais APIs ou toolkits de interface gráfica existem no Java?

Entre as opções conhecidas estão:

- **AWT (Abstract Window Toolkit):** toolkit gráfico original da plataforma Java, com componentes e recursos de desenho e eventos.
- **Swing:** conjunto de componentes gráficos construído sobre a infraestrutura do AWT, com controles como botões, tabelas, caixas de seleção e painéis.
- **JavaFX:** toolkit para aplicações desktop Java, com controles, layouts, gráficos, animações, CSS e suporte a FXML.
- **SWT (Standard Widget Toolkit):** toolkit mantido pelo projeto Eclipse, que oferece componentes de interface integrados ao sistema operacional.

## 3. O que são AWT, Swing e JavaFX?

**AWT:** é a biblioteca gráfica inicial do Java. Fornece classes fundamentais para janelas, componentes, desenho e tratamento de eventos.

**Swing:** é uma biblioteca de componentes gráficos do Java, construída sobre o AWT. Inclui classes como `JFrame`, `JPanel`, `JButton`, `JTextField`, `JComboBox` e `JTable`. É a tecnologia utilizada neste Sistema de Controle de Veículos.

**JavaFX:** é um toolkit para desenvolver aplicações gráficas Java. Possui controles visuais, layouts, CSS, recursos gráficos e integração com FXML para separar a descrição da interface da lógica da aplicação.

## 4. Qual é a relação entre uma API de interface gráfica e as classes utilizadas no código?

A API disponibiliza classes que representam componentes visuais. O programador cria objetos dessas classes, configura suas propriedades, organiza-os em contêineres e registra eventos para definir o que acontece quando o usuário interage.

Exemplo com Swing:

```java
JFrame janela = new JFrame("Sistema de Veículos");
JButton botao = new JButton("Salvar");
JTextField campoNome = new JTextField(20);
```

Nesse exemplo, `JFrame`, `JButton` e `JTextField` são classes da API Swing. As variáveis `janela`, `botao` e `campoNome` referenciam objetos criados a partir dessas classes.

## 5. O que é o JavaFX Scene Builder?

O JavaFX Scene Builder é uma ferramenta visual para montar interfaces JavaFX. O desenvolvedor pode arrastar e soltar componentes, organizar o layout e alterar propriedades. A ferramenta gera a descrição FXML da interface, que pode ser conectada ao código Java.

## 6. O Scene Builder é uma API de interface gráfica? Explique.

Não. O Scene Builder é uma ferramenta de autoria visual, e não a API que fornece os componentes usados pela aplicação. A API/toolkit é o JavaFX. O Scene Builder auxilia na construção da interface e gera FXML para descrever sua estrutura.

## 7. Qual a diferença entre JavaFX, Scene Builder e FXML?

- **JavaFX:** toolkit/API que fornece os componentes e recursos para a aplicação gráfica.
- **Scene Builder:** ferramenta visual que ajuda a desenhar a interface JavaFX.
- **FXML:** formato declarativo baseado em XML usado para descrever a hierarquia e as propriedades dos componentes da interface JavaFX.

Em um fluxo comum, o desenvolvedor monta a tela no Scene Builder, salva a descrição em FXML e carrega esse arquivo em uma aplicação JavaFX. Uma classe controladora pode tratar os eventos e conectar a interface à lógica do programa.

## 8. Imagem de uma aplicação JavaFX e identificação de componentes

A imagem abaixo apresenta uma aplicação de lista de tarefas feita com JavaFX. Nela podem ser identificados pelo menos cinco componentes:

1. **TextField:** campo para digitar o nome de uma tarefa.
2. **DatePicker:** seletor de data.
3. **TableView:** tabela que apresenta as tarefas.
4. **TableColumn:** colunas da tabela, como “Name” e “Date”.
5. **Button:** botões “Add” e “Remove”, usados para interagir com a lista.

![Exemplo de aplicação JavaFX com campo de texto, seletor de data, tabela e botões](https://miro.medium.com/v2/resize%3Afit%3A707/1%2AYrcIKeqmAnCQhvXiS_xpHg.png)

**Fonte da imagem:** artigo “Experimenting with Java Records and JavaFX”, publicado no Medium: https://medium.com/javarevisited/experimenting-with-java-records-datepicker-and-tableview-in-javafx-446ff272dfd2

## Referências consultadas

- Oracle. *The Java Tutorials — Creating a GUI With Swing*. https://docs.oracle.com/javase/tutorial/uiswing/
- Oracle. *About the JFC and Swing*. https://docs.oracle.com/javase/tutorial/uiswing/start/about.html
- Oracle. *JavaFX Documentation*. https://docs.oracle.com/en/java/java-components/javafx/
- Oracle. *JavaFX Scene Builder Information*. https://www.oracle.com/java/technologies/javase/javafxscenebuilder-info.html
- Gluon. *Scene Builder*. https://gluonhq.com/products/scene-builder/
- Gluon. *Scene Builder Wiki — Home*. https://github.com/gluonhq/scenebuilder/wiki
- Medium. *Experimenting with Java Records and JavaFX*. https://medium.com/javarevisited/experimenting-with-java-records-datepicker-and-tableview-in-javafx-446ff272dfd2

> Observação: a atividade prática deste projeto utiliza Java Swing. JavaFX, Scene Builder e FXML aparecem nesta pesquisa para comparação conceitual; o projeto não foi convertido para JavaFX.
