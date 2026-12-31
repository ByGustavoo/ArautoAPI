<div align="center"> <br>
  <img align="center" alt="arautoapi-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  API REST do <a href="https://github.com/ByGustavoo/ArautoWeb">Arauto</a>, construída em Spring Boot. O Arauto é um sistema de portaria para condomínios; esta API concentra a entrada no sistema, as permissões, as regras de negócio e a persistência em PostgreSQL.
</div>

<br> <br>

## 🚀 Ferramentas Utilizadas

* 🐳 Docker

* 🕊️ Flyway

* 📊 JaCoCo

* 📝 Log4j2

* 🔴 Lombok

* ☕️ Java 25

* 🧪 JUnit 5

* 🐘 PostgreSQL 18

* 🔐 Spring Security

* 🗺️ MapStruct 1.6.3

* 🟢 Spring Boot 4.1.1

* 🐘 Gradle 9.8.0 (Kotlin DSL)

* 📄 Springdoc OpenAPI 3.1.0 (Swagger UI)

<br>

## 📌 Status do Projeto

| Parte | O que entrega | Situação |
|---|---|---|
| 1 | Projeto, banco, primeira vez, entrar sem senha, sair e permissões | Construída |
| 2 | Usuários do sistema e dados do condomínio | Construída |
| 3 | Unidades, moradores e veículos | Construída |
| 4 | Autorizações e bloqueios | Construída |
| 5 | Portaria, Consulta, Registrar entrada e Entradas | Construída |
| 6 | Encomendas | Construída |
| 7 | Passagem de turno | Construída |
| 8 | Registro de ações, Dashboard e Relatórios | Construída |
| 9 | Revisão geral com dois perfis ao mesmo tempo | Construída |

<br>

## 🔎 Como Funciona

* **Sessão:** fica num cookie HttpOnly, que o código da página não consegue ler. O banco guarda só o resumo do código da sessão, nunca o próprio.

* **Fim da sessão:** a do porteiro acaba 12 horas depois de entrar, e a do síndico, depois de 30 minutos sem uso. Uma chamada com o cabeçalho `X-Atualizacao-Automatica: true` não conta como uso.

* **Primeira vez:** o sistema pede o nome do condomínio, dos síndicos e dos porteiros. Isso só acontece uma vez.

* **Entrar:** cada pessoa toca no próprio nome, sem senha. O porteiro que entra assume a portaria.

* **Quem pode abrir:** só os endereços em `REDE_PERMITIDA`. Os outros computadores recebem `403`.

* **Permissões:** toda rota exige sessão, e as do síndico respondem `403` ao porteiro. As regras ficam em `SegurancaConfig`.

<br>

## ⚙️ Pré-requisitos

* JDK 25 instalada

* Docker, para o PostgreSQL local

<br>

## 🔐 Variáveis de Ambiente

Obrigatórias nos perfis `dev` e `prod`:

| Variável | Descrição |
|---|---|
| `DATABASE_IP` | Host do PostgreSQL |
| `DATABASE_PORT` | Porta do PostgreSQL |
| `DATABASE_NAME` | Nome do banco |
| `DATABASE_USER` | Usuário do banco |
| `DATABASE_PASSWORD` | Senha do banco |

Opcional:

| Variável | Descrição |
|---|---|
| `REDE_PERMITIDA` | Endereços que podem abrir o sistema, separados por vírgula, como `127.0.0.1,192.168.0.0/24`. Sem ela, só o próprio computador |

No perfil `test`, `TestDataBaseConfig` assume `localhost:5434/arauto_teste` quando as variáveis não estão definidas.

<br>

## ▶️ Como Executar

```bash
# Sobe o PostgreSQL na porta 5434, com os bancos arauto e arauto_teste
docker compose -f docker-compose-postgres.yml up -d

# Ambiente de desenvolvimento (porta 9019)
./gradlew bootRun --args="--spring.profiles.active=dev"

# Ambiente de produção (porta 9029)
./gradlew bootRun --args="--spring.profiles.active=prod"
```

Produção no Docker, com as variáveis em um arquivo `.env` igual ao `.env.example`:

```bash
# Só na primeira vez, se o banco for o PostgreSQL do docker-compose-postgres.yml
docker exec ArautoPostgres createdb -U postgres arauto_prod

# Monta a imagem e sobe a API na porta 9029
docker compose -f docker-compose-arautoapi.yml up -d --build
```

O container só atende o computador onde está. Para abrir a outros, a regra de quem pode entrar precisa ficar no servidor
da frente, porque dentro do Docker a API vê todos com o mesmo endereço.

A aplicação sobe sob o context path `/ArautoAPI`. Em desenvolvimento, a documentação fica em
`http://localhost:9019/ArautoAPI/swagger-ui.html`; em produção, ela é desligada.

O banco de desenvolvimento já vem com um condomínio e usuários de exemplo, em `src/main/resources/db/dev`. O de
produção começa vazio, e essa pasta fica fora do jar.

<br>

## 📝 Logs

Cada linha traz a hora, a thread, o nível e a classe entre parênteses:

```
21:07:54.282 [http-nio-9029-exec-7] ERROR (UnidadeService) - A unidade já existe!
```

| Perfil | O que aparece |
|---|---|
| `dev` e `test` | Tudo, inclusive o SQL e os valores das consultas |
| `prod` | De `INFO` para cima, sem SQL. Também grava em `logs/ArautoAPI.log`, um arquivo por dia, guardado por 30 dias |

Os logs da API usam só ids: nome, documento, telefone e placa ficam de fora.

<br>

## 🔌 API

| Endpoint | O que faz |
|---|---|
| `GET /v1/sessao` | Diz se o sistema já foi preparado e quem está com a sessão aberta |
| `GET /v1/sessao/usuarios` | Lista quem pode entrar |
| `POST /v1/preparacao` | Cadastra o condomínio, os síndicos e os porteiros na primeira vez |
| `POST /v1/sessao` | Entra no sistema |
| `DELETE /v1/sessao` | Sai do sistema |
| `GET /v1/condominio` | Busca o condomínio, sem precisar entrar |
| `PUT /v1/condominio` | Muda o nome do condomínio |
| `GET /v1/usuarios` | Lista os usuários e quem está na portaria |
| `POST /v1/usuarios` | Cria um usuário |
| `PUT /v1/usuarios/{id}` | Edita um usuário |
| `POST /v1/usuarios/{id}/desativacao` | Desativa um usuário |
| `DELETE /v1/usuarios/{id}/desativacao` | Reativa um usuário |
| `GET /v1/unidades` | Lista as unidades, com moradores, veículos e vagas |
| `GET /v1/unidades/{chave}` | Busca a página de uma unidade, como `b-304` ou `casa-08` |
| `POST /v1/unidades` | Cadastra uma unidade |
| `PUT /v1/unidades/{chave}` | Edita o ramal e as vagas |
| `DELETE /v1/unidades/{chave}` | Exclui uma unidade sem histórico |
| `POST /v1/unidades/{chave}/moradores` | Adiciona um morador |
| `PUT /v1/unidades/{chave}/moradores/{id}` | Edita um morador |
| `DELETE /v1/unidades/{chave}/moradores/{id}` | Remove um morador |
| `POST /v1/unidades/{chave}/veiculos` | Adiciona um veículo |
| `PUT /v1/unidades/{chave}/veiculos/{id}` | Edita um veículo |
| `DELETE /v1/unidades/{chave}/veiculos/{id}` | Remove um veículo |
| `GET /v1/autorizacoes` | Lista as autorizações que não terminaram |
| `GET /v1/autorizacoes/esperados` | Lista quem é esperado hoje e ainda não entrou |
| `GET /v1/autorizacoes/{id}/pessoa` | Busca a pessoa de uma autorização |
| `POST /v1/autorizacoes` | Autoriza uma pessoa |
| `PUT /v1/autorizacoes/{id}` | Edita uma autorização |
| `DELETE /v1/autorizacoes/{id}` | Cancela uma autorização |
| `GET /v1/bloqueios` | Lista os bloqueios, com a última tentativa de entrada |
| `POST /v1/bloqueios` | Bloqueia uma pessoa, uma placa ou as duas |
| `POST /v1/bloqueios/{id}/desbloqueio` | Desbloqueia |
| `GET /v1/portaria/painel` | Busca o painel da Portaria |
| `GET /v1/portaria/resumo` | Busca os números do menu e do sino |
| `GET /v1/consultas?busca=` | Busca pessoas por nome ou placa |
| `GET /v1/consultas/pessoa?nome=` | Busca um visitante pelo nome inteiro |
| `GET /v1/entradas?dia=` | Busca as entradas de um dia |
| `POST /v1/entradas` | Registra uma entrada |
| `POST /v1/entradas/negadas` | Registra uma entrada negada |
| `POST /v1/entradas/{id}/anulacao` | Anula uma entrada registrada por engano |
| `GET /v1/encomendas` | Lista as encomendas pendentes e as retiradas dos últimos 30 dias |
| `POST /v1/encomendas` | Registra a chegada de uma encomenda |
| `POST /v1/encomendas/{id}/retirada` | Registra quem retirou a encomenda |
| `GET /v1/turnos/atual` | Busca a tela de Recados e os números do turno |
| `POST /v1/turnos` | Passa o turno e troca a sessão |
| `POST /v1/recados` | Escreve um recado |
| `POST /v1/recados/leituras` | Marca recados como lidos |
| `POST /v1/recados/{id}/resolucao` | Resolve um recado |
| `DELETE /v1/recados/{id}/resolucao` | Reabre um recado |
| `GET /v1/dashboard?inicio=&fim=` | Busca os números do Dashboard |
| `GET /v1/relatorios?inicio=&fim=` | Busca os relatórios do período |
| `GET /v1/acoes?inicio=&fim=` | Lista quem fez o quê no período |

Toda chamada que grava leva no cabeçalho `X-XSRF-TOKEN` o valor do cookie `XSRF-TOKEN`, criado na
primeira resposta da API.

<br>

## 🧪 Testes e Build

```bash
# Compilar
./gradlew classes

# Testes (gera o relatório JaCoCo em build/reports/jacoco)
./gradlew test

# Build sem testes
./gradlew clean build -x test
```

Os testes usam o PostgreSQL de verdade, no banco `arauto_teste`, e desfazem o que gravam.

Todo Pull Request para a `main` passa pela action `.github/workflows/workflow.yml`, que compila o projeto e roda os
testes em um PostgreSQL 18 criado só para ela.

<br>

## 📁 Estrutura

```
src/main/java/br/com/arautoapi
├── ArautoAPIApplication.java   # Classe de inicialização
├── config                      # Banco, permissões e leitura da sessão
├── controller                  # Um pacote por recurso: <Recurso>Controller + <Recurso>Docs
├── enums                       # Enums do domínio
├── exceptions                  # Exceções de negócio, dto e GlobalExceptionHandler
├── model                       # dto, entity e mapper (MapStruct)
├── repository                  # Repositórios Spring Data
├── service                     # Regras de negócio
└── util                        # Funções de texto e de data usadas por mais de uma classe

src/main/resources
├── application.yaml            # Configuração por perfil (dev, prod, test)
├── banner.txt                  # Banner com versão e data do build
├── log4j2.xml                  # Formato e destino dos logs
├── db/migration                # Migrations do Flyway
└── db/dev                      # Dados de exemplo, só nos perfis dev e test

src/test
├── java/br/com/arautoapi       # Testes de config, controller, repository e service
└── resources/requests          # Corpos das requisições dos testes
```

<br>

## 🖥️ Desenvolvedor

### 🔵 LinkedIn: [Gustavo Correa](https://www.linkedin.com/in/gustavo-chauar-correa-946168269/)
