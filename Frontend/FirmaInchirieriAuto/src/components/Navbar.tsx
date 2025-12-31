import { getLoggedUser, logout } from "../services/authService";
import { useNavigate, useLocation } from "react-router-dom";
import styles from "./Navbar.module.css";

export default function Navbar() {
  const user = getLoggedUser();
  const navigate = useNavigate();
  const location = useLocation();

  if (!user) return null;

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  const getActiveClass = (path: string) => {
    return location.pathname === path ? styles.active : "";
  };

  return (
    <nav className={styles.navbar}>
      <div className={styles.left}>
        <img
          src="/src/assets/car_rental.svg"
          alt="Logo Firma"
          className={styles.img}
        />
      </div>

      <ul className={styles.menu}>
        {user.rol === "MANAGER" && (
          <>
            <li>
              <button
                className={getActiveClass("/dashboard")}
                onClick={() => navigate("/dashboard")}
              >
                Dashboard
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/masini")}
                onClick={() => navigate("/masini")}
              >
                Mașini
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/clienti")}
                onClick={() => navigate("/clienti")}
              >
                Clienți
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/angajati")}
                onClick={() => navigate("/angajati")}
              >
                Angajați
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/inchirieri")}
                onClick={() => navigate("/inchirieri")}
              >
                Închirieri
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/plati")}
                onClick={() => navigate("/plati")}
              >
                Plăți
              </button>
            </li>
          </>
        )}

        {user.rol === "AGENT" && (
          <>
            <li>
              <button
                className={getActiveClass("/dashboard-agent")}
                onClick={() => navigate("/dashboard-agent")}
              >
                Dashboard
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/inchirieri")}
                onClick={() => navigate("/inchirieri")}
              >
                Închirieri
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/masini")}
                onClick={() => navigate("/masini")}
              >
                Mașini
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/clienti")}
                onClick={() => navigate("/clienti")}
              >
                Clienți
              </button>
            </li>
          </>
        )}

        {user.rol === "CLIENT" && (
          <>
            <li>
              <button
                className={getActiveClass("/dashboard-client")}
                onClick={() => navigate("/dashboard-client")}
              >
                Dashboard
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/masini")}
                onClick={() => navigate("/masini")}
              >
                Mașini disponibile
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/istoric")}
                onClick={() => navigate("/istoric")}
              >
                Închirierile mele
              </button>
            </li>
            <li>
              <button
                className={getActiveClass("/profil")}
                onClick={() => navigate("/profil")}
              >
                Profilul meu
              </button>
            </li>
          </>
        )}
      </ul>

      <div className={styles.right}>
        <button className={styles.logoutBtn} onClick={handleLogout}>
          Logout
        </button>
      </div>
    </nav>
  );
}
