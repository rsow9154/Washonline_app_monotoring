const API = import.meta.env.VITE_API_URL || "http://localhost:8080/api";

export async function fetchStats() {
  const res = await fetch(`${API}/flux/stats`);
  if (!res.ok) throw new Error("Stats unavailable");
  return res.json();
}

export async function fetchDernierFlux() {
  const res = await fetch(`${API}/flux`);
  if (!res.ok) throw new Error("Flux unavailable");
  return res.json();
}

export async function fetchHealth() {
  const res = await fetch(`${API}/flux/health`);
  return res.ok;
}
