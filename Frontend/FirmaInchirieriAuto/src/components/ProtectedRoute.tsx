import React from "react";
import { Navigate, useLocation } from "react-router-dom";
import { isAuthenticated } from "../services/authService";

export default function ProtectedRoute({
  children,
}: {
  children: React.ReactElement;
}) {
  const location = useLocation();
  const loggedIn = isAuthenticated();

  if (!loggedIn) {
    return <Navigate to="/" state={{ from: location }} replace />;
  }

  return children;
}
