import { Alert } from "../types/monitoring";

interface Props {
  alerts: Alert[];
}

export default function AlertPanel({ alerts }: Props) {
  return (
    <div>
      <h3>Recent Alerts</h3>
      {alerts.length === 0 && <p>No alerts</p>}
      <ul>
        {alerts.map((alert) => (
          <li key={alert.id}>
            <strong>[{alert.severity}]</strong> {alert.message} - {new Date(alert.timestamp).toLocaleString()}
          </li>
        ))}
      </ul>
    </div>
  );
}
