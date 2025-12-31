import React, { useState } from "react";
import type { Angajat } from "../types/Angajat";
import styles from "./PersonModal.module.css";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onSave: (angajat: Partial<Angajat>) => Promise<void>;
}

export const AngajatModal: React.FC<Props> = ({ isOpen, onClose, onSave }) => {
  const [formData, setFormData] = useState<Partial<Angajat>>({
    nume: "",
    prenume: "",
    cnp: "",
    email: "",
    numarTelefon: "",
    strada: "",
    numar: "",
    oras: "",
    judet: "",
    sector: "",
    tara: "Romania",
    dataNasterii: "",
    dataAngajarii: "",
    functie: "AGENT",
    salariu: 0,
    sex: "M",
  });
  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await onSave(formData);
      onClose();
    } catch (err: any) {
      setError(err.message);
    }
  };

  return (
    <div className={styles.overlay}>
      <div className={styles.modal}>
        <h2 className={styles.title}>Adăugare angajat nou</h2>
        {error && <div className={styles.error}>{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className={styles.grid}>
            <div className={styles.formGroup}>
              <label className={styles.label}>Nume</label>
              <input
                name="nume"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Prenume</label>
              <input
                name="prenume"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Funcție</label>
              <select
                name="functie"
                className={styles.input}
                onChange={handleChange}
              >
                <option value="AGENT">Agent închirieri</option>
                <option value="MANAGER">Manager</option>
              </select>
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Salariu (RON)</label>
              <input
                type="number"
                name="salariu"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>CNP</label>
              <input
                name="cnp"
                className={styles.input}
                onChange={handleChange}
                //maxLength={13}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Sex</label>
              <select
                name="sex"
                className={styles.input}
                onChange={handleChange}
              >
                <option value="M">Masculin</option>
                <option value="F">Feminin</option>
              </select>
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Data nașterii</label>
              <input
                type="date"
                name="dataNasterii"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Data angajării</label>
              <input
                type="date"
                name="dataAngajarii"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Email</label>
              <input
                type="email"
                name="email"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Telefon</label>
              <input
                name="numarTelefon"
                className={styles.input}
                onChange={handleChange}
              />
            </div>

            <div className={`${styles.formGroup} ${styles.fullWidth}`}>
              <hr
                style={{
                  border: "0",
                  borderTop: "1px solid #eee",
                  margin: "10px 0",
                }}
              />
              <h4 style={{ margin: "0 0 10px 0", color: "#7f8c8d" }}>Adresă</h4>
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Oraș</label>
              <input
                name="oras"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Județ</label>
              <input
                name="judet"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Stradă</label>
              <input
                name="strada"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Număr</label>
              <input
                name="numar"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Sector</label>
              <input
                name="sector"
                className={styles.input}
                onChange={handleChange}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Țară</label>
              <input
                name="tara"
                className={styles.input}
                defaultValue="Romania"
                onChange={handleChange}
              />
            </div>
          </div>

          <div className={styles.actions}>
            <button
              type="button"
              className={styles.cancelBtn}
              onClick={onClose}
            >
              Anulează
            </button>
            <button type="submit" className={styles.saveBtn}>
              Adaugă angajat
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
