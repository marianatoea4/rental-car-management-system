import { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import { employeeService } from "../services/employeeService";
import { AngajatModal } from "../components/AngajatModal";
import { ConfirmModal } from "../components/ConfirmModal";
import type { Angajat } from "../types/Angajat";
import styles from "./Clienti.module.css";

export default function Angajati() {
  const user = getLoggedUser();

  const isManager = user?.rol === "MANAGER";

  const [angajati, setAngajati] = useState<Angajat[]>([]);
  const [search, setSearch] = useState("");
  const [sortOption, setSortOption] = useState("");
  const [expandedId, setExpandedId] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);

  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [angajatDeSters, setAngajatDeSters] = useState<Angajat | null>(null);

  const renderSafe = (val: string | number | null | undefined) => {
    if (val === null || val === undefined || val === "") return "-";
    return val;
  };

  const renderAdresa = (a: Angajat) => {
    if (!a.strada && !a.oras && !a.judet) return "-";
    const strada = a.strada ? `Str. ${a.strada}` : "";
    const nr = a.numar ? `nr. ${a.numar}` : "";
    const oras = a.oras || "";
    const judet = a.judet ? `(Jud. ${a.judet})` : "";
    return `${strada} ${nr}, ${oras} ${judet}`.replace(/\s+/g, " ").trim();
  };

  const fetchData = async () => {
    setLoading(true);
    try {
      const data = await employeeService.getAll(search, sortOption);
      const dataFiltrata = data.filter((ang) => ang.angajatID !== 1);
      setAngajati(dataFiltrata);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (isManager) fetchData();
  }, [search, sortOption]);

  const toggleExpand = (id: number) => {
    setExpandedId(expandedId === id ? null : id);
  };

  /*
  const handleDelete = async (id: number) => {
    if (
      window.confirm("Ești sigur că vrei să concediezi (ștergi) acest angajat?")
    ) {
      try {
        await employeeService.deleteAngajat(id);
        fetchData();
      } catch (e: any) {
        alert("Eroare: " + e.message);
      }
    }
  }; */
  const handleDeleteClick = (angajat: Angajat) => {
    setAngajatDeSters(angajat);
    setIsDeleteModalOpen(true);
  };

  const handleConfirmDelete = async () => {
    if (!angajatDeSters) return;

    try {
      await employeeService.deleteAngajat(angajatDeSters.angajatID);
      fetchData();
    } catch (error: any) {
      alert("Eroare la ștergere: " + error.message);
    } finally {
      setIsDeleteModalOpen(false);
      setAngajatDeSters(null);
    }
  };

  const handleAdd = async (newAngajat: Partial<Angajat>) => {
    await employeeService.addAngajat(newAngajat);
    alert("Angajat adăugat cu succes!");
    fetchData();
  };

  if (!isManager) {
    return (
      <div style={{ padding: 100, textAlign: "center", color: "#c0392b" }}>
        <h2>ACCES INTERZIS</h2>
        <p>Doar managerul poate accesa această pagină.</p>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1 className={styles.title}>Angajați</h1>
        <div className={styles.controls}>
          <select
            className={styles.searchInput}
            style={{ width: "200px", cursor: "pointer" }}
            value={sortOption}
            onChange={(e) => setSortOption(e.target.value)}
          >
            <option value="">Sortare: A-Z (Implicit)</option>
            <option value="nume_desc">Sortare: Z-A</option>
          </select>

          <input
            className={styles.searchInput}
            placeholder="Caută angajat..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />

          <button
            className={styles.addBtn}
            onClick={() => setIsModalOpen(true)}
          >
            + Adaugă angajat
          </button>
        </div>
      </div>

      {loading ? (
        <p style={{ textAlign: "center" }}>Se încarcă lista de angajați...</p>
      ) : (
        <div className={styles.list}>
          {!loading && angajati.length === 0 && (
            <p style={{ textAlign: "center", color: "#7f8c8d" }}>
              Nu am găsit angajați.
            </p>
          )}

          {angajati.map((ang) => (
            <div key={ang.angajatID} className={styles.listItem}>
              <div
                className={styles.itemHeader}
                onClick={() => toggleExpand(ang.angajatID)}
              >
                <div className={styles.nameInfo}>
                  <span className={styles.fullName}>
                    {ang.nume} {ang.prenume}
                  </span>
                  <span className={styles.meta}>
                    {ang.functie} | {renderSafe(ang.email)} | ID:{" "}
                    {ang.angajatID}
                  </span>
                </div>
                <div style={{ color: "#95a5a6", fontSize: "1.2rem" }}>
                  {expandedId === ang.angajatID ? "▲" : "▼"}
                </div>
              </div>

              {/* DETALII EXPANDATE */}
              {expandedId === ang.angajatID && (
                <div className={styles.details}>
                  <div className={styles.detailGrid}>
                    <div className={styles.detailItem}>
                      <span className={styles.label}>Salariu</span>
                      <span
                        className={styles.value}
                        style={{ color: "#27ae60", fontWeight: "bold" }}
                      >
                        {ang.salariu} RON
                      </span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>Data angajării</span>
                      <span className={styles.value}>
                        {renderSafe(ang.dataAngajarii)}
                      </span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>CNP</span>
                      <span className={styles.value}>
                        {renderSafe(ang.cnp)}
                      </span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>Telefon</span>
                      <span className={styles.value}>
                        {renderSafe(ang.numarTelefon)}
                      </span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>Adresă</span>
                      <span className={styles.value}>{renderAdresa(ang)}</span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>Info Suplimentar</span>
                      <span className={styles.value}>
                        Sex: {renderSafe(ang.sex)}, Data nașterii:{" "}
                        {renderSafe(ang.dataNasterii)}
                      </span>
                    </div>
                  </div>

                  <button
                    className={styles.deleteBtn}
                    onClick={() => handleDeleteClick(ang)}
                  >
                    Concediază angajatul
                  </button>
                  <div style={{ clear: "both" }}></div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      <AngajatModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSave={handleAdd}
      />

      <ConfirmModal
        isOpen={isDeleteModalOpen}
        onClose={() => setIsDeleteModalOpen(false)}
        onConfirm={handleConfirmDelete}
        title="Concediere angajat"
        message={`Ești sigur că vrei să concediezi angajatul ${angajatDeSters?.nume} ${angajatDeSters?.prenume}? Această acțiune este ireversibilă.`}
      />
    </div>
  );
}
