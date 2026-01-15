import { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import type { Client } from "../types/Client";
import styles from "./Clienti.module.css";
import { clientService } from "../services/clientService";
import { ClientModal } from "../components/ClientModal";
import { ConfirmModal } from "../components/ConfirmModal";

export default function Clienti() {
  const user = getLoggedUser();

  const hasAccess = user?.rol === "MANAGER" || user?.rol === "AGENT";

  const [clienti, setClienti] = useState<Client[]>([]);
  const [search, setSearch] = useState("");
  const [sortOption, setSortOption] = useState("");
  const [expandedId, setExpandedId] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);

  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [clientDeSters, setClientDeSters] = useState<Client | null>(null);

  const renderSafe = (val: string | number | null | undefined) => {
    if (val === null || val === undefined || val === "") return "-";
    return val;
  };

  const renderAdresa = (c: Client) => {
    if (!c.strada && !c.oras && !c.judet) return "-";
    const strada = c.strada ? `Str. ${c.strada}` : "";
    const nr = c.numar ? `nr. ${c.numar}` : "";
    const oras = c.oras || "";
    const judet = c.judet ? `(Jud. ${c.judet})` : "";

    return `${strada} ${nr}, ${oras} ${judet}`.replace(/\s+/g, " ").trim();
  };

  const fetchData = async () => {
    setLoading(true);
    try {
      const data = await clientService.getAll(search, sortOption);
      setClienti(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (hasAccess) fetchData();
  }, [search, sortOption]);

  const toggleExpand = (id: number) => {
    setExpandedId(expandedId === id ? null : id);
  };

  /*
  const handleDelete = async (id: number) => {
    if (window.confirm("Ești sigur că vrei să ștergi acest client?")) {
      try {
        await clientService.deleteClient(id);
        fetchData();
      } catch (e: any) {
        alert("Eroare: " + e.message);
      }
    }
  }; */

  const handleDeleteClick = (client: Client) => {
    setClientDeSters(client);
    setIsDeleteModalOpen(true);
  };

  const handleConfirmDelete = async () => {
    if (!clientDeSters) return;

    try {
      await clientService.deleteClient(clientDeSters.clientID);
      fetchData();
    } catch (error: any) {
      alert("Eroare la ștergere: " + error.message);
    } finally {
      setIsDeleteModalOpen(false);
      setClientDeSters(null);
    }
  };

  const handleAdd = async (newClient: Partial<Client>) => {
    await clientService.addClient(newClient);
    alert("Client adăugat cu succes!");
    fetchData();
  };

  if (!hasAccess) {
    return (
      <div style={{ padding: 100, textAlign: "center", color: "#c0392b" }}>
        <h2>ACCES INTERZIS</h2>
        <p>Nu aveți dreptul să vizualizați această pagină.</p>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1 className={styles.title}>Clienți</h1>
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
            placeholder="Caută client..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />

          <button
            className={styles.addBtn}
            onClick={() => setIsModalOpen(true)}
          >
            + Adaugă client
          </button>
        </div>
      </div>

      {loading ? (
        <p style={{ textAlign: "center" }}>Se încarcă lista de clienți...</p>
      ) : (
        <div className={styles.list}>
          {!loading && clienti.length === 0 && (
            <p style={{ textAlign: "center", color: "#7f8c8d" }}>
              Nu am găsit clienți.
            </p>
          )}

          {clienti.map((client) => (
            <div key={client.clientID} className={styles.listItem}>
              {/* HEADER ELEMENT */}
              <div
                className={styles.itemHeader}
                onClick={() => toggleExpand(client.clientID)}
              >
                <div className={styles.nameInfo}>
                  <span className={styles.fullName}>
                    {client.nume} {client.prenume}
                  </span>
                  <span className={styles.meta}>
                    ID: {client.clientID} | {renderSafe(client.email)} |{" "}
                    {renderSafe(client.numarTelefon)}
                  </span>
                </div>
                <div style={{ color: "#95a5a6", fontSize: "1.2rem" }}>
                  {expandedId === client.clientID ? "▲" : "▼"}
                </div>
              </div>

              {/* DETALII EXPANDATE */}
              {expandedId === client.clientID && (
                <div className={styles.details}>
                  <div className={styles.detailGrid}>
                    <div className={styles.detailItem}>
                      <span className={styles.label}>CNP</span>
                      <span className={styles.value}>
                        {renderSafe(client.cnp)}
                      </span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>Data nașterii</span>
                      <span className={styles.value}>
                        {renderSafe(client.dataNasterii)}
                      </span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>Adresă</span>
                      <span className={styles.value}>
                        {renderAdresa(client)}
                      </span>
                    </div>

                    <div className={styles.detailItem}>
                      <span className={styles.label}>Locație</span>
                      <span className={styles.value}>
                        Sector: {renderSafe(client.sector)}, Țara:{" "}
                        {renderSafe(client.tara)}
                      </span>
                    </div>
                  </div>

                  <button
                    className={styles.deleteBtn}
                    onClick={() => handleDeleteClick(client)}
                  >
                    Șterge client
                  </button>
                  <div style={{ clear: "both" }}></div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* MODAL ADAUGARE */}
      <ClientModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSave={handleAdd}
      />

      <ConfirmModal
        isOpen={isDeleteModalOpen}
        onClose={() => setIsDeleteModalOpen(false)}
        onConfirm={handleConfirmDelete}
        title="Ștergere client"
        message={`Ești sigur că vrei să ștergi clientul ${clientDeSters?.nume} ${clientDeSters?.prenume}? Datele nu vor putea fi recuperate.`}
      />
    </div>
  );
}
