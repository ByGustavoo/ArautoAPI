# ArautoAPI

## O que é

API do Arauto, sistema de portaria para condomínios. O front é o `D:\Projetos\ArautoWeb`. O que cada
endpoint recebe, devolve e grava está no `ArautoAPI-contrato.md`, em `Downloads`. A Etapa 2 é feita em 9 partes, cada uma em um PR; o
merge só acontece com a action de testes verde. O README mostra em qual está.

## Tipo

Backend / API. Repositório `ByGustavoo/ArautoAPI`, com commits numerados `ART-<n>` a
partir do `ART-5`; antes a sigla era `VST`. O título do PR é só o código.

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
| Produção no Docker (9029) | `docker compose -f docker-compose-arautoapi.yml up -d --build`, com `.env` |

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
- **Passar o turno troca a sessão na mesma transação** (`SessaoService.passarTurno`): encerra a de quem passou e devolve o
  cookie de quem assumiu. O cookie é montado só em `SessaoCookie`.
- **A leitura de um recado é por pessoa** e é gravada com `ON CONFLICT DO NOTHING`, porque o site marca sozinho e repete.
- **Tela que junta mais de uma leitura usa `isolation = Isolation.REPEATABLE_READ`**, para ler tudo do mesmo instante. Sem
  isso, uma encomenda entregue entre duas leituras some das duas listas ou derruba a tela.
- **Dashboard e Relatórios usam a mesma conta**, a do `RelatorioService`, porque os números das duas telas têm de bater.
- **"Normal até esta hora" divide pelos dias desde a primeira entrada, até 30** (D6). Hoje não conta.
- **O sistema está preparado quando existe uma linha em `condominio`.** `POST /v1/preparacao` é aberto e só
  funciona uma vez.
- **Só um turno aberto e só um condomínio**, garantidos por índice único. O `pg_advisory_xact_lock` do
  `travar()` faz quem chega junto esperar e receber a recusa certa. O turno anterior é fechado com
  `saveAndFlush`, porque o Hibernate grava os novos antes de atualizar os antigos.
- **Toda mudança em usuário começa por `UsuarioRepository.travar()`**, inclusive entrar no sistema, e depois confere
  de novo quem está pedindo (`PermissaoService.buscarSindico`). Sem isso, dois síndicos que se desativassem ao mesmo
  tempo deixariam o sistema sem nenhum. Quem também mexe no turno trava primeiro os usuários e depois o turno.
- **Data e hora saem no horário do condomínio e sem segundos**, por `DataUtil.noHorarioDoCondominio` e `JsonConfig`.
  O front lê o texto pela posição; com fuso ou `Z`, a tela mostraria a hora errada.
- **"Quem e quando" é um `Autoria`** na entidade e um `AutoriaResponse` na saída.
- **`nome_busca` e `placa_busca` são calculadas pelo PostgreSQL** (`arauto.normalizar_nome` e `normalizar_placa`): sem
  acento, maiúscula, hífen nem espaço nas pontas. A API só lê. `TextoUtil` faz a mesma conta no Java: mudou uma, muda
  a outra.
- **Só um construtor público nas classes `@Embeddable`** (`Autoria`, `EnderecoUnidade`, `Validade`). Com o vazio também
  público, o MapStruct usa o vazio e grava tudo nulo, sem avisar.
- **`EnderecoUnidadeResponse` e `ValidadeResponse` não mandam campo nulo.** O front descobre se é casa pela existência
  do campo. Em todos os outros, campo sem valor vai como `null`.
- **Toda mudança em unidade, morador ou veículo começa por `UnidadeService.travarParaMudar`.**
- **Toda mudança em autorização, bloqueio ou entrada começa por `BloqueioService.travar`.** Sem isso, uma autorização ou
  entrada feita no mesmo instante do bloqueio passaria com a placa bloqueada.
- **A entrada bloqueada é o único erro com um campo a mais**: `EntradaBloqueadaResponse` leva o bloqueio junto.
- **`pessoas` guarda visitantes e entregadores, uma por nome.** Quem entra de novo só completa placa, documento e empresa
  que faltavam. A placa bloqueada sem nome vira `VisitanteDTO.SEM_NOME` na busca e nunca é guardada.
- **A Consulta compara nomes no Java** (`ComparacaoService`), e só depois lê as visitas de quem foi encontrado.
- **`dias` da validade: 0 é domingo.** No Java, `getDayOfWeek().getValue() % 7`. A conta de "vale no dia" fica só em
  `ValidadeUtil.valeEm`.
- **Os testes não contam com o "hoje" dos dados de exemplo**: as datas são do dia em que a migração rodou.
- **Só a rede da portaria abre o sistema.** `RedeFilter` compara o endereço da conexão com `REDE_PERMITIDA`
  (padrão: só o próprio computador) e ignora `X-Forwarded-For`, que qualquer um escreve. Com um servidor na
  frente da API, todas as chamadas chegam com o endereço dele: nesse caso, a regra vale também nele.
- **No Docker, a API vê o endereço da rede do Docker, não o do computador.** Por isso o compose publica a porta só em
  `127.0.0.1`, fixa a sub-rede e libera apenas o gateway dela. Abrir a porta para a rede deixaria qualquer um entrar.
- **Produção não usa o banco `arauto`**, que tem as migrações de `db/dev`: o Flyway recusa. O banco dela é outro.
- **Log leva id, nunca nome, documento, telefone, placa ou texto buscado.** `prod` não mostra SQL, e um conflito no banco
  registra só o nome da restrição. O que a tela repete sozinha (painel e resumo) é `DEBUG`.
- **Sem CORS.** O front chama a API pelo mesmo endereço (proxy do Vite em dev), e é isso que deixa o cookie ser
  `SameSite=Strict`. O cookie só leva `Secure` com `arautoapi.sessao.cookie-seguro: true`, porque o uso é em
  HTTP na rede do condomínio.
- **Dados de exemplo em `db/dev`**, usados por `dev` e `test` e retirados do jar no `bootJar`. As versões de
  `db/migration` e `db/dev` formam uma sequência só. Os ids de `usuarios` são os mesmos de `IDS_FICTICIOS` no
  front, que mistura dados reais e de exemplo até a parte 8.
- **Toda ação que a tela Registro de ações mostra é gravada em `acoes`**, por `AcaoService.salvar`, na mesma
  transação da própria ação.
