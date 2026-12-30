# ArautoAPI

## O que é

API do Arauto, sistema de portaria para condomínios. O front é o `D:\Projetos\GuaritaWeb` (repositório
`ArautoWeb`; só a pasta mantém o nome antigo). As decisões do produto estão na seção 11 do
`REQUISITOS.md` em `Downloads\Guarita-ideias-rodada-1`. A Etapa 2 é feita em 9 partes, cada uma aprovada
pelo usuário antes da próxima; o README mostra em qual está.

## Tipo

Backend / API. Repositório `ByGustavoo/ArautoAPI`, com commits numerados `VST-<n>`.

## Stack

Java 25, Spring Boot 4.1.1, Gradle Kotlin DSL, PostgreSQL 18 + Flyway, JPA, Spring Security 7,
MapStruct 1.6.3 + Lombok, Log4j2 (Logback excluído), Springdoc 3.1.0. O padrão de código é o da skill
`java-mvc-clean-architecture` e do `D:\Projetos\PrismaAPI`.

## Comandos

| Objetivo | Comando |
|---|---|
| Subir o banco (5434) | `docker compose -f docker-compose-postgres.yml up -d` |
| Rodar em dev (9019) | `./gradlew bootRun --args="--spring.profiles.active=dev"` com as `DATABASE_*` |
| Testes | `./gradlew test` |
| Jar | `./gradlew bootJar` |

## Convenções e armadilhas

- **Sessão própria, não a do servlet.** `SessaoFilter` lê o cookie `ARAUTO_SESSAO`, `SessaoService` confere
  na tabela `sessoes` (que guarda o SHA-256 do código). As regras por perfil estão em `SessaoService.vale` e
  em `SessaoRepository.deletarExpiradas`: mudou uma, muda a outra. O usuário é relido a cada chamada, então
  desativar alguém corta o acesso na hora.
- **Atualização automática não conta como uso.** O front manda `X-Atualizacao-Automatica: true` no que não
  veio de uma ação da pessoa. Sem isso, a tela aberta manteria o síndico logado para sempre. Vale para a
  atualização de 30 segundos da Portaria, na parte 5.
- **Quem fez a ação vem da sessão**, por `@AuthenticationPrincipal UsuarioDTO`, nunca do corpo.
- **`Request` entra, `Response` sai, `DTO` só circula dentro da API.** Três ou mais valores soltos em um método
  viram um objeto; no `@Query`, os campos dele são lidos com `:#{#objeto.campo}`.
- **Rota nova do síndico entra em `SegurancaConfig.definirPermissoes`** e no `SegurancaConfigTest`. O resto já
  exige sessão.
- **Entrar não pede senha.** A pessoa toca no próprio nome (`POST /v1/sessao` com o id). Se for porteiro, o
  `TurnoService.assumir` passa a portaria para ela na mesma transação; o síndico não mexe no turno.
- **O sistema está preparado quando existe uma linha em `condominio`.** `POST /v1/preparacao` é aberto e só
  funciona uma vez.
- **Só um turno aberto e só um condomínio**, garantidos por índice único. O `pg_advisory_xact_lock` do
  `travar()` faz quem chega junto esperar e receber a recusa certa. O turno anterior é fechado com
  `saveAndFlush`, porque o Hibernate grava os novos antes de atualizar os antigos.
- **Só a rede da portaria abre o sistema.** `RedeFilter` compara o endereço da conexão com `REDE_PERMITIDA`
  (padrão: só o próprio computador) e ignora `X-Forwarded-For`, que qualquer um escreve. Com um servidor na
  frente da API, todas as chamadas chegam com o endereço dele: nesse caso, a regra vale também nele.
- **Sem CORS.** O front chama a API pelo mesmo endereço (proxy do Vite em dev), e é isso que deixa o cookie ser
  `SameSite=Strict`. O cookie só leva `Secure` com `arautoapi.sessao.cookie-seguro: true`, porque o uso é em
  HTTP na rede do condomínio.
- **Dados de exemplo em `db/dev`**, usados por `dev` e `test` e retirados do jar no `bootJar`. As versões de
  `db/migration` e `db/dev` formam uma sequência só. Os ids de `usuarios` são os mesmos de `IDS_FICTICIOS` no
  front, que mistura dados reais e de exemplo até a parte 8.
- **Toda ação que a tela Registro de ações mostra é gravada em `acoes`**, por `AcaoService.salvar`, na mesma
  transação da própria ação.
