# Normalização do banco de dados

O banco de dados do Ocelot Games foi estruturado seguindo os princípios da normalização relacional, buscando reduzir a redundância de informações, preservar a integridade dos dados e facilitar sua manutenção.

## Primeira Forma Normal (1FN)

Os princípios da primeira forma normal estabelecem que os atributos devem possuir valores atômicos, ou seja, indivisíveis no contexto da aplicação, sem listas ou múltiplos valores em uma mesma coluna. Além disso, devem ser evitados grupos repetitivos de atributos destinados ao armazenamento de um mesmo tipo de informação. Por fim, cada registro deve ser identificado de forma única, o que é feito, neste caso, por meio de chaves primárias, representadas pelo atributo `id`.

No Ocelot Games, esses princípios são atendidos pelas seis tabelas, que armazenam seus atributos individualmente e possuem chaves primárias responsáveis pela identificação única dos registros.

O relacionamento entre usuários e jogos, por exemplo, é representado pela tabela `item_lista_desejos`, permitindo que cada associação seja armazenada individualmente.

Assim sendo, nota-se que as seis tabelas atendem à primeira forma normal.

## Segunda Forma Normal (2FN)

A segunda forma normal estabelece que uma relação deve atender à primeira forma normal e que todos os atributos não-chave devem depender funcionalmente de cada chave candidata em sua totalidade, sem dependências parciais.

Todas as tabelas possuem uma chave primária simples, representada pelo atributo `id`, conforme mencionado na análise da 1FN.

Também foram consideradas as chaves candidatas definidas pelas restrições de unicidade. Na tabela `item_lista_desejos`, a combinação dos atributos `usuario_id` e `jogo_id` identifica uma associação única, sendo a data de adição dependente dessa associação completa.

Não foram identificadas dependências parciais entre os atributos não-chave e as chaves candidatas consideradas, ou seja, o modelo atende à segunda forma normal.

## Terceira Forma Normal (3FN)

A terceira forma normal estabelece que uma relação deve atender à segunda forma normal e que os atributos não-chave não devem depender transitivamente das chaves candidatas por meio de outros atributos não-chave, evitando redundâncias e possíveis inconsistências.

A estrutura do banco foi organizada de modo a separar as informações de acordo com suas respectivas responsabilidades:

- `usuario`: informações cadastrais dos usuários.
- `jogo`: informações referentes aos jogos.
- `loja`: informações das lojas digitais.
- `oferta`: preços e condições comerciais dos jogos em cada loja.
- `historico_preco`: registros históricos das variações de preços.
- `item_lista_desejos`: associações entre usuários e jogos monitorados.

A utilização de chaves estrangeiras evita a repetição de informações cadastrais em diferentes tabelas. Por exemplo, uma oferta referencia o jogo e a loja por seus identificadores, sem armazenar novamente seus nomes e demais informações.

### Redundâncias controladas

A tabela `oferta` armazena o percentual de desconto juntamente com o preço original e o preço atual. Como o percentual pode ser calculado a partir desses preços, sua persistência representa uma redundância controlada quando considerado um valor derivado.

O atributo `moeda` também é mantido nas ofertas e nos registros históricos, embora o sistema trabalhe atualmente apenas com valores em reais (BRL).

Na tabela `historico_preco`, a manutenção dos valores registrados a cada alteração relevante permite preservar as condições comerciais observadas anteriormente, independentemente dos valores atuais da oferta.

Essas decisões foram adotadas para atender às necessidades de consulta, integração e acompanhamento histórico do sistema. A persistência dessas informações facilita sua recuperação e reduz a necessidade de determinados cálculos durante as consultas, além de permitir futuras ampliações do sistema. Dessa forma, a manutenção dessas redund