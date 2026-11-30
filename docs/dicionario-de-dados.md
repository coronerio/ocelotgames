# Dicionário de dados — Ocelot Games

## 1. Introdução

O presente dicionário de dados descreve a estrutura relacional do banco de dados do Ocelot Games, implementado utilizando o sistema gerenciador de banco de dados PostgreSQL.

As informações estruturais foram extraídas diretamente do banco de dados por meio de consultas ao `information_schema` e ao catálogo de metadados do PostgreSQL, sendo posteriormente complementadas com as descrições funcionais dos atributos.

## 2. Convenções utilizadas

| Sigla | Significado |
|---|---|
| PK | Chave primária |
| FK | Chave estrangeira |
| UNIQUE | Restrição de unicidade |
| CHECK | Restrição de validação |
| NOT NULL | Não permite valores nulos |
| DEFAULT | Valor padrão |
| — | Nenhuma restrição adicional |

Os atributos do tipo `timestamp(6)` não possuem informação de fuso horário. Os atributos do tipo `numeric(38,2)` possuem precisão de 38 dígitos, sendo dois destinados às casas decimais.

## 3. Descrição das tabelas

### 3.1. Tabela `usuario`

Armazena as informações cadastrais e de autenticação dos usuários do sistema.

| Atributo | Tipo | Obrigatório | Restrições | Descrição |
|---|---|---|---|---|
| `id` | bigint | Sim | PK | Identificador interno do usuário. |
| `ativo` | boolean | Sim | NOT NULL | Indica se a conta está ativa. |
| `data_cadastro` | timestamp(6) | Sim | NOT NULL | Data e horário do cadastro. |
| `nome` | varchar(255) | Sim | NOT NULL | Nome do usuário. |
| `senha` | varchar(255) | Sim | NOT NULL | Hash da senha utilizada na autenticação. |

### 3.2. Tabela `jogo`

Armazena as informações dos jogos cadastrados no sistema e seus respectivos identificadores nas APIs externas.

| Atributo | Tipo | Obrigatório | Restrições | Descrição |
|---|---|---|---|---|
| `id` | bigint | Sim | PK | Identificador interno do jogo. |
| `avaliacao` | numeric(38,2) | Não | — | Avaliação disponibilizada pela IGDB. |
| `data_lancamento` | date | Não | — | Data de lançamento do jogo. |
| `descricao` | text | Não | — | Descrição ou resumo do jogo. |
| `identificadorigdb` | bigint | Sim | UNIQUE, NOT NULL | Identificador do jogo na IGDB. |
| `imagemurl` | varchar(255) | Não | — | Endereço da imagem de capa. |
| `nome` | varchar(255) | Sim | NOT NULL | Título do jogo. |
| `quantidade_avaliacoes` | integer | Não | — | Quantidade de avaliações recebidas. |
| `identificadoritad` | varchar(255) | Sim | CHECK, NOT NULL | Identificador do jogo na IsThereAnyDeal. |

A restrição `chk_jogo_identificadoritad` impede o armazenamento de identificadores ITAD vazios ou compostos exclusivamente por espaços comuns.

### 3.3. Tabela `loja`

Armazena as informações das lojas digitais utilizadas na consulta e no monitoramento de ofertas.

| Atributo | Tipo | Obrigatório | Restrições | Descrição |
|---|---|---|---|---|
| `id` | bigint | Sim | PK | Identificador interno da loja. |
| `ativo` | boolean | Sim | NOT NULL | Indica se a loja está ativa. |
| `identificador_externo` | varchar(255) | Sim | UNIQUE, NOT NULL | Identificador da loja na IsThereAnyDeal. |
| `logo_url` | varchar(255) | Não | — | Endereço da imagem do logotipo. |
| `nome` | varchar(255) | Sim | NOT NULL | Nome comercial da loja. |
| `url` | varchar(255) | Não | — | Endereço eletrônico da loja. |

### 3.4. Tabela `oferta`

Armazena os preços e as condições comerciais dos jogos nas diferentes lojas digitais, sendo atualizada durante o processo de monitoramento.

| Atributo | Tipo | Obrigatório | Restrições | Descrição |
|---|---|---|---|---|
| `id` | bigint | Sim | PK | Identificador interno da oferta. |
| `data_consulta` | timestamp(6) | Sim | NOT NULL | Data e horário da última consulta registrada. |
| `disponivel` | boolean | Sim | NOT NULL | Indica a disponibilidade registrada da oferta. |
| `identificador_externo` | varchar(255) | Sim | NOT NULL | Identificador externo associado à oferta. |
| `moeda` | varchar(3) | Sim | NOT NULL | Código da moeda utilizada. |
| `percentual_desconto` | numeric(38,2) | Sim | NOT NULL | Percentual de desconto aplicado. |
| `preco_atual` | numeric(38,2) | Sim | NOT NULL | Preço registrado na última consulta. |
| `preco_original` | numeric(38,2) | Sim | NOT NULL | Preço regular do jogo na loja. |
| `url_oferta` | varchar(255) | Não | — | Endereço eletrônico da oferta. |
| `jogo_id` | bigint | Sim | FK, NOT NULL | Referência à tabela `jogo`. |
| `loja_id` | bigint | Sim | FK, NOT NULL | Referência à tabela `loja`. |

#### Regras de integridade

A trigger `trigger_validar_oferta` estabelece as seguintes condições:

- Os preços original e atual não podem ser negativos.
- O preço atual não pode ser superior ao preço original.
- O percentual de desconto deve estar entre 0 e 100.
- A moeda utilizada deve ser BRL.

### 3.5. Tabela `historico_preco`

Armazena os registros históricos das variações de preços e descontos das ofertas monitoradas.

| Atributo | Tipo | Obrigatório | Restrições | Descrição |
|---|---|---|---|---|
| `id` | bigint | Sim | PK, DEFAULT | Identificador interno do registro histórico. |
| `data_registro` | timestamp(6) | Sim | NOT NULL | Data e horário da consulta que originou o registro. |
| `moeda` | varchar(3) | Sim | NOT NULL | Código da moeda registrada. |
| `percentual_desconto` | numeric(38,2) | Sim | NOT NULL | Percentual de desconto no momento do registro. |
| `preco` | numeric(38,2) | Sim | NOT NULL | Preço da oferta no momento do registro. |
| `oferta_id` | bigint | Sim | FK, NOT NULL | Referência à tabela `oferta`. |

O atributo `id` possui como valor padrão `nextval('seq_historico'::regclass)`.

Os registros históricos são gerados automaticamente pela trigger `trigger_historico_preco` após a inserção de uma oferta ou quando ocorre uma alteração em seu preço atual, percentual de desconto ou moeda.

### 3.6. Tabela `item_lista_desejos`

Armazena as associações entre usuários e jogos adicionados às suas listas de desejos. Essas informações também permitem identificar os jogos que devem ser monitorados pelo sistema.

| Atributo | Tipo | Obrigatório | Restrições | Descrição |
|---|---|---|---|---|
| `id` | bigint | Sim | PK | Identificador interno do item. |
| `data_adicao` | timestamp(6) | Sim | NOT NULL | Data e horário da adição do jogo à lista. |
| `jogo_id` | bigint | Sim | FK, NOT NULL | Referência à tabela `jogo`. |
| `usuario_id` | bigint | Sim | FK, NOT NULL | Referência à tabela `usuario`. |

A combinação dos atributos `usuario_id` e `jogo_id` possui uma restrição de unicidade, impedindo que um mesmo usuário adicione o mesmo jogo mais de uma vez à sua lista de desejos.

## 4. Relacionamentos

| Tabela referenciada | Tabela dependente | Chave estrangeira | Cardinalidade |
|---|---|---|---|
| `usuario` | `item_lista_desejos` | `usuario_id` | 1:N |
| `jogo` | `item_lista_desejos` | `jogo_id` | 1:N |
| `jogo` | `oferta` | `jogo_id` | 1:N |
| `loja` | `oferta` | `loja_id` | 1:N |
| `oferta` | `historico_preco` | `oferta_id` | 1:N |

Cada registro de uma tabela dependente está associado a exatamente um registro da tabela referenciada. Um registro da tabela referenciada, por sua vez, pode possuir nenhum ou vários registros dependentes.

O relacionamento de muitos para muitos (N:N) entre usuários e jogos é representado pela tabela associativa `item_lista_desejos`.

## 5. Restrições de unicidade e validação

Além das chaves primárias e estrangeiras, o banco possui as seguintes restrições:

| Tabela | Tipo | Definição |
|---|---|---|
| `jogo` | UNIQUE | `identificadorigdb` |
| `jogo` | CHECK | `TRIM(identificadoritad) <> ''` |
| `loja` | UNIQUE | `identificador_externo` |
| `item_lista_desejos` | UNIQUE | `usuario_id, jogo_id` |

## 6. Sequências

A geração dos identificadores internos utiliza sequências do PostgreSQL.

| Sequência | Tabela associada |
|---|---|
| `seq_usuario` | `usuario` |
| `seq_jogo` | `jogo` |
| `seq_loja` | `loja` |
| `seq_oferta` | `oferta` |
| `seq_historico` | `historico_preco` |
| `seq_item_lista_desejos` | `item_lista_desejos` |

Todas as sequências foram definidas com valor inicial igual a 1 e incremento unitário.

## 7. Resumo da estrutura

| Elemento | Quantidade |
|---|---:|
| Tabelas | 6 |
| Atributos | 41 |
| Chaves primárias | 6 |
| Chaves estrangeiras | 5 |
| Restrições UNIQUE | 3 |
| Restrições CHECK | 1 |
| Sequências | 6 |

## 8. Documentação complementar

- [Modelo lógico do banco de dados](diagrama-logico-normalizado-bd.png)
- [Normalização do banco de dados](normalizacao.md)
- [Script de criação do banco de dados](../database/01_schema.sql)
