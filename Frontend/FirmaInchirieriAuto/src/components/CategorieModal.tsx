import React, { useState } from "react";
import { categoryService } from "../services/categoryService";
import styles from "./CategorieModal.module.css";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

export const CategorieModal: React.FC<Props> = ({
  isOpen,
  onClose,
  onSuccess,
}) => {
  const [denumire, setDenumire] = useState("");
  const [descriere, setDescriere] = useState("");

  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    try {
      await categoryService.addCategory({ denumire, descriere });
      setDenumire("");
      setDescriere("");
      onSuccess();
      onClose();
    } catch (err: any) {
      setError(err.message);
    }
  };

  const handleClose = () => {
    setError(null);
    onClose();
  };

  return (
    <div className={styles.overlay}>
      <div className={styles.modal}>
        <h3 className={styles.title}>Categorie nouă</h3>

        {error && <div className={styles.error}>{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className={styles.formGroup}>
            <label className={styles.label}>Nume categorie</label>
            <input
              className={styles.input}
              value={denumire}
              onChange={(e) => setDenumire(e.target.value)}
              placeholder="ex: Cabriolet"
              autoFocus
            />
          </div>
          <div className={styles.formGroup}>
            <label className={styles.label}>Descriere</label>
            <input
              className={styles.input}
              value={descriere}
              onChange={(e) => setDescriere(e.target.value)}
              placeholder="ex: Descriere opțională"
            />
          </div>
          <div className={styles.actions}>
            <button
              type="button"
              className={styles.cancelBtn}
              onClick={handleClose}
            >
              Anulează
            </button>
            <button type="submit" className={styles.saveBtn}>
              Adaugă categorie
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
