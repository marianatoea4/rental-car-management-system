import React, { useEffect, useState } from "react";
import { carService } from "../services/carService";
import { getLoggedUser } from "../services/authService";
import type { Masina } from "../types/Masina";
import styles from "./Masini.module.css";
import { MasinaModal } from "../components/MasinaModal";
import { RentModal } from "../components/RentModal";
import { rentalService } from "../services/rentalService";

const Masini: React.FC = () => {
  const [masini, setMasini] = useState<Masina[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [sortOption, setSortOption] = useState<string>("");

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCar, setEditingCar] = useState<Masina | null>(null);

  const [isRentModalOpen, setIsRentModalOpen] = useState(false);
  const [rentCar, setRentCar] = useState<Masina | null>(null);

  const user = getLoggedUser();
  const isAdminOrAgent = user?.rol === "MANAGER" || user?.rol === "AGENT";
  const isClient = user?.rol === "CLIENT";

  const fetchCars = async (sortValue = "") => {
    setLoading(true);
    const onlyAvailable = isClient;
    const data = await carService.getAllCars(sortValue, onlyAvailable);
    setMasini(data);
    setLoading(false);
  };

  useEffect(() => {
    fetchCars();
  }, []);

  const handleSortChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const val = e.target.value;
    setSortOption(val);
    fetchCars(val);
  };

  const handleAddClick = () => {
    setEditingCar(null);
    setIsModalOpen(true);
  };

  const handleEditClick = (masina: Masina) => {
    setEditingCar(masina);
    setIsModalOpen(true);
  };

  const handleSaveCar = async (carData: Partial<Masina>) => {
    try {
      if (editingCar) {
        await carService.updateCar(editingCar.masinaID, carData);
        alert("Mașina actualizată cu succes!");
      } else {
        await carService.createCar(carData);
        alert("Mașina adăugată cu succes!");
      }
      setIsModalOpen(false);
      fetchCars(sortOption);
    } catch (e: any) {
      alert("Eroare: " + e.message);
    }
  };

  const handleDeleteClick = async (masina: Masina) => {
    if (
      window.confirm(`Ești sigur că vrei să ștergi mașina ${masina.marca}?`)
    ) {
      try {
        await carService.deleteCar(masina.masinaID);
        fetchCars(sortOption);
      } catch (error: any) {
        alert("Eroare: " + error.message);
      }
    }
  };

  const handleRentClick = (masina: Masina) => {
    setRentCar(masina);
    setIsRentModalOpen(true);
  };

  const handleConfirmRent = async (start: string, end: string) => {
    if (!rentCar || !user) return;

    console.log("User Logat:", user);

    // --- MODIFICAREA ESTE AICI ---
    // Luam explicit clientID, deoarece baza de date cere FK catre Clienti
    // (user as any) este necesar daca TypeScript nu stie ca user are clientID
    const idClientReal = (user as any).clientID;

    if (!idClientReal) {
      alert(
        "Eroare: Nu am putut identifica ID-ul de Client. Te rugăm să te reautentifici."
      );
      return;
    }

    try {
      const inchiriereData = {
        masinaID: rentCar.masinaID,
        clientID: idClientReal, // Folosim ID-ul corect
        dataInceput: start,
        dataFinal: end,
      };

      await rentalService.create(inchiriereData);
      alert("Rezervare realizată cu succes! Verifică contul tău.");

      fetchCars(sortOption);
    } catch (e: any) {
      alert("Eroare: " + e.message);
    }
  };

  return (
    <div className={styles.container}>
      {/* HEADER */}
      <div className={styles.header}>
        <h1 className={styles.title}>Mașinile parcului auto</h1>

        {isAdminOrAgent && (
          <button
            className={`${styles.button} ${styles.addBtn}`}
            onClick={handleAddClick}
          >
            + Adaugă mașină
          </button>
        )}
      </div>

      {/* SORTARE */}
      <div
        style={{
          display: "flex",
          justifyContent: "center",
          marginBottom: "30px",
        }}
      >
        <select
          value={sortOption}
          onChange={handleSortChange}
          style={{
            padding: "10px",
            borderRadius: "8px",
            border: "1px solid #bdc3c7",
            fontSize: "1rem",
            cursor: "pointer",
          }}
        >
          <option value="">Sortare implicită (Alfabetic)</option>
          <option value="pret_crescator">Preț crescător</option>
          <option value="pret_descrescator">Preț descrescător</option>
        </select>
      </div>

      {/* GRID MASINI */}
      {loading ? (
        <p style={{ textAlign: "center" }}>Se încarcă mașinile...</p>
      ) : (
        <div className={styles.grid}>
          {masini.map((masina) => (
            <div key={masina.masinaID} className={styles.card}>
              <div className={styles.carHeader}>
                <h2 className={styles.carTitle}>
                  {masina.marca} {masina.model}
                </h2>
                <span className={styles.badge}>
                  {/* Afisam numele categoriei daca exista in DTO, altfel ID-ul */}
                  {masina.numeCategorie || `Cat: ${masina.categorieID}`}
                </span>
              </div>

              <div>
                <p className={styles.details}>
                  An fabricație: {masina.anFabricatie}
                </p>
                <p className={`${styles.details} ${styles.detailsMeta}`}>
                  Nr: {masina.numarInmatriculare}
                </p>
              </div>

              <div className={styles.footer}>
                <div className={styles.price}>
                  {masina.pretZi} <span>RON/zi</span>
                </div>

                {isAdminOrAgent ? (
                  <div className={styles.actionsGroup}>
                    <button
                      className={`${styles.button} ${styles.editBtn}`}
                      onClick={() => handleEditClick(masina)}
                    >
                      Edit
                    </button>
                    <button
                      className={`${styles.button} ${styles.deleteBtn}`}
                      onClick={() => handleDeleteClick(masina)}
                    >
                      Șterge
                    </button>
                  </div>
                ) : (
                  // Butonul de Client
                  <button
                    className={`${styles.button} ${styles.rentBtn || ""}`}
                    // Asigura-te ca ai stilul .rentBtn in CSS (e.g. verde), altfel va lua stilul .button
                    style={{
                      backgroundColor: "#27ae60",
                      color: "white",
                      border: "none",
                    }}
                    onClick={() => handleRentClick(masina)}
                  >
                    Alege
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {!loading && masini.length === 0 && (
        <p style={{ textAlign: "center", color: "#7f8c8d" }}>
          {isClient
            ? "Nu există mașini disponibile momentan."
            : "Nu există mașini în baza de date."}
        </p>
      )}

      {/* MODAL ADMIN */}
      <MasinaModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSave={handleSaveCar}
        masinaDeEditat={editingCar}
      />

      {/* MODAL CLIENT (NOU) */}
      <RentModal
        isOpen={isRentModalOpen}
        onClose={() => setIsRentModalOpen(false)}
        masina={rentCar}
        onConfirm={handleConfirmRent}
      />
    </div>
  );
};

export default Masini;
