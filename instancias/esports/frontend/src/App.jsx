import { useEffect, useMemo, useState } from 'react'
import { api, json } from './api.js'

const ranks = ['FERRO', 'BRONZE', 'PRATA', 'OURO', 'PLATINA', 'DIAMANTE', 'MESTRE', 'DESAFIANTE']

function App() {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('convoca-esports-user')) } catch { return null }
  })
  const [groups, setGroups] = useState([])
  const [selectedGroup, setSelectedGroup] = useState(null)
  const [events, setEvents] = useState([])
  const [notice, setNotice] = useState(null)
  const [busy, setBusy] = useState(false)

  async function run(action, successMessage) {
    setBusy(true)
    setNotice(null)
    try {
      const result = await action()
      if (successMessage) setNotice({ kind: 'success', text: successMessage })
      return result
    } catch (error) {
      setNotice({ kind: 'error', text: error.message })
      return null
    } finally {
      setBusy(false)
    }
  }

  async function loadGroups(currentUser = user) {
    if (!currentUser) return
    const result = await api(`/grupos?usuarioId=${currentUser.id}`)
    setGroups(result)
    if (selectedGroup) {
      const updated = result.find((group) => group.id === selectedGroup.id)
      setSelectedGroup(updated || null)
    }
  }

  async function loadEvents(group = selectedGroup) {
    if (!group || !user) return
    setEvents(await api(`/grupos/${group.id}/eventos?usuarioId=${user.id}`))
  }

  useEffect(() => {
    if (!user) return
    loadGroups(user).catch((error) => setNotice({ kind: 'error', text: error.message }))
  }, [user?.id])

  useEffect(() => {
    if (!selectedGroup || !user) {
      setEvents([])
      return
    }
    loadEvents(selectedGroup).catch((error) => setNotice({ kind: 'error', text: error.message }))
  }, [selectedGroup?.id, user?.id])

  function enterSession(value) {
    localStorage.setItem('convoca-esports-user', JSON.stringify(value))
    setUser(value)
    setSelectedGroup(null)
    setNotice({ kind: 'success', text: `Olá, ${value.nome}!` })
  }

  function leaveSession() {
    localStorage.removeItem('convoca-esports-user')
    setUser(null)
    setGroups([])
    setSelectedGroup(null)
    setNotice(null)
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#inicio" onClick={() => setSelectedGroup(null)}>
          <span className="brand-mark">C</span>
          <span>convoca<span className="brand-light">/esports</span></span>
        </a>
        {user && <div className="user-menu"><span className="online-dot" />{user.apelido || user.nome}<button className="button button-quiet" onClick={leaveSession}>Sair</button></div>}
      </header>

      <main className="main-content">
        {notice && <div className={`notice notice-${notice.kind}`} role="status">{notice.text}<button aria-label="Fechar aviso" onClick={() => setNotice(null)}>×</button></div>}
        {!user ? (
          <AuthPanel onSession={enterSession} run={run} busy={busy} />
        ) : (
          <>
            <section className="welcome-row">
              <div>
                <p className="eyebrow">NOITE DE E-SPORTS</p>
                <h1>{selectedGroup ? selectedGroup.nome : `Bem-vindo, ${user.apelido || user.nome}`}</h1>
                <p className="muted">Organize a próxima partida, monte as equipes e acompanhe o MVP.</p>
              </div>
              {selectedGroup && <button className="button button-quiet" onClick={() => setSelectedGroup(null)}>← Meus grupos</button>}
            </section>
            {!selectedGroup ? (
              <GroupHome groups={groups} user={user} run={run} busy={busy}
                onChanged={loadGroups} onSelect={setSelectedGroup} />
            ) : (
              <GroupDashboard group={selectedGroup} events={events} user={user} run={run} busy={busy}
                onRefresh={() => Promise.all([loadGroups(), loadEvents()])} />
            )}
          </>
        )}
      </main>
      <footer className="footer">Convoca · uma noite boa começa com todo mundo confirmado.</footer>
    </div>
  )
}

function AuthPanel({ onSession, run, busy }) {
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({ nome: '', apelido: '', email: '', senha: '' })
  const update = (field) => (event) => setForm((old) => ({ ...old, [field]: event.target.value }))

  async function submit(event) {
    event.preventDefault()
    const path = mode === 'login' ? '/usuarios/login' : '/usuarios/cadastro'
    const result = await run(() => api(path, json('POST', form)), mode === 'login' ? null : 'Cadastro criado.')
    if (result) onSession(result)
  }

  return (
    <section className="auth-layout">
      <div className="hero-copy">
        <p className="eyebrow">SEU GRUPO. SUA PARTIDA.</p>
        <h1>Chame a galera.<br /><span>O jogo começa aqui.</span></h1>
        <p className="muted">Crie seu grupo, confirme presença, equilibre os times por rank e descubra quem foi o MVP da noite.</p>
        <div className="feature-row"><span>01 · Grupos</span><span>02 · Times</span><span>03 · MVP</span></div>
      </div>
      <form className="panel auth-card" onSubmit={submit}>
        <div className="tabs"><button type="button" className={mode === 'login' ? 'tab active' : 'tab'} onClick={() => setMode('login')}>Entrar</button><button type="button" className={mode === 'cadastro' ? 'tab active' : 'tab'} onClick={() => setMode('cadastro')}>Criar conta</button></div>
        <h2>{mode === 'login' ? 'Bom ver você de volta' : 'Crie sua conta'}</h2>
        {mode === 'cadastro' && <><Field label="Nome" value={form.nome} onChange={update('nome')} required /><Field label="Apelido (opcional)" value={form.apelido} onChange={update('apelido')} /></>}
        <Field label="E-mail" type="email" value={form.email} onChange={update('email')} required />
        <Field label="Senha" type="password" value={form.senha} onChange={update('senha')} required />
        <button className="button button-primary button-wide" disabled={busy}>{busy ? 'Aguarde…' : mode === 'login' ? 'Entrar' : 'Cadastrar'}</button>
        <p className="helper-text">A senha é protegida antes de ser armazenada.</p>
      </form>
    </section>
  )
}

function GroupHome({ groups, user, run, busy, onChanged, onSelect }) {
  const [createOpen, setCreateOpen] = useState(false)
  const [joinOpen, setJoinOpen] = useState(false)
  const [create, setCreate] = useState({ nome: '', jogo: '', valorInscricao: '0', quantidadeEquipes: '2', nicknameFundador: '', rankFundador: 'OURO' })
  const [join, setJoin] = useState({ codigoConvite: '', nickname: '', rank: 'OURO' })
  const updateCreate = (field) => (event) => setCreate((old) => ({ ...old, [field]: event.target.value }))
  const updateJoin = (field) => (event) => setJoin((old) => ({ ...old, [field]: event.target.value }))

  async function createGroup(event) {
    event.preventDefault()
    const body = { ...create, fundadorId: user.id, valorInscricao: Number(create.valorInscricao), quantidadeEquipes: Number(create.quantidadeEquipes) }
    const result = await run(() => api('/grupos', json('POST', body)), 'Grupo criado.')
    if (result) {
      await onChanged(user)
      onSelect(result)
      setCreateOpen(false)
    }
  }

  async function joinGroup(event) {
    event.preventDefault()
    const result = await run(() => api('/grupos/entrar', json('POST', { ...join, usuarioId: user.id })), 'Você entrou no grupo.')
    if (result) {
      await onChanged(user)
      onSelect(result)
      setJoinOpen(false)
    }
  }

  return (
    <div className="dashboard-grid">
      <section className="section-block">
        <div className="section-heading"><div><p className="eyebrow">SUA COMUNIDADE</p><h2>Meus grupos <span className="count-pill">{groups.length}</span></h2></div><div className="button-row"><button className="button button-secondary" onClick={() => { setJoinOpen(!joinOpen); setCreateOpen(false) }}>Entrar com convite</button><button className="button button-primary" onClick={() => { setCreateOpen(!createOpen); setJoinOpen(false) }}>＋ Novo grupo</button></div></div>
        {createOpen && <form className="panel form-grid" onSubmit={createGroup}>
          <h3 className="form-title">Novo grupo de e-sports</h3>
          <Field label="Nome do grupo" value={create.nome} onChange={updateCreate('nome')} required />
          <Field label="Jogo" value={create.jogo} onChange={updateCreate('jogo')} placeholder="Ex.: Valorant" required />
          <Field label="Inscrição por jogador (R$)" type="number" min="0" step="0.01" value={create.valorInscricao} onChange={updateCreate('valorInscricao')} />
          <Field label="Quantidade de equipes" type="number" min="2" value={create.quantidadeEquipes} onChange={updateCreate('quantidadeEquipes')} />
          <Field label="Seu nickname no jogo" value={create.nicknameFundador} onChange={updateCreate('nicknameFundador')} required />
          <SelectField label="Seu rank" value={create.rankFundador} onChange={updateCreate('rankFundador')} options={ranks} />
          <div className="form-actions"><button className="button button-primary" disabled={busy}>Criar grupo</button></div>
        </form>}
        {joinOpen && <form className="panel form-grid join-form" onSubmit={joinGroup}>
          <h3 className="form-title">Entrar em um grupo</h3>
          <Field label="Código de convite" value={join.codigoConvite} onChange={updateJoin('codigoConvite')} required />
          <Field label="Seu nickname" value={join.nickname} onChange={updateJoin('nickname')} required />
          <SelectField label="Seu rank" value={join.rank} onChange={updateJoin('rank')} options={ranks} />
          <div className="form-actions"><button className="button button-primary" disabled={busy}>Entrar no grupo</button></div>
        </form>}
        {groups.length ? <div className="group-grid">{groups.map((group) => <button className="group-card" key={group.id} onClick={() => onSelect(group)}>
          <div className="group-card-top"><span className="game-icon">{(group.jogo || 'G').slice(0, 1).toUpperCase()}</span><span className="arrow">↗</span></div>
          <p className="eyebrow">{group.jogo || 'E-SPORTS'}</p><h3>{group.nome}</h3>
          <div className="group-meta"><span>{group.quantidadeEquipes} equipes</span><span>{money(group.valorInscricao)} / jogador</span></div>
          <div className="invite-code">Convite <strong>{group.codigoConvite}</strong></div>
        </button>)}</div> : <div className="empty-state"><div className="empty-icon">⌘</div><h3>Seu próximo time começa aqui</h3><p>Crie um grupo ou entre com um código de convite.</p></div>}
      </section>
      <aside className="side-note panel"><span className="side-kicker">COMO FUNCIONA</span><div className="step"><b>1</b><div><strong>Reúna seu grupo</strong><span>Convide quem joga com você.</span></div></div><div className="step"><b>2</b><div><strong>Confirme presença</strong><span>Saiba quem vai participar.</span></div></div><div className="step"><b>3</b><div><strong>Jogue e avalie</strong><span>Encontre o destaque da noite.</span></div></div></aside>
    </div>
  )
}

function GroupDashboard({ group, events, user, run, busy, onRefresh }) {
  const [scheduleOpen, setScheduleOpen] = useState(false)
  const [date, setDate] = useState('')
  const [time, setTime] = useState('20:00')

  async function schedule(event) {
    event.preventDefault()
    const result = await run(() => api(`/grupos/${group.id}/eventos`, json('POST', { usuarioId: user.id, data: date, hora: time })), 'Evento agendado.')
    if (result) {
      setScheduleOpen(false)
      setDate('')
      await onRefresh()
    }
  }

  return (
    <div className="group-dashboard">
      <section className="group-banner panel">
        <div><p className="eyebrow">{group.jogo}</p><h2>{group.nome}</h2><p className="muted">Inscrição de {money(group.valorInscricao)} por pessoa · {group.quantidadeEquipes} equipes</p></div>
        <div className="invite-box"><span>CÓDIGO DE CONVITE</span><strong>{group.codigoConvite}</strong></div>
      </section>
      <section className="section-block events-section">
        <div className="section-heading"><div><p className="eyebrow">AGENDA</p><h2>Eventos <span className="count-pill">{events.length}</span></h2></div><button className="button button-primary" onClick={() => setScheduleOpen(!scheduleOpen)}>＋ Agendar evento</button></div>
        {scheduleOpen && <form className="panel schedule-form" onSubmit={schedule}><Field label="Data" type="date" value={date} onChange={(e) => setDate(e.target.value)} required /><Field label="Horário" type="time" value={time} onChange={(e) => setTime(e.target.value)} required /><button className="button button-primary" disabled={busy}>Agendar</button></form>}
        {events.length ? <div className="event-list">{events.map((event) => <EventCard key={event.id} event={event} group={group} user={user} run={run} busy={busy} onRefresh={onRefresh} />)}</div> : <div className="empty-state compact"><div className="empty-icon">◷</div><h3>Nenhum evento agendado</h3><p>Marque a próxima sessão do grupo.</p></div>}
      </section>
    </div>
  )
}

function EventCard({ event, group, user, run, busy, onRefresh }) {
  const [attendees, setAttendees] = useState([])
  const [teams, setTeams] = useState([])
  const [payments, setPayments] = useState([])
  const [eventPayments, setEventPayments] = useState([])
  const [awards, setAwards] = useState([])
  const [prizes, setPrizes] = useState([])
  const [showEvaluation, setShowEvaluation] = useState(false)
  const [evaluation, setEvaluation] = useState({ avaliadoId: '', nota: '5', comentario: '' })
  const isPresent = attendees.some((person) => person.usuarioId === user.id)
  const others = attendees.filter((person) => person.usuarioId !== user.id)
  const canEvaluate = event.status === 'FINALIZADO' && others.length > 0

  async function load() {
    const [confirmed, ownPayments, eventCharges, recognitions, savedTeams, eventPrizes] = await Promise.all([
      api(`/eventos/${event.id}/checkins?usuarioId=${user.id}`).catch(() => []),
      api(`/usuarios/${user.id}/pagamentos`).catch(() => []),
      api(`/eventos/${event.id}/pagamentos?usuarioId=${user.id}`).catch(() => []),
      api(`/eventos/${event.id}/reconhecimentos?usuarioId=${user.id}`).catch(() => []),
      api(`/eventos/${event.id}/equipes?usuarioId=${user.id}`).catch(() => []),
      api(`/eventos/${event.id}/premios?usuarioId=${user.id}`).catch(() => []),
    ])
    setAttendees(confirmed)
    setPayments(ownPayments.filter((payment) => payment.eventoId === event.id))
    setEventPayments(eventCharges)
    setAwards(recognitions)
    setTeams(savedTeams)
    setPrizes(eventPrizes)
  }

  useEffect(() => { load() }, [event.id, user.id])

  async function action(call, message) {
    const result = await run(call, message)
    if (result !== null || message) {
      await load()
      await onRefresh()
    }
    return result
  }

  async function closeCheckin() {
    const result = await action(() => api(`/eventos/${event.id}/fechar-checkin`, json('POST', { usuarioId: user.id })), 'Equipes formadas e inscrições geradas.')
    if (result) setTeams(result)
  }

  async function submitEvaluation(e) {
    e.preventDefault()
    const result = await action(() => api(`/eventos/${event.id}/avaliacoes`, json('POST', {
      avaliadorId: user.id,
      avaliadoId: Number(evaluation.avaliadoId),
      nota: Number(evaluation.nota),
      comentario: evaluation.comentario || null,
    })), 'Avaliação registrada.')
    if (result) setShowEvaluation(false)
  }

  async function settleAward() {
    await action(() => api(`/eventos/${event.id}/reconhecimentos/apurar`, json('POST', { usuarioId: user.id })), 'Apuração concluída.')
  }

  async function distributePrize() {
    await action(() => api(`/eventos/${event.id}/premios/distribuir`, json('POST', { usuarioId: user.id })), 'Prêmio calculado e distribuído entre os MVPs.')
  }

  async function confirmPayment(paymentId) {
    await action(() => api(`/pagamentos/${paymentId}/confirmar`, json('POST', { usuarioId: user.id })), 'Pagamento confirmado.')
  }

  const statusLabel = { AGENDADO: 'Agendado', EM_ANDAMENTO: 'Em andamento', FINALIZADO: 'Finalizado', CANCELADO: 'Cancelado' }[event.status] || event.status

  return (
    <article className="event-card panel">
      <div className="event-header">
        <div className="event-date"><span>{new Date(`${event.data}T00:00:00`).toLocaleDateString('pt-BR', { day: '2-digit' })}</span><small>{new Date(`${event.data}T00:00:00`).toLocaleDateString('pt-BR', { month: 'short' })}</small></div>
        <div className="event-title"><div className="title-line"><h3>Evento #{event.id}</h3><span className={`status status-${event.status.toLowerCase()}`}>{statusLabel}</span></div><p>{new Date(`${event.data}T${event.hora}`).toLocaleDateString('pt-BR', { weekday: 'long' })} · {event.hora?.slice(0, 5)}</p></div>
        <div className="attendee-count"><strong>{attendees.length}</strong><span>confirmados</span></div>
      </div>

      {attendees.length > 0 && <div className="attendee-row"><span className="row-label">PARTICIPANTES</span>{attendees.map((person) => <span className="player-chip" key={person.usuarioId}>{person.nickname || `Jogador ${person.usuarioId}`}<small>{person.rank || 'Sem rank'}</small></span>)}</div>}

      <div className="event-actions">
        {event.status === 'AGENDADO' && <>
          {isPresent ? <button className="button button-secondary" onClick={() => action(() => api(`/eventos/${event.id}/checkins/${user.id}`, { method: 'DELETE' }), 'Presença cancelada.')}>Cancelar presença</button> : <button className="button button-primary" onClick={() => action(() => api(`/eventos/${event.id}/checkins`, json('POST', { usuarioId: user.id })), 'Presença confirmada.')}>Confirmar presença</button>}
          <button className="button button-secondary" disabled={busy} onClick={closeCheckin}>Fechar check-in e formar equipes</button>
          <button className="button button-quiet" disabled={busy} onClick={() => action(() => api(`/eventos/${event.id}/iniciar`, json('POST', { usuarioId: user.id })), 'Evento iniciado.')}>Iniciar evento</button>
        </>}
        {event.status === 'EM_ANDAMENTO' && <button className="button button-primary" disabled={busy} onClick={() => action(() => api(`/eventos/${event.id}/finalizar`, json('POST', { usuarioId: user.id, prazoAvaliacaoHoras: 24 })), 'Evento finalizado. As avaliações ficam abertas por 24 horas.')}>Finalizar e abrir avaliações</button>}
        {canEvaluate && <button className="button button-secondary" onClick={() => setShowEvaluation(!showEvaluation)}>Avaliar jogador</button>}
        {event.status === 'FINALIZADO' && <button className="button button-quiet" onClick={settleAward}>Apurar MVP</button>}
      {event.status === 'FINALIZADO' && awards.length > 0 && eventPayments.length > 0 && <button className="button button-secondary" onClick={distributePrize}>Gerar prêmio</button>}
      </div>

      {showEvaluation && <form className="evaluation-form" onSubmit={submitEvaluation}>
        <SelectField label="Jogador avaliado" value={evaluation.avaliadoId} onChange={(e) => setEvaluation({ ...evaluation, avaliadoId: e.target.value })} options={others.map((person) => ({ value: person.usuarioId, label: `${person.nickname || `Jogador ${person.usuarioId}`} · ${person.rank || 'Sem rank'}` }))} required />
        <SelectField label="Nota" value={evaluation.nota} onChange={(e) => setEvaluation({ ...evaluation, nota: e.target.value })} options={[1, 2, 3, 4, 5].map((value) => ({ value, label: `${value} · ${value === 5 ? 'Excelente' : value === 1 ? 'Precisa melhorar' : 'Bom jogo'}` }))} />
        <Field label="Comentário (opcional)" value={evaluation.comentario} onChange={(e) => setEvaluation({ ...evaluation, comentario: e.target.value })} />
        <button className="button button-primary">Enviar avaliação</button>
      </form>}

      {teams.length > 0 && <div className="result-block"><h4>Equipes formadas</h4><div className="team-grid">{teams.map((team) => <div className="team-card" key={team.id || team.nome}><strong>{team.nome}</strong>{team.membros.map((member) => <span key={member.usuarioId}>{member.nickname || `Jogador ${member.usuarioId}`} <small>{member.rank}</small></span>)}</div>)}</div></div>}
      {payments.length > 0 && <div className="result-block"><h4>Sua inscrição <span className="muted">{money(payments[0].valor)}</span></h4><span className={`status status-${payments[0].status.toLowerCase()}`}>{payments[0].status}</span></div>}
      {eventPayments.length > 0 && <div className="result-block payment-list"><h4>Inscrições do evento</h4>{eventPayments.map((payment) => <div className="payment-row" key={payment.id}><span>{payment.apelidoUsuario || payment.nomeUsuario}</span><span>{money(payment.valor)}</span><span className={`status status-${payment.status.toLowerCase()}`}>{payment.status}</span>{payment.status === 'PENDENTE' && <button className="button button-quiet" onClick={() => confirmPayment(payment.id)}>Confirmar recebimento</button>}</div>)}</div>}
      {awards.length > 0 && <div className="mvp-result"><span className="trophy">✦</span><div><small>MVP DA NOITE</small><strong>{awards.map((award) => award.nicknameVencedor || `Jogador ${award.vencedorUsuarioId}`).join(' · ')}</strong></div></div>}
      {prizes.length > 0 && <div className="result-block payment-list"><h4>Premiação</h4>{prizes.map((prize) => <div className="payment-row" key={prize.id}><span>{prize.nicknameVencedor || `Jogador ${prize.vencedorUsuarioId}`}</span><strong>{money(prize.valor)}</strong><span className={`status status-${prize.status.toLowerCase()}`}>{prize.status}</span>{prize.status === 'PENDENTE' && <button className="button button-quiet" onClick={() => action(() => api(`/eventos/${event.id}/premios/${prize.id}/confirmar`, json('POST', { usuarioId: user.id })), 'Prêmio marcado como pago.')}>Confirmar repasse</button>}</div>)}</div>}
      {event.status === 'FINALIZADO' && awards.length === 0 && <p className="helper-text">As avaliações ainda estão abertas ou não há notas suficientes para apurar um MVP.</p>}
    </article>
  )
}

function Field({ label, type = 'text', value, onChange, ...props }) {
  return <label className="field"><span>{label}</span><input type={type} value={value} onChange={onChange} {...props} /></label>
}

function SelectField({ label, value, onChange, options, ...props }) {
  return <label className="field"><span>{label}</span><select value={value} onChange={onChange} {...props}>
    {options.map((option) => typeof option === 'string'
      ? <option value={option} key={option}>{option}</option>
      : <option value={option.value} key={option.value}>{option.label}</option>)}
  </select></label>
}

function money(value) {
  return Number(value || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

export default App
