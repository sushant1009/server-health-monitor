import { useEffect, useState } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import { Alert, Metric } from "../types/monitoring";

export const useWebSocketFeed = (serverId: string) => {
  const [latestMetric, setLatestMetric] = useState<Metric | null>(null);
  const [alerts, setAlerts] = useState<Alert[]>([]);

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS("http://localhost:8080/ws-monitor"),
      reconnectDelay: 5000,
      debug: () => {}
    });

    client.onConnect = () => {
      client.subscribe(`/topic/metrics/${serverId}`, (message) => {
        setLatestMetric(JSON.parse(message.body) as Metric);
      });
      client.subscribe(`/topic/alerts/${serverId}`, (message) => {
        const incoming = JSON.parse(message.body) as Alert[];
        setAlerts((prev) => [...incoming, ...prev].slice(0, 20));
      });
    };

    client.activate();

    return () => {
      client.deactivate();
    };
  }, [serverId]);

  return { latestMetric, alerts };
};
