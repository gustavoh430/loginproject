# Arquitetura — loginproject

## Visão geral

O `loginproject` é uma aplicação Spring Boot com Java 17 e Maven. O
`README.md` descreve a organização atual como camadas lógicas de controller,
service e repository. O código confirma `UsersResource`, `UsersService` e
repositórios Spring Data JPA, além de entidades e componentes de segurança.

A arquitetura-alvo desta demanda é separar o núcleo de aplicação e domínio
das integrações web, persistência e segurança por portas e adaptadores
(proposta para HU-01 e HU-02). A estrutura e os critérios observáveis de
conformidade dependem da resposta a Q-1. A alteração não deve modificar a
lógica, as regras de negócio nem as funcionalidades existentes (RN-1,
HU-03); a referência para verificar essa preservação depende de Q-2.

## Módulos e responsabilidades

### Estrutura atual confirmada

- `com.project.loginproject.resources`: contém `UsersResource`, controller
  REST com operações de cadastro, autenticação, consulta de usuário e
  alteração de autoridade.
- `com.project.loginproject.services`: contém `UsersService`, que implementa
  operações de usuário e acessa `UsersRepository` e `RolesRepository`.
- `com.project.loginproject.repositories`: contém `UsersRepository` e
  `RolesRepository`, interfaces Spring Data JPA.
- `com.project.loginproject.entities`: contém `Users` e `Role`, entidades JPA.
  `Users` também implementa `UserDetails`; `Role` implementa
  `GrantedAuthority`.
- `com.project.loginproject.security`: contém a configuração Spring Security,
  o serviço de detalhes do usuário e os componentes JWT.
- `com.project.loginproject.config`: contém `config`, que inicializa papéis
  por meio de `RolesRepository`.
- `com.project.loginproject.dto`: contém os DTOs de autenticação e alteração
  de autoridades.
- `com.project.loginproject.resources.exceptions` e
  `com.project.loginproject.services.exceptions`: contêm tratamento e tipos
  de exceção.

### Limites arquiteturais propostos

Os pacotes abaixo são limites-alvo propostos, não componentes já existentes.
Seus nomes e responsabilidades finais dependem dos critérios aprovados em Q-1.

- **Adaptador de entrada HTTP:** `UsersResource` e DTOs recebem e respondem
  solicitações HTTP; encaminham operações às portas de entrada propostas.
- **Aplicação:** casos de uso propostos coordenam as operações existentes em
  `UsersService`, sem depender de Spring MVC, JPA ou Spring Security.
- **Domínio:** núcleo proposto para regras e modelos independentes de
  frameworks. A extração de `Users` e `Role` desse limite depende de Q-1,
  pois hoje são entidades JPA e também integram tipos do Spring Security.
- **Portas de saída:** contratos propostos para persistência e serviços de
  autenticação necessários aos casos de uso.
- **Adaptadores de saída:** implementações propostas que encapsulam
  `UsersRepository`, `RolesRepository` e integrações de segurança.
- **Configuração e composição:** `config` e `WebSecurityConfig` permanecem
  na borda de configuração da aplicação; seus limites finais dependem de
  Q-1.

## Fluxos principais

Fluxo atual confirmado pelo código e limites-alvo propostos. As portas e os
casos de uso são conceitos-alvo; seus tipos ainda não existem.

```mermaid
flowchart LR
    Client["Cliente HTTP"]
    Resource["UsersResource<br/>POST /login/signup<br/>POST /login/signin<br/>GET /login/{email}<br/>POST /login/authorities"]
    InPort["Portas de entrada propostas"]
    UseCases["Casos de uso propostos<br/>operações atualmente em UsersService<br/>e autenticação"]
    OutPort["Portas de saída propostas"]
    Repositories["UsersRepository<br/>RolesRepository"]
    Entities["Users<br/>Role"]
    DB["MySQL<br/>configuração em application.properties"]
    Security["WebSecurityConfig<br/>ImpUserDetailsService<br/>JWTAuthenticationFilter<br/>JWTGenerator"]
    Exceptions["resources.exceptions<br/>services.exceptions"]

    Client --> Resource
    Resource --> InPort
    InPort --> UseCases
    UseCases --> OutPort
    OutPort --> Repositories
    Repositories --> Entities
    Entities --> DB
    Security --> Repositories
    Resource --> Security
    Resource --> Exceptions
```

Os endpoints listados são confirmados em `UsersResource`. O fluxo de
autenticação e autorização observado inclui `WebSecurityConfig`,
`ImpUserDetailsService`, `JWTAuthenticationFilter` e `JWTGenerator`.
Políticas e comportamento atuais devem ser tratados como referência a
preservar até a definição de Q-2; este documento não declara que sejam
validados ou corretos.

## Integrações

| Origem | Destino | Protocolo ou mecanismo | Dados |
|---|---|---|---|
| Cliente | `UsersResource` | HTTP/JSON | Dados de cadastro, credenciais, consulta por e-mail e solicitação de alteração de autoridade; contratos descritos em `README.md` |
| Aplicação | MySQL | Spring Data JPA/JDBC | Entidades `Users` e `Role`; configuração de conexão em `application.properties` |
| Spring Security | `UsersRepository` por `ImpUserDetailsService` | Chamada interna | Usuário e autoridades usados na autenticação |
| Aplicação | JWT | Componentes internos Spring Security/JWT | Geração e processamento de token por componentes no pacote `security` |

## Dados

`Users` está mapeada para a tabela `tb_user`, com associação muitos-para-muitos
a `Role` pela tabela `usuarios_roles`. `Role` está mapeada para `tb_role`.
Essas informações estão nas anotações JPA de `Users` e `Role`.

`application.properties` configura a conexão MySQL, o dialeto Hibernate e
`spring.jpa.hibernate.ddl-auto=create`. O arquivo também contém valores de
configuração de conexão; não os reproduzir neste documento. Não está
confirmado se há dados pessoais em uso nem quais obrigações regulatórias se
aplicam (Q-3).

A proposta arquitetural não inclui mudanças intencionais no esquema ou nos
dados persistidos (suposição derivada de RN-1). A referência para confirmar
preservação de comportamento e de persistência depende de Q-2.

## Decisões (ADR)

### ADR-01 — Separar o núcleo dos adaptadores

- **Contexto:** O código atual usa camadas de recursos, serviços e
  repositórios; HU-01 solicita arquitetura hexagonal.
- **Decisão:** Propor portas de entrada e saída entre os casos de uso e os
  adaptadores HTTP, persistência e segurança. Os critérios para avaliar os
  limites dependem de Q-1.
- **Alternativas:** Manter apenas a organização atual em camadas; ou fazer
  uma reescrita ampla de tecnologias e contratos.
- **Consequências:** As dependências do núcleo ficam explícitas, mas a
  conformidade não pode ser aprovada sem os critérios observáveis de Q-1.
  A mudança deve preservar lógica, regras e funcionalidades (RN-1).

### ADR-02 — Tratar comportamento existente como limite de compatibilidade

- **Contexto:** RN-1 e HU-03 exigem preservar o comportamento; Q-2 ainda não
  definiu a referência nem os casos de comparação.
- **Decisão:** Usar os endpoints e componentes atuais como limites observados
  para a proposta, sem declarar equivalência comportamental comprovada.
- **Alternativas:** Alterar contratos durante a reorganização; ou presumir
  preservação sem uma referência aprovada.
- **Consequências:** A preservação não pode ser verificada nem aprovada até
  que Q-2 seja respondida.

### ADR-03 — Não presumir critérios de conformidade

- **Contexto:** HU-01 e HU-02 pedem conformidade hexagonal e SOLID, mas Q-1
  mantém em aberto os critérios observáveis.
- **Decisão:** Registrar os limites-alvo como proposta e não afirmar que a
  estrutura atual, ou a proposta, já atende aos critérios hexagonais e a
  cada princípio SOLID.
- **Alternativas:** Definir critérios sem aprovação de PO e TL; ou declarar
  conformidade sem evidência.
- **Consequências:** A avaliação verificável de HU-01 e HU-02 depende de Q-1.

## Como rodar

O repositório contém `mvnw` e `pom.xml`, com Spring Boot 3.0.2 e Java 17.
Com Java 17 instalado, os comandos Maven Wrapper a seguir são uma forma
padrão de iniciar a aplicação (suposição; não há instruções de execução
confirmadas no `README.md`):

- Linux/macOS: `./mvnw spring-boot:run`
- Windows: `mvnw.cmd spring-boot:run`

A configuração atual aponta para MySQL local em `application.properties`;
a aplicação depende de uma instância compatível disponível conforme essa
configuração.
