# Ocelot Games: Desenvolvimento de um Sistema de Monitoramento de Ofertas de Jogos Eletrônicos

<div align="right">

Felipe Schmitt¹  
Gabriel R. M. Corona¹  
Rafael Salles Tissian  
Thiago de Bortoli¹  
Thiago Stein¹  

Otilia Donato Barbora²  
Franciele Carla Petry²  
Roberson Junior Fernandes Alves²  

</div>

<div align="center">

Universidade do Oeste de Santa Catarina — UNOESC  
Campus de São Miguel do Oeste  
Curso de Ciência da Computação  
2026

</div>

---

## Resumo

[O resumo será elaborado após a conclusão do artigo, contemplando a contextualização, a problemática, os objetivos, a metodologia empregada e os principais resultados obtidos no desenvolvimento do sistema.]

**Palavras-chave:** Jogos eletrônicos. Monitoramento de preços. Engenharia de software. Banco de dados. Programação orientada a objetos.

---

<sup>1</sup> Discentes do curso de Ciência da Computação da Universidade do Oeste de Santa Catarina (UNOESC), Campus de São Miguel do Oeste. Rua Oiapoc, 211, São Miguel do Oeste, SC.

<sup>2</sup> Docentes do curso de Ciência da Computação da Universidade do Oeste de Santa Catarina (UNOESC), Campus de São Miguel do Oeste. Rua Oiapoc, 211, São Miguel do Oeste, SC.

---

## 1 INTRODUÇÃO

A distribuição digital de jogos eletrônicos revolucionou a maneira como os consumidores adquirem e acessam seus jogos. A criação de múltiplos estabelecimentos digitais não só ampliou as possibilidades de escolha e compra, como também proporcionou maior diversidade de preços e promoções, especialmente no mercado de jogos para computadores pessoais. Ao passo que o crescente número de lojas digitais proporciona maior competitividade, esse fenômeno também pode dificultar a identificação das ofertas mais vantajosas, uma vez que elas se encontram dispersas entre diferentes estabelecimentos, enquanto o consumidor pode concentrar suas pesquisas em uma única loja de sua preferência.

Diante dessa problemática, justifica-se o desenvolvimento de uma solução computacional capaz de centralizar informações sobre jogos eletrônicos e suas respectivas ofertas, facilitando a comparação de preços e o acompanhamento de suas variações. A disponibilização dessas informações em um único ambiente busca reduzir o esforço necessário para a pesquisa de produtos e contribuir para decisões de compra mais fundamentadas.

É nesse contexto que foi desenvolvido o Ocelot Games, um sistema web destinado à pesquisa, comparação, monitoramento e, sobretudo, centralização de ofertas de jogos eletrônicos, permitindo a análise não somente dos preços atuais, mas também de suas variações ao longo do tempo. A aplicação integra diferentes fontes externas de informação por meio das APIs IGDB e IsThereAnyDeal, permitindo consultar características dos jogos, visualizar ofertas disponibilizadas por diferentes lojas digitais, organizar listas de desejos e acompanhar o histórico de preços dos jogos monitorados.

O desenvolvimento do sistema utilizou conhecimentos adquiridos nas disciplinas de Programação II, Engenharia de Software I e Banco de Dados II, empregando conceitos de programação orientada a objetos, integração com interfaces de programação de aplicações (APIs), modelagem de software, persistência de dados e automatização de processos. Assim sendo, o projeto possibilita a aplicação conjunta dos conhecimentos teóricos e práticos dessas disciplinas no desenvolvimento de uma solução computacional voltada às necessidades dos consumidores de jogos eletrônicos.

## 2 REFERENCIAL TEÓRICO

### 2.1 COMÉRCIO DIGITAL E MERCADO DE JOGOS ELETRÔNICOS

A expansão do acesso à internet e o desenvolvimento das tecnologias de distribuição digital modificaram a estrutura comercial da indústria de jogos eletrônicos. Segundo Kelly et al. (2021), a comercialização de jogos por meios digitais reduziu a dependência da distribuição física e transformou as relações entre desenvolvedores, distribuidores e consumidores. No mercado de jogos para computadores pessoais, a distribuição digital possibilitou o surgimento de diferentes lojas, como Steam, Epic Games Store e Nuuvem, nas quais os consumidores podem adquirir jogos sem a necessidade de uma mídia física.

Entretanto, a disponibilidade de produtos em diferentes estabelecimentos virtuais não implica necessariamente uma uniformidade dos preços praticados. Brynjolfsson e Smith (2000), ao analisarem o comércio eletrônico, identificaram diferenças significativas entre os preços praticados por diferentes varejistas digitais, demonstrando que a comercialização pela internet não elimina a dispersão de preços.

Nesse contexto, os sistemas de comparação e monitoramento de preços constituem uma alternativa para a centralização de informações comerciais. Além de possibilitarem a comparação entre diferentes estabelecimentos, o armazenamento de informações históricas permite analisar as variações de preço de determinado produto ao longo do tempo.

### 2.2 PROGRAMAÇÃO ORIENTADA A OBJETOS

A programação orientada a objetos (POO) consiste em um paradigma de programação pautado na estruturação de sistemas por meio de objetos, ou seja, elementos com características (atributos) e comportamentos (métodos) próprios. No código, esses objetos são definidos a partir de classes, cuja estrutura estabelece os atributos e métodos que os caracterizam. De acordo com a Oracle (s.d.), entre os principais conceitos da programação orientada a objetos encontram-se o encapsulamento, a herança e o polimorfismo.

O encapsulamento consiste na proteção dos dados internos de um objeto, permitindo controlar o acesso e a modificação de seus atributos. A herança possibilita a definição de novos tipos a partir de estruturas existentes, favorecendo a reutilização de código. O polimorfismo, por sua vez, permite que objetos de diferentes tipos sejam manipulados por meio de uma abstração comum, apresentando comportamentos de acordo com suas respectivas implementações. Esses conceitos, quando empregados em conjunto, contribuem para a manutenção, a reutilização de código e a extensibilidade dos sistemas computacionais, especialmente daqueles compostos por diversas funcionalidades, como é o caso do Ocelot Games.

### 2.3 ENGENHARIA DE SOFTWARE E MODELAGEM UML

A engenharia de software compreende princípios, métodos e práticas que auxiliam no desenvolvimento e na manutenção organizada e eficiente de sistemas computacionais. Sua aplicação está presente, entre outros aspectos, nos processos de identificação de requisitos, planejamento das atividades e organização da implementação do software. Entre os recursos empregados na modelagem de sistemas encontra-se a UML (*Unified Modeling Language*), uma linguagem de modelagem padronizada pela Object Management Group (OMG, 2017), que possibilita representar diferentes aspectos estruturais e comportamentais de um sistema.

Os diagramas UML permitem analisar um mesmo sistema sob diferentes perspectivas. Enquanto os diagramas de classes representam sua estrutura e os relacionamentos entre seus componentes, os diagramas de casos de uso descrevem as funcionalidades disponibilizadas aos atores. Os diagramas de sequência representam as interações entre participantes ao longo do tempo, ao passo que os diagramas de atividades e de estados descrevem, respectivamente, os fluxos de execução e as possíveis mudanças de estado dos elementos modelados. Todos esses modelos contribuem, em maior ou menor grau, para a compreensão do funcionamento de um sistema e foram adotados no Ocelot Games de modo a estabelecer um equilíbrio entre a complexidade das representações e sua utilidade para a documentação do projeto.

### 2.4 BANCOS DE DADOS RELACIONAIS

Os bancos de dados relacionais constituem uma forma amplamente utilizada de organização e armazenamento de informações em sistemas computacionais, fundamentada no modelo relacional proposto por Codd (1970). Nesse modelo, os dados são organizados em relações, normalmente representadas por tabelas constituídas por linhas e colunas. O conceito de chaves é fundamental nesse modelo, pois permite estabelecer relacionamentos entre tabelas e associar informações armazenadas em diferentes estruturas. As chaves primárias permitem identificar individualmente os registros, enquanto as chaves estrangeiras contribuem para a manutenção da integridade referencial. Tal compreensão é fundamental não somente na área de banco de dados, mas também no desenvolvimento de aplicações orientadas a objetos que utilizam persistência relacional, uma vez que, em sistemas como o Ocelot Games, essas duas áreas de conhecimento se complementam diretamente.

Outro aspecto relevante na modelagem relacional é a normalização, processo que busca reduzir redundâncias desnecessárias e evitar inconsistências decorrentes das operações de inserção, atualização e exclusão de dados. A normalização é discutida com maior atenção em uma seção posterior deste artigo.

Além do armazenamento de informações, os sistemas gerenciadores de bancos de dados disponibilizam recursos que auxiliam na integridade, recuperação e manipulação dos registros. Entre esses recursos encontram-se as restrições de integridade (*constraints*), os índices, as visões (*views*), os gatilhos (*triggers*) e os procedimentos armazenados (*stored procedures*). Tais mecanismos permitem atribuir ao próprio banco de dados determinadas responsabilidades que poderiam ser implementadas na aplicação, além de contribuir para a organização das consultas, a integridade das informações e a otimização de determinadas operações. Esses aspectos tornam-se especialmente relevantes nas etapas de desenvolvimento em que a consistência dos dados e o desempenho do sistema passam a ser analisados com maior atenção.

## 3 MATERIAIS E MÉTODOS

### 3.1 METODOLOGIA DE DESENVOLVIMENTO E PLANEJAMENTO

Dentre as diversas possibilidades que poderiam ser utilizadas no desenvolvimento do Ocelot Games, destaca-se uma abordagem iterativa e incremental, sendo organizado em etapas que permitiram a implementação progressiva das funcionalidades do sistema. O grupo optou por essa abordagem, pois por se tratar de um projeto com muitas ideias iniciais, não somente o tempo de realização deveria ser analisado a fim de determinar o que ficaria na versão final, mas também a complexidade e viabilidade de implementação de certos elementos.

Em um primeiro momento, a proposta do sistema e os principais requisitos foram apontados. A seguir, as fontes externas necessárias para o funcionamento do sistema, notavelmente as APIs IGDB e IsThereAnyDeal, foram selecionadas com base em critérios de disponibilidade de valores em real, complexidade de implementação e diversidade de catálogo. A partir dessas definições iniciais, inicio-se a modelagem da base de dados e a estruturação da aplicação, com a montagem das classes básicas e o relacionamento entre elas. Dentre esses elementos, estavam as bases da pesquisa de jogos, consulta de ofertas, gerenciamento de usuários, listas de desejos e monitoramento de preços.

O planejamento das atividades considerou as relações de dependência entre os componentes do sistema. Dessa forma, determinadas funcionalidades somente puderam ser implementadas após a conclusão de estruturas fundamentais, como as entidades, os repositórios e os mecanismos de comunicação com as APIs externas. Desse modo, evitamos trabalhar em partes de código que seriam eventualmente descartadas por não se conectarem com o que já foi produzido até então.

O Quadro 1 apresenta as principais etapas que constituíram o desenvolvimento do projeto.

**Quadro 1: Etapas de desenvolvimento do Ocelot Games**

| Etapa | Atividades desenvolvidas |
|---|---|
| 1. Planejamento inicial | Definição da proposta, dos objetivos e dos requisitos do sistema. |
| 2. Modelagem inicial | Estruturação da arquitetura e elaboração do modelo de banco de dados. |
| 3. Estruturação da aplicação | Implementação das entidades, dos repositórios e dos componentes de configuração. |
| 4. Integração externa | Implementação da comunicação com as APIs IGDB e IsThereAnyDeal. |
| 5. Regras de negócio | Desenvolvimento dos serviços, controladores e mecanismos de monitoramento. |
| 6. Interfaces | Desenvolvimento das telas e dos mecanismos de interação com os usuários. |
| 7. Recursos complementares | Implementação dos mecanismos de segurança, histórico de preços e recursos administrativos do banco de dados. |
| 8. Testes e refinamentos | Identificação de falhas, correção de inconsistências e aperfeiçoamento das funcionalidades. |
| 9. Documentação técnica | Elaboração dos diagramas UML, do dicionário de dados e da documentação do código-fonte. |
| 10. Documentação acadêmica | Elaboração e organização do artigo no repositório do projeto. |

*Fonte: Os autores (2026).*

As etapas apresentadas não ocorreram de maneira estritamente sequencial, uma vez que a implementação de novas funcionalidades frequentemente exigiu a revisão de componentes desenvolvidos anteriormente. O planejamento foi, portanto, ajustado ao longo do projeto, considerando as dificuldades técnicas encontradas, os resultados dos testes e os requisitos estabelecidos pelas disciplinas envolvidas.
