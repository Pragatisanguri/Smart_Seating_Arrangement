import { BrowserRouter as Router, Routes, Route, Link, useNavigate, useLocation } from 'react-router-dom';
import { LayoutGrid, Upload, BarChart2, Loader2, Users, AlertCircle, Sun, Moon, Search, Download, ChevronRight, Zap, Shield, Building2 } from 'lucide-react';
import { useState, useMemo, useEffect, useCallback } from 'react';
import axios from 'axios';

const API = 'http://localhost:8080/api';

const PALETTE = ['#6366f1','#ef4444','#10b981','#f59e0b','#a855f7','#ec4899','#06b6d4','#84cc16','#f97316','#14b8a6','#8b5cf6','#e11d48'];

/* ═══════════════════════════════════════════════════════
 *  THEME CONTEXT  (dark / light)
 * ═══════════════════════════════════════════════════════ */
function useTheme() {
  const [dark, setDark] = useState(true);
  useEffect(() => { document.body.className = dark ? 'dark' : 'light'; }, [dark]);
  return { dark, toggle: () => setDark(d => !d) };
}

const t = (dark, dv, lv) => dark ? dv : lv;

/* ═══════════════════════════════════════════════════════
 *  NAVBAR
 * ═══════════════════════════════════════════════════════ */
function Navbar({ dark, toggle }) {
  const loc = useLocation();
  const links = [
    { to: '/', icon: Upload, label: 'Data Input' },
    { to: '/seating', icon: LayoutGrid, label: 'Seating' },
    { to: '/analytics', icon: BarChart2, label: 'Analytics' },
  ];
  return (
    <nav className={`fixed w-full top-0 left-0 z-50 backdrop-blur-xl border-b ${t(dark, 'bg-surface-dark/80 border-border-dark', 'bg-surface-light/80 border-border-light')}`}>
      <div className="max-w-[1440px] mx-auto flex items-center justify-between px-6 py-3">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-primary to-accent flex items-center justify-center">
            <LayoutGrid className="w-5 h-5 text-white" />
          </div>
          <span className="text-xl font-bold tracking-tight">SmartSeat<span className="text-primary">Pro</span></span>
        </div>
        <div className=" flex items-center gap-1">
          {links.map(l => {
            const active = loc.pathname === l.to;
            return (
              <Link key={l.to} to={l.to} className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition-all ${active ? 'bg-primary/15 text-primary' : t(dark, 'text-muted-dark hover:text-text-dark hover:bg-white/5', 'text-muted-light hover:text-text-light hover:bg-black/5')}`}>
                <l.icon className="w-4 h-4" />{l.label}
              </Link>
            );
          })}
          <button onClick={toggle} className={`ml-4 p-2 rounded-lg transition-colors ${t(dark, 'hover:bg-white/10 text-muted-dark', 'hover:bg-black/10 text-muted-light')}`}>
            {dark ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
          </button>
        </div>
      </div>
    </nav>
  );
}

/* ═══════════════════════════════════════════════════════
 *  STAT CARD
 * ═══════════════════════════════════════════════════════ */
function StatCard({ dark, icon: Icon, label, value, accent = 'primary', sub }) {
  const colors = { primary: 'from-primary/20 to-primary/5 text-primary', success: 'from-success/20 to-success/5 text-success', warning: 'from-warning/20 to-warning/5 text-warning', accent: 'from-accent/20 to-accent/5 text-accent', error: 'from-error/20 to-error/5 text-error' };
  return (
    <div className={`rounded-2xl p-5 border transition-all hover:scale-[1.02] ${t(dark, 'bg-card-dark border-border-dark', 'bg-card-light border-border-light')}`}>
      <div className={`w-10 h-10 rounded-xl bg-gradient-to-br ${colors[accent]} flex items-center justify-center mb-3`}><Icon className="w-5 h-5" /></div>
      <p className={`text-sm ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>{label}</p>
      <p className="text-3xl font-bold mt-1">{value}</p>
      {sub && <p className={`text-xs mt-1 ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>{sub}</p>}
    </div>
  );
}

/* ═══════════════════════════════════════════════════════
 *  DATA INPUT PAGE
 * ═══════════════════════════════════════════════════════ */
function InputPage({ dark, setData }) {
  const nav = useNavigate();
  const [loading, setLoading] = useState(false);
  const [count, setCount] = useState(60);
  const [dragOver, setDragOver] = useState(false);

  const gen = async () => {
    setLoading(true);
    try { const r = await axios.post(`${API}/upload/synthetic`, { count }); setData(p => ({ ...p, upload: r.data })); nav('/seating'); }
    catch (e) { alert('Connection Error: ' + (e.response?.data?.error || e.message || 'Backend not reachable')); }
    setLoading(false);
  };

  const upload = async e => {
    const f = (e.dataTransfer?.files || e.target.files)?.[0]; if (!f) return;
    e.preventDefault(); setDragOver(false); setLoading(true);
    const fd = new FormData(); fd.append('file', f);
    try { const r = await axios.post(`${API}/upload`, fd, { headers: { 'Content-Type': 'multipart/form-data' } }); setData(p => ({ ...p, upload: r.data })); nav('/seating'); }
    catch (e) { alert('Upload Error: ' + (e.response?.data?.error || e.message)); }
    setLoading(false);
  };

  return (
    <div className="max-w-4xl mx-auto animate-fade-in">
      <div className="text-center mb-12">
        <h1 className="text-5xl font-extrabold mb-4 tracking-tight">Smart Exam <span className="text-transparent bg-clip-text bg-gradient-to-r from-primary to-accent">Seating</span></h1>
        <p className={`text-lg ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Graph Coloring + DSATUR Algorithm for conflict-free exam seating</p>
      </div>

      {/* Upload Zone */}
      <div onDragOver={e => { e.preventDefault(); setDragOver(true); }} onDragLeave={() => setDragOver(false)} onDrop={upload}
        className={`relative rounded-2xl border-2 border-dashed p-16 text-center transition-all cursor-pointer group ${dragOver ? 'border-primary bg-primary/5 scale-[1.01]' : t(dark, 'border-border-dark hover:border-primary/50 bg-card-dark', 'border-border-light hover:border-primary/50 bg-card-light')}`}>
        <input type="file" accept=".csv" className="absolute inset-0 w-full h-full opacity-0 cursor-pointer" onChange={upload} />
        <div className="w-20 h-20 rounded-2xl bg-gradient-to-br from-primary/20 to-accent/20 flex items-center justify-center mx-auto mb-6 group-hover:scale-110 transition-transform">
          <Upload className={`w-10 h-10 ${dragOver ? 'text-primary' : t(dark, 'text-muted-dark', 'text-muted-light')}`} />
        </div>
        <h3 className="text-xl font-semibold mb-2">{dragOver ? 'Drop your CSV file!' : 'Drag & drop CSV here'}</h3>
        <p className={`text-sm ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>CSV columns: id, name, subject, branch, risk</p>
      </div>

      {/* Divider */}
      <div className="flex items-center gap-4 my-10">
        <div className={`flex-1 h-px ${t(dark, 'bg-border-dark', 'bg-border-light')}`}></div>
        <span className={`text-sm font-medium ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>OR GENERATE TEST DATA</span>
        <div className={`flex-1 h-px ${t(dark, 'bg-border-dark', 'bg-border-light')}`}></div>
      </div>

      {/* Synthetic Generator */}
      <div className={`rounded-2xl p-8 border ${t(dark, 'bg-card-dark border-border-dark', 'bg-card-light border-border-light')}`}>
        <div className="flex items-center gap-3 mb-6">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-accent/20 to-primary/20 flex items-center justify-center text-accent"><Users className="w-5 h-5" /></div>
          <div>
            <h3 className="font-semibold">Synthetic Data Generator</h3>
            <p className={`text-sm ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Create randomized student data for testing</p>
          </div>
        </div>
        <div className="flex gap-4 items-end">
          <div className="flex-1">
            <label className={`text-sm font-medium ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Number of Students</label>
            <input type="number" value={count} onChange={e => setCount(+e.target.value)}
              className={`mt-2 w-full px-4 py-3 rounded-xl border text-base font-medium outline-none transition-all focus:ring-2 focus:ring-primary/50 ${t(dark, 'bg-bg-dark border-border-dark', 'bg-bg-light border-border-light')}`} />
          </div>
          <button onClick={gen} disabled={loading}
            className="px-8 py-3 rounded-xl bg-gradient-to-r from-primary to-accent text-white font-semibold flex items-center gap-2 hover:opacity-90 transition-all disabled:opacity-50 shadow-lg shadow-primary/20">
            {loading ? <Loader2 className="w-5 h-5 animate-spin" /> : <Zap className="w-5 h-5" />}
            Generate
          </button>
        </div>
        {/* Preset buttons */}
        <div className="flex gap-2 mt-4">
          {[20, 50, 100, 200, 500].map(n => (
            <button key={n} onClick={() => setCount(n)} className={`px-3 py-1 rounded-lg text-xs font-medium transition-all ${count === n ? 'bg-primary text-white' : t(dark, 'bg-white/5 text-muted-dark hover:bg-white/10', 'bg-black/5 text-muted-light hover:bg-black/10')}`}>{n}</button>
          ))}
        </div>
      </div>
    </div>
  );
}

/* ═══════════════════════════════════════════════════════
 *  SEATING PAGE  –  Multi-room + Filters + Search + Tooltips
 * ═══════════════════════════════════════════════════════ */
function SeatingPage({ dark, data, setData }) {
  const [loading, setLoading] = useState(false);
  const [algo, setAlgo] = useState('dsatur');
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [filterSubject, setFilterSubject] = useState('');
  const [filterBranch, setFilterBranch] = useState('');
  const [tooltip, setTooltip] = useState(null);

  const generate = async (a) => {
    setAlgo(a); setLoading(true); setError('');
    try {
      const r = await axios.post(`${API}/generate-seating`, { algorithm: a });
      setData(p => ({ ...p, seating: r.data }));
    } catch (e) { setError(e.response?.data?.error || 'Failed.'); }
    setLoading(false);
  };

  const result = data?.seating;
  const rooms = result?.rooms || [];

  // Collect unique subjects/branches for filters
  const subjects = useMemo(() => [...new Set((result?.seatingList || []).map(s => s.subject))].sort(), [result]);
  const branches = useMemo(() => [...new Set((result?.seatingList || []).map(s => s.branch))].sort(), [result]);

  const matchesFilter = (s) => {
    if (!s) return false;
    if (search && !s.id.toLowerCase().includes(search.toLowerCase()) && !s.name.toLowerCase().includes(search.toLowerCase())) return false;
    if (filterSubject && s.subject !== filterSubject) return false;
    if (filterBranch && s.branch !== filterBranch) return false;
    return true;
  };

  return (
    <div className="max-w-[1440px] mx-auto animate-fade-in">
      {/* Header */}
      <div className="flex flex-wrap justify-between items-end gap-4 mb-8">
        <div>
          <h1 className="text-3xl font-bold">Seating Layout</h1>
          <p className={`${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Multi-room conflict-free seating visualization</p>
        </div>
        <div className={`flex items-center gap-2 p-1.5 rounded-xl ${t(dark, 'bg-card-dark border border-border-dark', 'bg-card-light border border-border-light')}`}>
          {[{ id: 'greedy', label: 'Greedy', sub: 'O(V²+E)' }, { id: 'dsatur', label: 'DSATUR', sub: 'Advanced' }].map(a => (
            <button key={a.id} onClick={() => generate(a.id)}
              className={`px-5 py-2.5 rounded-lg text-sm font-medium transition-all ${algo === a.id && result ? 'bg-gradient-to-r from-primary to-accent text-white shadow-lg shadow-primary/20' : t(dark, 'hover:bg-white/5 text-muted-dark', 'hover:bg-black/5 text-muted-light')}`}>
              <span>{a.label}</span>
              <span className={`block text-[10px] ${algo === a.id && result ? 'text-white/70' : ''}`}>{a.sub}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Stats Row */}
      {result && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
          <StatCard dark={dark} icon={Users} label="Total Students" value={result.seatingList?.length || 0} accent="primary" />
          <StatCard dark={dark} icon={Building2} label="Rooms Used" value={rooms.length} accent="accent" />
          <StatCard dark={dark} icon={Zap} label="Colors Used" value={result.totalColors} accent="success" sub={`${result.timeTakenMs} ms`} />
          <StatCard dark={dark} icon={Shield} label="Conflicts" value={result.totalConflicts} accent={result.totalConflicts === 0 ? 'success' : 'error'} sub={result.totalConflicts === 0 ? '✓ Zero conflicts' : '⚠ Issues found'} />
        </div>
      )}

      {/* Filters & Search */}
      {result && (
        <div className={`flex flex-wrap gap-3 mb-6 p-4 rounded-xl ${t(dark, 'bg-card-dark border border-border-dark', 'bg-card-light border border-border-light')}`}>
          <div className="relative flex-1 min-w-[200px]">
            <Search className={`absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 ${t(dark, 'text-muted-dark', 'text-muted-light')}`} />
            <input placeholder="Search student by ID or name..." value={search} onChange={e => setSearch(e.target.value)}
              className={`w-full pl-10 pr-4 py-2.5 rounded-lg border text-sm outline-none focus:ring-2 focus:ring-primary/50 ${t(dark, 'bg-bg-dark border-border-dark', 'bg-bg-light border-border-light')}`} />
          </div>
          <select value={filterSubject} onChange={e => setFilterSubject(e.target.value)}
            className={`px-4 py-2.5 rounded-lg border text-sm outline-none ${t(dark, 'bg-bg-dark border-border-dark text-text-dark', 'bg-bg-light border-border-light text-text-light')}`}>
            <option value="">All Subjects</option>
            {subjects.map(s => <option key={s} value={s}>{s}</option>)}
          </select>
          <select value={filterBranch} onChange={e => setFilterBranch(e.target.value)}
            className={`px-4 py-2.5 rounded-lg border text-sm outline-none ${t(dark, 'bg-bg-dark border-border-dark text-text-dark', 'bg-bg-light border-border-light text-text-light')}`}>
            <option value="">All Branches</option>
            {branches.map(b => <option key={b} value={b}>{b}</option>)}
          </select>
        </div>
      )}

      {/* Errors & Empty States */}
      {!data?.upload && (
        <div className={`rounded-xl p-6 border flex items-center gap-3 ${t(dark, 'bg-error/5 border-error/20 text-error', 'bg-error/5 border-error/20 text-error')}`}>
          <AlertCircle className="w-5 h-5 shrink-0" />Upload or generate data first on the Data Input page.
        </div>
      )}
      {error && (
        <div className="rounded-xl p-4 bg-error/10 border border-error/20 text-error flex items-center gap-2 mb-6"><AlertCircle className="w-5 h-5" />{error}</div>
      )}

      {/* Loading */}
      {loading && (
        <div className={`rounded-2xl p-20 border flex flex-col items-center justify-center ${t(dark, 'bg-card-dark border-border-dark', 'bg-card-light border-border-light')}`}>
          <Loader2 className="w-12 h-12 animate-spin text-primary mb-4" />
          <p className="font-semibold text-lg">Running {algo.toUpperCase()} Algorithm...</p>
          <p className={`text-sm ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Building conflict graph & assigning seats</p>
        </div>
      )}

      {/* Prompt to generate */}
      {!loading && !result && data?.upload && (
        <div className={`rounded-2xl p-20 border flex flex-col items-center justify-center ${t(dark, 'bg-card-dark border-border-dark', 'bg-card-light border-border-light')}`}>
          <LayoutGrid className={`w-16 h-16 mb-4 ${t(dark, 'text-muted-dark/30', 'text-muted-light/30')}`} />
          <p className={`${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Select an algorithm above to generate the seating plan</p>
        </div>
      )}

      {/* Room Grids */}
      {!loading && rooms.length > 0 && rooms.map((room, ri) => (
        <div key={ri} className={`rounded-2xl border p-6 mb-6 ${t(dark, 'bg-card-dark border-border-dark', 'bg-card-light border-border-light')}`}>
          <div className="flex items-center gap-3 mb-5">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-primary/30 to-accent/30 flex items-center justify-center text-primary font-bold text-sm">{ri + 1}</div>
            <div>
              <h3 className="font-bold text-lg">{room.roomName}</h3>
              <p className={`text-xs ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>{room.rows} rows × {room.cols} cols · {room.seats.filter(Boolean).length} students</p>
            </div>
          </div>
          <div className="grid gap-2" style={{ gridTemplateColumns: `repeat(${room.cols}, minmax(0, 1fr))` }}>
            {room.seats.map((seat, si) => {
              if (!seat) return <div key={si} className={`rounded-lg p-3 border border-dashed ${t(dark, 'border-border-dark/50', 'border-border-light/50')} opacity-30`}></div>;
              const color = PALETTE[seat.colorId % PALETTE.length];
              const highlighted = matchesFilter(seat);
              const dimmed = (search || filterSubject || filterBranch) && !highlighted;
              return (
                <div key={si}
                  onMouseEnter={e => setTooltip({ seat, x: e.clientX, y: e.clientY })}
                  onMouseLeave={() => setTooltip(null)}
                  style={{ borderColor: color, backgroundColor: `${color}15` }}
                  className={`relative border-2 rounded-xl p-2.5 flex flex-col items-center justify-center transition-all cursor-default group
                    ${dimmed ? 'opacity-20 scale-95' : 'hover:-translate-y-0.5 hover:shadow-lg hover:shadow-black/10'}
                    ${highlighted && (search || filterSubject || filterBranch) ? 'ring-2 ring-primary ring-offset-2 ring-offset-transparent animate-pulse-glow' : ''}`}>
                  <span style={{ color }} className="font-bold text-sm">{seat.id}</span>
                  <span className={`text-[10px] capitalize ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>{seat.subject}</span>
                  <span className={`text-[9px] ${t(dark, 'text-muted-dark/60', 'text-muted-light/60')}`}>{seat.branch}</span>
                  {seat.risk === 'high' && <span className="absolute top-1 right-1 w-2 h-2 rounded-full bg-error animate-pulse"></span>}
                </div>
              );
            })}
          </div>
        </div>
      ))}

      {/* Tooltip */}
      {tooltip && (
        <div className="fixed z-[9999] pointer-events-none" style={{ left: tooltip.x + 12, top: tooltip.y - 10 }}>
          <div className={`rounded-xl p-4 shadow-2xl border text-sm min-w-[200px] ${t(dark, 'bg-surface-dark border-border-dark', 'bg-surface-light border-border-light')}`}>
            <p className="font-bold text-base mb-2">{tooltip.seat.name}</p>
            <div className="space-y-1">
              <p><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>ID:</span> {tooltip.seat.id}</p>
              <p><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Subject:</span> {tooltip.seat.subject}</p>
              <p><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Branch:</span> {tooltip.seat.branch}</p>
              <p><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Risk:</span> <span className={tooltip.seat.risk === 'high' ? 'text-error font-semibold' : ''}>{tooltip.seat.risk}</span></p>
              <p><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Color Group:</span> {tooltip.seat.colorId}</p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

/* ═══════════════════════════════════════════════════════
 *  ANALYTICS PAGE
 * ═══════════════════════════════════════════════════════ */
function AnalyticsPage({ dark, data }) {
  const r = data?.seating;
  const comp = r?.comparison;

  const exportCSV = () => {
    if (!r?.seatingList) return;
    const hdr = "ID,Name,Subject,Branch,Risk,ColorGroup\n";
    const csv = r.seatingList.map(s => `${s.id},${s.name},${s.subject},${s.branch},${s.risk},${s.colorId}`).join('\n');
    const blob = new Blob([hdr + csv], { type: 'text/csv' });
    const a = document.createElement('a'); a.href = URL.createObjectURL(blob);
    a.download = 'seating_arrangement.csv'; a.click();
  };

  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <h1 className="text-3xl font-bold mb-8">Analytics & Comparison</h1>

      {!r ? (
        <div className={`rounded-2xl p-12 text-center border ${t(dark, 'bg-card-dark border-border-dark text-muted-dark', 'bg-card-light border-border-light text-muted-light')}`}>
          Generate a seating plan first to view analytics.
        </div>
      ) : (
        <div className="space-y-8">
          {/* Current Run Stats */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <StatCard dark={dark} icon={Zap} label="Algorithm" value={r.algorithm?.toUpperCase()} accent="primary" />
            <StatCard dark={dark} icon={Zap} label="Execution Time" value={`${r.timeTakenMs} ms`} accent="warning" />
            <StatCard dark={dark} icon={LayoutGrid} label="Colors Used" value={r.totalColors} accent="success" />
            <StatCard dark={dark} icon={Shield} label="Conflicts" value={r.totalConflicts} accent={r.totalConflicts === 0 ? 'success' : 'error'} />
          </div>

          {/* Algorithm Comparison */}
          {comp && (
            <div className={`rounded-2xl p-8 border ${t(dark, 'bg-card-dark border-border-dark', 'bg-card-light border-border-light')}`}>
              <h2 className="text-xl font-bold mb-6 flex items-center gap-2"><BarChart2 className="w-5 h-5 text-primary" /> Greedy vs DSATUR Comparison</h2>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {/* Greedy */}
                <div className={`rounded-xl p-6 border ${t(dark, 'border-border-dark', 'border-border-light')}`}>
                  <h3 className="font-bold mb-4 text-lg">Greedy <span className={`text-sm font-normal ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>O(V²+E)</span></h3>
                  <div className="space-y-3">
                    <div className="flex justify-between"><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Time</span><span className="font-mono font-bold">{comp.greedyTimeMs} ms</span></div>
                    <div className="flex justify-between"><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Colors</span><span className="font-mono font-bold">{comp.greedyColors}</span></div>
                    <div className="flex justify-between"><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Conflicts</span><span className={`font-mono font-bold ${comp.greedyConflicts === 0 ? 'text-success' : 'text-error'}`}>{comp.greedyConflicts}</span></div>
                  </div>
                </div>
                {/* DSATUR */}
                <div className={`rounded-xl p-6 border-2 border-primary/30 bg-primary/5`}>
                  <h3 className="font-bold mb-4 text-lg">DSATUR <span className={`text-sm font-normal ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Advanced Heuristic</span><span className="ml-2 text-xs bg-primary/20 text-primary px-2 py-0.5 rounded-full">Recommended</span></h3>
                  <div className="space-y-3">
                    <div className="flex justify-between"><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Time</span><span className="font-mono font-bold">{comp.dsaturTimeMs} ms</span></div>
                    <div className="flex justify-between"><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Colors</span><span className="font-mono font-bold">{comp.dsaturColors}</span></div>
                    <div className="flex justify-between"><span className={t(dark, 'text-muted-dark', 'text-muted-light')}>Conflicts</span><span className={`font-mono font-bold ${comp.dsaturConflicts === 0 ? 'text-success' : 'text-error'}`}>{comp.dsaturConflicts}</span></div>
                  </div>
                </div>
              </div>
              {/* Winner */}
              {comp.dsaturColors <= comp.greedyColors && (
                <div className="mt-6 p-4 rounded-xl bg-success/10 border border-success/20 text-success text-sm flex items-center gap-2">
                  <Shield className="w-5 h-5" /> DSATUR used {comp.dsaturColors} colors vs Greedy's {comp.greedyColors} — {comp.dsaturColors < comp.greedyColors ? `${comp.greedyColors - comp.dsaturColors} fewer rooms needed!` : 'same optimal result!'}
                </div>
              )}
            </div>
          )}

          {/* Complexity Notes */}
          <div className={`rounded-2xl p-8 border ${t(dark, 'bg-card-dark border-border-dark', 'bg-card-light border-border-light')}`}>
            <h2 className="text-xl font-bold mb-4">Algorithm Complexity</h2>
            <div className="space-y-4">
              <div className={`p-4 rounded-xl ${t(dark, 'bg-bg-dark', 'bg-bg-light')}`}>
                <p className="font-semibold mb-1">Greedy Coloring — <code className="text-primary bg-primary/10 px-1.5 py-0.5 rounded text-sm">O(V² + E)</code></p>
                <p className={`text-sm ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Iterates vertices in insertion order; assigns the smallest available color. Fast but may use extra colors.</p>
              </div>
              <div className={`p-4 rounded-xl ${t(dark, 'bg-bg-dark', 'bg-bg-light')}`}>
                <p className="font-semibold mb-1">DSATUR — <code className="text-accent bg-accent/10 px-1.5 py-0.5 rounded text-sm">O(V² + E)</code></p>
                <p className={`text-sm ${t(dark, 'text-muted-dark', 'text-muted-light')}`}>Picks the vertex with the maximum saturation degree (most distinct neighbor colors). Produces near-optimal coloring and often matches the chromatic number.</p>
              </div>
            </div>
          </div>

          {/* Export */}
          <div className="flex gap-4">
            <button onClick={exportCSV} className="flex items-center gap-2 px-6 py-3 rounded-xl bg-gradient-to-r from-primary to-accent text-white font-semibold hover:opacity-90 transition-all shadow-lg shadow-primary/20">
              <Download className="w-5 h-5" /> Export Seating Plan (CSV)
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

/* ═══════════════════════════════════════════════════════
 *  APP ROOT
 * ═══════════════════════════════════════════════════════ */
function App() {
  const theme = useTheme();
  const [data, setData] = useState({ upload: null, seating: null });

  return (
    <Router>
      <div className="min-h-screen pt-16 pb-12">
        <Navbar dark={theme.dark} toggle={theme.toggle} />
        <main className="px-6 pt-8">
          <Routes>
            <Route path="/" element={<InputPage dark={theme.dark} setData={setData} />} />
            <Route path="/seating" element={<SeatingPage dark={theme.dark} data={data} setData={setData} />} />
            <Route path="/analytics" element={<AnalyticsPage dark={theme.dark} data={data} />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
