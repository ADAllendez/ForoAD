import { useState } from "react";
import type { FormEvent } from "react";
import { createTopic } from "../lib/api";
import { useNavigate, Link } from "react-router-dom";

export default function TopicNew() {
  const nav = useNavigate();
  const [title, setTitle] = useState("");
  const [message, setMessage] = useState("");
  const [course, setCourse] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setError("");
    setSaving(true);
    try {
      const t = await createTopic({ title, message, course });
      nav(`/topics/${t.id}`);
    } catch (err: any) {
      setError(err?.response?.data?.message || "Error creando el topic");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="form-wrap">
      <div className="topics-toolbar">
        <h1 className="topics-title">Nuevo topic</h1>
        <Link to="/topics" className="btn btn-ghost">Volver</Link>
      </div>

      <form onSubmit={onSubmit} className="form-card">
        <div className="field">
          <label htmlFor="title">Título</label>
          <input
            id="title"
            className="input"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            required
            maxLength={200}
            placeholder="Ej.: Duda con filtros JWT"
          />
        </div>

        <div className="field">
          <label htmlFor="message">Mensaje</label>
          <textarea
            id="message"
            className="textarea"
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            required
            rows={6}
            placeholder="Contá el problema, qué intentaste, logs, etc."
          />
        </div>

        <div className="field">
          <label htmlFor="course">Curso</label>
          <input
            id="course"
            className="input"
            value={course}
            onChange={(e) => setCourse(e.target.value)}
            required
            maxLength={100}
            placeholder="Ej.: Spring Boot"
          />
        </div>

        {error && <p className="form-error">{error}</p>}

        <div className="form-actions">
          <Link to="/topics" className="btn btn-ghost">Cancelar</Link>
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? "Creando…" : "Crear"}
          </button>
        </div>
      </form>
    </div>
  );
}