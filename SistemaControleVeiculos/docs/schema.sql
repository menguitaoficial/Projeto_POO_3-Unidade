PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS categorias (
  codigo INTEGER PRIMARY KEY AUTOINCREMENT,
  nome VARCHAR(60) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS marcas (
  codigo INTEGER PRIMARY KEY AUTOINCREMENT,
  nome VARCHAR(60) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS modelos (
  codigo INTEGER PRIMARY KEY AUTOINCREMENT,
  nome VARCHAR(60) NOT NULL,
  codigo_categoria INTEGER NOT NULL REFERENCES categorias(codigo),
  codigo_marca INTEGER NOT NULL REFERENCES marcas(codigo),
  CONSTRAINT uk_modelo_marca_categoria UNIQUE(nome, codigo_marca, codigo_categoria)
);
CREATE TABLE IF NOT EXISTS funcionarios (
  codigo INTEGER PRIMARY KEY AUTOINCREMENT,
  nome VARCHAR(60) NOT NULL,
  cpf VARCHAR(11) NOT NULL UNIQUE,
  carteira_motorista VARCHAR(20) NOT NULL
);
CREATE TABLE IF NOT EXISTS veiculos (
  codigo INTEGER PRIMARY KEY AUTOINCREMENT,
  placa VARCHAR(10) NOT NULL UNIQUE,
  codigo_categoria INTEGER NOT NULL REFERENCES categorias(codigo),
  codigo_marca INTEGER NOT NULL REFERENCES marcas(codigo),
  codigo_modelo INTEGER NOT NULL REFERENCES modelos(codigo)
);
CREATE TABLE IF NOT EXISTS saida_veiculos (
  codigo INTEGER PRIMARY KEY AUTOINCREMENT,
  data_hora TEXT NOT NULL,
  codigo_funcionario INTEGER NOT NULL REFERENCES funcionarios(codigo),
  codigo_veiculo INTEGER NOT NULL REFERENCES veiculos(codigo)
);

-- Protege contra diferenças apenas de maiúsculas/minúsculas e espaços no nome.
CREATE UNIQUE INDEX IF NOT EXISTS ux_modelos_nome_normalizado
ON modelos(LOWER(TRIM(nome)), codigo_marca, codigo_categoria);
