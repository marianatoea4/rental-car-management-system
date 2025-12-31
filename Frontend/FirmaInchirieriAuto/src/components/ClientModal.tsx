import React, { useState } from "react";
import type { Client } from "../types/Client";
import styles from "./PersonModal.module.css"; // CSS-ul comun

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onSave: (client: Partial<Client>) => Promise<void>;
}

export const ClientModal: React.FC<Props> = ({ isOpen, onClose, onSave }) => {
  const [formData, setFormData] = useState<Partial<Client>>({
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
  });
  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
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
        <h2 className={styles.title}>Adăugare client nou</h2>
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
              <label className={styles.label}>CNP</label>
              <input
                name="cnp"
                className={styles.input}
                onChange={handleChange}
                //maxLength={13}
              />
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
              <label className={styles.label}>Sector(Opțional)</label>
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
                value={formData.tara}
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
              Adaugă client
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
