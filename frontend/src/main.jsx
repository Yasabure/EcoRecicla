import { useState, useEffect } from 'react';
import { createRoot } from 'react-dom/client';
import { AlertTriangle, BarChart3, Database, Leaf, Pencil, Plus, RefreshCw, Search, Trash2, X } from 'lucide-react';
import './styles.css';

const API_URL = 'http://localhost:8081/api/registros';
const META_RECICLAGEM = 30;

const estadoInicial = {
  municipio: '',
  estado: '',
  quantidadeGerada: '',
  taxaReciclagem: '',
  ano: new Date().getFullYear()
};

function App() {
  const [registros, setRegistros] = useState([]);
  const [estadoFiltro, setEstadoFiltro] = useState('');
  const [mostrarAbaixoMeta, setMostrarAbaixoMeta] = useState(false);
  const [formulario, setFormulario] = useState(estadoInicial);
  const [idEdicao, setIdEdicao] = useState(null);
  const [mensagem, setMensagem] = useState('');
  const [carregando, setCarregando] = useState(false);

  async function carregarRegistros() {
    setCarregando(true);
    setMensagem('');

    try {
      let url = API_URL;

      if (mostrarAbaixoMeta) {
        url = `${API_URL}/abaixo-meta?meta=${META_RECICLAGEM}`;
      } else if (estadoFiltro.trim()) {
        url = `${API_URL}/estado/${estadoFiltro.trim()}`;
      }

      const resposta = await fetch(url);

      if (!resposta.ok) {
        throw new Error('Nao foi possivel carregar os registros.');
      }

      const dados = await resposta.json();
      setRegistros(dados);
    } catch (erro) {
      setMensagem(erro.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    const timeout = setTimeout(() => {
      carregarRegistros();
    }, 250);

    return () => clearTimeout(timeout);
  }, [estadoFiltro, mostrarAbaixoMeta]);

  function atualizarCampo(evento) {
    const { name, value } = evento.target;
    setFormulario((atual) => ({ ...atual, [name]: value }));
  }

  async function salvarRegistro(evento) {
    evento.preventDefault();
    setMensagem('');

    const novoRegistro = {
      municipio: formulario.municipio,
      estado: formulario.estado,
      quantidadeGerada: Number(formulario.quantidadeGerada),
      taxaReciclagem: Number(formulario.taxaReciclagem),
      ano: Number(formulario.ano)
    };

    try {
      const resposta = await fetch(idEdicao ? `${API_URL}/${idEdicao}` : API_URL, {
        method: idEdicao ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(novoRegistro)
      });

      if (!resposta.ok) {
        throw new Error('Verifique os campos e tente novamente.');
      }

      setFormulario(estadoInicial);
      setIdEdicao(null);
      setMensagem(idEdicao ? 'Registro atualizado com sucesso.' : 'Registro cadastrado com sucesso.');
      carregarRegistros();
    } catch (erro) {
      setMensagem(erro.message);
    }
  }

  function prepararEdicao(registro) {
    setIdEdicao(registro.id);
    setFormulario({
      municipio: registro.municipio,
      estado: registro.estado,
      quantidadeGerada: registro.quantidadeGerada,
      taxaReciclagem: registro.taxaReciclagem,
      ano: registro.ano
    });
  }

  function cancelarEdicao() {
    setIdEdicao(null);
    setFormulario(estadoInicial);
  }

  async function excluirRegistro(id) {
    const resposta = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });

    if (resposta.status === 204) {
      setMensagem('Registro excluido.');
      carregarRegistros();
    } else {
      setMensagem('Registro nao encontrado para exclusao.');
    }
  }

  const totalToneladas = registros.reduce((total, registro) => total + registro.quantidadeGerada, 0);
  const mediaReciclagem = registros.length
    ? registros.reduce((total, registro) => total + registro.taxaReciclagem, 0) / registros.length
    : 0;
  const abaixoDaMeta = registros.filter((registro) => registro.taxaReciclagem < META_RECICLAGEM).length;

  return (
    <main className="app">
      <section className="topbar">
        <div>
          <p className="eyebrow">Sistema de Monitoramento Ambiental</p>
          <h1>EcoRecicla</h1>
        </div>
        <button className="iconButton" type="button" onClick={carregarRegistros} title="Atualizar dados">
          <RefreshCw size={20} />
        </button>
      </section>

      <section className="metrics" aria-label="Indicadores ambientais">
        <Metric icon={<Database size={22} />} label="Registros" value={registros.length} />
        <Metric icon={<BarChart3 size={22} />} label="Residuos gerados" value={`${totalToneladas.toLocaleString('pt-BR')} t`} />
        <Metric icon={<Leaf size={22} />} label="Media reciclada" value={`${mediaReciclagem.toFixed(1)}%`} />
        <Metric icon={<AlertTriangle size={22} />} label="Abaixo da meta" value={abaixoDaMeta} />
      </section>

      <section className="workspace">
        <div className="panel tablePanel">
          <div className="toolbar">
            <label className="searchBox">
              <Search size={18} />
              <input
                value={estadoFiltro}
                onChange={(evento) => setEstadoFiltro(evento.target.value.toUpperCase())}
                placeholder="Filtrar por UF"
                maxLength="2"
                disabled={mostrarAbaixoMeta}
              />
            </label>

            <label className="switch">
              <input
                type="checkbox"
                checked={mostrarAbaixoMeta}
                onChange={(evento) => setMostrarAbaixoMeta(evento.target.checked)}
              />
              <span>Abaixo da meta</span>
            </label>
          </div>

          {mensagem && <p className="message">{mensagem}</p>}

          <div className="tableWrap">
            <table>
              <thead>
                <tr>
                  <th>Municipio</th>
                  <th>UF</th>
                  <th>Toneladas</th>
                  <th>Reciclagem</th>
                  <th>Ano</th>
                  <th>Acoes</th>
                </tr>
              </thead>
              <tbody>
                {registros.map((registro) => (
                  <tr key={registro.id}>
                    <td>{registro.municipio}</td>
                    <td>{registro.estado}</td>
                    <td>{registro.quantidadeGerada.toLocaleString('pt-BR')}</td>
                    <td>
                      <span className={registro.taxaReciclagem < META_RECICLAGEM ? 'badge warning' : 'badge success'}>
                        {registro.taxaReciclagem.toFixed(1)}%
                      </span>
                    </td>
                    <td>{registro.ano}</td>
                    <td className="actions">
                      <button className="editButton" type="button" onClick={() => prepararEdicao(registro)} title="Editar">
                        <Pencil size={16} />
                      </button>
                      <button className="deleteButton" type="button" onClick={() => excluirRegistro(registro.id)} title="Excluir">
                        <Trash2 size={16} />
                      </button>
                    </td>
                  </tr>
                ))}
                {!carregando && registros.length === 0 && (
                  <tr>
                    <td colSpan="6" className="empty">Nenhum registro encontrado.</td>
                  </tr>
                )}
                {carregando && (
                  <tr>
                    <td colSpan="6" className="empty">Carregando dados...</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        <form className="panel formPanel" onSubmit={salvarRegistro}>
          <div className="formTitle">
            {idEdicao ? <Pencil size={20} /> : <Plus size={20} />}
            <h2>{idEdicao ? 'Editar Registro' : 'Novo Registro'}</h2>
          </div>

          <label>
            Municipio
            <input name="municipio" value={formulario.municipio} onChange={atualizarCampo} required />
          </label>

          <label>
            Estado
            <input name="estado" value={formulario.estado} onChange={atualizarCampo} maxLength="2" required />
          </label>

          <label>
            Quantidade gerada
            <input name="quantidadeGerada" type="number" min="0" step="0.01" value={formulario.quantidadeGerada} onChange={atualizarCampo} required />
          </label>

          <label>
            Taxa de reciclagem
            <input name="taxaReciclagem" type="number" min="0" max="100" step="0.01" value={formulario.taxaReciclagem} onChange={atualizarCampo} required />
          </label>

          <label>
            Ano
            <input name="ano" type="number" min="2000" value={formulario.ano} onChange={atualizarCampo} required />
          </label>

          <button className="primaryButton" type="submit">{idEdicao ? 'Salvar alteracoes' : 'Cadastrar'}</button>
          {idEdicao && (
            <button className="secondaryButton" type="button" onClick={cancelarEdicao}>
              <X size={16} />
              Cancelar
            </button>
          )}
        </form>
      </section>
    </main>
  );
}

function Metric({ icon, label, value }) {
  return (
    <article className="metric">
      <div className="metricIcon">{icon}</div>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
      </div>
    </article>
  );
}

createRoot(document.getElementById('root')).render(<App />);
