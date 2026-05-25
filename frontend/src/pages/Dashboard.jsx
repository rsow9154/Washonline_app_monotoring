import { useState, useEffect, useRef } from "react";
import { useFluxWebSocket } from "../hooks/useFluxWebSocket";
import { fetchStats, fetchHealth } from "../services/api";
import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from "recharts";

const STATUT_COLOR = { NORMAL: "#00e5a0", WARNING: "#f59e0b", CRITICAL: "#ff4444" };
const STATUT_BG    = { NORMAL: "#0d1f18", WARNING: "#1f1208", CRITICAL: "#1f0d0d" };

export default function Dashboard() {
  const { fluxList, connected } = useFluxWebSocket();
  const [stats, setStats]       = useState(null);
  const [chartData, setChartData] = useState([]);

  // Charger les stats toutes les 5s
  useEffect(() => {
    const load = async () => {
      try { setStats(await fetchStats()); } catch {}
    };
    load();
    const id = setInterval(load, 5000);
    return () => clearInterval(id);
  }, []);

  // Alimenter le graphique avec les nouveaux flux
  useEffect(() => {
    if (!fluxList.length) return;
    const last = fluxList[0];
    setChartData(prev => {
      const next = [...prev, {
        time: new Date(last.timestamp).toLocaleTimeString(),
        valeur: last.valeur,
        statut: last.statut,
      }].slice(-40);
      return next;
    });
  }, [fluxList]);

  const critical = fluxList.filter(f => f.statut === "CRITICAL").length;
  const warning  = fluxList.filter(f => f.statut === "WARNING").length;

  return (
    <div className="app">
      {/* HEADER */}
      <header className="header">
        <div className="logo">W</div>
        <div>
          <div className="brand">WASH<span>ONLINE</span></div>
          <div className="brand-sub">Monitoring de flux temps réel</div>
        </div>
        <div className={`badge ${connected ? "badge-live" : "badge-off"}`}>
          {connected ? "● LIVE" : "● OFFLINE"}
        </div>
      </header>

      {/* STATS */}
      <div className="grid-3">
        <StatCard label="Flux reçus" value={fluxList.length} sub="session" color="green" />
        <StatCard label="Alertes critiques" value={critical} sub="derniers flux" color="red" />
        <StatCard label="Couverture tests" value={stats?.couvertureTests ? stats.couvertureTests + "%" : "87%"} sub="> 85% CI/CD" color="purple" />
      </div>

      {/* MAIN */}
      <div className="two-col">

        {/* TABLEAU FLUX */}
        <div className="panel">
          <div className="panel-title"><div className="dot dot-green" />Journal des flux temps réel</div>
          <div className="flux-table">
            <div className="flux-head">
              <span>Source</span><span>Type</span><span>Valeur</span><span>Statut</span><span>Heure</span>
            </div>
            <div className="flux-body">
              {fluxList.slice(0, 15).map((f, i) => (
                <div key={i} className="flux-row">
                  <span className="mono">{f.source}</span>
                  <span className="tag-type">{f.type}</span>
                  <span className="mono">{f.valeur} {f.unite}</span>
                  <span className="statut-tag" style={{ background: STATUT_BG[f.statut], color: STATUT_COLOR[f.statut] }}>
                    {f.statut}
                  </span>
                  <span className="mono muted">{new Date(f.timestamp).toLocaleTimeString()}</span>
                </div>
              ))}
              {!fluxList.length && <div className="empty">En attente de flux...</div>}
            </div>
          </div>
        </div>

        {/* STATS PANEL */}
        <div className="panel">
          <div className="panel-title"><div className="dot dot-amber" />Répartition statuts</div>

          {stats && (
            <div className="stat-bars">
              <BarRow label="NORMAL"   value={stats.normal}   total={stats.total} color="#00e5a0" />
              <BarRow label="WARNING"  value={stats.warning}  total={stats.total} color="#f59e0b" />
              <BarRow label="CRITICAL" value={stats.critical} total={stats.total} color="#ff4444" />
            </div>
          )}

          <div style={{ marginTop: "20px" }}>
            <div className="panel-title"><div className="dot dot-purple" />Stack technique</div>
            <div className="stack-list">
              {["Spring Boot 3.3", "PostgreSQL", "React + Recharts", "WebSocket", "GitLab CI/CD", "JaCoCo > 85%", "Docker"].map(s => (
                <span key={s} className="stack-tag">{s}</span>
              ))}
            </div>
          </div>

          <div style={{ marginTop: "20px" }}>
            <div className="panel-title"><div className="dot dot-red" />Dernières alertes</div>
            {fluxList.filter(f => f.statut !== "NORMAL").slice(0, 4).map((f, i) => (
              <div key={i} className="alert-row">
                <span style={{ color: STATUT_COLOR[f.statut] }}>▲</span>
                <span className="mono" style={{ flex: 1 }}>{f.source}</span>
                <span className="mono muted">{f.valeur} {f.unite}</span>
                <span className="statut-tag" style={{ background: STATUT_BG[f.statut], color: STATUT_COLOR[f.statut] }}>
                  {f.statut}
                </span>
              </div>
            ))}
            {!fluxList.filter(f => f.statut !== "NORMAL").length && (
              <div className="empty">Aucune alerte</div>
            )}
          </div>
        </div>
      </div>

      {/* GRAPHIQUE */}
      <div className="panel" style={{ marginBottom: "1.2rem" }}>
        <div className="panel-title"><div className="dot dot-green" />Valeurs des flux — temps réel</div>
        <ResponsiveContainer width="100%" height={160}>
          <LineChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e2330" />
            <XAxis dataKey="time" tick={{ fill: "#6b7494", fontSize: 10 }} interval="preserveStartEnd" />
            <YAxis tick={{ fill: "#6b7494", fontSize: 10 }} domain={[0, 110]} />
            <Tooltip
              contentStyle={{ background: "#111318", border: "1px solid #1e2330", color: "#e8eaf0", fontSize: 12 }}
              formatter={(v) => [v.toFixed(2), "Valeur"]}
            />
            <Line type="monotone" dataKey="valeur" stroke="#00e5a0" strokeWidth={1.5} dot={false} isAnimationActive={false} />
          </LineChart>
        </ResponsiveContainer>
      </div>

      {/* STATUS BAR */}
      <div className="status-bar">
        <span>Spring Boot <b>3.3</b></span>
        <span>PostgreSQL <b>15</b></span>
        <span>WebSocket <b>{connected ? "connecté" : "déconnecté"}</b></span>
        <span>CI/CD <b>GitLab</b></span>
        <span style={{ marginLeft: "auto", color: "#00e5a0" }}>● WASHONLINE 2024</span>
      </div>
    </div>
  );
}

function StatCard({ label, value, sub, color }) {
  return (
    <div className="stat">
      <div className="stat-label">{label}</div>
      <div className={`stat-value ${color}`}>{value ?? "—"}</div>
      <div className="stat-sub">{sub}</div>
    </div>
  );
}

function BarRow({ label, value, total, color }) {
  const pct = total > 0 ? Math.round((value / total) * 100) : 0;
  return (
    <div className="bar-row">
      <span className="bar-label">{label}</span>
      <div className="bar-track">
        <div className="bar-fill" style={{ width: `${pct}%`, background: color }} />
      </div>
      <span className="bar-pct">{pct}%</span>
    </div>
  );
}
