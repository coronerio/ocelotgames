# Ocelot Games: Desenvolvimento de um Sistema de Monitoramento de Ofertas de Jogos Eletrônicos

<div align="right">

Felipe Schmitt¹  
Gabriel R. M. Corona¹  
Rafael Salles Tissian¹  
Thiago de Bortoli¹  
Thiago Stein¹  

Otilia Donato Barbosa²  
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

### RESUMO

A comercialização de jogos eletrônicos por meio de diferentes lojas digitais proporciona aos consumidores diversas possibilidades de aquisição, mas também dificulta a comparação das condições comerciais disponíveis. Diante desse cenário, este trabalho apresenta o desenvolvimento do Ocelot Games, um sistema web destinado à centralização de informações sobre jogos eletrônicos para computadores, à comparação de ofertas e ao monitoramento das variações de preços. O desenvolvimento adotou uma abordagem iterativa e incremental, utilizando a linguagem Java, o framework Spring Boot, o sistema gerenciador de banco de dados PostgreSQL e tecnologias web. A obtenção das informações ocorreu por meio da integração das APIs IGDB e IsThereAnyDeal, exigindo a elaboração de mecanismos de correspondência entre seus respectivos catálogos. Entre as funcionalidades implementadas, destacam-se a pesquisa de jogos, a apresentação de vitrines de ofertas, a comparação de preços, o gerenciamento de listas de desejos e o registro automatizado do histórico de preços. Os resultados dos testes realizados evidenciaram o funcionamento das operações avaliadas, embora tenham sido reconhecidas limitações relacionadas à dependência de serviços externos e à correspondência entre catálogos. O projeto possibilitou a integração prática dos conhecimentos adquiridos nas disciplinas de Programação II, Engenharia de Software I e Banco de Dados II, resultando em uma aplicação funcional voltada ao auxílio na tomada de decisão dos consumidores.

**Palavras-chave:** Jogos eletrônicos. Monitoramento de preços. Integração de APIs. Desenvolvimento de software. Banco de dados.

---

<sup>1</sup> Discentes do curso de Ciência da Computação da Universidade do Oeste de Santa Catarina (UNOESC), Campus de São Miguel do Oeste. Rua Oiapoc, 211, São Miguel do Oeste, SC.

<sup>2</sup> Docentes do curso de Ciência da Computação da Universidade do Oeste de Santa Catarina (UNOESC), Campus de São Miguel do Oeste. Rua Oiapoc, 211, São Miguel do Oeste, SC.

---

## SUMÁRIO

- [1 INTRODUÇÃO](#1-introdução)
- [2 REFERENCIAL TEÓRICO](#2-referencial-teórico)
  - [2.1 Comércio digital e mercado de jogos eletrônicos](#21-comércio-digital-e-mercado-de-jogos-eletrônicos)
  - [2.2 Programação orientada a objetos](#22-programação-orientada-a-objetos)
  - [2.3 Engenharia de software e modelagem UML](#23-engenharia-de-software-e-modelagem-uml)
  - [2.4 Bancos de dados relacionais](#24-bancos-de-dados-relacionais)
- [3 MATERIAIS E MÉTODOS](#3-materiais-e-métodos)
  - [3.1 Metodologia de desenvolvimento e planejamento](#31-metodologia-de-desenvolvimento-e-planejamento)
  - [3.2 Tecnologias utilizadas](#32-tecnologias-utilizadas)
  - [3.3 Arquitetura da aplicação](#33-arquitetura-da-aplicação)
  - [3.4 Integração com APIs externas](#34-integração-com-apis-externas)
  - [3.5 Versionamento e testes](#35-versionamento-e-testes)
- [4 RESULTADOS E DISCUSSÃO](#4-resultados-e-discussão)
  - [4.1 Descrição do modelo de negócio](#41-descrição-do-modelo-de-negócio)
  - [4.2 Funcionalidades e telas do sistema](#42-funcionalidades-e-telas-do-sistema)
    - [4.2.1 Página inicial e vitrines de ofertas](#421-página-inicial-e-vitrines-de-ofertas)
    - [4.2.2 Pesquisa de jogos](#422-pesquisa-de-jogos)
    - [4.2.3 Detalhes dos jogos e comparação de ofertas](#423-detalhes-dos-jogos-e-comparação-de-ofertas)
    - [4.2.4 Cadastro e autenticação de usuários](#424-cadastro-e-autenticação-de-usuários)
    - [4.2.5 Lista de desejos](#425-lista-de-desejos)
    - [4.2.6 Monitoramento e histórico de preços](#426-monitoramento-e-histórico-de-preços)
  - [4.3 Implementação dos conceitos de POO](#43-implementação-dos-conceitos-de-poo)
    - [4.3.1 Encapsulamento](#431-encapsulamento)
    - [4.3.2 Herança](#432-herança)
    - [4.3.3 Polimorfismo](#433-polimorfismo)
    - [4.3.4 Considerações sobre a aplicação da POO](#434-considerações-sobre-a-aplicação-da-poo)
  - [4.4 Modelagem UML](#44-modelagem-uml)
    - [4.4.1 Diagrama de casos de uso](#441-diagrama-de-casos-de-uso)
    - [4.4.2 Diagramas de sequência](#442-diagramas-de-sequência)
    - [4.4.3 Diagramas de atividades](#443-diagramas-de-atividades)
    - [4.4.4 Diagramas de estados](#444-diagramas-de-estados)
    - [4.4.5 Diagramas de classes](#445-diagramas-de-classes)
      - [4.4.5.1 Entidades de domínio](#4451-entidades-de-domínio)
      - [4.4.5.2 Pesquisa, correspondência e detalhes de jogos](#4452-pesquisa-correspondência-e-detalhes-de-jogos)
      - [4.4.5.3 Ofertas, vitrines e lojas](#4453-ofertas-vitrines-e-lojas)
      - [4.4.5.4 Lista de desejos](#4454-lista-de-desejos)
      - [4.4.5.5 Monitoramento e histórico de preços](#4455-monitoramento-e-histórico-de-preços)
      - [4.4.5.6 Usuários, autenticação e segurança](#4456-usuários-autenticação-e-segurança)
      - [4.4.5.7 Configurações e backup](#4457-configurações-e-backup)
      - [4.4.5.8 Objetos de transferência de dados](#4458-objetos-de-transferência-de-dados)
  - [4.5 Banco de dados](#45-banco-de-dados)
    - [4.5.1 Modelo lógico relacional e normalização](#451-modelo-lógico-relacional-e-normalização)
    - [4.5.2 Dicionário de dados](#452-dicionário-de-dados)
    - [4.5.3 Scripts de criação e restrições de integridade](#453-scripts-de-criação-e-restrições-de-integridade)
    - [4.5.4 Índices](#454-índices)
    - [4.5.5 Views e consultas dos relatórios](#455-views-e-consultas-dos-relatórios)
      - [4.5.5.1 Relatório das melhores ofertas](#4551-relatório-das-melhores-ofertas)
      - [4.5.5.2 Relatório dos jogos mais monitorados](#4552-relatório-dos-jogos-mais-monitorados)
      - [4.5.5.3 Relatório de análise do histórico de preços](#4553-relatório-de-análise-do-histórico-de-preços)
    - [4.5.6 Gatilhos (triggers)](#456-gatilhos-triggers)
      - [4.5.6.1 Validação das ofertas](#4561-validação-das-ofertas)
      - [4.5.6.2 Registro do histórico de preços](#4562-registro-do-histórico-de-preços)
    - [4.5.7 Procedimentos armazenados](#457-procedimentos-armazenados)
      - [4.5.7.1 Desativação de ofertas desatualizadas](#4571-desativação-de-ofertas-desatualizadas)
      - [4.5.7.2 Desativação de ofertas de jogos não monitorados](#4572-desativação-de-ofertas-de-jogos-não-monitorados)
    - [4.5.8 Políticas de acesso](#458-políticas-de-acesso)
    - [4.5.9 Backup e restauração](#459-backup-e-restauração)
      - [4.5.9.1 Procedimento de restauração](#4591-procedimento-de-restauração)
  - [4.6 Documentação do código-fonte](#46-documentação-do-código-fonte)
  - [4.7 Validação e resultados dos testes](#47-validação-e-resultados-dos-testes)
- [5 CONCLUSÃO](#5-conclusão)
- [ABSTRACT](#abstract)
- [REFERÊNCIAS](#referências)

---

## 1 INTRODUÇÃO

A distribuição digital de jogos eletrônicos revolucionou a maneira como os consumidores adquirem e acessam seus jogos. A criação de múltiplos estabelecimentos digitais não só ampliou as possibilidades de escolha e compra, como também proporcionou maior diversidade de preços e promoções, especialmente no mercado de jogos para computadores pessoais. Ao passo que o crescente número de lojas digitais proporciona maior competitividade, esse fenômeno também pode dificultar a identificação das ofertas mais vantajosas, uma vez que elas se encontram dispersas entre diferentes estabelecimentos, enquanto o consumidor pode concentrar suas pesquisas em uma única loja de sua preferência.

Diante dessa problemática, justifica-se o desenvolvimento de uma solução computacional capaz de centralizar informações sobre jogos eletrônicos e suas respectivas ofertas, facilitando a comparação de preços e o acompanhamento de suas variações. A disponibilização dessas informações em um único ambiente busca reduzir o esforço necessário para a pesquisa de produtos e contribuir para decisões de compra mais fundamentadas.

É nesse contexto que foi desenvolvido o Ocelot Games, um sistema web destinado à pesquisa, comparação, monitoramento e, sobretudo, centralização de ofertas de jogos eletrônicos, permitindo a análise não somente dos preços atuais, mas também de suas variações ao longo do tempo. A aplicação integra diferentes fontes externas de informação por meio das APIs IGDB e IsThereAnyDeal, permitindo consultar características dos jogos, visualizar ofertas disponibilizadas por diferentes lojas digitais, organizar listas de desejos e acompanhar o histórico de preços dos jogos monitorados.

O desenvolvimento do sistema utilizou conhecimentos adquiridos nas disciplinas de Programação II, Engenharia de Software I e Banco de Dados II, empregando conceitos de programação orientada a objetos, integração com interfaces de programação de aplicações (APIs), modelagem de software, persistência de dados e automatização de processos. Assim sendo, o projeto possibilita a aplicação conjunta dos conhecimentos teóricos e práticos dessas disciplinas no desenvolvimento de uma solução computacional voltada às necessidades dos consumidores de jogos eletrônicos.

## 2 REFERENCIAL TEÓRICO

### 2.1 COMÉRCIO DIGITAL E MERCADO DE JOGOS ELETRÔNICOS

A expansão do acesso à internet e o desenvolvimento das tecnologias de distribuição digital modificaram a estrutura comercial da indústria de jogos eletrônicos. Segundo Kelly *et al.* (2021), a comercialização de jogos por meios digitais reduziu a dependência da distribuição física e transformou as relações entre desenvolvedores, distribuidores e consumidores. No mercado de jogos para computadores pessoais, a distribuição digital possibilitou o surgimento de diferentes lojas, como Steam, Epic Games Store e Nuuvem, nas quais os consumidores podem adquirir jogos sem a necessidade de uma mídia física.

Entretanto, a disponibilidade de produtos em diferentes estabelecimentos virtuais não implica necessariamente uma uniformidade dos preços praticados. Brynjolfsson e Smith (2000), ao analisarem o comércio eletrônico, identificaram diferenças significativas entre os preços praticados por diferentes varejistas digitais, demonstrando que a comercialização pela internet não elimina a dispersão de preços.

Nesse contexto, os sistemas de comparação e monitoramento de preços constituem uma alternativa para a centralização de informações comerciais. Além de possibilitarem a comparação entre diferentes estabelecimentos, o armazenamento de informações históricas permite analisar as variações de preço de determinado produto ao longo do tempo.

### 2.2 PROGRAMAÇÃO ORIENTADA A OBJETOS

A programação orientada a objetos (POO) consiste em um paradigma de programação pautado na estruturação de sistemas por meio de objetos, ou seja, elementos com características (atributos) e comportamentos (métodos) próprios. No código, esses objetos são definidos a partir de classes, cuja estrutura estabelece os atributos e métodos que os caracterizam. De acordo com Gosling e McGilton (1996), entre os principais conceitos da programação orientada a objetos encontram-se o encapsulamento, a herança e o polimorfismo.

O encapsulamento consiste na proteção dos dados internos de um objeto, permitindo controlar o acesso e a modificação de seus atributos. A herança possibilita a definição de novos tipos a partir de estruturas existentes, favorecendo a reutilização de código. O polimorfismo, por sua vez, permite que objetos de diferentes tipos sejam manipulados por meio de uma abstração comum, apresentando comportamentos de acordo com suas respectivas implementações. Esses conceitos, quando empregados em conjunto, contribuem para a manutenção, a reutilização de código e a extensibilidade dos sistemas computacionais, especialmente daqueles compostos por diversas funcionalidades, como é o caso do Ocelot Games.

### 2.3 ENGENHARIA DE SOFTWARE E MODELAGEM UML

A engenharia de software compreende princípios, métodos e práticas que auxiliam no desenvolvimento e na manutenção organizada e eficiente de sistemas computacionais. Sua aplicação está presente, entre outros aspectos, nos processos de identificação de requisitos, planejamento das atividades e organização da implementação do software. Entre os recursos empregados na modelagem de sistemas encontra-se a UML (*Unified Modeling Language*), uma linguagem de modelagem padronizada pela Object Management Group (OMG, 2017), que possibilita representar diferentes aspectos estruturais e comportamentais de um sistema.

Os diagramas UML permitem analisar um mesmo sistema sob diferentes perspectivas. Enquanto os diagramas de classes representam sua estrutura e os relacionamentos entre seus componentes, os diagramas de casos de uso descrevem as funcionalidades disponibilizadas aos atores. Os diagramas de sequência representam as interações entre participantes ao longo do tempo, ao passo que os diagramas de atividades e de estados descrevem, respectivamente, os fluxos de execução e as possíveis mudanças de estado dos elementos modelados. Todos esses modelos contribuem, em maior ou menor grau, para a compreensão do funcionamento de um sistema e foram adotados no Ocelot Games de modo a estabelecer um equilíbrio entre a complexidade das representações e sua utilidade para a documentação do projeto.

### 2.4 BANCOS DE DADOS RELACIONAIS

Os bancos de dados relacionais constituem uma forma amplamente utilizada de organização e armazenamento de informações em sistemas computacionais, fundamentada no modelo relacional proposto por Codd (1970). Nesse modelo, os dados são organizados em relações, normalmente representadas por tabelas constituídas por linhas e colunas. O conceito de chaves é fundamental nesse modelo, pois permite estabelecer relacionamentos entre tabelas e associar informações armazenadas em diferentes estruturas. As chaves primárias permitem identificar individualmente os registros, enquanto as chaves estrangeiras contribuem para a manutenção da integridade referencial. Tal compreensão é fundamental não somente na área de banco de dados, mas também no desenvolvimento de aplicações orientadas a objetos que utilizam persistência relacional, uma vez que, em sistemas como o Ocelot Games, essas duas áreas de conhecimento se complementam diretamente.

Outro aspecto relevante na modelagem relacional é a normalização, processo que busca reduzir redundâncias desnecessárias e evitar inconsistências decorrentes das operações de inserção, atualização e exclusão de dados. A normalização é discutida com maior atenção em uma seção posterior deste artigo.

Conforme a documentação do PostgreSQL Global Development Group (2026), os sistemas gerenciadores de bancos de dados disponibilizam, além do armazenamento de informações, recursos que auxiliam na integridade, recuperação e manipulação dos registros. Entre esses recursos encontram-se as restrições de integridade (*constraints*), os índices, as visões (*views*), os gatilhos (*triggers*) e os procedimentos armazenados (*stored procedures*). Tais mecanismos permitem atribuir ao próprio banco de dados determinadas responsabilidades que poderiam ser implementadas na aplicação, além de contribuir para a organização das consultas, a integridade das informações e a otimização de determinadas operações. Esses aspectos tornam-se especialmente relevantes nas etapas de desenvolvimento em que a consistência dos dados e o desempenho do sistema passam a ser analisados com maior atenção.

## 3 MATERIAIS E MÉTODOS

### 3.1 METODOLOGIA DE DESENVOLVIMENTO E PLANEJAMENTO

Dentre as diversas abordagens que poderiam ser utilizadas no desenvolvimento do Ocelot Games, optou-se pela abordagem iterativa e incremental, organizando o desenvolvimento em etapas que permitiram a implementação progressiva das funcionalidades do sistema. Por se tratar de um projeto com muitas ideias iniciais, foi necessário considerar não somente o tempo disponível para sua realização, mas também a complexidade e a viabilidade de implementação de determinados elementos, a fim de definir quais funcionalidades integrariam a versão final.

Em um primeiro momento, foram definidos a proposta do sistema e seus principais requisitos. A seguir, as fontes externas necessárias para seu funcionamento, especialmente as APIs IGDB e IsThereAnyDeal, foram selecionadas considerando critérios como a disponibilidade de informações comerciais em reais, a complexidade de implementação e a diversidade dos catálogos. A partir dessas definições iniciais, iniciou-se a modelagem da base de dados e a estruturação da aplicação, com a implementação das classes fundamentais e dos relacionamentos entre elas. Dentre esses elementos, estavam as bases das funcionalidades de pesquisa de jogos, consulta de ofertas, gerenciamento de usuários, listas de desejos e monitoramento de preços.

O planejamento das atividades considerou as relações de dependência entre os componentes do sistema. Dessa forma, determinadas funcionalidades somente puderam ser implementadas após a conclusão de estruturas fundamentais, como as entidades, os repositórios e os mecanismos de comunicação com as APIs externas. Com isso, buscou-se evitar o desenvolvimento prematuro de componentes que poderiam se tornar incompatíveis com as estruturas existentes ou exigir reformulações significativas.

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

*Fonte: Elaborado pelos autores (2026).*

As etapas apresentadas não ocorreram de maneira estritamente sequencial, uma vez que a implementação de novas funcionalidades frequentemente exigiu a revisão de componentes desenvolvidos anteriormente. O planejamento foi, portanto, ajustado ao longo do projeto, considerando as dificuldades técnicas encontradas, os resultados dos testes e os requisitos estabelecidos pelas disciplinas envolvidas.

### 3.2 TECNOLOGIAS UTILIZADAS

A seleção das tecnologias empregadas no Ocelot Games levou em consideração os conteúdos estudados nas três disciplinas envolvidas ao longo do semestre, assim como as necessidades específicas do sistema. Para o desenvolvimento do *back-end*, utilizou-se a linguagem Java, em sua versão 21, juntamente com o *framework* Spring Boot. Isso possibilitou não somente colocar em prática conhecimentos abordados ao longo do semestre, mas também aprofundá-los mediante a integração de componentes com responsabilidades distintas e a implementação de mecanismos de persistência e comunicação entre sistemas. O *front-end* foi desenvolvido utilizando HTML, CSS e JavaScript, tecnologias responsáveis, respectivamente, pela estruturação das páginas, pela apresentação visual dos elementos e pela implementação dos comportamentos interativos das interfaces.

Para o armazenamento de informações, foi utilizado o PostgreSQL, sistema gerenciador de banco de dados estudado na disciplina de Banco de Dados II. A comunicação entre a aplicação Java e o banco de dados ocorreu por meio da Jakarta Persistence API (JPA), sendo o Hibernate utilizado como mecanismo de mapeamento objeto-relacional.

O Visual Paradigm Online foi utilizado na elaboração dos diagramas UML. Na elaboração dos diagramas de classes, recorreu-se também ao auxílio de ferramentas de inteligência artificial, sob supervisão e revisão dos integrantes do grupo, considerando a quantidade de classes, atributos, métodos e relacionamentos presentes na aplicação, muitos dos quais foram acrescentados ou modificados ao longo do desenvolvimento iterativo.

O Quadro 2 apresenta as principais tecnologias e ferramentas utilizadas durante o desenvolvimento.

**Quadro 2: Tecnologias e ferramentas utilizadas no projeto**

| Tecnologia ou ferramenta | Finalidade |
|---|---|
| Java 21 | Desenvolvimento da lógica da aplicação. |
| Spring Boot 4.1.2 | Estruturação e execução da aplicação web. |
| Spring Web MVC | Implementação dos controladores e disponibilização dos recursos da aplicação. |
| Spring Data JPA | Abstração das operações de persistência de dados. |
| Hibernate | Mapeamento objeto-relacional. |
| Spring Security | Implementação dos mecanismos de autenticação e segurança. |
| PostgreSQL | Armazenamento e gerenciamento dos dados relacionais. |
| HTML | Estruturação das interfaces. |
| CSS | Estilização das interfaces. |
| JavaScript | Interatividade e comunicação das interfaces com o servidor. |
| Apache Maven | Gerenciamento de dependências e construção da aplicação. |
| JUnit 5 | Implementação e execução de testes automatizados. |
| Mockito | Simulação de dependências durante os testes. |
| Eclipse IDE | Ambiente de desenvolvimento da aplicação Java. |
| DBeaver | Administração e modelagem do banco de dados. |
| Visual Paradigm Online | Elaboração dos diagramas UML. |
| Git | Controle de versões do projeto. |
| GitHub | Hospedagem do repositório e disponibilização da documentação. |
| IGDB API | Consulta de informações sobre jogos eletrônicos. |
| IsThereAnyDeal API | Consulta de preços, ofertas e informações sobre lojas digitais. |

*Fonte: Elaborado pelos autores (2026).*

A utilização conjunta dessas tecnologias permitiu estabelecer uma estrutura de desenvolvimento que contempla desde a apresentação das informações aos usuários até o processamento das regras de negócio, a comunicação com serviços externos e a persistência dos dados.

### 3.3 ARQUITETURA DA APLICAÇÃO

A arquitetura do Ocelot Games foi desenvolvida em camadas, seguindo práticas de organização de aplicações que utilizam o Spring Boot, com o objetivo de estabelecer uma separação clara entre as responsabilidades dos componentes que constituem o sistema. O grupo buscou manter essa organização à medida que novas funcionalidades foram implementadas, facilitando não somente a documentação e a manutenção do sistema, mas também a compreensão das responsabilidades de cada elemento.

A camada de apresentação é constituída pelas interfaces desenvolvidas em HTML, CSS e JavaScript, responsáveis pela interação com o usuário e pelo envio de requisições ao servidor.

No *back-end*, os controladores (*controllers*) são responsáveis por receber as requisições e encaminhá-las aos serviços correspondentes. Os serviços (*services*), por sua vez, concentram as principais regras de negócio da aplicação, incluindo o processamento das informações recebidas, a validação dos dados e a execução das operações solicitadas.

A comunicação com as APIs externas é realizada por componentes denominados *providers*, responsáveis por estabelecer a comunicação com os serviços externos e disponibilizar as informações obtidas aos demais componentes da aplicação. A camada de persistência é constituída pelas entidades e pelos repositórios (*repositories*). As entidades representam os elementos do domínio que necessitam de armazenamento, enquanto os repositórios disponibilizam operações de consulta, inserção, atualização e exclusão de registros no banco de dados.

Além dessas estruturas principais, um levantamento realizado pelo grupo antes da implementação do projeto indicou a relevância dos objetos de transferência de dados, denominados DTOs (*Data Transfer Objects*), para a organização das informações transmitidas entre os componentes da aplicação. O principal fator que motivou sua utilização foi a necessidade de manipular informações provenientes da pesquisa de jogos que ainda não estivessem cadastrados no banco de dados, sem exigir a persistência imediata dessas informações.

O sistema também dispõe de componentes de configuração e agendamento de tarefas, responsáveis por estabelecer aspectos relacionados à segurança, à comunicação externa e à execução automatizada de processos, como o monitoramento de preços e a atualização das vitrines de ofertas.

O Quadro 3 apresenta a organização dos principais pacotes da aplicação.

**Quadro 3: Organização dos pacotes da aplicação**

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebimento de requisições e disponibilização dos recursos da aplicação. |
| `service` | Implementação das regras de negócio. |
| `provider` | Comunicação com as APIs externas. |
| `repository` | Operações de persistência e consulta ao banco de dados. |
| `model` | Representação das entidades do domínio. |
| `dto` | Organização e transferência de informações. |
| `config` | Configuração dos componentes e mecanismos da aplicação. |
| `scheduler` | Agendamento e execução automatizada de tarefas. |

*Fonte: Elaborado pelos autores (2026).*

A divisão das responsabilidades entre esses componentes contribui para a redução do acoplamento entre diferentes partes do sistema, favorecendo a organização, a realização de testes e a manutenção das funcionalidades implementadas.

### 3.4 INTEGRAÇÃO COM APIs EXTERNAS

Uma das principais características do Ocelot Games consiste na integração de informações provenientes de diferentes serviços externos. Para viabilizar suas funcionalidades, foram utilizadas duas APIs: a IGDB (*Internet Game Database*) e a IsThereAnyDeal (ITAD).

A IGDB é utilizada como fonte de informações relacionadas às características dos jogos eletrônicos. Por meio dessa API, a aplicação obtém dados como nome, descrição, imagem de capa, data de lançamento e avaliações. O acesso ao serviço ocorre mediante autenticação utilizando os mecanismos disponibilizados pela Twitch (IGDB, [20--]). A API IsThereAnyDeal é responsável pelo fornecimento das informações comerciais utilizadas pelo sistema, incluindo preços atuais, preços originais, percentuais de desconto, lojas responsáveis pela comercialização dos jogos e endereços eletrônicos das ofertas (IsThereAnyDeal, [20--]).
A escolha das APIs constituiu uma das etapas mais decisivas do projeto. Durante o levantamento realizado pelo grupo, foram identificadas APIs que possibilitariam a inclusão de jogos destinados a consoles. Entretanto, essas alternativas não foram adotadas por disponibilizarem informações comerciais em dólares, sem contemplar adequadamente os preços praticados no mercado brasileiro.

Considerando a existência de políticas de precificação regional na indústria de jogos eletrônicos, a simples conversão monetária com base na cotação vigente não representaria necessariamente os valores efetivamente praticados no Brasil. Além disso, dentre as alternativas analisadas pelo grupo, não foi identificada uma API de uso gratuito que reunisse satisfatoriamente as informações comerciais e descritivas necessárias ao funcionamento do sistema, incluindo ofertas, descrições e imagens dos jogos. Esses fatores fundamentaram a decisão de integrar duas APIs distintas, apesar do aumento da complexidade de implementação.

Considerando que as duas APIs possuem estruturas e identificadores próprios, foi necessário desenvolver mecanismos de correspondência entre os jogos retornados por cada serviço. Essa correspondência constitui uma etapa importante do processamento das informações, uma vez que permite associar as características de determinado jogo às suas respectivas ofertas, apesar de os dados serem provenientes de fontes distintas.

O sistema foi delimitado ao mercado de jogos eletrônicos para computadores pessoais, considerando ofertas disponibilizadas para consumidores brasileiros e apresentadas em reais (BRL). Jogos gratuitos não fazem parte do escopo estabelecido para o monitoramento de ofertas, embora possam ser encontrados por meio do mecanismo de pesquisa da versão atual do sistema.

As informações obtidas externamente são processadas conforme as regras de negócio da aplicação. Determinados dados são armazenados no banco de dados, especialmente aqueles relacionados aos jogos monitorados, às ofertas e aos registros históricos necessários para o acompanhamento das variações de preços.

A integração entre essas fontes permite complementar as informações disponibilizadas individualmente por cada API, constituindo a base para as funcionalidades de pesquisa, comparação e monitoramento oferecidas pelo Ocelot Games.

### 3.5 VERSIONAMENTO E TESTES

Durante o desenvolvimento do Ocelot Games, utilizou-se o Git como ferramenta de controle de versões e o GitHub como plataforma de hospedagem do repositório. A utilização dessas ferramentas possibilitou o registro das alterações realizadas no código-fonte e nos documentos que constituem o projeto, permitindo acompanhar sua evolução ao longo do desenvolvimento.

O repositório reúne, além do código-fonte da aplicação, os scripts SQL responsáveis pela estruturação e configuração do banco de dados, os diagramas UML, o modelo lógico relacional, o dicionário de dados e a documentação acadêmica do projeto.

Para auxiliar na verificação do funcionamento dos componentes da aplicação, foram implementados testes automatizados utilizando JUnit 5 e Mockito. Buscou-se abranger diferentes componentes e funcionalidades do sistema, considerando a diversidade de responsabilidades presentes na aplicação. Os testes facilitaram a detecção de erros e regressões decorrentes das frequentes alterações realizadas nas classes ao longo do desenvolvimento.

A utilização do Mockito possibilitou simular o comportamento de determinadas dependências, permitindo avaliar componentes de maneira isolada, sem exigir que todas as estruturas da aplicação ou serviços externos estivessem disponíveis durante a execução dos testes unitários.

Além dos testes automatizados, foram realizadas verificações manuais das funcionalidades por meio da execução da aplicação e da observação das informações retornadas pelo sistema. Esse processo possibilitou identificar inconsistências relacionadas à comunicação com as APIs externas, à persistência das informações e ao comportamento das funcionalidades disponibilizadas aos usuários.

Os testes e as verificações ocorreram ao longo do desenvolvimento, contribuindo para o refinamento das regras de negócio e para a identificação de problemas que exigiram a revisão de componentes previamente implementados.

## 4 RESULTADOS E DISCUSSÃO

O desenvolvimento do Ocelot Games resultou em uma aplicação web voltada à centralização de informações e ofertas de jogos eletrônicos, reunindo funcionalidades relacionadas à pesquisa de produtos, comparação de preços, gerenciamento de listas de desejos e monitoramento automatizado. Nesta seção, são apresentados os resultados obtidos durante a implementação do sistema, considerando seus aspectos funcionais, estruturais e técnicos, bem como os requisitos estabelecidos pelas disciplinas envolvidas.

### 4.1 DESCRIÇÃO DO MODELO DE NEGÓCIO

O Ocelot Games não atua diretamente na comercialização dos produtos apresentados no sistema, mas como um intermediário informacional entre os consumidores e os estabelecimentos responsáveis por sua comercialização. Busca-se favorecer a comparação entre as ofertas disponibilizadas por diferentes lojas digitais, contribuindo para ampliar a visibilidade daquelas menos conhecidas pelos consumidores e estimular a concorrência entre os estabelecimentos.

A proposta geral baseia-se na centralização de ofertas de jogos eletrônicos comercializados por diferentes lojas digitais, facilitando o acesso dos consumidores às informações necessárias para a tomada de decisões de compra. O público-alvo é constituído principalmente por consumidores brasileiros de jogos eletrônicos para computadores pessoais que desejam comparar preços, identificar oportunidades de compra e acompanhar as variações de preço de produtos de seu interesse.

Uma das características centrais do modelo de negócio consiste na possibilidade de consultar informações sobre jogos e suas respectivas ofertas sem a necessidade de realizar um cadastro no sistema. Entretanto, para utilizar os recursos de gerenciamento da lista de desejos, é necessário possuir uma conta e estar autenticado na aplicação.

A lista de desejos possui uma finalidade que vai além da simples organização dos interesses do consumidor. Sua implementação também foi planejada para evitar o armazenamento de grandes volumes de dados relacionados a produtos pelos quais não existe interesse manifestado pelos usuários. A inclusão de determinado jogo nessa lista estabelece sua participação no processo automatizado de monitoramento de preços. Dessa forma, o sistema direciona seus recursos de monitoramento aos produtos pelos quais existe interesse manifestado por pelo menos um usuário.

As consultas automatizadas são realizadas por jogo monitorado, independentemente da quantidade de usuários que o possuem em suas listas de desejos, enquanto os registros históricos são armazenados individualmente para cada oferta. Essa organização permite que as informações históricas sejam compartilhadas entre os consumidores interessados no mesmo produto, evitando consultas externas repetidas e armazenamentos redundantes.

O Quadro 4 apresenta os principais elementos que caracterizam o modelo de negócio do Ocelot Games.

**Quadro 4: Caracterização do modelo de negócio do Ocelot Games**

| Elemento | Descrição |
|---|---|
| Proposta de valor | Centralização, comparação e monitoramento de ofertas de jogos eletrônicos. |
| Público-alvo | Consumidores brasileiros de jogos para computadores pessoais. |
| Canal de acesso | Aplicação web. |
| Recursos principais | Pesquisa de jogos, vitrines de ofertas, comparação de preços, lista de desejos e histórico de preços. |
| Fontes de informação | APIs IGDB e IsThereAnyDeal. |
| Infraestrutura | Aplicação Java desenvolvida com Spring Boot e banco de dados PostgreSQL. |
| Atividade principal | Obtenção, processamento, organização e monitoramento de informações comerciais sobre jogos eletrônicos. |
| Comercialização | Realizada externamente pelas respectivas lojas digitais. |
| Receita | Não foi implementado um mecanismo de monetização na versão desenvolvida. |

*Fonte: Elaborado pelos autores (2026).*

A partir da proposta estabelecida, foram definidas regras de negócio responsáveis por delimitar o comportamento do sistema e orientar a implementação de suas funcionalidades. As principais regras são apresentadas no Quadro 5.

**Quadro 5: Principais regras de negócio do Ocelot Games**

| Identificador | Regra de negócio |
|---|---|
| RN01 | O sistema é direcionado ao mercado de jogos eletrônicos para computadores pessoais. |
| RN02 | As ofertas apresentadas devem possuir valores em reais (BRL). |
| RN03 | A pesquisa de jogos e a consulta de ofertas podem ser realizadas sem autenticação. |
| RN04 | O gerenciamento da lista de desejos exige que o usuário esteja autenticado. |
| RN05 | Um usuário não pode adicionar o mesmo jogo mais de uma vez à sua lista de desejos. |
| RN06 | Um jogo participa do monitoramento automatizado enquanto estiver presente na lista de desejos de pelo menos um usuário. |
| RN07 | O monitoramento de um jogo é compartilhado entre todos os usuários interessados nele. |
| RN08 | As alterações relevantes nos preços das ofertas monitoradas devem ser registradas em seu histórico. |
| RN09 | A indisponibilidade de uma oferta não deve implicar a exclusão de seu histórico de preços. |
| RN10 | As transações comerciais são realizadas nas lojas responsáveis pelas ofertas, e não no Ocelot Games. |
| RN11 | Jogos gratuitos não constituem o foco do monitoramento de ofertas do sistema. |

*Fonte: Elaborado pelos autores (2026).*

As regras estabelecidas orientaram tanto a implementação das funcionalidades quanto a estruturação do banco de dados, especialmente no que diz respeito aos relacionamentos entre usuários, jogos, listas de desejos, ofertas e registros históricos.

### 4.2 FUNCIONALIDADES E TELAS DO SISTEMA

As interfaces do Ocelot Games foram desenvolvidas buscando estabelecer uma identidade visual consistente e facilitar o acesso às principais funcionalidades da aplicação. Para isso, adotou-se uma composição predominantemente escura, com elementos em tonalidades de laranja destinados a destacar informações relevantes e recursos de interação.

As funcionalidades são apresentadas a seguir, considerando as interfaces desenvolvidas e suas respectivas contribuições para o modelo de negócio estabelecido.

#### 4.2.1 Página inicial e vitrines de ofertas

A página inicial constitui o primeiro contato do usuário com o Ocelot Games, apresentando a proposta do sistema e disponibilizando recursos de pesquisa, navegação, consulta de ofertas e autenticação.

Conforme apresentado na Figura 1, o usuário pode iniciar a pesquisa de jogos ou explorar as ofertas disponibilizadas pelo sistema sem a necessidade de possuir uma conta cadastrada.

**Figura 1: Página inicial do Ocelot Games**

![Página inicial do Ocelot Games](docs/telas/01-pagina-inicial.png)

*Fonte: Elaborado pelos autores (2026).*

As vitrines de ofertas constituem um dos principais recursos da página inicial. Sua finalidade consiste em apresentar oportunidades de compra organizadas segundo diferentes critérios, permitindo que o usuário encontre jogos de seu interesse mesmo sem realizar uma pesquisa específica.

Entre os critérios utilizados para a organização das vitrines encontram-se a economia proporcionada pelas ofertas, a data de lançamento dos jogos, sua popularidade e os estabelecimentos responsáveis pela comercialização.

A Figura 2 apresenta a vitrine de lançamentos em promoção, destinada à exibição de ofertas de jogos lançados nos últimos 365 dias.

**Figura 2: Vitrine de lançamentos em promoção**

![Vitrine de lançamentos em promoção](docs/telas/02-vitrines-ofertas.png)

*Fonte: Elaborado pelos autores (2026).*

Cada oferta apresenta informações como o nome do jogo, sua imagem de capa, a loja responsável pela comercialização, o preço original, o preço promocional, o percentual de desconto e a economia proporcionada em reais.

Além disso, são disponibilizadas opções para adicionar o jogo à lista de desejos, mediante autenticação, ou acessar diretamente a página da oferta na respectiva loja.

A organização das vitrines considera a economia absoluta proporcionada pelas ofertas, em vez de utilizar exclusivamente o percentual de desconto como critério de classificação. Essa decisão permite destacar ofertas que representam reduções monetárias mais expressivas para o consumidor.

#### 4.2.2 Pesquisa de jogos

O mecanismo de pesquisa permite localizar jogos eletrônicos a partir dos termos informados pelo usuário. Diferentemente de uma consulta restrita aos registros armazenados no banco de dados, a pesquisa utiliza informações provenientes das APIs externas, ampliando a quantidade de produtos que podem ser encontrados sem exigir seu cadastramento prévio na aplicação.

Durante o processamento da pesquisa, são realizadas verificações destinadas a identificar correspondências entre os jogos retornados pela IGDB e aqueles disponíveis na IsThereAnyDeal.

A Figura 3 apresenta os resultados obtidos a partir de uma pesquisa pelo termo "Resident Evil".

**Figura 3: Interface de pesquisa de jogos**

![Resultados da pesquisa de jogos](docs/telas/03-pesquisa-jogos.png)

*Fonte: Elaborado pelos autores (2026).*

A interface apresenta o nome, a imagem de capa e a data de lançamento dos jogos encontrados, além de disponibilizar opções para consultar suas ofertas e adicioná-los à lista de desejos.

Uma particularidade dessa funcionalidade consiste na apresentação progressiva dos resultados. Enquanto as correspondências inicialmente identificadas são disponibilizadas ao usuário, o sistema realiza verificações complementares sobre os demais jogos encontrados. O progresso desse processamento é apresentado na própria interface.

Essa abordagem foi adotada com o objetivo de reduzir o tempo de espera pela apresentação dos primeiros resultados, evitando que o usuário necessite aguardar a conclusão de todas as verificações para iniciar sua interação com o sistema.

#### 4.2.3 Detalhes dos jogos e comparação de ofertas

Ao selecionar um jogo, o usuário pode acessar uma interface que reúne suas informações descritivas e comerciais. Essa interface é apresentada em uma janela sobreposta à página atual, possibilitando a consulta das informações sem exigir o redirecionamento para uma nova página.

A Figura 4 apresenta a interface de detalhes do jogo Dark Souls III.

**Figura 4: Interface de detalhes de um jogo**

![Detalhes do jogo Dark Souls III](docs/telas/04-detalhes-jogo.png)

*Fonte: Elaborado pelos autores (2026).*

As informações descritivas são obtidas por meio da IGDB e incluem o nome do jogo, a imagem de capa, a descrição, a data de lançamento, a avaliação e a quantidade de avaliações registradas na plataforma.

A interface também apresenta a situação de monitoramento do jogo e disponibiliza a possibilidade de adicioná-lo à lista de desejos, desde que o usuário esteja autenticado.

As informações comerciais são apresentadas na mesma janela, conforme demonstrado na Figura 5.

**Figura 5: Comparação de ofertas entre diferentes lojas digitais**

![Comparação de ofertas do jogo Dark Souls III](docs/telas/05-comparacao-ofertas.png)

*Fonte: Elaborado pelos autores (2026).*

As ofertas são organizadas de acordo com a economia absoluta proporcionada, apresentando o preço original, o preço atual, o percentual de desconto e o valor correspondente à redução do preço.

É importante destacar que a maior economia absoluta não implica necessariamente o menor preço final. Por esse motivo, a interface disponibiliza as diferentes informações comerciais simultaneamente, permitindo que o próprio consumidor determine qual oferta considera mais vantajosa.

Caso o usuário tenha interesse em adquirir determinado jogo, poderá acessar o endereço eletrônico da oferta por meio da opção "Ver na loja". A aquisição do produto ocorre externamente ao Ocelot Games, no estabelecimento responsável pela comercialização.

#### 4.2.4 Cadastro e autenticação de usuários

Embora as principais funcionalidades de consulta possam ser utilizadas por visitantes, determinados recursos do Ocelot Games exigem a identificação do usuário. Para essa finalidade, foram implementados mecanismos de cadastro e autenticação.

A Figura 6 apresenta a interface disponibilizada na página inicial para acesso a uma conta existente ou realização de um novo cadastro.

**Figura 6: Interface de acesso e opção de cadastro**

![Interface de autenticação e opção de cadastro](docs/telas/06-cadastro.png)

*Fonte: Elaborado pelos autores (2026).*

A autenticação permite estabelecer a identificação do usuário durante sua interação com a aplicação, possibilitando o acesso às funcionalidades vinculadas à sua conta.

Após a autenticação, a interface inicial apresenta um painel contendo a identificação do usuário e opções para consultar sua lista de desejos ou encerrar a sessão, conforme demonstrado na Figura 7.

**Figura 7: Painel do usuário autenticado**

![Painel do usuário autenticado](docs/telas/07-login.png)

*Fonte: Elaborado pelos autores (2026).*

A separação entre funcionalidades públicas e funcionalidades que exigem autenticação foi estabelecida com o objetivo de preservar a facilidade de acesso às informações comerciais, ao mesmo tempo que permite individualizar os dados relacionados às preferências de cada usuário.

#### 4.2.5 Lista de desejos

A lista de desejos permite que os usuários autenticados organizem os jogos pelos quais possuem interesse, disponibilizando um ambiente destinado à consulta dos produtos selecionados.

Conforme apresentado na Figura 8, cada registro contém a identificação do jogo, sua imagem de capa, a data de inclusão na lista e opções para consultar suas ofertas ou removê-lo da coleção.

**Figura 8: Interface da lista de desejos**

![Lista de desejos do usuário](docs/telas/08-lista-desejos.png)

*Fonte: Elaborado pelos autores (2026).*

Além de proporcionar uma forma de organização pessoal, essa funcionalidade está diretamente relacionada ao monitoramento automatizado de preços. A inclusão de um jogo na lista de desejos estabelece sua participação nesse processo, caso ainda não esteja sendo monitorado em razão do interesse de outro usuário.

A remoção de um jogo da lista não implica necessariamente a interrupção de seu monitoramento, uma vez que outros usuários podem mantê-lo em suas respectivas listas de desejos.

Essa característica permite separar os interesses individuais dos usuários do processo coletivo de monitoramento, evitando a necessidade de realizar consultas externas independentes para cada registro da lista de desejos.

#### 4.2.6 Monitoramento e histórico de preços

O monitoramento de preços constitui uma das principais funcionalidades do Ocelot Games, sendo responsável pela obtenção periódica das informações comerciais referentes aos jogos presentes nas listas de desejos dos usuários.

Os dados obtidos durante esse processo são utilizados para atualizar as ofertas armazenadas no banco de dados e registrar suas variações de preço ao longo do tempo.

A Figura 9 apresenta o histórico de preços do jogo Chrono Cross: The Radical Dreamers Edition, comercializado pela Humble Store.

**Figura 9: Interface de consulta ao histórico de preços**

![Histórico de preços de Chrono Cross](docs/telas/09-historico-precos.png)

*Fonte: Elaborado pelos autores (2026).*

A interface apresenta três indicadores principais: o último preço registrado, o menor preço registrado e o maior preço registrado. Além desses indicadores, são disponibilizados um gráfico de evolução dos preços e uma tabela contendo as datas, os horários, os valores e os percentuais de desconto correspondentes aos registros históricos.

No exemplo apresentado, o menor preço registrado corresponde a R$ 44,47, enquanto o maior corresponde a R$ 46,54. O último preço registrado é de R$ 44,65.

Embora o percentual de desconto permaneça em 60% nos registros visíveis na figura, observa-se uma variação nos valores monetários ao longo do período. Esse comportamento demonstra a relevância de armazenar e analisar os preços efetivamente praticados, em vez de considerar exclusivamente os percentuais promocionais.

Cabe destacar que o histórico é constituído pelos registros efetivamente obtidos pelo Ocelot Games durante os processos de monitoramento. Portanto, os dados não representam necessariamente todas as variações ocorridas entre as consultas realizadas, tampouco contemplam períodos anteriores ao início do monitoramento do jogo.

A disponibilização dessas informações possibilita ao consumidor avaliar as ofertas atuais considerando os valores anteriormente registrados, complementando a comparação de preços entre diferentes estabelecimentos e consolidando a proposta central do sistema.

### 4.3 IMPLEMENTAÇÃO DOS CONCEITOS DE POO

A programação orientada a objetos, conforme mencionado anteriormente, foi um dos pilares centrais do desenvolvimento do Ocelot Games, tanto para montar um isstema organizado dentre tantos objetos com comportamentos distintos quanto para utilizar os conceitos abordados na disciplina de Programação II. Os conceitos principais são: encapsulamento, herança e polimorfismo.

#### 4.3.1 Encapsulamento

O encapsulamento foi empregado na definição dos atributos das classes e no estabelecimento de mecanismos de acesso e modificação de seus valores. Nas entidades do domínio, por exemplo, os atributos foram declarados com o modificador de acesso `private`, sendo disponibilizados métodos públicos para sua manipulação.

Um exemplo da aplicação desse conceito encontra-se na classe `Usuario`, especificamente no método responsável pela atribuição do nome do usuário.

```java
private String nome;

public String getNome() {
    return nome;
}

public void setNome(String nome) {
    if (nome == null || nome.isBlank()) {
        throw new IllegalArgumentException(
            "O nome de usuário não pode ser vazio."
        );
    }

    this.nome = nome.trim();
}
```

Nesse exemplo, o atributo `nome` não pode ser acessado diretamente por outras classes. Sua modificação ocorre por meio de um método que verifica a validade do valor recebido e remove espaços desnecessários de suas extremidades antes de atribuí-lo ao objeto.

Dessa forma, o encapsulamento não se limita à restrição de acesso aos atributos, mas também permite estabelecer regras para sua manipulação, contribuindo para a manutenção de um estado consistente dos objetos.

#### 4.3.2 Herança

A herança está presente na estrutura dos repositórios da aplicação, por meio da extensão de interfaces disponibilizadas pelo Spring Data JPA.

Os repositórios foram definidos de modo a aproveitar as operações de persistência fornecidas pela interface `JpaRepository`, acrescentando métodos específicos conforme as necessidades de cada entidade.

A interface `JogoRepository` constitui um exemplo dessa implementação.

```java
@Repository
public interface JogoRepository extends JpaRepository<Jogo, Long> {

    Optional<Jogo> findByIdentificadorIGDB(Long identificadorIGDB);

    boolean existsByIdentificadorIGDB(Long identificadorIGDB);

    List<Jogo> findByNomeContainingIgnoreCase(String nome);
}
```

Ao estender a interface `JpaRepository`, o repositório passa a disponibilizar operações de persistência previamente definidas, como `save()`, `findById()`, `findAll()` e `deleteById()`, sem que seja necessário declará-las individualmente em cada repositório.

Além dessas operações, a interface apresenta métodos específicos relacionados à pesquisa e à identificação dos jogos armazenados no banco de dados.

A utilização da herança entre interfaces contribui para a reutilização de abstrações, a redução de declarações repetitivas e a padronização das operações de persistência realizadas pelos diferentes componentes da aplicação.

#### 4.3.3 Polimorfismo

O polimorfismo foi empregado na utilização de interfaces como abstrações para componentes cujas implementações concretas podem variar.

Um exemplo encontra-se no mecanismo responsável pela proteção das senhas dos usuários. Na classe `SecurityConfig`, foi definido um componente cujo tipo de retorno corresponde à interface `PasswordEncoder`, enquanto o objeto retornado pertence à classe `BCryptPasswordEncoder`.

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

Na classe `UsuarioService`, a dependência é declarada utilizando a interface, conforme apresentado no trecho a seguir.

```java
private final PasswordEncoder passwordEncoder;
private final UsuarioRepository usuarioRepository;

public UsuarioService(
        PasswordEncoder passwordEncoder,
        UsuarioRepository usuarioRepository) {

    this.passwordEncoder = passwordEncoder;
    this.usuarioRepository = usuarioRepository;
}
```

Durante o cadastramento de um usuário, o serviço utiliza o método `encode()` para produzir o hash da senha antes de armazená-la no banco de dados.

```java
usuario.setSenha(passwordEncoder.encode(senha));
```

Embora o serviço utilize uma referência do tipo `PasswordEncoder`, o comportamento executado corresponde à implementação concreta disponibilizada pela classe `BCryptPasswordEncoder`.

Essa abordagem permite que a implementação do mecanismo de proteção de senhas seja substituída por outra compatível com a interface, sem exigir alterações no código responsável pelo cadastramento dos usuários.

A aplicação do polimorfismo, associada à injeção de dependências, contribui para a redução do acoplamento entre os componentes e facilita a realização de testes automatizados.

#### 4.3.4 Considerações sobre a aplicação da POO

A utilização dos conceitos de programação orientada a objetos no Ocelot Games não se restringiu à representação das entidades armazenadas no banco de dados. Esses conceitos também estiveram presentes na organização dos serviços, repositórios, controladores e demais componentes responsáveis pelo funcionamento da aplicação.

O Quadro 6 sintetiza os exemplos apresentados nesta seção.

**Quadro 6: Aplicação dos conceitos de programação orientada a objetos**

| Conceito | Componente utilizado como exemplo | Aplicação |
|---|---|---|
| Encapsulamento | `Usuario` | Restrição de acesso aos atributos e validação dos valores por meio de métodos públicos. |
| Herança | `JogoRepository` | Extensão da interface `JpaRepository` e reutilização das operações de persistência. |
| Polimorfismo | `SecurityConfig` e `UsuarioService` | Utilização da interface `PasswordEncoder` com uma implementação concreta baseada no BCrypt. |

*Fonte: Elaborado pelos autores (2026).*

A utilização conjunta desses conceitos contribuiu para a organização do código-fonte e para a implementação de componentes com responsabilidades distintas, favorecendo a manutenção, a reutilização de abstrações e a evolução das funcionalidades do sistema.

### 4.4 MODELAGEM UML

A modelagem do Ocelot Games foi realizada no Visual Paradigm Online, contemplando diagramas de casos de uso, sequência, atividades, estados e classes. Os modelos foram organizados em representações complementares, com diferentes níveis de abstração, para facilitar sua leitura e atualização.

#### 4.4.1 Diagrama de casos de uso

A Figura 10 identifica os atores e as principais funcionalidades do sistema.

**Figura 10: Diagrama de casos de uso do Ocelot Games**

![Diagrama de casos de uso](docs/uml/diagrama-casos-uso.png)

*Fonte: Elaborado pelos autores (2026).*

O visitante pode pesquisar jogos, explorar vitrines e consultar ofertas. O usuário autenticado, representado como uma especialização do visitante, também pode gerenciar sua conta e lista de desejos. As APIs IGDB e IsThereAnyDeal fornecem as informações necessárias à identificação dos jogos e de suas ofertas. O caso de uso "Encontrar jogo" reúne as possibilidades de pesquisa e exploração das vitrines, enquanto o monitoramento automatizado, por constituir um processo interno, é detalhado nos demais diagramas.

#### 4.4.2 Diagramas de sequência

Foram elaborados cinco diagramas de sequência, representando as interações entre usuário, interface, serviços, banco de dados e APIs externas. Adotou-se um nível de abstração funcional, utilizando descrições das operações em vez dos nomes dos métodos Java e omitindo detalhes como a autenticação via Twitch.

A Figura 11 representa a pesquisa de jogos.

**Figura 11: Diagrama de sequência da pesquisa de jogos**

![Diagrama de sequência da pesquisa de jogos](docs/uml/diagrama-sequencia-pesquisa-jogos.png)

*Fonte: Elaborado pelos autores (2026).*

Os candidatos obtidos na IGDB são validados em lotes de cinco, consultando-se o banco de dados para reaproveitar correspondências existentes e recorrendo às APIs quando necessário. Essa estratégia permite disponibilizar os resultados progressivamente, enquanto as verificações complementares são realizadas.

A consulta de detalhes é representada na Figura 12.

**Figura 12: Diagrama de sequência da consulta de detalhes de jogos**

![Diagrama de sequência da consulta de detalhes de jogos](docs/uml/diagrama-sequencia-detalhe-jogos.png)

*Fonte: Elaborado pelos autores (2026).*

O sistema verifica o estado de monitoramento no banco de dados e utiliza os identificadores da IGDB e da IsThereAnyDeal para obter, respectivamente, as informações descritivas e comerciais do jogo, reunindo-as na mesma interface.

A Figura 13 representa a inclusão de jogos na lista de desejos.

**Figura 13: Diagrama de sequência da adição de jogos à lista de desejos**

![Diagrama de sequência da adição de jogos à lista de desejos](docs/uml/diagrama-sequencia-adiciona-lista-desejos.png)

*Fonte: Elaborado pelos autores (2026).*

Após identificar o usuário, o sistema verifica se o jogo está cadastrado e possui correspondência válida na IsThereAnyDeal. Quando necessário, obtém os dados externos, estabelece a correspondência e persiste o jogo. A associação com o usuário é criada somente quando ainda não existe, evitando duplicidades e o cadastramento indiscriminado dos resultados das pesquisas.

O processo automatizado de monitoramento é apresentado na Figura 14.

**Figura 14: Diagrama de sequência do monitoramento automatizado de preços**

![Diagrama de sequência do monitoramento de preços](docs/uml/diagrama-sequencia-monitoramento-precos.png)

*Fonte: Elaborado pelos autores (2026).*

O `MonitoramentoScheduler` inicia a execução na inicialização da aplicação e em intervalos de uma hora. Para cada jogo distinto presente nas listas de desejos, são consultadas as ofertas na IsThereAnyDeal e selecionado o menor preço por loja. A aplicação identifica a loja e insere ou atualiza a oferta correspondente, enquanto o banco de dados registra o histórico por meio de um gatilho, quando aplicável. As ofertas anteriormente cadastradas que não retornam na consulta são marcadas como indisponíveis.

A Figura 15 apresenta a consulta ao histórico de preços.

**Figura 15: Diagrama de sequência da consulta ao histórico de preços**

![Diagrama de sequência da consulta ao histórico de preços](docs/uml/diagrama-sequencia-consulta-historico-de-precos.png)

*Fonte: Elaborado pelos autores (2026).*

Os registros associados à oferta são recuperados do PostgreSQL em ordem cronológica, sem depender de uma nova consulta às APIs externas. A interface utiliza essas informações para calcular os indicadores e apresentar o gráfico e a tabela do histórico.

#### 4.4.3 Diagramas de atividades

Foram modelados dois fluxos de execução: a interação do usuário com o sistema (Figura 16) e o monitoramento automatizado de preços (Figura 17).

**Figura 16: Diagrama de atividades da interação do usuário com o sistema**

![Diagrama de atividades da interação do usuário](docs/uml/diagrama-atividades-1.png)

*Fonte: Elaborado pelos autores (2026).*

O primeiro fluxo contempla a pesquisa e a exploração das vitrines, que convergem para a consulta de detalhes. A bifurcação e a sincronização representam a composição das informações descritivas, comerciais e de monitoramento. As decisões posteriores distinguem a inclusão na lista de desejos, condicionada à autenticação, a consulta ao histórico, condicionada à existência de registros, e o acesso à loja. Pesquisas sem resultados permitem uma nova tentativa.

**Figura 17: Diagrama de atividades do monitoramento automatizado de preços**

![Diagrama de atividades do monitoramento de preços](docs/uml/diagrama-atividades-2.png)

*Fonte: Elaborado pelos autores (2026).*

O segundo fluxo evidencia duas estruturas de repetição: uma para os jogos monitorados e outra para suas ofertas. As decisões determinam a inserção ou atualização das ofertas, o registro histórico quando aplicável e a desativação daquelas ausentes no retorno da API. O processo é repetido até que todos os jogos sejam processados.

#### 4.4.4 Diagramas de estados

Foram representados dois aspectos do sistema: a participação dos jogos no monitoramento (Figura 18) e a disponibilidade das ofertas (Figura 19).

**Figura 18: Diagrama de estados do monitoramento de jogos**

![Diagrama de estados do monitoramento de jogos](docs/uml/diagrama-estados-monitoramento.png)

*Fonte: Elaborado pelos autores (2026).*

O jogo passa ao estado monitorado com a primeira inclusão em uma lista de desejos e permanece nesse estado enquanto houver pelo menos um usuário interessado. A remoção da última associação interrompe o monitoramento, evidenciando seu caráter compartilhado.

**Figura 19: Diagrama de estados da disponibilidade de ofertas**

![Diagrama de estados da disponibilidade de ofertas](docs/uml/diagrama-estados-disponibilidade-oferta.png)

*Fonte: Elaborado pelos autores (2026).*

Uma oferta é cadastrada como disponível e passa ao estado indisponível quando deixa de ser retornada durante o monitoramento. Seu reaparecimento permite a reativação, preservando os registros históricos. Nenhum dos diagramas apresenta estado final, pois os estados podem se alternar ao longo da utilização do sistema.

#### 4.4.5 Diagramas de classes

A modelagem estrutural foi dividida em oito diagramas, considerando as responsabilidades dos componentes. O modelo inicial, elaborado durante o planejamento, foi ampliado à medida que novas funcionalidades foram desenvolvidas. As representações a seguir destacam as principais dependências e decisões estruturais.

##### 4.4.5.1 Entidades de domínio

A Figura 20 apresenta as seis entidades persistidas e seus relacionamentos.

**Figura 20: Diagrama de classes das entidades de domínio**

![Diagrama de classes das entidades de domínio](docs/uml/diagrama-classes-dom%C3%ADnio.png)

*Fonte: Elaborado pelos autores (2026).*

`ItemListaDesejos` estabelece a associação entre `Usuario` e `Jogo`, enquanto `Oferta` relaciona `Jogo` e `Loja`. Cada `HistoricoPreco` pertence a uma oferta. Essa estrutura fundamenta o mapeamento objeto-relacional e permite compartilhar os registros comerciais entre usuários sem duplicar os jogos.

##### 4.4.5.2 Pesquisa, correspondência e detalhes de jogos

A Figura 21 reúne os componentes responsáveis pela pesquisa, correspondência e consulta dos jogos.

**Figura 21: Diagrama de classes da pesquisa, correspondência e detalhes de jogos**

![Diagrama de classes da pesquisa e correspondência de jogos](docs/uml/diagrama-classes-pesquisa-correspondencia-e-detalhes-de-jogos.png)

*Fonte: Elaborado pelos autores (2026).*

Destaca-se `CorrespondenciaJogoService`, que centraliza a validação rápida e complementar entre os catálogos, utilizando armazenamento temporário de informações. `PesquisaJogoService` e `JogoService` utilizam os componentes de integração e persistência conforme suas responsabilidades. A autenticação na IGDB é realizada com o auxílio de `TwitchAuthProvider`.

##### 4.4.5.3 Ofertas, vitrines e lojas

A Figura 22 apresenta a organização dos componentes comerciais.

**Figura 22: Diagrama de classes das ofertas, vitrines e lojas**

![Diagrama de classes das ofertas, vitrines e lojas](docs/uml/diagrama-classes-ofertas-vitrines-e-lojas.png)

*Fonte: Elaborado pelos autores (2026).*

`OfertaService` concentra a consulta de ofertas, enquanto `VitrineService` prepara as categorias exibidas na página inicial. A atualização automatizada é coordenada por `VitrineScheduler`, com consulta de estado por `VitrineStatusController`. `LojaService` realiza a sincronização das lojas, mantendo separadas as responsabilidades de obtenção e apresentação das informações comerciais.

##### 4.4.5.4 Lista de desejos

A Figura 23 representa a estrutura de gerenciamento das listas de desejos.

**Figura 23: Diagrama de classes da lista de desejos**

![Diagrama de classes da lista de desejos](docs/uml/diagrama-classes-lista-desejos.png)

*Fonte: Elaborado pelos autores (2026).*

A dependência de `ItemListaDesejosService` em relação a `JogoService` permite reutilizar a obtenção e o cadastramento de jogos. `ItemListaDesejosRepository` disponibiliza tanto as operações relativas às associações individuais quanto a consulta dos jogos monitorados, integrando os interesses dos usuários ao monitoramento compartilhado.

##### 4.4.5.5 Monitoramento e histórico de preços

A Figura 24 apresenta os componentes de monitoramento e consulta histórica.

**Figura 24: Diagrama de classes do monitoramento e histórico de preços**

![Diagrama de classes do monitoramento e histórico de preços](docs/uml/diagrama-classes-monitoramento-e-historico-precos.png)

*Fonte: Elaborado pelos autores (2026).*

`MonitoramentoScheduler` aciona `MonitoramentoService`, que consulta os jogos monitorados, obtém as ofertas externas e realiza sua persistência. Não existe dependência direta de `HistoricoPrecoService` para a criação do histórico, pois essa responsabilidade pertence ao gatilho do PostgreSQL. O serviço de histórico concentra-se na recuperação dos registros e na identificação do estado de monitoramento.

##### 4.4.5.6 Usuários, autenticação e segurança

A Figura 25 reúne os componentes responsáveis pelas contas e pela segurança da aplicação.

**Figura 25: Diagrama de classes dos usuários, autenticação e segurança**

![Diagrama de classes dos usuários, autenticação e segurança](docs/uml/diagrama-classes-usuarios-autenticacao-e-seguranca.png)

*Fonte: Elaborado pelos autores (2026).*

`UsuarioController` e `UsuarioService` concentram as operações cadastrais, enquanto `SecurityConfig` define a autenticação, a proteção das senhas e a cadeia de filtros. `SessaoController` disponibiliza informações da sessão e `CsrfController` fornece o token de proteção contra requisições indevidas entre sites (*Cross-Site Request Forgery*).

##### 4.4.5.7 Configurações e backup

A Figura 26 apresenta os componentes de inicialização, comunicação externa e backup.

**Figura 26: Diagrama de classes das configurações e do backup**

![Diagrama de classes das configurações e do backup](docs/uml/diagrama-classes-configuracoes-e-backup.png)

*Fonte: Elaborado pelos autores (2026).*

`OcelotGamesApplication` representa o ponto de entrada da aplicação e `RestClientConfig` configura os clientes utilizados nas requisições externas. `BackupInicializador` aciona `BackupService`, que concentra as configurações e operações necessárias à geração das cópias de segurança.

##### 4.4.5.8 Objetos de transferência de dados

A Figura 27 reúne as 18 classes do pacote `dto`.

**Figura 27: Diagrama de classes dos objetos de transferência de dados**

![Diagrama de classes dos objetos de transferência de dados](docs/uml/diagrama-classes-dtos.png)

*Fonte: Elaborado pelos autores (2026).*

Os DTOs organizam informações de jogos, ofertas, lojas, usuários, listas de desejos, históricos e autenticação externa sem exigir correspondência direta com as entidades persistidas. Destacam-se as associações de `RespostaOfertasITADDTO` e `RespostaPrecosJogoITADDTO` com os elementos das respostas da IsThereAnyDeal, que podem conter nenhum ou vários registros de ofertas.

Em conjunto, os diagramas estruturais e comportamentais documentam as responsabilidades dos componentes e os principais fluxos do Ocelot Games.

### 4.5 BANCO DE DADOS

O PostgreSQL foi utilizado para persistir os dados do Ocelot Games, estabelecer regras de integridade, automatizar operações, organizar consultas e controlar privilégios de acesso.

#### 4.5.1 Modelo lógico relacional e normalização

A Figura 28 apresenta o modelo lógico relacional obtido no DBeaver. As finalidades das seis tabelas são sintetizadas no Quadro 7.

**Figura 28: Modelo lógico relacional do Ocelot Games**

![Modelo lógico relacional do Ocelot Games](docs/diagrama-logico-normalizado-bd.png)

*Fonte: Elaborado pelos autores (2026).*

**Quadro 7: Tabelas do banco de dados**

| Tabela | Finalidade |
|---|---|
| `usuario` | Armazenamento das informações cadastrais e de autenticação dos usuários. |
| `jogo` | Armazenamento das informações dos jogos e de seus identificadores nas APIs externas. |
| `loja` | Armazenamento das informações referentes às lojas digitais. |
| `oferta` | Armazenamento dos preços e das condições comerciais dos jogos monitorados. |
| `historico_preco` | Armazenamento dos registros históricos associados às ofertas. |
| `item_lista_desejos` | Representação das associações entre usuários e jogos presentes nas listas de desejos. |

*Fonte: Elaborado pelos autores (2026).*

A tabela `item_lista_desejos` representa o relacionamento de muitos para muitos entre usuários e jogos. A tabela `oferta` relaciona jogos e lojas, enquanto `historico_preco` armazena os registros associados às ofertas. Embora o diagrama apresente participação mínima igual a um nas extremidades dependentes, as chaves estrangeiras permitem que os registros referenciados existam sem dependentes.

A normalização considerou as três primeiras formas normais. Na 1FN, foram observadas a atomicidade dos atributos e a ausência de grupos repetitivos. Na 2FN, foram analisadas as dependências funcionais em relação às chaves candidatas, incluindo a combinação entre usuário e jogo na lista de desejos. Na 3FN, buscou-se evitar dependências transitivas mediante a separação das informações conforme suas responsabilidades. Foram mantidas redundâncias controladas, como o percentual de desconto derivável dos preços e a indicação da moeda, atualmente restrita a BRL.

A análise detalhada está disponível em:

- [Normalização do banco de dados](docs/normalizacao.md).

#### 4.5.2 Dicionário de dados

O dicionário foi elaborado a partir de consultas ao `information_schema` e aos catálogos do PostgreSQL, complementadas pelas descrições funcionais dos atributos. O Quadro 8 sintetiza a estrutura documentada.

**Quadro 8: Resumo da estrutura do banco de dados**

| Elemento | Quantidade |
|---|---:|
| Tabelas | 6 |
| Atributos | 41 |
| Chaves primárias | 6 |
| Chaves estrangeiras | 5 |
| Restrições de unicidade (UNIQUE) | 3 |
| Restrições de validação (CHECK) | 1 |
| Sequências | 6 |

*Fonte: Elaborado pelos autores (2026).*

O documento descreve os tipos, a obrigatoriedade, as restrições, os relacionamentos e as sequências, além da finalidade de cada atributo. Entre os tipos utilizados estão `bigint`, `numeric(38,2)`, `timestamp(6)` e `boolean`.

- [Dicionário de dados do Ocelot Games](docs/dicionario-de-dados.md).

#### 4.5.3 Scripts de criação e restrições de integridade

O script principal foi exportado com `pg_dump` e permite reconstruir os objetos do esquema em uma base previamente criada. Os demais arquivos documentam separadamente os recursos implementados, conforme o Quadro 9.

**Quadro 9: Organização dos scripts SQL**

| Arquivo | Finalidade |
|---|---|
| [`01_schema.sql`](database/01_schema.sql) | Definição da estrutura exportada do banco de dados. |
| [`02_views.sql`](database/02_views.sql) | Definição das visões utilizadas nas consultas. |
| [`03_indices.sql`](database/03_indices.sql) | Criação dos índices adicionais. |
| [`04_triggers.sql`](database/04_triggers.sql) | Implementação das funções e dos gatilhos. |
| [`05_procedures.sql`](database/05_procedures.sql) | Implementação dos procedimentos armazenados. |
| [`06_permissoes.sql`](database/06_permissoes.sql) | Configuração dos usuários, grupos e privilégios de acesso. |
| [`07_relatorios.sql`](database/07_relatorios.sql) | Consultas SQL destinadas aos relatórios de negócio. |

*Fonte: Elaborado pelos autores (2026).*

Além das chaves primárias, estrangeiras e restrições `NOT NULL`, foram estabelecidas as restrições de unicidade e validação apresentadas no Quadro 10.

**Quadro 10: Principais restrições adicionais de integridade**

| Tabela | Restrição | Finalidade |
|---|---|---|
| `jogo` | `UNIQUE (identificadorigdb)` | Impedir o cadastramento duplicado de um jogo com o mesmo identificador da IGDB. |
| `loja` | `UNIQUE (identificador_externo)` | Impedir a duplicação de lojas identificadas pela IsThereAnyDeal. |
| `item_lista_desejos` | `UNIQUE (usuario_id, jogo_id)` | Impedir que um usuário adicione o mesmo jogo mais de uma vez à sua lista de desejos. |
| `jogo` | `CHECK (TRIM(identificadoritad) <> '')` | Impedir identificadores ITAD vazios ou compostos exclusivamente por espaços comuns. |

*Fonte: Elaborado pelos autores (2026).*

Os identificadores internos são gerados por seis sequências, com valor inicial um e incremento unitário. Em `historico_preco`, o valor padrão associado à sequência possibilita a geração do identificador durante a inserção automatizada pelo gatilho.

- [Script de criação da estrutura do banco de dados](database/01_schema.sql).

#### 4.5.4 Índices

Foram implementados cinco índices adicionais do tipo B-tree, destinados a consultas recorrentes do monitoramento e do histórico de preços, conforme o Quadro 11.

**Quadro 11: Índices adicionais implementados**

| Índice | Tabela | Atributos indexados | Finalidade |
|---|---|---|---|
| `idx_oferta_jogo_loja` | `oferta` | `jogo_id`, `loja_id` | Auxiliar na localização de ofertas durante o monitoramento. |
| `idx_oferta_loja` | `oferta` | `loja_id` | Auxiliar nas consultas de ofertas associadas a determinada loja. |
| `idx_historico_oferta_data` | `historico_preco` | `oferta_id`, `data_registro` | Auxiliar na recuperação cronológica dos registros históricos. |
| `idx_historico_oferta_preco` | `historico_preco` | `oferta_id`, `preco` | Auxiliar na identificação dos menores preços registrados. |
| `idx_lista_desejos_jogo` | `item_lista_desejos` | `jogo_id` | Auxiliar na identificação dos jogos monitorados e dos usuários interessados. |

*Fonte: Elaborado pelos autores (2026).*

Como exemplo, o índice a seguir auxilia a localização de uma oferta pela combinação entre jogo e loja.

```sql
CREATE INDEX IF NOT EXISTS idx_oferta_jogo_loja
ON oferta (jogo_id, loja_id);
```

Esse índice não estabelece unicidade; a seleção e a atualização das ofertas são tratadas pela aplicação. Não foram realizadas medições quantitativas dos ganhos individuais de desempenho.

- [Script de criação dos índices](database/03_indices.sql).

#### 4.5.5 Views e consultas dos relatórios

Foram implementadas três *views*, utilizando junções e, quando necessário, agrupamentos e agregações para disponibilizar informações consolidadas. O Quadro 12 apresenta suas finalidades.

**Quadro 12: *Views* implementadas no banco de dados**

| View | Finalidade |
|---|---|
| `vw_ofertas_disponiveis` | Reunir informações dos jogos, das lojas e das ofertas disponíveis, incluindo a economia proporcionada. |
| `vw_jogos_monitorados` | Identificar os jogos presentes nas listas de desejos e a quantidade de usuários interessados. |
| `vw_resumo_historico_precos` | Consolidar informações históricas dos preços por jogo, loja e moeda. |

*Fonte: Elaborado pelos autores (2026).*

A primeira reúne ofertas disponíveis e calcula a economia absoluta. A segunda contabiliza usuários distintos interessados em cada jogo e as datas de adição às listas. A terceira consolida preços mínimos, máximos e médios, quantidades de registros e datas do histórico.

- [Script de criação das views](database/02_views.sql).

A partir dessas visões, foram elaborados três relatórios de negócio, todos com junções adicionais a tabelas do banco de dados.

##### 4.5.5.1 Relatório das melhores ofertas

A consulta combina `vw_ofertas_disponiveis` e `jogo`, identificando até dez ofertas em BRL com as maiores reduções monetárias e apresentando dados complementares sobre os produtos.

```sql
SELECT
    v.jogo,
    v.loja,
    j.avaliacao,
    j.data_lancamento,
    v.preco_original,
    v.preco_atual,
    v.percentual_desconto,
    v.economia,
    v.moeda
FROM public.vw_ofertas_disponiveis v
INNER JOIN public.jogo j
    ON v.jogo_id = j.id
WHERE v.moeda = 'BRL'
    AND v.economia > 0
ORDER BY v.economia DESC,
         v.oferta_id ASC
LIMIT 10;
```

A ordenação considera a economia absoluta e utiliza o identificador da oferta como critério de desempate.

##### 4.5.5.2 Relatório dos jogos mais monitorados

O relatório utiliza `vw_jogos_monitorados` e `jogo` para identificar os produtos com maior quantidade de usuários interessados, associando esse indicador às informações cadastrais dos jogos.

```sql
SELECT
    v.jogo_id,
    v.jogo,
    j.avaliacao,
    j.quantidade_avaliacoes,
    j.data_lancamento,
    v.quantidade_usuarios,
    v.primeira_adicao,
    v.ultima_adicao
FROM public.vw_jogos_monitorados v
INNER JOIN public.jogo j
    ON v.jogo_id = j.id
ORDER BY v.quantidade_usuarios DESC,
         v.jogo ASC,
         v.jogo_id ASC;
```

Diferentemente da popularidade obtida pelas APIs externas, esse indicador resulta dos interesses manifestados pelos usuários do próprio sistema.

##### 4.5.5.3 Relatório de análise do histórico de preços

A consulta combina `vw_resumo_historico_precos` e `loja`, complementando as informações históricas com a situação cadastral e o endereço eletrônico do estabelecimento.

```sql
SELECT
    v.jogo,
    v.loja,
    l.url AS url_loja,
    l.ativo AS loja_ativa,
    v.moeda,
    v.menor_preco,
    v.maior_preco,
    v.preco_medio,
    v.maior_preco - v.menor_preco AS amplitude_preco,
    v.quantidade_registros,
    v.primeiro_registro,
    v.ultimo_registro
FROM public.vw_resumo_historico_precos v
INNER JOIN public.loja l
    ON v.loja_id = l.id
ORDER BY v.quantidade_registros DESC,
         v.jogo ASC,
         v.jogo_id ASC,
         v.loja_id ASC,
         v.moeda ASC
LIMIT 15;
```

São apresentados até quinze resultados, priorizados pela quantidade de registros. A amplitude corresponde à diferença entre o maior e o menor preço observado. A média é calculada sobre os registros armazenados, sem ponderação pela duração de cada preço.

Os três relatórios encontram-se disponíveis em:

- [Script SQL dos relatórios de negócio](database/07_relatorios.sql).

#### 4.5.6 Gatilhos (triggers)

Foram implementados dois gatilhos na tabela `oferta`, responsáveis pela validação das informações comerciais e pela geração automatizada do histórico de preços.

##### 4.5.6.1 Validação das ofertas

O gatilho `trigger_validar_oferta` é executado antes de inserções e atualizações.

```sql
CREATE OR REPLACE TRIGGER trigger_validar_oferta
BEFORE INSERT OR UPDATE
ON public.oferta
FOR EACH ROW
EXECUTE FUNCTION public.validar_oferta();
```

A função `validar_oferta()` impede preços negativos, preço atual superior ao original, descontos fora do intervalo de 0 a 100 e moedas diferentes de BRL. Caso uma condição seja violada, uma exceção impede a operação, independentemente de sua origem.

##### 4.5.6.2 Registro do histórico de preços

O gatilho `trigger_historico_preco` é executado após inserções e atualizações.

```sql
CREATE OR REPLACE TRIGGER trigger_historico_preco
AFTER INSERT OR UPDATE
ON public.oferta
FOR EACH ROW
EXECUTE FUNCTION public.registrar_historico_preco();
```

A função `registrar_historico_preco()` cria o primeiro registro histórico durante a inserção da oferta. Nas atualizações, verifica se houve alteração do preço atual, do desconto ou da moeda:

```sql
ELSIF OLD.preco_atual IS DISTINCT FROM NEW.preco_atual
   OR OLD.percentual_desconto IS DISTINCT FROM NEW.percentual_desconto
   OR OLD.moeda IS DISTINCT FROM NEW.moeda THEN
```

Quando a condição é satisfeita, são registrados a oferta, o preço, o desconto, a moeda e a data da consulta. Alterações isoladas de disponibilidade ou data da consulta não geram registros repetitivos.

- [Script de criação dos triggers](database/04_triggers.sql).

#### 4.5.7 Procedimentos armazenados

Foram desenvolvidos dois procedimentos em PL/pgSQL para a manutenção administrativa da disponibilidade das ofertas.

##### 4.5.7.1 Desativação de ofertas desatualizadas

O procedimento `desativar_ofertas_desatualizadas` recebe uma quantidade positiva de dias e desativa ofertas cuja última consulta ultrapassa esse limite.

```sql
UPDATE public.oferta
SET disponivel = FALSE
WHERE disponivel = TRUE
  AND data_consulta < LOCALTIMESTAMP
      - (p_dias * INTERVAL '1 day');
```

Exemplo de execução para ofertas sem atualização há mais de sete dias:

```sql
CALL public.desativar_ofertas_desatualizadas(7);
```

O procedimento informa a quantidade de registros desativados.

##### 4.5.7.2 Desativação de ofertas de jogos não monitorados

O procedimento `desativar_ofertas_nao_monitoradas` desativa ofertas de jogos ausentes das listas de desejos.

```sql
UPDATE public.oferta o
SET disponivel = FALSE
WHERE o.disponivel = TRUE
  AND NOT EXISTS (
      SELECT 1
      FROM public.item_lista_desejos i
      WHERE i.jogo_id = o.jogo_id
  );
```

Sua execução ocorre por meio do comando:

```sql
CALL public.desativar_ofertas_nao_monitoradas();
```

Ambos os procedimentos informam a quantidade de ofertas desativadas e preservam seus registros e históricos. Constituem recursos administrativos, sem execução automática no fluxo principal do monitoramento.

- [Script de criação dos procedimentos armazenados](database/05_procedures.sql).

#### 4.5.8 Políticas de acesso

O controle de acesso utiliza os papéis (*roles*) do PostgreSQL, organizados em três grupos com usuários correspondentes, conforme o Quadro 13.

**Quadro 13: Grupos e usuários do banco de dados**

| Grupo | Usuário associado | Finalidade |
|---|---|---|
| `grupo_ocelot_admin` | `ocelot_admin` | Administração dos objetos e execução de operações administrativas. |
| `grupo_ocelot_app` | `ocelot_app` | Operações necessárias ao funcionamento da aplicação. |
| `grupo_ocelot_consulta` | `ocelot_consulta` | Consulta de informações e execução dos relatórios de negócio. |

*Fonte: Elaborado pelos autores (2026).*

Os grupos recebem privilégios de conexão e utilização do esquema `public`. O administrador possui privilégios administrativos e a propriedade dos principais objetos. O grupo da aplicação recebe permissões de leitura e modificação de registros e utilização das sequências:

```sql
GRANT SELECT, INSERT, UPDATE, DELETE
ON ALL TABLES IN SCHEMA public
TO grupo_ocelot_app;

GRANT USAGE, SELECT
ON ALL SEQUENCES IN SCHEMA public
TO grupo_ocelot_app;
```

O grupo de consulta recebe acesso de leitura às três visões:

```sql
GRANT SELECT ON
    public.vw_ofertas_disponiveis,
    public.vw_jogos_monitorados,
    public.vw_resumo_historico_precos
TO grupo_ocelot_consulta;
```

Também são concedidas permissões de leitura sobre atributos específicos de `jogo` e `loja` necessários aos relatórios. A execução dos procedimentos administrativos é restrita ao grupo administrador, mediante revogação dos privilégios do papel `PUBLIC`. O script estabelece ainda privilégios padrão para determinados objetos futuros.

- [Script de usuários, grupos e privilégios](database/06_permissoes.sql).

Esses perfis são distintos da autenticação dos usuários da aplicação web. Sua utilização depende das credenciais configuradas no ambiente de execução.

#### 4.5.9 Backup e restauração

O backup foi implementado nas classes `BackupInicializador` e `BackupService`. O processo é acionado pelo evento `ApplicationReadyEvent`, quando `backup.enabled` está habilitado, e utiliza `pg_dump` no formato personalizado. Os arquivos seguem o padrão:

```text
ocelotGames_auto_AAAA-MM-DD.backup
```

O Quadro 14 apresenta a política de backup adotada.

**Quadro 14: Política de backup do Ocelot Games**

| Elemento | Configuração |
|---|---|
| Tipo de backup | Exportação lógica do banco de dados. |
| Ferramenta de geração | `pg_dump`. |
| Formato | Custom (`.backup`). |
| Acionamento | Inicialização da aplicação, quando habilitado. |
| Frequência | No máximo uma cópia por data pelo mecanismo implementado. |
| Tempo limite | Cinco minutos por tentativa. |
| Retenção padrão | Sete arquivos de backup. |
| Verificação | Código de saída do processo e tamanho do arquivo. |
| Ferramenta de restauração | `pg_restore`. |

*Fonte: Elaborado pelos autores (2026).*

A geração é dispensada quando já existe um arquivo não vazio correspondente à data atual. O novo backup utiliza um arquivo temporário, transferido para seu destino definitivo somente após a verificação do código de saída e da existência de conteúdo. Após uma geração bem-sucedida, são removidos os arquivos que excedem o limite de retenção. Como o processo é acionado na inicialização, não há garantia de geração diária caso a aplicação permaneça continuamente em execução.

##### 4.5.9.1 Procedimento de restauração

Foram realizados dois testes de restauração com o DBeaver, utilizando `pg_restore`. No segundo teste, em 28 de novembro de 2026, foi criada a base `ocelotGames_restore_final`, preservando-se a base original. O Quadro 15 apresenta a comparação das quantidades de registros obtidas por consultas SQL.

**Quadro 15: Resultados do teste de restauração do banco de dados**

| Tabela | Registros originais | Registros restaurados |
|---|---:|---:|
| `historico_preco` | 145 | 145 |
| `item_lista_desejos` | 11 | 11 |
| `jogo` | 20 | 20 |
| `loja` | 35 | 35 |
| `oferta` | 63 | 63 |
| `usuario` | 1 | 1 |
| **Total** | **275** | **275** |

*Fonte: Elaborado pelos autores (2026).*

As seis tabelas apresentaram quantidades correspondentes, totalizando 275 registros em cada base. Embora essa comparação não constitua uma verificação integral do conteúdo, os resultados evidenciam a recuperação da estrutura e dos dados.

A restauração é uma operação administrativa manual, preferencialmente realizada inicialmente em uma base separada. Como `pg_dump` não exporta os papéis globais do PostgreSQL, estes devem ser preservados separadamente ou restabelecidos no novo ambiente, utilizando os mecanismos administrativos e os scripts do projeto.

As orientações de utilização dos utilitários encontram-se disponíveis na documentação oficial do PostgreSQL (PostgreSQL Global Development Group, 2026):

- [Documentação do pg_dump](https://www.postgresql.org/docs/18/app-pgdump.html).
- [Documentação do pg_restore](https://www.postgresql.org/docs/18/app-pgrestore.html).
- [Documentação do pg_dumpall](https://www.postgresql.org/docs/18/app-pg-dumpall.html).

Os recursos implementados integram a persistência, a integridade, a automatização de operações, a segurança e a recuperação de dados às funcionalidades do Ocelot Games.

### 4.6 DOCUMENTAÇÃO DO CÓDIGO-FONTE

A documentação de código-fonte do Ocelot Games foi elaborada, de acordo com os requisitos, utilizando JavaDOC. Dada a quantidade grande de classes e métodos do sistema, buscou-se documentar principalmente as responsabilidades dos componentes da aplicação e as operações relevantes para o funcionamento do sistema, o que perimite uma boa compreensão das finalidades do sistema sem manter informações redundantes ou que acrescentariam complexidade desnecessária à documentação.

Na versão analisada do projeto, os 59 arquivos Java da aplicação principal apresentam documentação JavaDOC, totalizando 179 blocos de documentação. Foram utilizadas descrições textuais e marcações específicas, entre as quais se destacam `@param`, destinada à descrição dos parâmetros recebidos pelos métodos, e `@return`, utilizada para documentar os valores retornados.

O Quadro 16 apresenta a distribuição dos arquivos Java documentados de acordo com a organização dos pacotes da aplicação.

**Quadro 16: Distribuição dos arquivos Java documentados**

| Pacote | Quantidade de arquivos Java | Arquivos com JavaDOC |
|---|---:|---:|
| `model` | 6 | 6 |
| `repository` | 6 | 6 |
| `service` | 11 | 11 |
| `controller` | 9 | 9 |
| `provider` | 3 | 3 |
| `dto` | 18 | 18 |
| `config` | 3 | 3 |
| `scheduler` | 2 | 2 |
| Pacote principal | 1 | 1 |
| **Total** | **59** | **59** |

*Fonte: Elaborado pelos autores (2026).*

Como exemplo da documentação atribuída às classes, apresenta-se um trecho da classe `MonitoramentoService`, responsável pelas operações relacionadas ao monitoramento automatizado das ofertas.

```java
/**
 * Atualiza as ofertas dos jogos presentes nas listas de desejos.
 */
@Service
public class MonitoramentoService {
```

A descrição permite identificar diretamente a responsabilidade do componente dentro da aplicação, complementando as informações apresentadas nos diagramas de classes.

A documentação dos métodos, por sua vez, contempla informações relacionadas às operações realizadas, aos parâmetros necessários e aos resultados esperados. Um exemplo encontra-se no método `obterOuCadastrarJogo()`, pertencente à classe `JogoService`.

```java
/**
 * Recupera ou cadastra um jogo com correspondência validada entre os catálogos.
 *
 * @param identificadorIGDB identificador do jogo na IGDB
 * @return jogo recuperado ou cadastrado, quando disponível
 */
@Transactional
public Optional<Jogo> obterOuCadastrarJogo(
        Long identificadorIGDB) {
```

Nesse caso, a documentação informa a finalidade do método, identifica o significado do parâmetro recebido e descreve o resultado esperado da operação. A utilização de `Optional<Jogo>` como tipo de retorno também indica a possibilidade de ausência de um jogo correspondente.

Outro exemplo encontra-se na classe `ItemListaDesejosService`, especificamente no método responsável por verificar se determinado jogo está presente na lista de desejos de um usuário.

```java
/**
 * Verifica se o jogo está na lista de desejos do usuário.
 *
 * @param usuarioId identificador interno do usuário
 * @param identificadorIGDB identificador do jogo na IGDB
 * @return verdadeiro se o jogo estiver na lista
 */
@Transactional
public boolean verificarJogoNaLista(
        Long usuarioId, Long identificadorIGDB) {
```

A documentação estabelece uma distinção entre o identificador interno do usuário e o identificador externo do jogo na IGDB, facilitando a compreensão dos parâmetros necessários à execução do método.

Os trechos apresentados correspondem às declarações e aos comentários presentes no código-fonte da aplicação, tendo sido omitidos os corpos dos métodos para destacar sua documentação.

A nomenclatura dos componentes também foi definida considerando suas respectivas responsabilidades. Classes como `MonitoramentoService`, `HistoricoPrecoController` e `ItemListaDesejosRepository`, por exemplo, permitem identificar tanto o domínio ao qual pertencem quanto a função que desempenham na arquitetura da aplicação.

A documentação completa está incorporada ao próprio código-fonte, disponibilizado no repositório do projeto:

- [Código-fonte Java do Ocelot Games](src/main/java/br/edu/unoesc/springboot/ocelotGames).

A utilização do JavaDOC, associada à organização dos pacotes, à separação das responsabilidades e à padronização da nomenclatura, contribui para a compreensão e a manutenção do sistema, especialmente diante da quantidade de componentes acrescentados ao longo do desenvolvimento.

### 4.7 VALIDAÇÃO E RESULTADOS DOS TESTES

A validação do Ocelot Games ocorreu por meio de testes unitários, testes de integração e verificações manuais realizadas ao longo do desenvolvimento. Buscou-se avaliar tanto o comportamento individual dos componentes quanto sua comunicação com as demais estruturas da aplicação, incluindo o banco de dados e as APIs externas.

Os testes de integração realizados durante a etapa de desenvolvimento, e, posteriormente, logo antes da escrita desde artigo, permitiram verificar operações relacionadas à pesquisa de jogos, à correspondência entre os catálogos da IGDB e da IsThereAnyDeal, ao gerenciamento das listas de desejos, à persistência das ofertas e à geração dos registros históricos.

Entre os resultados obtidos, destaca-se a validação de sete cenários relacionados à inclusão de jogos nas listas de desejos. Em cinco deles, foram confirmadas as correspondências entre os identificadores das APIs e a inclusão dos respectivos jogos. Nos outros dois cenários, envolvendo Dark Souls e Bloodborne, o sistema rejeitou corretamente a operação diante da ausência de uma correspondência válida, impedindo o cadastramento indevido de informações.

Também foi verificada a atuação dos mecanismos de integridade implementados no PostgreSQL, incluindo a rejeição de ofertas em moedas diferentes de BRL pelo gatilho responsável pela validação das informações comerciais.

Os testes contribuíram para a identificação de inconsistências e o aperfeiçoamento das regras de negócio durante o desenvolvimento. Embora os resultados observados demonstrem o funcionamento das operações avaliadas, não foi realizada uma análise quantitativa de cobertura de código ou de desempenho sob condições de elevada demanda.

Os testes implementados encontram-se disponíveis no repositório do projeto:

- [Código-fonte dos testes automatizados](src/test/java).

## 5 CONCLUSÃO

O desenvolvimento do Ocelot Games possibilitou a construção de um sistema voltado à unificação de informações comerciais sobre jogos eletrônicos em um único ambiente, favorecendo a conexão dos consumidores com as ofertas mais vantajosas, seja em termos quantitativos, seja em termos qualitativos. As funcionalidades de consulta, comparação de preços e análise de histórico não foram concebidas de maneira isolada, mas como recursos complementares que compõem um ambiente integrado, buscando proporcionar uma boa experiência ao usuário por meio de uma interface com identidade visual bem definida e navegação intuitiva. Nesse sentido, considera-se que os objetivos estabelecidos inicialmente foram alcançados dentro do escopo definido para o projeto.

O principal desafio do desenvolvimento do sistema foi a integração de duas APIs cujos catálogos não possuem um identificador em comum, conforme discutido ao longo do artigo. A necessidade de estabelecer correspondências entre jogos provenientes de fontes distintas, considerando diferenças de nomenclatura, edições e datas de lançamento, desencadeou a elaboração de um mecanismo de pesquisa complexo, que, apesar dos testes e aperfeiçoamentos realizados, ainda está sujeito a imperfeições, embora se mostre adequado à proposta atual do projeto acadêmico. As sucessivas análises e reformulações das estratégias adotadas demonstraram que a integração entre sistemas não se limita à obtenção de informações, envolvendo também sua interpretação, validação e adequação às regras de negócio da aplicação.

Sob a perspectiva acadêmica, o projeto possibilitou a integração prática dos conhecimentos adquiridos nas disciplinas de Programação II, Engenharia de Software I e Banco de Dados II. A aplicação dos conceitos de programação orientada a objetos, a elaboração dos diagramas UML, a modelagem relacional e a implementação dos recursos do PostgreSQL contribuíram para uma compreensão mais ampla das diferentes etapas e responsabilidades envolvidas no desenvolvimento de software.

Apesar dos resultados alcançados, o sistema apresenta limitações decorrentes do escopo estabelecido e da dependência de serviços externos. A disponibilidade e a precisão das informações estão condicionadas, em parte, aos dados fornecidos pelas APIs utilizadas. Além disso, o monitoramento periódico não garante o registro de todas as variações de preços ocorridas entre os intervalos de consulta. Ainda assim, a integração com serviços externos foi fundamental para evitar a dependência do cadastramento manual de informações em um sistema que requer grandes volumes de dados provenientes de diversas fontes. Em suma, as APIs representam tanto uma fonte de limitações quanto um meio de ampliar as possibilidades da aplicação.

Como possibilidades de trabalhos futuros, destacam-se a implementação de notificações personalizadas sobre reduções de preços, o estabelecimento de valores desejados pelos usuários, a ampliação da cobertura de lojas e plataformas e a realização de análises mais aprofundadas sobre o desempenho e a escalabilidade da aplicação.

Por fim, o desenvolvimento do Ocelot Games representou uma oportunidade de aplicar os conhecimentos adquiridos em sala de aula à resolução de um problema concreto. Mais do que a construção de uma aplicação funcional, o projeto proporcionou experiências relacionadas à tomada de decisões, à investigação de problemas, à revisão de soluções e à necessidade de conciliar diferentes aspectos técnicos na construção de um mesmo sistema.

## OCELOT GAMES: DEVELOPMENT OF A VIDEO GAME DEAL MONITORING SYSTEM

### ABSTRACT

The sale of video games through different digital stores provides consumers with various purchasing options but also makes it difficult to compare available commercial conditions. In this context, this study presents the development of Ocelot Games, a web-based system designed to centralize information about PC games, compare deals, and monitor price fluctuations. The development adopted an iterative and incremental approach, using the Java programming language, the Spring Boot framework, the PostgreSQL database management system, and web technologies. Information was obtained through the integration of the IGDB and IsThereAnyDeal APIs, requiring the development of mechanisms to match games across their respective catalogs. The implemented features include game search, deal showcases, price comparison, wishlist management, and automated price history recording. The test results demonstrated the operation of the evaluated features, although limitations related to external service dependency and catalog matching were acknowledged. The project enabled the practical integration of knowledge acquired in the Programming II, Software Engineering I, and Database II courses, resulting in a functional application designed to support consumer decision-making.

**Keywords:** Video games. Price monitoring. API integration. Software development. Database.

## REFERÊNCIAS

BRYNJOLFSSON, Erik; SMITH, Michael D. Frictionless commerce? A comparison of Internet and conventional retailers. **Management Science**, [S. l.], v. 46, n. 4, p. 563-585, abr. 2000. DOI: 10.1287/mnsc.46.4.563.12061. Disponível em: https://doi.org/10.1287/mnsc.46.4.563.12061. Acesso em: 2 dez. 2026.

CODD, Edgar F. A relational model of data for large shared data banks. **Communications of the ACM**, New York, v. 13, n. 6, p. 377-387, jun. 1970. DOI: 10.1145/362384.362685. Disponível em: https://doi.org/10.1145/362384.362685. Acesso em: 2 dez. 2026.

GOSLING, James; MCGILTON, Henry. **The Java Language Environment: a white paper**. Sun Microsystems, maio 1996. Disponível em: https://www.oracle.com/java/technologies/language-environment.html. Acesso em: 2 dez. 2026.

IGDB. **IGDB API docs**. Versão 4. [20--]. Disponível em: https://api-docs.igdb.com/. Acesso em: 2 dez. 2026.

ISTHEREANYDEAL. **IsThereAnyDeal API**. [20--]. Disponível em: https://docs.isthereanydeal.com/. Acesso em: 2 dez. 2026.

KELLY, Stephen; KLÉZL, Vojtech; ISRAILIDIS, John; MALONE, Neil; BUTLER, Stuart. Digital supply chain management in the videogames industry: a systematic literature review. **The Computer Games Journal**, [S. l.], v. 10, n. 1-4, p. 19-40, jun. 2021. DOI: 10.1007/s40869-020-00118-0. Disponível em: https://doi.org/10.1007/s40869-020-00118-0. Acesso em: 2 dez. 2026.

OBJECT MANAGEMENT GROUP (OMG). **Unified Modeling Language (UML)**. Versão 2.5.1. OMG, dez. 2017. Disponível em: https://www.omg.org/spec/UML/2.5.1. Acesso em: 2 dez. 2026.

POSTGRESQL GLOBAL DEVELOPMENT GROUP. **PostgreSQL 18.7 documentation**. c2026. Disponível em: https://www.postgresql.org/docs/18/. Acesso em: 2 dez. 2026.
