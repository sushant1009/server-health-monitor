import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend
} from "chart.js";
import { Line } from "react-chartjs-2";
import { Metric } from "../types/monitoring";

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Title, Tooltip, Legend);

interface Props {
  history: Metric[];
}

export default function MetricsChart({ history }: Props) {
  const labels = history.map((point) => new Date(point.timestamp).toLocaleTimeString());
  const data = {
    labels,
    datasets: [
      {
        label: "CPU %",
        data: history.map((point) => point.cpuUsagePercent),
        borderColor: "#ff6384"
      },
      {
        label: "Memory %",
        data: history.map((point) => point.memoryUsagePercent),
        borderColor: "#36a2eb"
      },
      {
        label: "Disk %",
        data: history.map((point) => point.diskUsagePercent),
        borderColor: "#4bc0c0"
      }
    ]
  };

  return <Line data={data} />;
}
