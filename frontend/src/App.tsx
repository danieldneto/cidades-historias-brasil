import React, { useEffect, useState } from 'react';
import {
  BookOpen,
  Compass,
  Landmark,
  MapPin,
  Plus,
  Search,
  Sparkles,
  X,
} from 'lucide-react';

interface Story {
  id: number;
  title: string;
  content: string;
  authorName: string;
  createdAt: string;
}

interface City {
  id: number;
  name: string;
  stateUf: string;
  region: string;
  foundedYear: number;
  summary: string;
  historyText: string;
  curiosities: string;
  landmarks: string;
  contributedBy: string;
  storyCount: number;
  stories: Story[];
}

interface Stats {
  totalCities: number;
  totalStories: number;
  statesCovered: number;
}

const REGIONS = ['TODAS', 'Norte', 'Nordeste', 'Centro-Oeste', 'Sudeste', 'Sul'];

export const App: React.FC = () => {
  const [stats, setStats] = useState<Stats | null>(null);
  const [cities, setCities] = useState<City[]>([]);
  const [region, setRegion] = useState('TODAS');
  const [search, setSearch] = useState('');
  const [selected, setSelected] = useState<City | null>(null);
  const [createOpen, setCreateOpen] = useState(false);

  // Story form
  const [storyTitle, setStoryTitle] = useState('');
  const [storyContent, setStoryContent] = useState('');
  const [storyAuthor, setStoryAuthor] = useState('');

  // New city form
  const [cName, setCName] = useState('');
  const [cUf, setCUf] = useState('');
  const [cRegion, setCRegion] = useState('Sudeste');
  const [cYear, setCYear] = useState(1900);
  const [cSummary, setCSummary] = useState('');
  const [cHistory, setCHistory] = useState('');
  const [cCuriosities, setCCuriosities] = useState('');
  const [cLandmarks, setCLandmarks] = useState('');
  const [cBy, setCBy] = useState('');

  const loadData = async () => {
    const qs = new URLSearchParams();
    if (region !== 'TODAS') qs.set('region', region);
    if (search.trim()) qs.set('search', search.trim());
    const [stRes, listRes] = await Promise.all([
      fetch('/api/health'),
      fetch(`/api/cities?${qs.toString()}`),
    ]);
    if (stRes.ok) setStats(await stRes.json());
    if (listRes.ok) setCities(await listRes.json());
  };

  useEffect(() => {
    loadData().catch(() => {});
  }, [region]);

  const openCity = async (id: number) => {
    const res = await fetch(`/api/cities/${id}`);
    if (res.ok) setSelected(await res.json());
  };

  const handleAddStory = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selected || !storyTitle.trim() || !storyContent.trim()) return;
    const res = await fetch(`/api/cities/${selected.id}/stories`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title: storyTitle.trim(),
        content: storyContent.trim(),
        authorName: storyAuthor.trim() || 'Morador / Colaborador',
      }),
    });
    if (res.ok) {
      const updated = (await res.json()) as City;
      setSelected(updated);
      setStoryTitle('');
      setStoryContent('');
      setStoryAuthor('');
      loadData();
    }
  };

  const handleCreateCity = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!cName.trim() || !cUf.trim() || !cHistory.trim()) return;
    const res = await fetch('/api/cities', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: cName.trim(),
        stateUf: cUf.trim().toUpperCase(),
        region: cRegion,
        foundedYear: cYear,
        summary: cSummary.trim(),
        historyText: cHistory.trim(),
        curiosities: cCuriosities.trim(),
        landmarks: cLandmarks.trim(),
        contributedBy: cBy.trim() || 'Colaborador',
      }),
    });
    if (res.ok) {
      setCreateOpen(false);
      setCName('');
      setCUf('');
      setCSummary('');
      setCHistory('');
      setCCuriosities('');
      setCLandmarks('');
      setCBy('');
      loadData();
    }
  };

  return (
    <div className="wrap">
      <header className="topbar">
        <div className="brand">
          <div className="brand-icon">
            <Compass size={20} />
          </div>
          <div>
            <h1>Histórias do Brasil</h1>
            <span>Acervo colaborativo das origens e memórias das cidades brasileiras</span>
          </div>
        </div>

        <div className="topbar-right">
          {stats && (
            <span className="meta-pill">
              {stats.totalCities} cidades • {stats.statesCovered} estados • {stats.totalStories}{' '}
              relatos
            </span>
          )}
          <button type="button" className="btn-primary" onClick={() => setCreateOpen(true)}>
            <Plus size={15} /> Catalogar Cidade
          </button>
        </div>
      </header>

      <section className="toolbar">
        <form
          className="search-bar"
          onSubmit={(e) => {
            e.preventDefault();
            loadData();
          }}
        >
          <Search size={16} />
          <input
            type="text"
            placeholder="Buscar cidade, estado (UF) ou marco histórico..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <button type="submit">Buscar</button>
        </form>

        <div className="region-pills">
          {REGIONS.map((r) => (
            <button
              key={r}
              type="button"
              className={`pill ${region === r ? 'active' : ''}`}
              onClick={() => setRegion(r)}
            >
              {r === 'TODAS' ? 'Todas as Regiões' : r}
            </button>
          ))}
        </div>
      </section>

      <main className="grid">
        {cities.map((c) => (
          <article key={c.id} className="city-card" onClick={() => openCity(c.id)}>
            <div className="card-head">
              <span className="region-tag">{c.region}</span>
              <span className="year-tag">Fundada em {c.foundedYear}</span>
            </div>
            <h3>
              <MapPin size={16} /> {c.name} — {c.stateUf}
            </h3>
            <p className="summary">{c.summary}</p>
            <div className="card-foot">
              <span>Por {c.contributedBy}</span>
              <span>{c.storyCount} relato(s) da comunidade</span>
            </div>
          </article>
        ))}
      </main>

      {selected && (
        <div className="modal-backdrop" onClick={() => setSelected(null)}>
          <div className="modal-card large" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div>
                <span className="region-tag">
                  {selected.region} • Fundada em {selected.foundedYear}
                </span>
                <h2>
                  {selected.name} ({selected.stateUf})
                </h2>
              </div>
              <button type="button" className="icon-btn" onClick={() => setSelected(null)}>
                <X size={16} />
              </button>
            </div>

            <div className="modal-body">
              <div className="story-block">
                <h3>
                  <BookOpen size={15} /> História &amp; Origem
                </h3>
                <p>{selected.historyText}</p>
              </div>

              {selected.curiosities && (
                <div className="curiosity-box">
                  <strong>
                    <Sparkles size={14} /> Curiosidade:
                  </strong>{' '}
                  {selected.curiosities}
                </div>
              )}

              {selected.landmarks && (
                <div className="landmarks-box">
                  <Landmark size={15} />
                  <span>
                    <strong>Marcos históricos:</strong> {selected.landmarks}
                  </span>
                </div>
              )}

              <div className="community-section">
                <h3>Relatos &amp; Memórias de Moradores ({selected.stories.length})</h3>
                {selected.stories.length === 0 ? (
                  <p className="muted-sm">
                    Seja o primeiro a compartilhar uma história, lenda ou curiosidade desta cidade!
                  </p>
                ) : (
                  <div className="stories-list">
                    {selected.stories.map((s) => (
                      <div key={s.id} className="story-item">
                        <strong>{s.title}</strong>
                        <p>{s.content}</p>
                        <span>— {s.authorName}</span>
                      </div>
                    ))}
                  </div>
                )}

                <form className="add-form" onSubmit={handleAddStory}>
                  <h4>Contribuir com uma história desta cidade</h4>
                  <div className="row-2">
                    <input
                      type="text"
                      placeholder="Título da história ou curiosidade *"
                      value={storyTitle}
                      onChange={(e) => setStoryTitle(e.target.value)}
                      required
                    />
                    <input
                      type="text"
                      placeholder="Seu nome (opcional)"
                      value={storyAuthor}
                      onChange={(e) => setStoryAuthor(e.target.value)}
                    />
                  </div>
                  <textarea
                    rows={3}
                    placeholder="Conte a história, tradição ou curiosidade..."
                    value={storyContent}
                    onChange={(e) => setStoryContent(e.target.value)}
                    required
                  />
                  <button type="submit" className="btn-primary">
                    Publicar Relato
                  </button>
                </form>
              </div>
            </div>
          </div>
        </div>
      )}

      {createOpen && (
        <div className="modal-backdrop" onClick={() => setCreateOpen(false)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Catalogar Nova Cidade do Brasil</h2>
              <button type="button" className="icon-btn" onClick={() => setCreateOpen(false)}>
                <X size={16} />
              </button>
            </div>
            <form className="modal-body" onSubmit={handleCreateCity}>
              <div className="row-3">
                <input
                  type="text"
                  placeholder="Nome da cidade *"
                  value={cName}
                  onChange={(e) => setCName(e.target.value)}
                  required
                />
                <input
                  type="text"
                  maxLength={2}
                  placeholder="UF (ex: SP) *"
                  value={cUf}
                  onChange={(e) => setCUf(e.target.value.toUpperCase())}
                  required
                />
                <select value={cRegion} onChange={(e) => setCRegion(e.target.value)}>
                  {REGIONS.filter((r) => r !== 'TODAS').map((r) => (
                    <option key={r} value={r}>
                      {r}
                    </option>
                  ))}
                </select>
              </div>
              <div className="row-2">
                <input
                  type="number"
                  min={1500}
                  max={2026}
                  placeholder="Ano de fundação"
                  value={cYear}
                  onChange={(e) => setCYear(Number(e.target.value))}
                />
                <input
                  type="text"
                  placeholder="Seu nome (colaborador)"
                  value={cBy}
                  onChange={(e) => setCBy(e.target.value)}
                />
              </div>
              <input
                type="text"
                placeholder="Resumo em 1 frase"
                value={cSummary}
                onChange={(e) => setCSummary(e.target.value)}
              />
              <textarea
                rows={4}
                placeholder="História completa da cidade *"
                value={cHistory}
                onChange={(e) => setCHistory(e.target.value)}
                required
              />
              <input
                type="text"
                placeholder="Curiosidade ou origem do nome (opcional)"
                value={cCuriosities}
                onChange={(e) => setCCuriosities(e.target.value)}
              />
              <input
                type="text"
                placeholder="Marcos históricos separados por vírgula (opcional)"
                value={cLandmarks}
                onChange={(e) => setCLandmarks(e.target.value)}
              />
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8 }}>
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => setCreateOpen(false)}
                >
                  Cancelar
                </button>
                <button type="submit" className="btn-primary">
                  Salvar Cidade
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
