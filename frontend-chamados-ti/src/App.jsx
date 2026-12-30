import { useEffect, useMemo, useState } from 'react'
import { Plus, Search, Ticket, Clock3, CheckCircle2, AlertCircle, Pencil, Trash2, X, RefreshCw } from 'lucide-react'

const API = import.meta.env.VITE_API_URL || 'https://chamados-helpdesk.onrender.com'
const emptyForm = {
  nomePessoa: '', setorPessoa: '', nivelUrgencia: 'MEDIA', tipoProblema: '',
  dataEnvio: '', 
  dataEncerramento: (() => {
    const agora = new Date();
    agora.setMinutes(agora.getMinutes() - agora.getTimezoneOffset());
    return agora.toISOString().slice(0, 16);
})(),
  descricaoResolucao: ''
}
const urgencias = [
  { value: 'BAIXO', label: 'Baixo' },
  { value: 'MEDIO', label: 'Médio' },
  { value: 'URGENTE', label: 'Urgente' }
]
const nomesFuncionarios = [
  'Ana Souza',
  'Bruno Oliveira',
  'Camila Santos',
  'Carlos Pereira',
  'Mariana Costa'
]
const setores = [
  'Administrativo',
  'Comercial',
  'Financeiro',
  'Recursos Humanos',
  'Tecnologia da Informação'
]
const tiposProblema = [
  'Acesso ao sistema',
  'Computador ou notebook',
  'Impressora',
  'Internet ou rede',
  'E-mail',
  'Software'
]

function formatDate(value) {
  if (!value) return '—'
  return new Date(value).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
}
function dateKey(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}
function urgencyLabel(value) {
  return urgencias.find(item => item.value === value)?.label || value
}

function SearchableSelect({ id, value, options, placeholder, onChange }) {
  const [query, setQuery] = useState(value)
  const [open, setOpen] = useState(false)

  useEffect(() => {
    if (!open) setQuery(value)
  }, [value, open])

  const filteredOptions = options.filter(option =>
    option.toLowerCase().includes(query.toLowerCase())
  )

  function choose(option) {
    onChange(option)
    setQuery(option)
    setOpen(false)
  }

  return <div className="searchable-select">
    <input
      id={id}
      role="combobox"
      aria-autocomplete="list"
      aria-expanded={open}
      aria-controls={`${id}-options`}
      autoComplete="off"
      value={query}
      onFocus={() => setOpen(true)}
      onBlur={() => {
        setOpen(false)
        setQuery(value)
      }}
      onChange={event => {
        setQuery(event.target.value)
        setOpen(true)
        onChange('')
      }}
      onKeyDown={event => {
        if (event.key === 'Escape') {
          setQuery(value)
          setOpen(false)
        } else if (event.key === 'Enter' && open && filteredOptions.length) {
          event.preventDefault()
          choose(filteredOptions[0])
        }
      }}
      placeholder={placeholder}
      required
    />
    {open && <div id={`${id}-options`} className="searchable-options" role="listbox">
      {filteredOptions.length
        ? filteredOptions.map(option => <button
            type="button"
            key={option}
            role="option"
            aria-selected={option === value}
            onMouseDown={event => event.preventDefault()}
            onClick={() => choose(option)}
          >{option}</button>)
        : <span className="no-options">Nenhuma opção encontrada</span>}
    </div>}
  </div>
}

export default function App() {
  const [chamados, setChamados] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('TODOS')
  const [dateFrom, setDateFrom] = useState('')
  const [dateTo, setDateTo] = useState('')
  const [modal, setModal] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [saving, setSaving] = useState(false)

  async function loadChamados() {
    setLoading(true); setError('')
    try {
      const response = await fetch(API)
      if (!response.ok) throw new Error('Não foi possível carregar os chamados.')
      setChamados(await response.json())
    } catch (e) {
      setError(`${e.message} Verifique se a API Spring Boot está em execução.`)
    } finally { setLoading(false) }
  }
  useEffect(() => { loadChamados() }, [])

  const filtered = useMemo(() => chamados.filter(c => {
    const term = search.toLowerCase()
    const matches = `${c.id} ${c.nomePessoa} ${c.setorPessoa} ${c.tipoProblema}`.toLowerCase().includes(term)
    const status = statusFilter === 'TODOS' || (statusFilter === 'ABERTOS' ? !c.dataEncerramento : !!c.dataEncerramento)
    const sentDate = dateKey(c.dataEnvio)
    const matchesDate = (!dateFrom || sentDate >= dateFrom) && (!dateTo || sentDate <= dateTo)
    return matches && status && matchesDate
  }).sort((a, b) => Number(b.id) - Number(a.id)), [chamados, search, statusFilter, dateFrom, dateTo])

  const stats = {
    total: chamados.length,
    abertos: chamados.filter(c => !c.dataEncerramento).length,
    encerrados: chamados.filter(c => !!c.dataEncerramento).length
  }

  function openNew() { setEditingId(null); setForm(emptyForm); setModal(true) }
  function openEdit(c) {
    setEditingId(c.id)
    setForm({
      nomePessoa: c.nomePessoa || '', setorPessoa: c.setorPessoa || '',
      nivelUrgencia: c.nivelUrgencia || 'MEDIA', tipoProblema: c.tipoProblema || '',
      dataEnvio: c.dataEnvio ? c.dataEnvio.slice(0, 16) : '',
      dataEncerramento: c.dataEncerramento ? c.dataEncerramento.slice(0, 16) : '',
      descricaoResolucao: c.descricaoResolucao || ''
    })
    setModal(true)
  }
  function update(field, value) { setForm(current => ({ ...current, [field]: value })) }

  async function save(e) {
    e.preventDefault()
    if (!form.nomePessoa || !form.setorPessoa || !form.tipoProblema) {
      setError('Selecione um nome, um setor e um tipo de problema nas listas.')
      return
    }
    setSaving(true); setError('')
    const payload = {
      ...form,
      dataEnvio: form.dataEnvio ? `${form.dataEnvio}:00` : null,
      dataEncerramento: form.dataEncerramento ? `${form.dataEncerramento}:00` : null
    }
    try {
      const response = await fetch(editingId ? `${API}/${editingId}` : API, {
        method: editingId ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      })
      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Não foi possível salvar o chamado.')
      }
      setModal(false); await loadChamados()
    } catch (e) { setError(e.message) }
    finally { setSaving(false) }
  }

  async function remove(c) {
    if (!window.confirm(`Deseja excluir o chamado #${c.id}?`)) return
    try {
      const response = await fetch(`${API}/${c.id}`, { method: 'DELETE' })
      if (!response.ok) throw new Error('Não foi possível excluir o chamado.')
      await loadChamados()
    } catch (e) { setError(e.message) }
  }

  async function closeTicket(c) {
    const now = new Date().toISOString()
    try {
      const response = await fetch(`${API}/${c.id}/encerrar`, {
        method: 'PATCH', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ dataEncerramento: now, descricaoResolucao: c.descricaoResolucao || 'Chamado encerrado.' })
      })
      if (!response.ok) throw new Error('Não foi possível encerrar o chamado.')
      await loadChamados()
    } catch (e) { setError(e.message) }
  }

  return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand"><div className="brand-icon"><Ticket size={22}/></div><div><strong>HelpDesk</strong><span>Central de TI</span></div></div>
      <div className="side-label">WORKSPACE</div>
      <div className="nav-item active"><Ticket size={18}/> Chamados</div>
      <div className="sidebar-bottom"><div className="avatar">TI</div><div><strong>Equipe de suporte</strong><span>Gestão de chamados</span></div></div>
    </aside>

    <main className="main-content">
      <header className="topbar"><div><span className="eyebrow">CENTRAL DE ATENDIMENTO</span><h1>Chamados de suporte</h1><p>Gerencie solicitações e acompanhe as atividades da equipe de TI.</p></div>
        <button className="primary-btn" onClick={openNew}><Plus size={18}/> Novo chamado</button>
      </header>

      {error && <div className="error-banner"><AlertCircle size={18}/><span>{error}</span><button onClick={() => setError('')}><X size={16}/></button></div>}

      <section className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon purple"><Ticket size={19}/></div><span>Total de chamados</span><strong>{stats.total}</strong><small>Todos os registros</small>
        </div>

        <div className="stat-card">
          <div className="stat-icon orange"><Ticket size={19}/></div><span>Total de chamados abertos</span><strong>{stats.abertos}</strong>
        </div>
      </section>

      <section className="content-card">
        <div className="table-heading"><div><h2>Todos os chamados</h2><p>Consulte, edite ou atualize os registros.</p></div><button className="icon-btn" title="Atualizar" onClick={loadChamados}><RefreshCw size={17}/></button></div>
        <div className="toolbar">
          <div className="search-box"><Search size={17}/><input value={search} onChange={e => setSearch(e.target.value)} placeholder="Buscar por pessoa, setor ou problema..."/></div>
          <label className="date-filter">Envio de<input aria-label="Data de envio inicial" type="date" value={dateFrom} onChange={e => setDateFrom(e.target.value)}/></label>
          <label className="date-filter">Até<input aria-label="Data de envio final" type="date" value={dateTo} onChange={e => setDateTo(e.target.value)}/></label>
        </div>
        <div className="table-wrap">
          <table><thead><tr><th>CHAMADO</th><th>SOLICITANTE</th><th>TIPO DE PROBLEMA</th><th>URGÊNCIA</th><th>DATA DE ENVIO</th><th>DATA DE ENCERRAMENTO</th><th>STATUS</th><th>AÇÕES</th></tr></thead>
            <tbody>
              {loading ? <tr><td colSpan="8" className="empty-state">Carregando chamados...</td></tr> :
              filtered.length === 0 ? <tr><td colSpan="8" className="empty-state">Nenhum chamado encontrado.</td></tr> :
              filtered.map(c => <tr key={c.id}>
                <td><strong className="ticket-id">#{c.id}</strong></td>
                <td><div className="person-cell"><div className="person-avatar">{(c.nomePessoa || '?').slice(0,1).toUpperCase()}</div><div><strong>{c.nomePessoa}</strong><small>{c.setorPessoa}</small></div></div></td>
                <td>{c.tipoProblema}</td>
                <td><span className={`urgency ${String(c.nivelUrgencia).toLowerCase()}`}>{urgencyLabel(c.nivelUrgencia)}</span></td>
                <td className="date-cell">{formatDate(c.dataEnvio)}</td>
                <td className="date-cell">{formatDate(c.dataEncerramento)}</td>
                <td><span className={`status ${c.dataEncerramento ? 'done' : 'open'}`}><i/>{c.dataEncerramento ? 'Encerrado' : 'Em aberto'}</span></td>
                <td><div className="actions"><button className="icon-btn" title="Editar" onClick={() => openEdit(c)}><Pencil size={16}/></button>{!c.dataEncerramento && <button className="icon-btn finish" title="Encerrar" onClick={() => openEdit({...c, dataEncerramento: new Date().toISOString()})}><CheckCircle2 size={16}/></button>}<button className="icon-btn danger" title="Excluir" onClick={() => remove(c)}><Trash2 size={16}/></button></div></td>
              </tr>)}
            </tbody>
          </table>
        </div>
        <div className="table-footer">Exibindo <strong>{filtered.length}</strong> de <strong>{chamados.length}</strong> chamados</div>
      </section>
    </main>

    {modal && <div className="modal-backdrop" onMouseDown={e => { if (e.target === e.currentTarget) setModal(false) }}>
      <section className="modal">
        <div className="modal-header"><div><span className="eyebrow">{editingId ? `CHAMADO #${editingId}` : 'NOVO REGISTRO'}</span><h2>{editingId ? 'Editar chamado' : 'Abrir chamado'}</h2></div><button className="icon-btn" onClick={() => setModal(false)}><X size={19}/></button></div>
        <form onSubmit={save}>
          <div className="form-grid">
            <label>Nome da pessoa<SearchableSelect id="nome-pessoa" value={form.nomePessoa} options={nomesFuncionarios} placeholder="Digite para buscar um nome" onChange={value => update('nomePessoa', value)}/></label>
            <label>Setor da pessoa<SearchableSelect id="setor-pessoa" value={form.setorPessoa} options={setores} placeholder="Digite para buscar um setor" onChange={value => update('setorPessoa', value)}/></label>
            <label>Nível de urgência<select value={form.nivelUrgencia} onChange={e => update('nivelUrgencia', e.target.value)}>{urgencias.map(u => <option key={u.value} value={u.value}>{u.label}</option>)}</select></label>
            <label>Tipo de problema<SearchableSelect id="tipo-problema" value={form.tipoProblema} options={tiposProblema} placeholder="Digite para buscar um problema" onChange={value => update('tipoProblema', value)}/></label>
            <label>Data de envio<input required type="datetime-local" value={form.dataEnvio} onChange={e => update('dataEnvio', e.target.value)}/></label>
            <label>Data de encerramento<input type="datetime-local" value={form.dataEncerramento} onChange={e => update('dataEncerramento', e.target.value)}/></label>
            <label className="full">Descrição da resolução<textarea rows="4" value={form.descricaoResolucao} onChange={e => update('descricaoResolucao', e.target.value)} placeholder="Descreva o que foi feito para resolver o problema..."/></label>
          </div>
          <div className="modal-actions"><button type="button" className="secondary-btn" onClick={() => setModal(false)}>Cancelar</button><button className="primary-btn" disabled={saving}>{saving ? 'Salvando...' : 'Salvar chamado'}</button></div>
        </form>
      </section>
    </div>}
  </div>
}
