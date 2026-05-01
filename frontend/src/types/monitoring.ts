export interface ProcessMetric {
  pid: number;
  name: string;
  cpuPercent: number;
  memoryBytes: number;
}

export interface Metric {
  id: string;
  serverId: string;
  timestamp: string;
  cpuUsagePercent: number;
  memoryUsagePercent: number;
  diskUsagePercent: number;
  topProcesses: ProcessMetric[];
}

export interface Alert {
  id: string;
  serverId: string;
  severity: string;
  message: string;
  timestamp: string;
}
