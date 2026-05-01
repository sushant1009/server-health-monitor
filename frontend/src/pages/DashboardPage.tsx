import { useEffect, useMemo, useState } from "react";
import AlertPanel from "../components/AlertPanel";
import MetricsChart from "../components/MetricsChart";
import ProcessTable from "../components/ProcessTable";
import { getAlerts, getAlertsByRange, getMetricHistory, getLatestMetrics } from "../api/client";
import { useWebSocketFeed } from "../hooks/useWebSocketFeed";
import { Alert, Metric } from "../types/monitoring";

const DEFAULT_SERVER_ID = "local-agent";

function toDateInputValue(date: Date) {
  const yyyy = date.getFullYear();
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  return `${yyyy}-${mm}-${dd}`;
}

function dayRangeIso(localDateYYYYMMDD: string): { fromIso: string; toIso: string } {
  const [y, m, d] = localDateYYYYMMDD.split("-").map((v) => Number(v));
  const from = new Date(y, m - 1, d, 0, 0, 0, 0);
  const to = new Date(y, m - 1, d, 23, 59, 59, 999);
  return { fromIso: from.toISOString(), toIso: to.toISOString() };
}

export default function DashboardPage() {
  const [serverId, setServerId] = useState(DEFAULT_SERVER_ID);
  const [selectedDate, setSelectedDate] = useState(() => toDateInputValue(new Date()));
  const [history, setHistory] = useState<Metric[]>([]);
  const [storedAlerts, setStoredAlerts] = useState<Alert[]>([]);
  const { latestMetric, alerts: streamAlerts } = useWebSocketFeed(serverId);

  useEffect(() => {
    const load = async () => {
      const { fromIso, toIso } = dayRangeIso(selectedDate);
      const historyData = await getMetricHistory(serverId, fromIso, toIso);
      const alertData = await getAlertsByRange(serverId, fromIso, toIso);
      setHistory(historyData);
      setStoredAlerts(alertData);
    };
    load();
  }, [serverId, selectedDate]);

  useEffect(() => {
    getLatestMetrics().then((metrics) => {
      const unique = Array.from(new Set(metrics.map((metric) => metric.serverId)));
      if (unique.length > 0 && !unique.includes(serverId)) {
        setServerId(unique[0]);
      }
    });
  }, [serverId]);

  useEffect(() => {
    if (latestMetric) {
      setHistory((prev) => [...prev.slice(-59), latestMetric]);
    }
  }, [latestMetric]);

  const mergedAlerts = useMemo(() => [...streamAlerts, ...storedAlerts].slice(0, 20), [streamAlerts, storedAlerts]);

  return (
    <main style={{ padding: "1rem", fontFamily: "Arial, sans-serif" }}>
      <h1>Distributed Server Health Monitoring Dashboard</h1>
      <div style={{ display: "flex", alignItems: "center", gap: "0.75rem", marginBottom: "0.5rem" }}>
        <div>Selected Server: <strong>{serverId}</strong></div>
        <label style={{ display: "flex", alignItems: "center", gap: "0.5rem" }}>
          Date
          <input
            type="date"
            value={selectedDate}
            onChange={(e) => setSelectedDate(e.target.value)}
          />
        </label>
        <button type="button" onClick={() => getAlerts(serverId).then(setStoredAlerts)}>
          Load recent alerts
        </button>
      </div>
      <MetricsChart history={history} />
      <ProcessTable processes={latestMetric?.topProcesses ?? []} />
      <AlertPanel alerts={mergedAlerts} />
    </main>
  );
}
