import type { ReactElement } from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Login from "./pages/Login";
import Topics from "./pages/Topics";   // listado
import TopicPage from "./pages/Topic";  // detalle
import TopicNew from "./pages/TopicNew";

function PrivateRoute({ children }: { children: ReactElement }) {
  const token = localStorage.getItem("token");
  return token ? children : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />

        <Route
          path="/topics"
          element={
            <PrivateRoute>
              <Topics />
            </PrivateRoute>
          }
        />
        <Route
          path="/topics/new"
          element={
            <PrivateRoute>
              <TopicNew />
            </PrivateRoute>
          }
        />
        <Route
          path="/topics/:id"
          element={
            <PrivateRoute>
              <TopicPage />
            </PrivateRoute>
          }
        />

        <Route path="*" element={<Navigate to="/topics" replace />} />
      </Routes>
    </BrowserRouter>
  );
}