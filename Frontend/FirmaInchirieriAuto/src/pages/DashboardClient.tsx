import React, { useState, useEffect } from "react";
import { getLoggedUser } from "../services/authService";
import { carService } from "../services/carService";
import { rentalService } from "../services/rentalService";
import styles from "./Dashboard.module.css";
import type { Masina } from "../types/Masina";
import { RentModal } from "../components/RentModal";
import { StatCard } from "../components/StatCard"; // Refolosim componenta ta!

export default function ClientDashboard() {
  const user = getLoggedUser();
  const userId =
    user?.utilizatorID || (user as any)?.clientID || (user as any)?.userID;

  // State-uri
  const [stats, setStats] = useState<any>(null);
  const [buget, setBuget] = useState(500);
  const [categorie, setCategorie] = useState("");
  const [categoriiList, setCategoriiList] = useState<any[]>([]);
  const [rezultate, setRezultate] = useState<Masina[] | null>(null);
  const [selectedCar, setSelectedCar] = useState<Masina | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  useEffect(() => {
    if (userId) {
      // 1. Incarca statistici
      fetch(`http://localhost:8080/api/dashboard/client/${userId}`)
        .then((res) => res.json())
        .then(setStats)
        .catch(console.error);

      // 2. Incarca categorii
      carService.getCategories().then(setCategoriiList).catch(console.error);
    }
  }, [userId]);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      let url = `http://localhost:8080/api/masini/recomandari?buget=${buget}`;
      if (categorie) url += `&categorieId=${categorie}`;
      const res = await fetch(url);
      const data = await res.json();
      setRezultate(data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleRent = (m: Masina) => {
    setSelectedCar(m);
    setIsModalOpen(true);
  };

  const confirmRent = async (s: string, e: string) => {
    if (!selectedCar || !userId) return;
    try {
      await rentalService.create({
        masinaID: selectedCar.masinaID,
        clientID: userId,
        dataInceput: s,
        dataFinal: e,
      });
      alert("Rezervat cu succes!");
      setRezultate(null); // Resetam cautarea
      // Reincarcam statisticile ca sa creasca contorul
      fetch(`http://localhost:8080/api/dashboard/client/${userId}`)
        .then((r) => r.json())
        .then(setStats);
    } catch (err: any) {
      alert(err.message);
    }
  };

  if (!user) return null;

  return (
    <div className={styles.dashboardContainer}>
      <div className={styles.header}>
        <h2 className={styles.greeting}>
          Salutare, {user.nume} {user.prenume} 👋
        </h2>
      </div>

      {/* 1. STATISTICI PERSONALE */}
      {stats && (
        <div className={styles.statsGrid}>
          <StatCard
            title="Rezervări total"
            value={stats.istoricTotal}
            color="#8e44ad"
          />
          <StatCard
            title="Rezervări active"
            value={stats.activeAcum}
            color={stats.activeAcum > 0 ? "#27ae60" : "#95a5a6"}
          />
          <StatCard
            title="Mașini disponibile acum"
            value={stats.masiniDisponibile}
            color="#3498db"
          />
        </div>
      )}

      {/* 2. ZONA DE CAUTARE (HERO) */}
      <div className={styles.searchCard}>
        <div className={styles.searchTitle}>🔍 Găsește mașina perfectă</div>
        <form onSubmit={handleSearch}>
          <div className={styles.rangeContainer}>
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                marginBottom: 10,
                color: "#7f8c8d",
                fontWeight: "bold",
              }}
            >
              <span>Buget maxim</span>
              <span style={{ color: "#3498db" }}>{buget} RON / zi</span>
            </div>
            <input
              type="range"
              min="100"
              max="1000"
              step="10"
              value={buget}
              onChange={(e) => setBuget(Number(e.target.value))}
              className={styles.rangeInput}
            />
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                fontSize: "0.8rem",
                color: "#bdc3c7",
                marginTop: 5,
              }}
            >
              <span>100 RON</span>
              <span>1000 RON+</span>
            </div>
          </div>

          <select
            className={styles.selectInput}
            value={categorie}
            onChange={(e) => setCategorie(e.target.value)}
          >
            <option value="">Categorii</option>
            {categoriiList.map((c: any) => (
              <option key={c.categorieID} value={c.categorieID}>
                {c.denumire}
              </option>
            ))}
          </select>

          <div>
            <button type="submit" className={styles.searchBtn}>
              Caută mașini
            </button>
          </div>
        </form>
      </div>

      {/* 3. REZULTATE */}
      {rezultate && (
        <div style={{ maxWidth: 1000, margin: "0 auto" }}>
          <h3
            style={{
              borderLeft: "5px solid #3498db",
              paddingLeft: 15,
              color: "#2c3e50",
            }}
          >
            Rezultate găsite ({rezultate.length})
          </h3>

          <div className={styles.resultsGrid}>
            {rezultate.map((m) => (
              <div key={m.masinaID} className={styles.carCard}>
                <div className={styles.carHeader}>
                  <h4 className={styles.carTitle}>
                    {m.marca} {m.model}
                  </h4>
                  <small style={{ color: "#95a5a6" }}>{m.anFabricatie}</small>
                </div>
                <div className={styles.carBody}>
                  <div className={styles.priceTag}>
                    {m.pretZi}{" "}
                    <span
                      style={{
                        fontSize: "0.6em",
                        color: "#7f8c8d",
                        fontWeight: "normal",
                      }}
                    >
                      RON/zi
                    </span>
                  </div>
                  <button
                    onClick={() => handleRent(m)}
                    className={styles.bookBtn}
                  >
                    Rezervă acum
                  </button>
                </div>
              </div>
            ))}
          </div>

          {rezultate.length === 0 && (
            <div
              style={{
                textAlign: "center",
                padding: 40,
                color: "#95a5a6",
                fontSize: "1.2rem",
              }}
            >
              Nu am găsit mașini conform criteriilor tale. Încearcă să mărești
              bugetul! 💸
            </div>
          )}
        </div>
      )}

      <RentModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        masina={selectedCar}
        onConfirm={confirmRent}
      />
    </div>
  );
}
