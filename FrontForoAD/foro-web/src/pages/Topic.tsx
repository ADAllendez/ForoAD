import { useEffect, useState } from "react";
import { useNavigate, useParams, Link } from "react-router-dom";
import type { Topic } from "../lib/api";
import { getTopic, closeTopic, deleteTopic } from "../lib/api";

export default function TopicPage() {
  const { id } = useParams<{ id: string }>();
  const topicId = Number(id);
  const nav = useNavigate();

  const [topic, setTopic] = useState<Topic | null>(null);
  const [error, setError] = useState("");

  async function load() {
    try {
      const t = await getTopic(topicId);
      setTopic(t);
    } catch (err: any) {
      setError(err?.response?.data?.message || "Error cargando el topic");
    }
  }

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function onClose() {
    if (!confirm("¿Cerrar este topic?")) return;
    try {
      await closeTopic(topicId);
      await load();
    } catch (err: any) {
      alert(err?.response?.data?.message || "No se pudo cerrar");
    }
  }

  async function onDelete() {
    if (!confirm("¿Borrar este topic? Esta acción no se puede deshacer.")) return;
    try {
      await deleteTopic(topicId);
      nav("/topics");
    } catch (err: any) {
      alert(err?.response?.data?.message || "No se pudo borrar");
    }
  }

  if (error) return <p style={{ color: "tomato" }}>{error}</p>;
  if (!topic) return <p>Cargando...</p>;

  return (
    <div style={{ maxWidth: 800, margin: "2rem auto" }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "start" }}>
        <h1>#{topic.id} - {topic.title}</h1>
        <Link to="/topics">Volver</Link>
      </div>

      <p><b>Curso:</b> {topic.course}</p>
      <p><b>Estado:</b> {topic.status}</p>
      <p><b>Autor:</b> {topic.authorEmail}</p>
      <p style={{ whiteSpace: "pre-wrap" }}>{topic.message}</p>

      <div style={{ display: "flex", gap: 8, marginTop: 16 }}>
        {topic.status === "OPEN" && <button onClick={onClose}>Cerrar</button>}
        <button onClick={onDelete}>Borrar</button>
      </div>
    </div>
  );
}