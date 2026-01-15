import { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import type { InchiriereDTO } from "../types/Inchiriere";
import styles from "./Inchirieri.module.css";
import { rentalService } from "../services/rentalService";
import { ConfirmModal } from "../components/ConfirmModal";

export default function Inchirieri() {
  const user = getLoggedUser();

  const hasAccess = user?.rol === "MANAGER" || user?.rol === "AGENT";

  const [inchirieri, setInchirieri] = useState<InchiriereDTO[]>([]);
  const [statusFilter, setStatusFilter] = useState("");
  const [loading, setLoading] = useState(false);

  const [isFinalizeModalOpen, setIsFinalizeModalOpen] = useState(false);
  const [inchiriereDeFinalizat, setInchiriereDeFinalizat] = useState<
    number | null
  >(null);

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

  const fetchData = async () => {
    setLoading(true);
    try {
      const data = await rentalService.getAll(statusFilter);
      setInchirieri(data);
    } catch (error) {
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (hasAccess) fetchData();
  }, [statusFilter]);

  /*
  const handleFinalize = async (id: number) => {
    if (window.confirm("Confirmi că mașina a fost returnată și verificată?")) {
      try {
        await rentalService.finalizeaza(id);
        fetchData();
      } catch (err) {
        alert("Eroare la finalizare!");
      }
    }
  }; */
  const handleFinalizeClick = (id: number) => {
    setInchiriereDeFinalizat(id);
    setIsFinalizeModalOpen(true);
  };

  const handleConfirmFinalize = async () => {
    if (!inchiriereDeFinalizat) return;

    try {
      await rentalService.finalizeaza(inchiriereDeFinalizat);
      fetchData(); // Reîmprospătăm lista
    } catch (err) {
      alert("Eroare la finalizare!");
    } finally {
      setIsFinalizeModalOpen(false);
      setInchiriereDeFinalizat(null);
    }
  };

  if (!hasAccess) {
    return (
      <div style={{ padding: 50, textAlign: "center", color: "red" }}>
        <h2>ACCES INTERZIS</h2>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1 className={styles.title}>Registru închirieri</h1>

        <div className={styles.controls}>
          <select
            className={styles.select}
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
          >
            <option value="">Toate statusurile</option>
            <option value="Activ">Doar active (în curs)</option>
            <option value="Finalizat">Doar finalizate (istoric)</option>
          </select>
        </div>
      </div>

      {loading ? (
        <p style={{ textAlign: "center" }}>Se încarcă datele...</p>
      ) : (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>ID</th>
                <th>Mașină</th>
                <th>Client</th>
                <th>Angajat</th>
                <th>Perioadă</th>
                <th>Preț total</th>
                <th>Status</th>
                <th>Acțiuni</th>
              </tr>
            </thead>
            <tbody>
              {inchirieri.map((i) => (
                <tr key={i.inchiriereID}>
                  <td>#{i.inchiriereID}</td>
                  <td>
                    <strong>
                      {i.marca} {i.model}
                    </strong>
                    <br />
                    <span style={{ color: "#7f8c8d", fontSize: "0.9em" }}>
                      {i.numarInmatriculare}
                    </span>
                  </td>
                  <td>
                    {i.numeClient} {i.prenumeClient}
                  </td>

                  <td>
                    {i.numeAngajat ? (
                      <span style={{ fontWeight: 500, color: "#2c3e50" }}>
                        {i.numeAngajat}
                      </span>
                    ) : (
                      <span style={{ color: "#bdc3c7", fontStyle: "italic" }}>
                        -
                      </span>
                    )}
                  </td>
                  <td>
                    <div style={{ fontSize: "0.9rem" }}>
                      Data preluării: {formatDate(i.dataInceput)}
                      <br />
                      Data returnării: {formatDate(i.dataFinal)}
                    </div>
                  </td>
                  <td>
                    <span className={styles.price}>{i.pretTotal} RON</span>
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
                  <td>
                    {i.status === "Activ" && (
                      <button
                        className={styles.btnAction}
                        onClick={() => handleFinalizeClick(i.inchiriereID)}
                      >
                        Finalizează
                      </button>
                    )}
                  </td>
                </tr>
              ))}
              {inchirieri.length === 0 && (
                <tr>
                  <td
                    colSpan={8}
                    style={{
                      textAlign: "center",
                      padding: 30,
                      color: "#95a5a6",
                    }}
                  >
                    Nu există înregistrări pentru filtrul selectat.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
      <ConfirmModal
        isOpen={isFinalizeModalOpen}
        onClose={() => setIsFinalizeModalOpen(false)}
        onConfirm={handleConfirmFinalize}
        title="Finalizare închiriere"
        message="Confirmi că mașina a fost returnată și verificată? Această acțiune va marca închirierea ca finalizată în sistem."
        confirmText="Da, finalizează"
      />
    </div>
  );
}
