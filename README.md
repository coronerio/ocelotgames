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

A IGDB é utilizada como fonte de informações relacionadas às características dos jogos eletrônicos. Por meio dessa API, a aplicação obtém dados como nome, descrição, imagem de capa, data de lançamento e avaliações. O acesso ao serviço ocorre mediante autenticação utilizando os mecanismos disponibilizados pela Twitch. A API IsThereAnyDeal é responsável pelo fornecimento das informações comerciais utilizadas pelo sistema, incluindo preços atuais, preços originais, percentuais de desconto, lojas responsáveis pela comercialização dos jogos e endereços eletrônicos das ofertas.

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
