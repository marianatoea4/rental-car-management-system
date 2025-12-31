import { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import styles from "./Dashboard.module.css";
import { useNavigate } from "react-router-dom";
import { StatCard } from "../components/StatCard";

const API_URL = "http://localhost:8080/api/dashboard/agent";

export default function AgentDashboard() {
  const [stats, setStats] = useState<any>(null);
  const [nume, setNume] = useState("");
  const [prenume, setPrenume] = useState("");

  const user = getLoggedUser();
  const navigate = useNavigate();

  useEffect(() => {
    // 1. Verificare securitate si setare nume
    if (!user || (user.rol !== "AGENT" && user.rol !== "MANAGER")) {
      navigate("/");
      return;
    }
    setNume(user.nume);
    setPrenume(user.prenume);

    // 2. Incarcare date
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      const res = await fetch(API_URL, {
        headers: { "X-User-Role": user?.rol || "AGENT" },
      });
      if (res.ok) {
        const data = await res.json();
        setStats(data);
      }
    } catch (e) {
      console.error(e);
    }
  };

  const formatDate = (dateStr: string) => {
    if (!dateStr) return "-";
    return new Date(dateStr).toLocaleDateString("ro-RO");
  };

  if (!stats)
    return (
      <div className={styles.dashboardContainer}>Se încarcă datele...</div>
    );

  return (
    <div className={styles.dashboardContainer}>
      {/* HEADER CU SALUT (Exact ca la Manager) */}
      <div className={styles.header}>
        <h2 className={styles.greeting}>
          Salutare, {nume} {prenume} 👋
        </h2>
      </div>

      {/* CARDURI STATISTICI */}
      <div className={styles.statsGrid}>
        <StatCard
          title="TOTAL MAȘINI"
          value={stats.totalMasini}
          color="#3498db"
        />
        <StatCard
          title="ALERTE ASIGURĂRI"
          value={stats.alerteAsigurari.length}
          color="#e74c3c"
        />
      </div>

      {/* SECTIUNEA DE ALERTE (Tabel Stilizat) */}
      <div className={styles.section} style={{ marginTop: 30 }}>
        <h3
          className={styles.sectionTitle}
          style={{
            color: "#c0392b",
            display: "flex",
            alignItems: "center",
            gap: "10px",
          }}
        >
          ⚠️ Asigurări expirate sau scadente (30 zile)
        </h3>

        {stats.alerteAsigurari.length === 0 ? (
          <p
            className={styles.textSuccess}
            style={{ textAlign: "center", padding: 20 }}
          >
            Toate mașinile au actele în regulă! ✅
          </p>
        ) : (
          <div className={styles.tableContainer}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Mașină</th>
                  <th>Nr. înmatriculare</th>
                  <th>Companie asigurări</th>
                  <th>Data expirării</th>
                </tr>
              </thead>
              <tbody>
                {stats.alerteAsigurari.map((item: any, idx: number) => (
                  <tr key={idx}>
                    <td>
                      <strong>
                        {item[0]} {item[1]}
                      </strong>
                    </td>
                    <td>
                      <span
                        style={{
                          backgroundColor: "#ecf0f1",
                          padding: "4px 8px",
                          borderRadius: "4px",
                          fontFamily: "monospace",
                        }}
                      >
                        {item[2]}
                      </span>
                    </td>
                    <td>
                      {/* item[4] este Compania. Daca e null, punem liniuta */}
                      {item[4] || "-"}
                    </td>
                    <td className={styles.textDanger}>{formatDate(item[3])}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
