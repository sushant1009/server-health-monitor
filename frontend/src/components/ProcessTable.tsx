import { ProcessMetric } from "../types/monitoring";

interface Props {
  processes: ProcessMetric[];
}

export default function ProcessTable({ processes }: Props) {
  return (
    <div>
      <h3>Top CPU Processes</h3>
      <table>
        <thead>
          <tr>
            <th>PID</th>
            <th>Name</th>
            <th>CPU %</th>
            <th>Memory (MB)</th>
          </tr>
        </thead>
        <tbody>
          {processes.map((process) => (
            <tr key={process.pid}>
              <td>{process.pid}</td>
              <td>{process.name}</td>
              <td>{process.cpuPercent.toFixed(2)}</td>
              <td>{(process.memoryBytes / 1024 / 1024).toFixed(2)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
