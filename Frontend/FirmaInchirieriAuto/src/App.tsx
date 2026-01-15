import { BrowserRouter, Routes, Route } from "react-router-dom";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import DashboardManager from "./pages/Dashboard";
import AgentDashboard from "./pages/DashboardAgent";
import ClientDashboard from "./pages/DashboardClient";
import Masini from "./pages/Masini";
import ProtectedRoute from "./components/ProtectedRoute";
import MainLayout from "./layouts/MainLayout";
import Clienti from "./pages/Clienti";
import Angajati from "./pages/Angajati";
import Inchirieri from "./pages/Inchirieri";
import IstoricClient from "./pages/IstoricClient";
import Profil from "./pages/Profil";
import Plati from "./pages/Plati";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Rute publice */}
        <Route path="/" element={<Login />} />
        <Route path="/signup" element={<Signup />} />

        {/* Rute protejate + Layout comun */}
        <Route element={<MainLayout />}>
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <DashboardManager />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard-agent"
            element={
              <ProtectedRoute>
                <AgentDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard-client"
            element={
              <ProtectedRoute>
                <ClientDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/masini"
            element={
              <ProtectedRoute>
                <Masini />
              </ProtectedRoute>
            }
          />
          <Route
            path="/clienti"
            element={
              <ProtectedRoute>
                <Clienti />
              </ProtectedRoute>
            }
          />
          <Route
            path="/angajati"
            element={
              <ProtectedRoute>
                <Angajati />
              </ProtectedRoute>
            }
          />
          <Route
            path="/inchirieri"
            element={
              <ProtectedRoute>
                <Inchirieri />
              </ProtectedRoute>
            }
          />

          <Route
            path="/istoric"
            element={
              <ProtectedRoute>
                <IstoricClient />
              </ProtectedRoute>
            }
          />

          <Route
            path="/profil"
            element={
              <ProtectedRoute>
                <Profil />
              </ProtectedRoute>
            }
          />

          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <DashboardManager />
              </ProtectedRoute>
            }
          />

          <Route
            path="/plati"
            element={
              <ProtectedRoute>
                <Plati />
              </ProtectedRoute>
            }
          />
        </Route>

        <Route path="*" element={<div>404 Not Found</div>} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
