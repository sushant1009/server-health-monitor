import axios from "axios";
import { Alert, Metric } from "../types/monitoring";

const API_BASE = "http://localhost:8080/api/dashboard";

const api = axios.create({
  baseURL: API_BASE,
  auth: {
    username: "admin",
    password: "admin123"
  }
});

export const getLatestMetrics = async (): Promise<Metric[]> => {
  const response = await api.get<Metric[]>("/metrics/latest");
  return response.data;
};

export const getMetricHistory = async (serverId: string, fromIso: string, toIso: string): Promise<Metric[]> => {
  const response = await api.get<Metric[]>(`/metrics/history/${serverId}`, {
    params: { from: fromIso, to: toIso }
  });
  return response.data;
};

export const getAlerts = async (serverId: string): Promise<Alert[]> => {
  const response = await api.get<Alert[]>(`/alerts/${serverId}`);
  return response.data;
};

export const getAlertsByRange = async (serverId: string, fromIso: string, toIso: string): Promise<Alert[]> => {
  const response = await api.get<Alert[]>(`/alerts/${serverId}`, {
    params: { from: fromIso, to: toIso }
  });
  return response.data;
};
