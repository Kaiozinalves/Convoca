# Convoca — Noite de E-sports

Instância do Convoca para organizar campeonatos online entre amigos. Ela reutiliza os fluxos de
grupos e eventos do framework e define as regras próprias de jogadores, equipes, inscrições,
avaliações, MVP e premiação.

## Regras implementadas

- **Perfil do jogador:** nickname e rank competitivo.
- **Configuração do grupo:** jogo, valor da inscrição e quantidade de equipes (duas por padrão).
- **Equipes:** ordena os jogadores por rank e distribui em zigue-zague entre as equipes para
  reduzir a diferença de habilidade.
- **Inscrição:** gera uma cobrança pendente do mesmo valor para cada jogador confirmado. Valor
  zero significa participação sem cobrança.
- **MVP da noite:** depois do evento, os participantes podem avaliar uns aos outros com notas de
  1 a 5. O MVP é quem tiver a maior média das avaliações recebidas. Empates reconhecem todos os
  participantes empatados.
- **Premiação:** considera as inscrições efetivamente pagas e divide o total igualmente entre os
  MVPs. Centavos restantes são distribuídos um a um, em ordem de participante. O administrador
  registra cada repasse.

## Fluxo principal

1. Cadastre um usuário e entre na aplicação.
2. Crie um grupo ou entre usando um código de convite. Informe nickname e rank.
3. Agende um evento; os integrantes confirmam presença.
4. O administrador fecha o check-in, forma as equipes e gera as inscrições.
5. O administrador confirma os pagamentos recebidos e inicia o evento.
6. Ao finalizar, o administrador abre uma janela de avaliação (em horas).
7. Os confirmados avaliam o desempenho dos outros participantes.
8. Depois do prazo, o administrador apura o MVP e calcula a premiação.
9. O administrador registra os repasses do prêmio.

## API

| Recurso | Rotas principais |
|---|---|
| Usuários | `POST /api/usuarios/cadastro`, `POST /api/usuarios/login`, `GET /api/usuarios/{id}` |
| Grupos | `POST /api/grupos`, `POST /api/grupos/entrar`, `GET /api/grupos?usuarioId=...` |
| Eventos | `POST /api/grupos/{id}/eventos`, `GET /api/grupos/{id}/eventos?usuarioId=...` |
| Presença e equipes | `POST /api/eventos/{id}/checkins`, `POST /api/eventos/{id}/fechar-checkin`, `GET /api/eventos/{id}/equipes?usuarioId=...` |
| Ciclo do evento | `POST /api/eventos/{id}/iniciar`, `POST /api/eventos/{id}/finalizar` |
| Avaliações e MVP | `POST /api/eventos/{id}/avaliacoes`, `POST /api/eventos/{id}/reconhecimentos/apurar`, `GET /api/eventos/{id}/reconhecimentos?usuarioId=...` |
| Inscrições | `GET /api/eventos/{id}/pagamentos?usuarioId=...`, `GET /api/usuarios/{id}/pagamentos`, `POST /api/pagamentos/{id}/confirmar` |
| Premiação | `POST /api/eventos/{id}/premios/distribuir`, `GET /api/eventos/{id}/premios?usuarioId=...`, `POST /api/eventos/{id}/premios/{premioId}/confirmar` |

Erros são devolvidos como JSON com mensagem e, para campos inválidos, detalhes por campo. As
operações recebem IDs de usuário nos pedidos; este MVP não emite token nem mantém sessão de
autenticação.

## Executar o backend

Requer Java 17 e PostgreSQL. Por padrão, a instância usa o banco `convoca_esports` em
`localhost:5432`, com usuário e senha `postgres`. É possível substituir as configurações com as
variáveis `ESPORTS_DATABASE_URL`, `ESPORTS_DATABASE_USERNAME` e `ESPORTS_DATABASE_PASSWORD`.

Na raiz do repositório:

```bash
./mvnw -pl instancias/esports spring-boot:run
```

No Windows, use `./mvnw.cmd`.

## Executar o frontend

Com o backend e o banco em execução:

```bash
cd instancias/esports/frontend
npm install
npm run dev
```

O Vite encaminha as chamadas `/api` para `http://localhost:8080`.
