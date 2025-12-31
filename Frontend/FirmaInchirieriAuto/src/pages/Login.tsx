import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import styles from "./Login.module.css";
import { login, logout, isAuthenticated } from "../services/authService";
import type { IUser } from "../types/User";

function Login() {
  const [email, setEmail] = useState("");
  const [parola, setParola] = useState("");
  const [eroare, setEroare] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  // cand intru pe / (pagina de login), se sterge sesiunea existenta
  useEffect(() => {
    if (isAuthenticated()) {
      logout();
      console.log("Sesiunea anterioară a fost ștearsă.");
    }
  }, []);

  const handleLogin = async () => {
    setEroare("");
    setLoading(true);
    try {
      const user: IUser = await login(email, parola);
      console.log("Utilizator autentificat:", user);
      if (user.rol === "MANAGER") navigate("/dashboard");
      else if (user.rol === "AGENT") navigate("/dashboard-agent");
      else navigate("/dashboard-client");
    } catch (err) {
      setEroare((err as Error).message || "Eroare la autentificare!");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.loginContainer}>
      <div className={styles.loginCard}>
        <img
          src="/src/assets/car_rental.svg"
          alt="Logo Firma"
          className={styles.img}
        />
        <h2 className={styles.h2}>Autentificare</h2>

        <label className={styles.label}>Email:</label>
        <input
          className={styles.input}
          type="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="ex: prenume.nume@firma.ro"
        />

        <label className={styles.label}>Parolă:</label>
        <input
          className={styles.input}
          type="password"
          value={parola}
          onChange={(e) => setParola(e.target.value)}
          placeholder="Introdu parola"
        />

        <button
          className={styles.button}
          onClick={handleLogin}
          disabled={loading}
        >
          {loading ? "Se conectează..." : "Autentifică-te"}
        </button>

        {eroare && <p className={styles.error}>{eroare}</p>}

        <p className={styles.p}>
          Nu ai cont?{" "}
          <a href="/signup" className={styles.a}>
            Creează unul
          </a>
        </p>
      </div>
    </div>
  );
}

export default Login;
