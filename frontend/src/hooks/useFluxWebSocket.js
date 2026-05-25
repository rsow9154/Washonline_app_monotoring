import { useEffect, useRef, useState } from "react";

const WS_URL = import.meta.env.VITE_WS_URL || "ws://localhost:8080/ws/flux";

export function useFluxWebSocket() {
  const [fluxList, setFluxList]   = useState([]);
  const [connected, setConnected] = useState(false);
  const wsRef = useRef(null);

  useEffect(() => {
    function connect() {
      const ws = new WebSocket(WS_URL);
      wsRef.current = ws;

      ws.onopen = () => {
        setConnected(true);
        // keepalive ping toutes les 20s
        const ping = setInterval(() => {
          if (ws.readyState === WebSocket.OPEN) ws.send("ping");
        }, 20000);
        ws._ping = ping;
      };

      ws.onmessage = (e) => {
        try {
          const msg = JSON.parse(e.data);
          if (msg.type === "NEW_FLUX") {
            setFluxList(prev => [msg.data, ...prev].slice(0, 100));
          }
        } catch {}
      };

      ws.onclose = () => {
        setConnected(false);
        clearInterval(ws._ping);
        // Reconnexion auto après 3s
        setTimeout(connect, 3000);
      };

      ws.onerror = () => ws.close();
    }

    connect();
    return () => {
      if (wsRef.current) wsRef.current.close();
    };
  }, []);

  return { fluxList, connected };
}
