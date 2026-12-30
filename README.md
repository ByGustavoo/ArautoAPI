<div align="center"> <br>
  <img align="center" alt="arautoapi-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  API REST do <a href="https://github.com/ByGustavoo/ArautoWeb">Arauto</a>, construída em Spring Boot. O Arauto é um sistema de portaria para condomínios; esta API concentra o login, as permissões, as regras de negócio e a persistência em PostgreSQL.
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
| 1 | Projeto, banco, Login, sair e permissões | Construída |
| 2 | Usuários do sistema e dados do condomínio | A fazer |
| 3 | Unidades, moradores e veículos | A fazer |
| 4 | Autorizações e bloqueios | A fazer |
| 5 | Portaria, Consulta, Registrar entrada e Entradas | A fazer |
| 6 | Encomendas | A fazer |
| 7 | Passagem de turno | A fazer |
| 8 | Registro de ações, Dashboard e Relatórios | A fazer |
| 9 | Revisão geral com dois perfis ao mesmo tempo | A fazer |

<br>

## 🔎 Como Funciona

* **Sessão:** fica num cookie HttpOnly, que o código da página não consegue ler. O banco guarda só o resumo do código da sessão, nunca o próprio.

* **Fim da sessão:** a do porteiro acaba 12 horas depois do Login, e a do síndico, depois de 30 minutos sem uso. Uma chamada com o cabeçalho `X-Atualizacao-Automatica: true` não conta como uso.

* **Senhas:** guardadas com BCrypt. Depois de 5 erros seguidos, o usuário espera 5 minutos, mesmo que acerte a senha nesse tempo. A resposta 429 leva os segundos que faltam no cabeçalho `Retry-After`.

* **Senha provisória:** não abre a sessão. A pessoa cria a própria senha primeiro.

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

Obrigatórias só enquanto o banco não tem síndico, na primeira vez que a API sobe em `prod`:

| Variável | Descrição |
|---|---|
| `SINDICO_NOME` | Nome completo do primeiro síndico |
| `SINDICO_USUARIO` | Usuário dele, com letras minúsculas, números e ponto |
| `SINDICO_SENHA_PROVISORIA` | Senha do primeiro acesso, trocada por ele na própria tela |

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

A aplicação sobe sob o context path `/ArautoAPI`. Em desenvolvimento, a documentação fica em
`http://localhost:9019/ArautoAPI/swagger-ui.html`; em produção, ela é desligada.

O banco de desenvolvimento já vem com usuários de exemplo, em `src/main/resources/db/dev`. O de
produção começa vazio, e essa pasta fica fora do jar.

<br>

## 🔌 API

| Endpoint | O que faz |
|---|---|
| `GET /v1/sessao` | Diz quem está com a sessão aberta, ou `204` quando não há ninguém |
| `POST /v1/sessao` | Entra no sistema |
| `POST /v1/sessao/senha` | Troca a senha provisória e entra |
| `DELETE /v1/sessao` | Sai do sistema |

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
└── service                     # Regras de negócio

src/main/resources
├── application.yaml            # Configuração por perfil (dev, prod, test)
├── banner.txt                  # Banner com versão e data do build
├── log4j2.xml                  # Configuração de logging
├── db/migration                # Migrations do Flyway
└── db/dev                      # Dados de exemplo, só nos perfis dev e test

src/test
├── java/br/com/arautoapi       # Testes de config, controller, repository e service
└── resources/requests          # Corpos das requisições dos testes
```

<br>

## 🖥️ Desenvolvedor

### 🔵 LinkedIn: [Gustavo Correa](https://www.linkedin.com/in/gustavo-chauar-correa-946168269/)
