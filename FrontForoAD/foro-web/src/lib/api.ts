import axios from "axios";

const baseURL =
  (import.meta.env.VITE_API_URL as string) || "http://localhost:8080";

const api = axios.create({ baseURL });

// Adjunta el token en cada request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers = config.headers ?? {};
    (config.headers as any).Authorization = `Bearer ${token}`;
  }
  return config;
});

export default api;

/** Tipos + helpers */
export type Topic = {
  id: number;
  title: string;
  message: string;
  course: string;
  status: "OPEN" | "CLOSED";
  createdAt: string;
  authorEmail: string;
};

export async function getTopic(id: number): Promise<Topic> {
  const { data } = await api.get(`/topics/${id}`);
  return data;
}

export async function createTopic(body: {
  title: string;
  message: string;
  course: string;
}): Promise<Topic> {
  const { data } = await api.post("/topics", body);
  return data;
}

export async function closeTopic(id: number): Promise<void> {
  await api.post(`/topics/${id}/close`);
}

export async function deleteTopic(id: number): Promise<void> {
  await api.delete(`/topics/${id}`);
}
