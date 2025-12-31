import { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import styles from "./Inchirieri.module.css"; // Refolosim stilul

const API_URL = "http://localhost:8080/api/plati";

export default function Plati() {
  const user = getLoggedUser();
  const [plati, setPlati] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user?.rol === "MANAGER") {
      fetchPlati();
    }
  }, []);

  const fetchPlati = async () => {
    try {
      const res = await fetch(API_URL, {
        headers: { "X-User-Role": "MANAGER" },
      });
      if (res.ok) setPlati(await res.json());
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateStr: string) => {
    return new Date(dateStr).toLocaleString("ro-RO", {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  if (user?.rol !== "MANAGER")
    return <div style={{ padding: 40 }}>Acces Interzis</div>;

  return (
    <div className={styles.container}>
      <h1 className={styles.title} style={{ marginBottom: 30 }}>
        Registru încasări 💸
      </h1>

      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>ID Plată</th>
                <th>Client</th>
                <th>Mașină achitată</th>
                <th>Data tranzacției</th>
                <th>Metodă</th>
                <th>Suma</th>
              </tr>
            </thead>
            <tbody>
              {plati.map((p) => (
                <tr key={p.plataID}>
                  <td>#{p.plataID}</td>
                  <td>
                    {p.numeClient} {p.prenumeClient}
                  </td>
                  <td>
                    {p.marca} {p.model}
                  </td>
                  <td>{formatDate(p.dataPlatii)}</td>
                  <td>
                    <span
                      style={{
                        backgroundColor: "#dfe6e9",
                        padding: "4px 8px",
                        borderRadius: "4px",
                        fontSize: "0.85em",
                      }}
                    >
                      {p.metodaPlata}
                    </span>
                  </td>
                  <td
                    style={{
                      color: "#27ae60",
                      fontWeight: "bold",
                      fontSize: "1.1em",
                    }}
                  >
                    +{p.suma} RON
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
