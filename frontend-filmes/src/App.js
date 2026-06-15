import { useState, useEffect, useCallback } from 'react';

const FILMES_URL = 'http://localhost:8080/filmes';
const AUTH_URL = 'http://localhost:8080/auth';

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token') || '');
  const [usuario, setUsuario] = useState(() => {
    try {
      const u = localStorage.getItem('usuario');
      return u ? JSON.parse(u) : null;
    } catch {
      return null;
    }
  });

  const [telaAuth, setTelaAuth] = useState('login'); // 'login' | 'cadastro'
  const [formNome, setFormNome] = useState('');
  const [formEmail, setFormEmail] = useState('');
  const [formSenha, setFormSenha] = useState('');

  const [aba, setAba] = useState('populares'); // 'populares' | 'busca' | 'favoritos' | 'avaliacoes'

  const [filmesPopulares, setFilmesPopulares] = useState([]);
  const [resultadosBusca, setResultadosBusca] = useState([]);
  const [favoritos, setFavoritos] = useState([]);
  const [avaliacoes, setAvaliacoes] = useState([]);
  const [tituloBusca, setTituloBusca] = useState('');

  const [avaliacaoAberta, setAvaliacaoAberta] = useState(null); // filmeId
  const [notaForm, setNotaForm] = useState('');
  const [comentarioForm, setComentarioForm] = useState('');

  const [mensagem, setMensagem] = useState({ texto: '', tipo: '' });
  const [carregando, setCarregando] = useState(false);


  const getAuthHeaders = useCallback(() => {
    return {
      'Content-Type': 'application/json',
      Authorization: 'Bearer ' + token,
    };
  }, [token]);

  function exibirMensagem(texto, tipo = 'success') {
    setMensagem({ texto, tipo });
    setTimeout(() => setMensagem({ texto: '', tipo: '' }), 4000);
  }

  const limparFormulario = useCallback(() => {
    setFormNome('');
    setFormEmail('');
    setFormSenha('');
    setNotaForm('');
    setComentarioForm('');
  }, []);


  async function cadastrarUsuario(e) {
    e.preventDefault();
    try {
      const res = await fetch(`${AUTH_URL}/cadastro`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nome: formNome, email: formEmail, senha: formSenha }),
      });
      const data = await res.json();
      if (res.ok) {
        exibirMensagem('Cadastro realizado com sucesso. Faça login.', 'success');
        setTelaAuth('login');
        limparFormulario();
      } else {
        exibirMensagem(data.erro || 'Erro ao cadastrar.', 'danger');
      }
    } catch {
      exibirMensagem('Erro ao conectar com o servidor.', 'danger');
    }
  }

  async function login(e) {
    e.preventDefault();
    try {
      const res = await fetch(`${AUTH_URL}/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: formEmail, senha: formSenha }),
      });
      const data = await res.json();
      if (res.ok) {
        setToken(data.token);
        setUsuario({ nome: data.nome, email: data.email });
        localStorage.setItem('token', data.token);
        localStorage.setItem('usuario', JSON.stringify({ nome: data.nome, email: data.email }));
        limparFormulario();
        exibirMensagem('Login realizado com sucesso.', 'success');
      } else {
        exibirMensagem(data.erro || 'Usuário ou senha inválidos.', 'danger');
      }
    } catch {
      exibirMensagem('Erro ao conectar com o servidor.', 'danger');
    }
  }

  const logout = useCallback(() => {
    setToken('');
    setUsuario(null);
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
    setFilmesPopulares([]);
    setResultadosBusca([]);
    setFavoritos([]);
    setAvaliacoes([]);
    setAba('populares');
    limparFormulario();
  }, [limparFormulario]);


  const carregarFilmesPopulares = useCallback(async () => {
    setCarregando(true);
    try {
      const res = await fetch(`${FILMES_URL}/populares`, { headers: getAuthHeaders() });
      if (res.status === 401) { logout(); exibirMensagem('Sessão expirada. Faça login novamente.', 'warning'); return; }
      const data = await res.json();
      setFilmesPopulares(data);
    } catch {
      exibirMensagem('Erro ao buscar filmes.', 'danger');
    } finally {
      setCarregando(false);
    }
  }, [getAuthHeaders, logout]);

  async function buscarFilmesPorTitulo(e) {
    e.preventDefault();
    if (!tituloBusca.trim()) return;
    setCarregando(true);
    try {
      const res = await fetch(
        `${FILMES_URL}/buscar?titulo=${encodeURIComponent(tituloBusca)}`,
        { headers: getAuthHeaders() }
      );
      if (res.status === 401) { logout(); exibirMensagem('Sessão expirada. Faça login novamente.', 'warning'); return; }
      const data = await res.json();
      setResultadosBusca(data);
      setAba('busca');
      if (data.length === 0) exibirMensagem('Nenhum filme encontrado.', 'warning');
    } catch {
      exibirMensagem('Erro ao buscar filmes.', 'danger');
    } finally {
      setCarregando(false);
    }
  }


  function prepararAvaliacao(filmeId) {
    setAvaliacaoAberta(avaliacaoAberta === filmeId ? null : filmeId);
    setNotaForm('');
    setComentarioForm('');
  }

  async function salvarAvaliacao(filmeId) {
    if (notaForm === '' || notaForm === null) {
      exibirMensagem('Nota é obrigatória.', 'warning');
      return;
    }
    const nota = parseFloat(notaForm);
    if (isNaN(nota) || nota < 0 || nota > 10) {
      exibirMensagem('A nota deve estar entre 0 e 10.', 'warning');
      return;
    }
    try {
      const res = await fetch(`${FILMES_URL}/${filmeId}/avaliacao`, {
        method: 'POST',
        headers: getAuthHeaders(),
        body: JSON.stringify({ notaUsuario: nota, comentario: comentarioForm }),
      });
      if (res.status === 401) { logout(); exibirMensagem('Sessão expirada. Faça login novamente.', 'warning'); return; }
      const data = await res.json();
      if (res.ok) {
        exibirMensagem('Avaliação salva com sucesso.', 'success');
        setAvaliacaoAberta(null);
        setNotaForm('');
        setComentarioForm('');
        carregarAvaliacoes();
      } else {
        exibirMensagem(data.erro || 'Erro ao salvar avaliação.', 'danger');
      }
    } catch {
      exibirMensagem('Erro ao salvar avaliação.', 'danger');
    }
  }

  const carregarAvaliacoes = useCallback(async () => {
    try {
      const res = await fetch(`${FILMES_URL}/avaliacoes`, { headers: getAuthHeaders() });
      if (res.status === 401) { logout(); return; }
      const data = await res.json();
      setAvaliacoes(data);
    } catch {}
  }, [getAuthHeaders, logout]);

  async function removerAvaliacao(filmeId) {
    try {
      const res = await fetch(`${FILMES_URL}/avaliacoes/${filmeId}`, {
        method: 'DELETE',
        headers: getAuthHeaders(),
      });
      if (res.status === 401) { logout(); exibirMensagem('Sessão expirada. Faça login novamente.', 'warning'); return; }
      const data = await res.json();
      if (res.ok) {
        exibirMensagem('Avaliação removida com sucesso.', 'success');
        carregarAvaliacoes();
      } else {
        exibirMensagem(data.erro || 'Erro ao remover avaliação.', 'danger');
      }
    } catch {
      exibirMensagem('Erro ao remover avaliação.', 'danger');
    }
  }


  async function adicionarFavorito(filmeId) {
    try {
      const res = await fetch(`${FILMES_URL}/${filmeId}/favorito`, {
        method: 'POST',
        headers: getAuthHeaders(),
      });
      if (res.status === 401) { logout(); exibirMensagem('Sessão expirada. Faça login novamente.', 'warning'); return; }
      const data = await res.json();
      if (res.ok) {
        exibirMensagem('Filme adicionado aos favoritos.', 'success');
        carregarFavoritos();
      } else {
        exibirMensagem(data.erro || 'Erro ao adicionar favorito.', 'danger');
      }
    } catch {
      exibirMensagem('Erro ao adicionar favorito.', 'danger');
    }
  }

  const carregarFavoritos = useCallback(async () => {
    try {
      const res = await fetch(`${FILMES_URL}/favoritos`, { headers: getAuthHeaders() });
      if (res.status === 401) { logout(); return; }
      const data = await res.json();
      setFavoritos(data);
    } catch {}
  }, [getAuthHeaders, logout]);

  async function removerFavorito(filmeId) {
    try {
      const res = await fetch(`${FILMES_URL}/favoritos/${filmeId}`, {
        method: 'DELETE',
        headers: getAuthHeaders(),
      });
      if (res.status === 401) { logout(); exibirMensagem('Sessão expirada. Faça login novamente.', 'warning'); return; }
      const data = await res.json();
      if (res.ok) {
        exibirMensagem('Filme removido dos favoritos.', 'success');
        carregarFavoritos();
      } else {
        exibirMensagem(data.erro || 'Erro ao remover favorito.', 'danger');
      }
    } catch {
      exibirMensagem('Erro ao remover favorito.', 'danger');
    }
  }


  useEffect(() => {
    if (token && usuario) {
      carregarFilmesPopulares();
      carregarFavoritos();
      carregarAvaliacoes();
    }
  }, [token, usuario, carregarFilmesPopulares, carregarFavoritos, carregarAvaliacoes]);


  function MensagemFeedback() {
    if (!mensagem.texto) return null;
    return (
      <div className={`alert alert-${mensagem.tipo} feedback-message mb-3`} role="alert">
        {mensagem.texto}
      </div>
    );
  }

  function CardFilme({ filme }) {
    const aberto = avaliacaoAberta === filme.id;
    return (
      <div className="col-sm-6 col-md-4 col-lg-3 mb-4">
        <div className="movie-card d-flex flex-column">
          <img
            src={filme.posterUrl}
            alt={filme.titulo}
            className="movie-poster"
            onError={(e) => { e.target.src = 'https://placehold.co/300x450?text=Sem+Poster'; }}
          />
          <div className="card-body d-flex flex-column">
            <h6 className="card-title">{filme.titulo}</h6>
            <p className="card-text"><strong>Diretor:</strong> {filme.diretor}</p>
            <p className="card-text"><strong>Gênero:</strong> {filme.genero}</p>
            <p className="card-text"><strong>Ano:</strong> {filme.anoLancamento || 'N/A'}</p>
            <span className="nota-badge">⭐ {filme.notaMediaApi ? filme.notaMediaApi.toFixed(1) : '—'}</span>
            <p className="sinopse">{filme.sinopse}</p>
            <div className="mt-auto pt-2 d-flex flex-column gap-2">
              <button
                className="btn btn-cineavalia btn-sm w-100"
                onClick={() => prepararAvaliacao(filme.id)}
              >
                {aberto ? 'Cancelar' : '✏️ Avaliar'}
              </button>
              <button
                className="btn btn-outline-cineavalia btn-sm w-100"
                onClick={() => adicionarFavorito(filme.id)}
              >
                ❤️ Favoritar
              </button>
            </div>
            {aberto && (
              <div className="avaliacao-form mt-2">
                <label className="form-label mb-1">Nota (0–10)</label>
                <input
                  type="number"
                  className="form-control mb-2"
                  min="0"
                  max="10"
                  step="0.1"
                  placeholder="Ex: 8.5"
                  value={notaForm}
                  onChange={(e) => setNotaForm(e.target.value)}
                />
                <label className="form-label mb-1">Comentário (opcional)</label>
                <textarea
                  className="form-control mb-2"
                  rows="2"
                  placeholder="Sua opinião..."
                  value={comentarioForm}
                  onChange={(e) => setComentarioForm(e.target.value)}
                />
                <button
                  className="btn btn-cineavalia btn-sm w-100"
                  onClick={() => salvarAvaliacao(filme.id)}
                >
                  Salvar Avaliação
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    );
  }


  if (!token || !usuario) {
    return (
      <div className="auth-background">
        <div className="auth-card">
          <h2>CineAvalia</h2>
          <p className="subtitle">Avaliação de Filmes</p>

          <MensagemFeedback />

          <div className="d-flex gap-2 mb-3">
            <button
              className={`btn w-50 ${telaAuth === 'login' ? 'btn-cineavalia' : 'btn-outline-cineavalia'}`}
              onClick={() => { setTelaAuth('login'); limparFormulario(); }}
            >
              Entrar
            </button>
            <button
              className={`btn w-50 ${telaAuth === 'cadastro' ? 'btn-cineavalia' : 'btn-outline-cineavalia'}`}
              onClick={() => { setTelaAuth('cadastro'); limparFormulario(); }}
            >
              Cadastrar
            </button>
          </div>

          {telaAuth === 'login' ? (
            <form onSubmit={login}>
              <div className="mb-3">
                <label className="form-label">Email</label>
                <input
                  type="email"
                  className="form-control"
                  placeholder="seu@email.com"
                  value={formEmail}
                  onChange={(e) => setFormEmail(e.target.value)}
                  required
                />
              </div>
              <div className="mb-3">
                <label className="form-label">Senha</label>
                <input
                  type="password"
                  className="form-control"
                  placeholder="Sua senha"
                  value={formSenha}
                  onChange={(e) => setFormSenha(e.target.value)}
                  required
                />
              </div>
              <button type="submit" className="btn btn-cineavalia w-100">Entrar</button>
            </form>
          ) : (
            <form onSubmit={cadastrarUsuario}>
              <div className="mb-3">
                <label className="form-label">Nome</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="Seu nome"
                  value={formNome}
                  onChange={(e) => setFormNome(e.target.value)}
                  required
                />
              </div>
              <div className="mb-3">
                <label className="form-label">Email</label>
                <input
                  type="email"
                  className="form-control"
                  placeholder="seu@email.com"
                  value={formEmail}
                  onChange={(e) => setFormEmail(e.target.value)}
                  required
                />
              </div>
              <div className="mb-3">
                <label className="form-label">Senha</label>
                <input
                  type="password"
                  className="form-control"
                  placeholder="Crie uma senha"
                  value={formSenha}
                  onChange={(e) => setFormSenha(e.target.value)}
                  required
                />
              </div>
              <button type="submit" className="btn btn-cineavalia w-100">Cadastrar</button>
            </form>
          )}
        </div>
      </div>
    );
  }


  return (
    <div className="app-background">
      
      <header className="app-header">
        <h1>🎬 CineAvalia</h1>
        <div className="d-flex align-items-center gap-3">
          <span className="user-info">Olá, <strong style={{ color: '#fff' }}>{usuario.nome}</strong></span>
          <button className="btn btn-outline-cineavalia btn-sm" onClick={logout}>Sair</button>
        </div>
      </header>

      <div className="container-fluid px-4 py-4">
        <MensagemFeedback />

        
        <form className="d-flex search-bar mb-4" onSubmit={buscarFilmesPorTitulo}>
          <input
            type="text"
            className="form-control"
            placeholder="Buscar filmes por título..."
            value={tituloBusca}
            onChange={(e) => setTituloBusca(e.target.value)}
          />
          <button type="submit" className="btn btn-cineavalia" style={{ borderRadius: '0 8px 8px 0' }}>
            Buscar
          </button>
        </form>

        
        <ul className="nav nav-tabs-cineavalia nav-tabs mb-0">
          {[
            { id: 'populares', label: '🔥 Populares' },
            { id: 'busca', label: '🔍 Resultados' },
            { id: 'favoritos', label: `❤️ Favoritos (${favoritos.length})` },
            { id: 'avaliacoes', label: `⭐ Avaliações (${avaliacoes.length})` },
          ].map((tab) => (
            <li className="nav-item" key={tab.id}>
              <button
                className={`nav-link ${aba === tab.id ? 'active' : ''}`}
                onClick={() => setAba(tab.id)}
              >
                {tab.label}
              </button>
            </li>
          ))}
        </ul>

        
        <div className="pt-3">

          
          {aba === 'populares' && (
            <div>
              <p className="section-title">Filmes Populares</p>
              {carregando && <p className="text-secondary">Carregando...</p>}
              {!carregando && filmesPopulares.length === 0 && (
                <p className="text-secondary">Nenhum filme carregado.</p>
              )}
              <div className="row">
                {filmesPopulares.map((f) => <CardFilme key={f.id} filme={f} />)}
              </div>
            </div>
          )}

          
          {aba === 'busca' && (
            <div>
              <p className="section-title">
                {tituloBusca ? `Resultados para "${tituloBusca}"` : 'Resultados da Busca'}
              </p>
              {carregando && <p className="text-secondary">Buscando...</p>}
              {!carregando && resultadosBusca.length === 0 && (
                <p className="text-secondary">Nenhum resultado encontrado. Tente outra busca.</p>
              )}
              <div className="row">
                {resultadosBusca.map((f) => <CardFilme key={f.id} filme={f} />)}
              </div>
            </div>
          )}

          
          {aba === 'favoritos' && (
            <div>
              <p className="section-title">Meus Favoritos</p>
              {favoritos.length === 0 && (
                <p className="text-secondary">Você ainda não tem filmes favoritos.</p>
              )}
              <div className="d-flex flex-column gap-3" style={{ maxWidth: 700 }}>
                {favoritos.map((f) => (
                  <div className="list-card" key={f.filmeId}>
                    <img
                      src={f.posterUrl}
                      alt={f.tituloFilme}
                      onError={(e) => { e.target.src = 'https://placehold.co/300x450?text=Sem+Poster'; }}
                    />
                    <div className="info">
                      <h6>{f.tituloFilme}</h6>
                      <p><strong>Gênero:</strong> {f.genero}</p>
                      <p><strong>Ano:</strong> {f.anoLancamento || 'N/A'}</p>
                      <button
                        className="btn btn-sm btn-outline-danger mt-1"
                        onClick={() => removerFavorito(f.filmeId)}
                      >
                        Remover dos Favoritos
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          
          {aba === 'avaliacoes' && (
            <div>
              <p className="section-title">Minhas Avaliações</p>
              {avaliacoes.length === 0 && (
                <p className="text-secondary">Você ainda não avaliou nenhum filme.</p>
              )}
              <div className="d-flex flex-column gap-3" style={{ maxWidth: 700 }}>
                {avaliacoes.map((a) => (
                  <div className="list-card" key={a.filmeId}>
                    <img
                      src={a.posterUrl}
                      alt={a.tituloFilme}
                      onError={(e) => { e.target.src = 'https://placehold.co/300x450?text=Sem+Poster'; }}
                    />
                    <div className="info">
                      <h6>{a.tituloFilme}</h6>
                      <p><span className="nota-badge">⭐ {a.notaUsuario}</span></p>
                      {a.comentario && <p><em>"{a.comentario}"</em></p>}
                      <button
                        className="btn btn-sm btn-outline-danger mt-1"
                        onClick={() => removerAvaliacao(a.filmeId)}
                      >
                        Excluir Avaliação
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

        </div>
      </div>
    </div>
  );
}