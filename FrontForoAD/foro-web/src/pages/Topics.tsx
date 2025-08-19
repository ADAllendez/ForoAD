import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import api from "../lib/api";

type Topic = {
  id: number;
  title: string;
  message: string;
  course: string;
  status: "OPEN" | "CLOSED";
  createdAt: string;
  authorEmail: string;
};

export default function Topics() {
  const [items, setItems] = useState<Topic[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const nav = useNavigate();

  async function load() {
    try {
      setLoading(true);
      const { data } = await api.get("/topics", {
        params: { size: 50, sort: "createdAt,desc" },
      });
      setItems(data.content ?? []);
    } catch (e: any) {
      setError(e?.response?.data?.message || "Error cargando los topics");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  function logout() {
    localStorage.removeItem("token");
    nav("/login", { replace: true });
  }

  if (loading) return <p style={{ margin: 24 }}>Cargando…</p>;
  if (error)   return <p style={{ margin: 24, color: "tomato" }}>{error}</p>;

  return (
    <div className="topics-wrap">
      {/* Toolbar */}
      <div className="topics-toolbar">
        <h1 className="topics-title">Topics</h1>
        <div className="topics-actions">
          <Link to="/topics/new" className="btn btn-primary">
            Nuevo <span className="plus">＋</span>
          </Link>
          <button className="btn btn-ghost" onClick={logout}>Salir</button>
        </div>
      </div>

      {/* Listado */}
      <div className="topics-list">
        {items.map((t) => (
          <Link
            key={t.id}
            to={`/topics/${t.id}`}
            className="topic-card"
          >
            <div className="topic-card__title">
              <b>#{t.id} — {t.title}</b>
            </div>
            <div className="topic-card__meta">
              {t.course} · {t.status} · {new Date(t.createdAt).toLocaleString()} · {t.authorEmail}
            </div>
            <div className="topic-card__text">
              {t.message.length > 220 ? t.message.slice(0, 220) + "…" : t.message}
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
}