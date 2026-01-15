import React, { useEffect, useState } from "react";
import { carService } from "../services/carService";
import { getLoggedUser } from "../services/authService";
import type { Masina } from "../types/Masina";
import styles from "./Masini.module.css";
import { MasinaModal } from "../components/MasinaModal";
import { RentModal } from "../components/RentModal";
import { rentalService } from "../services/rentalService";
import { ConfirmModal } from "../components/ConfirmModal";

const Masini: React.FC = () => {
  const [masini, setMasini] = useState<Masina[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [sortOption, setSortOption] = useState<string>("");

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCar, setEditingCar] = useState<Masina | null>(null);
  const [formError, setFormError] = useState<string | null>(null);

  const [isRentModalOpen, setIsRentModalOpen] = useState(false);
  const [rentCar, setRentCar] = useState<Masina | null>(null);

  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [masinaDeSters, setMasinaDeSters] = useState<Masina | null>(null);

  const user = getLoggedUser();
  const isAdminOrAgent = user?.rol === "MANAGER" || user?.rol === "AGENT";
  const isClient = user?.rol === "CLIENT";

  const fetchCars = async (sortValue = "") => {
    setLoading(true);
    const onlyAvailable = isClient;
    let data = await carService.getAllCars(sortValue, onlyAvailable);
    // const data = await carService.getAllCars(sortValue, onlyAvailable);

    if (onlyAvailable && sortValue) {
      if (sortValue === "pret_crescator") {
        data.sort((a: Masina, b: Masina) => a.pretZi - b.pretZi);
      } else if (sortValue === "pret_descrescator") {
        data.sort((a: Masina, b: Masina) => b.pretZi - a.pretZi);
      }
    }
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
    setFormError(null);
    setEditingCar(null);
    setIsModalOpen(true);
  };

  const handleEditClick = (masina: Masina) => {
    setFormError(null);
    setEditingCar(masina);
    setIsModalOpen(true);
  };

  const handleSaveCar = async (carData: Partial<Masina>) => {
    try {
      setFormError(null);
      if (editingCar) {
        await carService.updateCar(editingCar.masinaID, carData);
      } else {
        await carService.createCar(carData);
      }
      setIsModalOpen(false);
      fetchCars(sortOption);
    } catch (e: any) {
      setFormError(e.message);
    }
  };

  const handleDeleteClick = (masina: Masina) => {
    setMasinaDeSters(masina);
    setIsDeleteModalOpen(true);
  };

  const handleConfirmDelete = async () => {
    if (!masinaDeSters) return;

    try {
      await carService.deleteCar(masinaDeSters.masinaID);
      fetchCars(sortOption);
    } catch (error: any) {
      alert("Eroare la ștergere: " + error.message);
    } finally {
      setIsDeleteModalOpen(false);
      setMasinaDeSters(null);
    }
  };

  const handleRentClick = (masina: Masina) => {
    setRentCar(masina);
    setIsRentModalOpen(true);
  };

  const handleConfirmRent = async (start: string, end: string) => {
    if (!rentCar || !user) return;

    console.log("User Logat:", user);

    const idClientReal = (user as any).clientID;

    if (!idClientReal) {
      alert(
        "Eroare: Nu am putut identifica ID-ul de client. Te rugăm să te reautentifici."
      );
      return;
    }

    try {
      const inchiriereData = {
        masinaID: rentCar.masinaID,
        clientID: idClientReal,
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
                  <button
                    className={`${styles.button} ${styles.rentBtn || ""}`}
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

      <MasinaModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        onSave={handleSaveCar}
        masinaDeEditat={editingCar}
        errorMessage={formError}
      />

      <RentModal
        isOpen={isRentModalOpen}
        onClose={() => setIsRentModalOpen(false)}
        masina={rentCar}
        onConfirm={handleConfirmRent}
      />

      <ConfirmModal
        isOpen={isDeleteModalOpen}
        onClose={() => setIsDeleteModalOpen(false)}
        onConfirm={handleConfirmDelete}
        title="Ștergere mașină"
        message={`Ești sigur că vrei să ștergi definitiv mașina ${masinaDeSters?.marca} ${masinaDeSters?.model}?`}
      />
    </div>
  );
};

export default Masini;
