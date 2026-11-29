# Convoca — Noite de E-sports

Instância inicial do Convoca para campeonatos online entre amigos. Ela usa os eventos,
check-ins, equipes, avaliações, pagamentos e reconhecimentos do núcleo, e fornece as regras
específicas de e-sports.

## Regras implementadas

- **Perfil do jogador:** nickname e rank competitivo.
- **Configuração do grupo:** jogo, valor da inscrição e quantidade de equipes (duas por padrão).
- **Equipes:** ordena os jogadores por rank e distribui em zigue-zague entre as equipes para
  reduzir a diferença de habilidade.
- **Inscrição:** gera uma cobrança pendente do mesmo valor para cada jogador confirmado. Valor
  zero significa participação sem cobrança.
- **MVP da noite:** a política não abre votação; ao finalizar o evento, reconhece quem tiver a
  maior média nas avaliações daquele evento. Empates geram mais de um reconhecimento.

O núcleo não representa ainda o caixa acumulado nem o repasse do prêmio. Por enquanto, os
pagamentos representam as inscrições individuais; a distribuição do prêmio fica para uma etapa
posterior.

## Execução

Requer Java 17 e PostgreSQL. Por padrão, a instância usa o banco `convoca_esports` em
`localhost:5432`, com usuário e senha `postgres`. É possível substituir as configurações com as
variáveis `ESPORTS_DATABASE_URL`, `ESPORTS_DATABASE_USERNAME` e `ESPORTS_DATABASE_PASSWORD`.

Na raiz do repositório:

```bash
./mvnw -pl instancias/esports spring-boot:run
```

No Windows, use `./mvnw.cmd`.
