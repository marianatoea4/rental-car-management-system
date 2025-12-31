import { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import styles from "./Dashboard.module.css";
import { useNavigate } from "react-router-dom";
import { StatCard } from "../components/StatCard";

// URL-ul backend-ului
const API_URL = "http://localhost:8080/api/dashboard";

export default function DashboardManager() {
  const [nume, setNume] = useState("");
  const [prenume, setPrenume] = useState("");

  const [stats, setStats] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  const [luni, setLuni] = useState(3);
  const [raportMasini, setRaportMasini] = useState<any[]>([]);
  const [loadingRaport, setLoadingRaport] = useState(false);
  const [raportGenerat, setRaportGenerat] = useState(false);

  const navigate = useNavigate();
  const user = getLoggedUser();

  useEffect(() => {
    if (user) {
      setNume(user.nume);
      setPrenume(user.prenume);
      fetchStats();
    } else {
      navigate("/");
    }
  }, []);

  const fetchStats = async () => {
    try {
      const response = await fetch(`${API_URL}/manager`, {
        headers: {
          "X-User-Role": user?.rol || "MANAGER",
        },
      });
      if (response.ok) {
        const data = await response.json();
        setStats(data);
      } else {
        console.error("Eroare la incarcare statistici");
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const genereazaRaport = async () => {
    setLoadingRaport(true);
    try {
      const url = `${API_URL}/manager/neutilizate?luni=${luni}`;

      const response = await fetch(url, {
        headers: {
          Rol: user?.rol || "MANAGER",
          "Content-Type": "application/json",
        },
      });

      if (response.ok) {
        const data = await response.json();
        setRaportMasini(data);
        setRaportGenerat(true);
      } else {
        alert("Eroare la generarea raportului!");
      }
    } catch (err) {
      console.error(err);
      alert("Eroare de conexiune!");
    } finally {
      setLoadingRaport(false);
    }
  };

  if (!user) return null;

  return (
    <div className={styles.dashboardContainer}>
      <div className={styles.header}>
        <h2 className={styles.greeting}>
          Salutare, {nume} {prenume} 👋
        </h2>
      </div>

      {loading ? (
        <p>Se încarcă datele...</p>
      ) : (
        stats && (
          <>
            <div className={styles.statsGrid}>
              <StatCard
                title="Venit Total"
                value={`${stats.venitTotal} RON`}
                color="#27ae60"
              />
              <StatCard
                title="Închirieri Active"
                value={stats.inchirieriActive}
                color="#e67e22"
              />
              <StatCard
                title="Total Clienți"
                value={stats.totalClienti}
                color="#3498db"
              />
              <StatCard
                title="Total Mașini"
                value={stats.totalMasini}
                color="#8e44ad"
              />
            </div>

            <div className={styles.contentGrid}>
              <div className={styles.section}>
                <h3 className={styles.sectionTitle}>
                  🏆 Top 3 cele mai închiriate mașini
                </h3>
                <div>
                  {stats.topMasini.map((item: any, index: number) => (
                    <div key={index} className={styles.listItem}>
                      <span className={styles.itemLabel}>
                        {index + 1}. {item[0]}
                      </span>
                      <span className={styles.itemValue}>
                        {item[1]} închirieri
                      </span>
                    </div>
                  ))}
                  {stats.topMasini.length === 0 && <p>Nu există date.</p>}
                </div>
              </div>

              {/* VENIT PE CATEGORII */}
              <div className={styles.section}>
                <h3 className={styles.sectionTitle}>
                  💰 Venituri per categorie
                </h3>
                <div>
                  {stats.venitCategorii.map((item: any, index: number) => (
                    <div key={index} className={styles.listItem}>
                      <span className={styles.itemLabel}>{item[0]}</span>
                      <span className={styles.itemValue}>{item[1]} RON</span>
                    </div>
                  ))}
                  {stats.venitCategorii.length === 0 && <p>Nu există date.</p>}
                </div>
              </div>
            </div>

            <div className={styles.section} style={{ marginTop: "30px" }}>
              <h3 className={styles.sectionTitle}>📉 Mașini neînchiriate</h3>

              <div
                style={{
                  display: "flex",
                  alignItems: "center",
                  gap: "15px",
                  marginBottom: "20px",
                }}
              >
                <label style={{ fontWeight: "bold", color: "#2c3e50" }}>
                  Vezi mașinile care nu au fost închiriate în ultimele:
                </label>
                <input
                  type="number"
                  value={luni}
                  onChange={(e) => setLuni(parseInt(e.target.value))}
                  min="1"
                  max="24"
                  style={{
                    padding: "8px",
                    borderRadius: "5px",
                    border: "1px solid #ccc",
                    width: "80px",
                  }}
                />
                <span style={{ fontWeight: "bold", color: "#2c3e50" }}>
                  luni
                </span>

                <button
                  onClick={genereazaRaport}
                  disabled={loadingRaport}
                  style={{
                    backgroundColor: "#e74c3c",
                    color: "white",
                    border: "none",
                    padding: "8px 20px",
                    borderRadius: "5px",
                    cursor: "pointer",
                    fontWeight: "bold",
                    opacity: loadingRaport ? 0.7 : 1,
                  }}
                >
                  {loadingRaport ? "Se procesează..." : "Generează Raport"}
                </button>
              </div>

              {/* Tabel Rezultate Raport */}
              {raportGenerat && (
                <div className={styles.tableContainer}>
                  {raportMasini.length > 0 ? (
                    <table className={styles.table}>
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Marca & Model</th>
                          <th>Categorie</th>
                          <th>Nr. Înmatriculare</th>
                          <th>Preț/Zi</th>
                          <th>An</th>
                        </tr>
                      </thead>
                      <tbody>
                        {raportMasini.map((m: any) => (
                          <tr key={m.masinaID}>
                            <td>{m.masinaID}</td>
                            <td style={{ fontWeight: "bold" }}>
                              {m.marca} {m.model}
                            </td>
                            <td>{m.numeCategorie}</td>
                            <td>
                              <span
                                style={{
                                  background: "#ecf0f1",
                                  padding: "2px 6px",
                                  borderRadius: "4px",
                                  border: "1px solid #bdc3c7",
                                  fontFamily: "monospace",
                                }}
                              >
                                {m.numarInmatriculare}
                              </span>
                            </td>
                            <td className={styles.textSuccess}>
                              {m.pretZi} RON
                            </td>
                            <td>{m.anFabricatie}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  ) : (
                    <p style={{ color: "#27ae60", fontWeight: "bold" }}>
                      Excelent! Toate mașinile au fost închiriate în această
                      perioadă. Nu există mașini "leneșe".
                    </p>
                  )}
                </div>
              )}
            </div>
          </>
        )
      )}
    </div>
  );
}
