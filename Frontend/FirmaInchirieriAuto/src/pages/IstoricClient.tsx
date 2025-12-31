import { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import { rentalService } from "../services/rentalService";
import type { InchiriereDTO } from "../types/Inchiriere";
import styles from "./Inchirieri.module.css"; // Refolosim stilul de la tabelul Managerului

export default function IstoricClient() {
  const user = getLoggedUser();
  const [istoric, setIstoric] = useState<InchiriereDTO[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchHistory = async () => {
      if (user && user.rol === "CLIENT") {
        // Truc: luam ID-ul corect (id, clientID sau userID)
        const userId =
          user.utilizatorID || (user as any).clientID || (user as any).userID;
        if (userId) {
          const data = await rentalService.getMyHistory(userId);
          setIstoric(data);
        }
      }
      setLoading(false);
    };
    fetchHistory();
  }, []);

  const formatDate = (dateString: string) => {
    if (!dateString) return "-";
    return new Date(dateString).toLocaleString("ro-RO", {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  if (!user || user.rol !== "CLIENT") {
    return (
      <div style={{ padding: 40, textAlign: "center" }}>
        Acces interzis. Această pagină este doar pentru clienți.
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <h1 className={styles.title} style={{ marginBottom: 30 }}>
        Istoricul rezervărilor mele
      </h1>

      {loading ? (
        <p>Se încarcă...</p>
      ) : (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Mașină</th>
                <th>Perioadă</th>
                <th>Preț total</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {istoric.map((i) => (
                <tr key={i.inchiriereID}>
                  <td>
                    <strong>
                      {i.marca} {i.model}
                    </strong>
                    <br />
                    <small style={{ color: "#7f8c8d" }}>
                      {i.numarInmatriculare}
                    </small>
                  </td>
                  <td>
                    <div style={{ fontSize: "0.9rem" }}>
                      De la: {formatDate(i.dataInceput)}
                      <br />
                      Până la: {formatDate(i.dataFinal)}
                    </div>
                  </td>
                  <td style={{ fontWeight: "bold", color: "#27ae60" }}>
                    {i.pretTotal} RON
                  </td>
                  <td>
                    <span
                      className={`${styles.badge} ${
                        i.status === "Activ" ? styles.active : styles.finished
                      }`}
                    >
                      {i.status}
                    </span>
                  </td>
                </tr>
              ))}
              {istoric.length === 0 && (
                <tr>
                  <td
                    colSpan={4}
                    style={{
                      textAlign: "center",
                      padding: 30,
                      color: "#95a5a6",
                    }}
                  >
                    Nu ai nicio rezervare înregistrată.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
