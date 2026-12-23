
# Contexto do Projeto — Palpitou API

Documento gerado para registrar o estado atual da arquitetura, escopo funcional, tecnologias, regras de negócio e pendências técnicas do projeto **Palpitou API**, servindo como fonte de verdade para continuidade de desenvolvimento.

---

## 1. Visão Geral

- **Propósito:** Aplicação backend para gestão de bolões de futebol, com foco inicial no Campeonato Brasileiro e no Campeonato Paulista.
- **Público-alvo:** Usuários organizadores e participantes de bolões de futebol em grupos de amigos, bolões corporativos ou plataformas de palpites.
- **Funcionalidades previstas:** Cadastro de usuários, times, campeonatos, jogos, criação e gestão de bolões, inscrições/participações com comprovação de pagamento (PIX), envio de palpites, cálculo automatizado de pontuação e ranking, além de premiações e dashboard consolidado.

---

## 2. Metodologia híbrida de desenvolvimento

O projeto segue o modelo **aprendizado supervisionado + automação inteligente**, preservando a autonomia do desenvolvedor e sua responsabilidade pelas decisões técnicas:

1. **Entender:** explicar problema, objetivo, escopo e conceitos da feature.
2. **Aprender:** ensinar os conceitos novos antes da implementação.
3. **Implementar juntos:** o desenvolvedor implementa uma parte importante com supervisão e revisão.
4. **Automatizar:** após compreender e aplicar o primeiro caso, delegar somente tarefas repetitivas que sigam o padrão aprendido.
5. **Revisar:** analisar com o desenvolvedor todas as alterações feitas por agentes, incluindo arquitetura, regras, diff e testes.
6. **Consolidar:** registrar aprendizado, padrões, decisões e atualizar a documentação.

Regras de negócio diferentes, conceitos novos e decisões arquiteturais não devem ser automatizados imediatamente. Devem ser estudados e implementados juntos primeiro. A comunicação deve ser objetiva, simples e conversacional, com uma etapa por vez e sem entregar implementações completas para simples cópia.

## 3. Escopo Funcional

- **Usuários (`User`):** Cadastro de participantes/administradores com controle de perfil (`Role`).
- **Times (`Time`):** Cadastro de clubes de futebol (nome, escudo, sigla).
- **Campeonatos (`Campeonato`):** Gestão de campeonatos por temporada (ex: Brasileirão, Paulistão) e status global.
- **Jogos (`Jogo`):** Partidas vinculadas a um campeonato, envolvendo mandante, visitante, data/hora, rodada, gols e status global.
- **Bolões (`Bolao`):** Grupos de bolões associados a um campeonato, com valor de inscrição, data de início/fim, status, participações e premiações.
- **Participações (`Participacao`):** Inscrição de usuários em bolões, associada a status de participação e comprovação de pagamento.
- **Pagamentos (`Pagamento`):** Registro de pagamentos via PIX (valor, status, nome do pagador, comprovante) vinculados ao usuário e ao bolão.
- **Palpites (`Palpite`):** Palpites de placares (gols mandante e visitante) enviados por usuários para partidas específicas, registrando pontos obtidos.
- **Premiações (`Premiacao`):** Definição de premiações por posição/valor/descrição em bolões.
- **Pontuação e Ranking (`PontuacaoService` / `RankingResponse`):** Cálculo automatizado de pontos por partida e geração de rankings por rodada/bolão.
- **Dashboard (`DashboardController` / `DashboardService`):** Visão consolidada de estatísticas e bolões.

---

## 4. Arquitetura Atual

A aplicação segue uma arquitetura em camadas padrão do Spring Boot:

- **Controller (`br.com.palpitou.controller`):** Exposição dos endpoints REST para todas as entidades e recursos (`BolaoController`, `CampeonatoController`, `DashboardController`, `JogoController`, `PagamentoController`, `PalpiteController`, `ParticipacaoController`, `PremiacaoController`, `TimeController`, `UserController`).
- **Service (`br.com.palpitou.service`):** Camada de regras de negócio (`BolaoService`, `CampeonatoService`, `DashboardService`, `JogoService`, `PagamentoService`, `PalpiteService`, `ParticipacaoService`, `PontuacaoService`, `PremiacaoService`, `TimeService`, `UserService`).
- **Repository (`br.com.palpitou.repository`):** Interfaces Spring Data JPA para persistência (`JpaRepository`).
- **Entity (`br.com.palpitou.entity`):** Entidades JPA mapeando tabelas relacionais (`User`, `Time`, `Campeonato`, `Jogo`, `Bolao`, `Participacao`, `Pagamento`, `Palpite`, `Premiacao`).
- **DTO / Mapper (`br.com.palpitou.dto` e `br.com.palpitou.mapper`):** Objetos de transferência de dados (Request, Response, PutRequest, PutResponse, Dashboard) e mappers.
- **Exception (`br.com.palpitou.exception`):** Tratamento global de exceções (`GlobalExceptionHandler`, `BusinessRuleException`, `ResourceNotFoundException`).
- **Security (`br.com.palpitou.security`):** Configuração do Spring Security (`SecurityConfig`).

---

## 5. Tecnologias

Confirmado no `pom.xml` e no código:
- **Java:** 17
- **Spring Boot:** 4.1.0
- **Spring Web / WebMVC**
- **Spring Data JPA**
- **Spring Security**
- **Spring Validation**
- **Lombok**
- **Banco de Dados:** H2 Database (em memória, modo `update`)
- **Documentação API:** SpringDoc OpenAPI / Swagger UI (versão `2.8.9`)
- **Build / Gerenciamento:** Maven
- **Testes:** JUnit 5 / Spring Boot Test starters (`spring-boot-starter-data-jpa-test`, `spring-boot-starter-security-test`, `spring-boot-starter-validation-test`, `spring-boot-starter-webmvc-test`)

---

## 6. Estado Atual (O que está implementado)

- **Estrutura Completa de CRUDs:** Controllers, services, repositories, entidades e DTOs implementados para Usuários, Times, Campeonatos, Jogos, Bolões, Participações, Pagamentos, Palpites e Premiações.
- **Dashboard:** Endpoints `/dashboard` e `/dashboard/boloes` funcionais.
- **Cálculo de Pontuação (`PontuacaoService`):** Lógica implementada para pontuar palpites com base em regras de placar exato, vencedor com gols exatos, vencedor simples e empate.
- **Testes automatizados:**
  - Testes unitários de serviços: `BolaoServiceTest`, `AuthServiceTest`, `CampeonatoServiceTest`, `DashboardServiceTest`, `PagamentoServiceTest`, `PalpiteServiceTest`, `ParticipacaoServiceTest`, `PontuacaoServiceTest`, `PremiacaoServiceTest`, `TimeServiceTest` e `UserServiceTest`.
  - Testes de segurança/token: `TokenServiceTest` e `UserDetailsServiceImplTest`.
  - Testes de controllers: `AuthControllerTest`, `BolaoControllerTest` e `CampeonatoControllerTest`.
  - Teste de carga do contexto: `ApiApplicationTests`.
  - Última execução verificada: **57 testes, 0 falhas, 0 erros e 0 ignorados**.

- **Separação do cadastro de usuários:**
  - Cadastro público utiliza `UserRegistrationRequest`, sem campo `role`.
  - O `UserService` define `Role.USER` no cadastro público.
  - Operação administrativa utiliza `UserRequestAdmin` e permanece protegida por `@PreAuthorize("hasRole('ADMIN')")` em `UserController`.
  - O `UserMapper` possui mapeamentos separados para os contextos público e administrativo, sem criptografar a senha; a criptografia permanece no service.

---

## 7. Regras de Negócio Confirmadas e Pendentes

### Confirmadas (por implementação):
- **Pontuação por Palpite (`PontuacaoService`):**
  - Placar exato: **10 pontos**.
  - Vencedor correto + gols do mandante/visitante corretos: **7 pontos**.
  - Vencedor correto (mandante ou visitante): **5 pontos**.
  - Empate previsto corretamente: **5 pontos**.
  - Outros cenários: **0 pontos**.
- **Validação de Inscrição/Pagamento:**
  - Verificação de pagamento aprovado (`Pagamento.isPagamentoAprovado`) para participação.
- **Validações de Campos:**
  - Uso de `@NotBlank`, `@NotNull`, `@Email` nas entidades e DTOs validados via Spring Validation (`@Valid`).

### A Confirmar / Pendentes de Negócio:
- Critérios de desempate no ranking geral do bolão.
- Regras para alteração ou exclusão de palpites após o início da partida (*a confirmar*).
- Regras de distribuição automática de premiações (*a confirmar*).

---

## 8. Pendências Técnicas

- **Segurança (Spring Security):**
  - JWT, BCrypt, sessão stateless e proteção inicial por roles já estão implementados.
  - O cadastro público foi separado do fluxo administrativo: `UserRegistrationRequest` não recebe `role` e o service atribui `Role.USER`.
  - Na criação de palpites, o `PalpiteService` agora usa o `User` armazenado como `principal` no `SecurityContext` para definir o proprietário e ignora o `userId` enviado pelo cliente para essa finalidade.
  - A validação de palpite duplicado usa a combinação do ID do usuário autenticado e do ID do jogo encontrado.
  - A autorização por propriedade foi implementada nas consultas individuais de palpites, pagamentos e participações, com `404 Not Found` para recursos de terceiros.
  - Ainda faltam autorização por propriedade em alteração e exclusão de palpites, proteção do perfil e proteção equivalente nos fluxos de criação, alteração e exclusão de pagamentos e participações.
  - Ainda faltam testes de integração do `SecurityFilterChain` para comprovar respostas `401`/`403` e validar JWT em contexto Spring real.
  - Ainda é necessário tratar de forma consistente tokens inválidos/expirados e revisar o segredo JWT padrão antes da homologação.
- **Persistência:**
  - Atualmente utiliza H2 Database em memória (`jdbc:h2:mem:palpitou`). Necessário configurar suporte a banco relacional persistente (PostgreSQL/MySQL) para ambiente de produção.
  - A coluna de senha e demais constraints devem ser validadas para o tamanho de hashes BCrypt e regras de integridade.
- **Validação de Erros:**
  - Tratamento de exceções consolidado via `GlobalExceptionHandler`, mas necessita revisão de códigos de status HTTP e mensagens de erro padronizadas.
- **Testes:**
  - A suíte atual possui 57 testes aprovados, mas faltam testes de integração para os controllers restantes, segurança real, repositórios e integração externa.

### Ponto de Continuidade — última atualização

- **Último bloco implementado:** autorização por propriedade nas consultas individuais de palpites, pagamentos e participações.
- **Implementação verificada:** `PalpiteService.buscar`, `PagamentoService.buscar` e `ParticipacaoService.buscar` obtêm o `User` autenticado pelo `SecurityContextHolder`, comparam seu ID ao proprietário do recurso e lançam `ResourceNotFoundException` quando o recurso pertence a terceiro. A criação de palpites também usa o usuário autenticado e ignora o `userId` do request para definir a propriedade.
- **Testes verificados:** testes específicos de `PagamentoServiceTest` e `ParticipacaoServiceTest`, além de `bash mvnw -q test` — 57 testes, 0 falhas, 0 erros e 0 ignorados. Os testes cobrem acesso do proprietário e rejeição de recurso de terceiro, limpando o `SecurityContext` após cada teste.
- **Estado Git verificado nesta sessão:** existem alterações locais não commitadas na documentação, nas instruções dos agentes, em `PalpiteService`/`PalpiteServiceTest` e nos services/testes de pagamentos e participações. Preservar todas as alterações; não fazer commit, push ou descarte sem solicitação explícita.
- **Limite do bloco atual:** ainda não foram implementadas autorização por propriedade em alteração e exclusão de palpites, proteção do perfil, nem proteção nos fluxos de criação, alteração e exclusão de pagamentos e participações.
- **Decisão de autorização:** recurso inexistente ou pertencente a outro usuário deve retornar `404 Not Found`, para não revelar a existência de IDs de terceiros.
- **Próximas três features prioritárias:**
  1. Autorização por propriedade dos recursos — impedir IDOR/BOLA em perfil, palpites, pagamentos e participações.
  2. Testes de segurança e integração dos controllers — validar `401`, `403`, roles, JWT e `SecurityFilterChain` real.
  3. Integridade de dados e preparação da persistência — corrigir constraints, revisar transações, validar BCrypt e preparar PostgreSQL.
- **Próxima feature indicada:** autorização por propriedade dos recursos.

**Instrução para continuidade:** na próxima sessão, consultar primeiro este documento e `docs/ROADMAP.md`. Usar este ponto de continuidade sem repetir a análise completa do projeto; fazer somente verificações pontuais quando houver dúvida ou inconsistência. Após confirmar o estado local, apresentar as três prioridades acima e indicar diretamente a autorização por propriedade como próxima feature.

---

## 9. Roadmap Proposto

### Fase 1: Fundação e Estrutura Básica (Concluído)
- Configuração do project, entidades principais, repositories, serviços e DTOs de todas as entidades.

### Fase 2: Lógica de Negócio e Testes Unitários (Concluído / Em andamento)
- Implementação do motor de pontuação (`PontuacaoService`), dashboard e testes unitários de serviços.

### Fase 3: Segurança e Autenticação (Planejado / Pendente)
- Implementação de autenticação (JWT), criptografia de senhas e autorização por perfis.

### Fase 4: Persistência Externa e Integrações (Planejado)
- Configuração de banco de dados persistente (PostgreSQL) e preparação para consumo de APIs de resultados de futebol externos.

### Fase 5: Testes de Integração e Documentação Final (Planejado)
- Cobertura de testes de integração, testes end-to-end e refinamento da documentação OpenAPI/Swagger.

---

## 10. Decisões e Cuidados

- **Padrões de Código:** Manter a separação clara entre Entities, DTOs (Request/Response/Put) e Services. Respeitar as anotações do Lombok (`@Getter`, `@Setter`, `@NoArgsConstructor`, `@RequiredArgsConstructor`).
- **Tratamento de Exceções:** Utilizar `BusinessRuleException` para violações de regras de negócio e `ResourceNotFoundException` para recursos não encontrados.
- **Proteção do Repositório:** Não alterar arquivos fora do escopo, preservar alterações locais não commitadas e nunca expor credenciais ou segredos.
