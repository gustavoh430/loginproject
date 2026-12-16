# Arquitetura — loginproject

## Visão geral

O `loginproject` é uma aplicação Java 17 com Maven e Spring Boot. O `pom.xml`
confirma Spring Boot 3.2.11; a versão 3.0.13 mencionada anteriormente neste
documento estava desatualizada. O `README.md` ainda descreve uma organização
em camadas lógicas, enquanto a arquitetura registrada para a aplicação contém
portas de entrada, casos de uso e modelos de domínio, além de componentes HTTP,
JPA, segurança e observabilidade.

A demanda CORE-3 separa o núcleo das bordas por portas e adaptadores (HU-01,
HU-02; ADR-01, ADR-03). A implementação relaciona essa mudança a testes de
limites e compatibilidade (T-01 a T-20), mas a equivalência com uma baseline
anterior não foi comprovada (HU-03, RN-1; ADR-02). Os critérios arquiteturais
registrados para Q-1 são provisórios (suposição); não se deve declarar
conformidade final sem validar esses critérios.

A correção desta etapa implementa `equals` e `hashCode` em
`domain.model.UserRole`, comparando conjuntamente `id` e `name`. Instâncias
distintas com os mesmos valores são iguais e têm o mesmo hash; se qualquer um
dos campos diferir, não são iguais (T-14). A alteração não modifica os campos
do modelo nem declara mudanças intencionais nos contratos HTTP ou nos
mapeamentos JPA (HU-03, RN-1; RNF-02).

## Módulos e responsabilidades

- **Porta de entrada — `application.port.in.UsersOperations`:** define
  operações para consultar e salvar usuários, validar campos, verificar
  e-mail, alterar autoridades e salvar papéis. Usa `UserAccount` e
  `UserRole`.
- **Caso de uso — `application.usecase.UsersUseCase`:** implementa
  `UsersOperations` e recebe `UserPersistencePort` e `PasswordHashPort`.
  Instrumenta operações com `Observability.observe`.
- **Domínio — `domain.model.UserAccount` e `UserRole`:** modelos Java de
  usuário e papel, sem anotações JPA ou imports de Spring nos arquivos
  consultados. `UserRole.equals` e `UserRole.hashCode` usam os valores de
  `id` e `name` (T-14).
- **Adaptador HTTP — `resources.UsersResource`:** expõe as operações REST,
  encaminha operações de usuário a `UsersOperations` e usa
  `AuthenticationManager` e `JWTGenerator` no login. Os DTOs HTTP incluem
  `UserAccountRequestDTO`, `UserAccountResponseDTO`, `AuthResponseDTO`,
  `LoginDto` e `SetAuthoritiesDTO`.
- **Persistência — `entities.Users`, `entities.Role`, `repositories.UsersRepository`
  e `repositories.RolesRepository`:** `Users` e `Role` são entidades JPA e
  também implementam interfaces do Spring Security (`UserDetails` e
  `GrantedAuthority`, respectivamente).
- **Segurança — pacote `security`:** inclui `ImpUserDetailsService`,
  `WebSecurityConfig`, `JWTAuthenticationFilter` e `JWTGenerator`.
  `ImpUserDetailsService` consulta `UserDetailsLookupPort` e converte os
  papéis para `SimpleGrantedAuthority`.
- **Composição — `config.config`:** declara o bean `UsersOperations` como
  `UsersUseCase` e inicializa os papéis `ADMIN` e `USER` por meio da porta de
  entrada.
- **Observabilidade — `observability.Observability`:** cria spans OpenTelemetry,
  registra o contador `loginproject.operations`, o histograma
  `loginproject.operation.duration` em milissegundos e logs com operação,
  resultado e ID de correlação.
  `observability.CorrelationIdFilter` gera um UUID por requisição, define
  `X-Correlation-ID` na resposta e mantém o valor em `correlation_id` no MDC
  durante o processamento.
- **Exceções:** `resources.exceptions` e `services.exceptions` contêm handlers
  e tipos de exceção usados pela aplicação.

### Portas e adaptadores de saída: verificação pendente

`UsersUseCase`, `config.config` e `security.ImpUserDetailsService` importam
`UserPersistencePort`, `PasswordHashPort` e `UserDetailsLookupPort`.
`ArchitectureBoundaryTests` referencia
`adapters/out/persistence/JpaUserPersistenceAdapter.java` e
`adapters/out/security/SpringPasswordHashAdapter.java`, e verifica que
implementam as portas esperadas.

A relação de arquivos consultada para esta atualização não lista os adaptadores
nem `JpaUserPersistenceAdapterTests`. A implementação aprovada informa que os
testes de `JpaUserPersistenceAdapterTests` passaram após a correção de T-14.
Essa evidência é um resultado reportado pela implementação, não uma confirmação
independente da presença dos arquivos nesta consulta. Confirmar os arquivos e
a composição dos beans antes de considerar a integração de persistência, busca
de usuário e hash de senha verificada (T-03 a T-05, T-11; risco R-04 do
Solution Design).

A relação de arquivos fornecida não inclui `services.UsersService`.
`config.config` compõe `UsersOperations` com `UsersUseCase`, e
`LoginprojectApplicationTests` verifica a implementação da porta com
`UsersUseCase` (T-10). Isso não comprova, por si só, a remoção de toda
implementação duplicada na branch (ADR-04).

## Fluxos principais

### HTTP, autenticação e cadastro

`UsersResource` declara as seguintes rotas. Elas são limites de compatibilidade
a preservar, não evidência de equivalência comprovada (HU-03, RN-1; RNF-02;
ADR-02).

| Método | Caminho | Operação |
|---|---|---|
| `POST` | `/login/signup` | Valida e-mail, nome, idade e senha; verifica se o e-mail já existe; solicita o cadastro e retorna mensagem de sucesso. |
| `POST` | `/login/signin` | Autentica com `AuthenticationManager` e retorna token gerado por `JWTGenerator`. |
| `GET` | `/login/{email}` | Consulta usuário e monta `UserAccountResponseDTO`. |
| `POST` | `/login/authorities` | Solicita a alteração de autoridade e retorna mensagem de sucesso. |

O `README.md` contém exemplos descritivos de payloads e respostas, mas não
constitui uma baseline anterior executada. A comparação de respostas, erros,
efeitos de persistência e autenticação com uma referência aprovada permanece
pendente de Q-2. Não concluir que a compatibilidade foi comprovada apenas pela
existência de testes de caracterização (T-01, T-07; HU-03, RN-1).

No fluxo de autenticação, `ImpUserDetailsService` busca uma conta por
`UserDetailsLookupPort` e constrói um `User` do Spring Security com as
autoridades da conta. `UsersResource` autentica a solicitação de login e gera
o JWT. As regras efetivas de acesso também dependem de `WebSecurityConfig` e
dos filtros de segurança.

### Inicialização

`config.config` fornece o bean `UsersOperations` criado com `UsersUseCase`.
Seu `CommandLineRunner` tenta salvar os papéis `ADMIN` e `USER` usando a porta
de entrada. A inicialização da aplicação também depende dos beans das portas
de saída importadas pela configuração; a presença de todos os adaptadores não
foi confirmada na relação de arquivos consultada.

```mermaid
flowchart LR
    Client["Cliente HTTP"]
    Resource["UsersResource<br/>POST /login/signup<br/>POST /login/signin<br/>GET /login/{email}<br/>POST /login/authorities"]
    InPort["UsersOperations"]
    UseCase["UsersUseCase"]
    Domain["UserAccount / UserRole"]
    PersistencePort["UserPersistencePort"]
    LookupPort["UserDetailsLookupPort"]
    HashPort["PasswordHashPort"]
    OutAdapters["Adaptadores de saída<br/>presença a confirmar"]
    Repositories["UsersRepository<br/>RolesRepository"]
    Entities["Users / Role"]
    DB["MySQL"]
    Security["AuthenticationManager<br/>ImpUserDetailsService<br/>WebSecurityConfig"]
    JWT["JWTGenerator<br/>JWTAuthenticationFilter"]
    Observability["Observability<br/>CorrelationIdFilter"]

    Client --> Resource
    Resource --> InPort --> UseCase
    UseCase --> Domain
    UseCase --> PersistencePort --> OutAdapters
    UseCase --> HashPort --> OutAdapters
    Security --> LookupPort --> OutAdapters
    OutAdapters --> Repositories --> Entities --> DB
    Resource --> Security
    Resource --> JWT
    Resource --> Observability
    Client --> Observability
```

## Integrações

| Origem | Destino | Protocolo ou mecanismo | Dados |
|---|---|---|---|
| Cliente | `UsersResource` | HTTP/JSON | Cadastro, credenciais, consulta por e-mail e solicitação de alteração de autoridade. |
| `UsersResource` | `UsersOperations` | Chamada interna | Operações de usuário e papéis. |
| `UsersResource` | Spring Security e `JWTGenerator` | Chamada interna | Autenticação e geração de token no login. |
| `ImpUserDetailsService` | `UserDetailsLookupPort` | Chamada interna | Conta e papéis usados na autenticação. |
| Portas de saída | Implementações correspondentes | Chamada interna; presença dos adaptadores a confirmar nesta consulta | Persistência, busca para autenticação e codificação de senha. |
| Persistência JPA | MySQL | Spring Data JPA | Entidades `Users` e `Role`. |

## Dados

`Users` mapeia a tabela `tb_user` e a associação muitos-para-muitos
`usuarios_roles`; `Role` mapeia `tb_role`. A refatoração não declara alterações
intencionais nessas tabelas ou associações (RNF-02; HU-03, RN-1; ADR-02).
A equivalência dos dados persistidos não foi comprovada.

`application.properties` configura conexão com MySQL local, dialeto Hibernate
e `spring.jpa.hibernate.ddl-auto=create`, além da exibição de SQL. O arquivo
contém valores de conexão; não os reproduzir em documentação ou logs. A
relação de arquivos não confirma se há dados pessoais em uso nem quais
obrigações regulatórias se aplicam (Q-3; RNF-03).

## Decisões arquiteturais (ADR)

### ADR-01 — Completar os limites hexagonais

Manter `UsersResource` como adaptador HTTP e `UsersOperations` como porta de
entrada. Separar modelos de domínio das entidades JPA e encapsular persistência,
busca para autenticação e codificação de senha por portas e adaptadores
(HU-01, HU-02). A presença dos adaptadores de saída precisa ser confirmada
antes de declarar essa separação concluída.

### ADR-02 — Tratar comportamento observado como baseline provisória

Tratar os quatro caminhos HTTP, os contratos, o fluxo JWT e o esquema
persistido como limites de compatibilidade. Usar o comportamento atual
observável como baseline é uma proposta (suposição), não uma referência
aprovada para Q-2. A equivalência antes/depois não foi comprovada (HU-03,
RN-1; RNF-02).

### ADR-03 — Usar critérios arquiteturais verificáveis, sujeitos a Q-1

Os critérios a seguir são provisórios (suposição). Não declarar conformidade
final com arquitetura hexagonal ou SOLID sem confirmação de PO e TL:

- `domain` e `application` não importam Spring Web, Spring Data JPA,
  Jakarta Persistence ou Spring Security.
- Chamadas do núcleo a persistência e codificação de senha passam por portas.
- HTTP, coordenação de casos de uso, persistência/conversão e codificação de
  senha têm responsabilidades separadas.
- Implementações alternativas podem ser conectadas pelas portas sem adicionar
  dependências de framework ao caso de uso.
- Adaptadores respeitam os contratos das portas e se limitam às operações
  necessárias.

`ArchitectureBoundaryTests` verifica imports proibidos nos pacotes
`domain` e `application` e inspeciona o uso de portas e adaptadores. A
execução do teste e a presença de todos os arquivos referenciados não foram
confirmadas nesta consulta (HU-01, HU-02; RNF-01; T-11).

### ADR-04 — Manter uma única implementação da porta de entrada

`config.config` registra `UsersUseCase` como implementação de
`UsersOperations`. A ausência de outra implementação na branch precisa ser
confirmada antes de declarar que a composição não tem duplicidade.

## Regras, requisitos e perguntas em aberto

- **RN-1 / HU-03:** não alterar a lógica, as regras de negócio nem as
  funcionalidades existentes.
- **RNF-01:** isolamento arquitetural conforme os critérios provisórios de
  Q-1 (suposição).
- **RNF-02:** não alterar intencionalmente os quatro endpoints, seus payloads
  ou as tabelas existentes; equivalência observável ainda não comprovada.
- **RNF-03:** não introduzir campos persistidos ou novas categorias de dados.
  Dados pessoais e obrigações regulatórias não foram confirmados.
- **RNF-04:** não há metas aprovadas de latência ou disponibilidade; não
  introduzir chamadas de rede adicionais.
- **T-14:** `UserRole` compara por `id` e `name`; o hash é consistente com
  essa igualdade. A alteração é interna ao modelo de domínio e não muda os
  campos do modelo.

Permanecem em aberto: **Q-1**, critérios de conformidade hexagonal e SOLID;
**Q-2**, baseline e evidência para confirmar preservação; **Q-3**, dados
pessoais e restrições regulatórias. Não registrar essas perguntas como
resolvidas sem resposta de PO/TL.

## Como rodar e testar

O `pom.xml` confirma Java 17, Spring Boot 3.2.11 e Maven. Com Java 17 instalado,
os comandos Maven Wrapper a seguir são instruções de execução padrão
(suposição):

- Linux/macOS: `./mvnw test`
- Windows: `mvnw.cmd test`
- Linux/macOS: `./mvnw spring-boot:run`
- Windows: `mvnw.cmd spring-boot:run`

A configuração atual aponta para MySQL local em `application.properties`.
A aplicação depende de uma instância MySQL compatível e dos beans das portas
de saída. A inicialização local não foi comprovada nesta documentação.

A implementação aprovada reporta execução de `./mvnw -q -B test` com 33 testes,
0 falhas, 0 erros e 0 ignorados, e execução de
`./mvnw -q -B -DskipTests package` com sucesso. Esse resultado é o informado
para a implementação, não uma execução feita durante esta atualização
documental.

Para T-14, `UserRoleTests` verifica igualdade e hash para papéis com os mesmos
valores, desigualdade quando `id` ou `name` diferem, identidade do objeto,
comparação com `null` e papéis com campos nulos. A implementação também
reporta que os cinco casos de comparação em `JpaUserPersistenceAdapterTests`
passaram após a correção; a presença desse teste não foi confirmada na relação
de arquivos consultada.
