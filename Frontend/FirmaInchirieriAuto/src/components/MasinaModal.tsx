import React, { useState, useEffect } from "react";
import type { Masina } from "../types/Masina";
import styles from "./MasinaModal.module.css";
import { categoryService } from "../services/categoryService";
import { CategorieModal } from "./CategorieModal";
import type { Categorie } from "../types/Categorie";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  onSave: (masina: Partial<Masina>) => Promise<void>;
  masinaDeEditat?: Masina | null;
}

export const MasinaModal: React.FC<Props> = ({
  isOpen,
  onClose,
  onSave,
  masinaDeEditat,
}) => {
  const [formData, setFormData] = useState<Partial<Masina>>({
    marca: "",
    model: "",
    anFabricatie: 2023,
    numarInmatriculare: "",
    pretZi: 0,
    categorieID: 1,
  });

  const [categorii, setCategorii] = useState<Categorie[]>([]);
  const [isCatModalOpen, setIsCatModalOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchCategories = async () => {
    const data = await categoryService.getAllCategories();
    setCategorii(data);
    if (
      data.length > 0 &&
      (!formData.categorieID || formData.categorieID === 0)
    ) {
      setFormData((prev) => ({ ...prev, categorieID: data[0].categorieID }));
    }
  };

  useEffect(() => {
    if (isOpen) {
      fetchCategories();
      if (masinaDeEditat) {
        setFormData(masinaDeEditat);
      } else {
        setFormData({
          marca: "",
          model: "",
          anFabricatie: 2023,
          numarInmatriculare: "",
          pretZi: 0,
          categorieID: 1,
        });
      }
      setError(null);
    }
  }, [masinaDeEditat, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await onSave(formData);
      onClose();
    } catch (err: any) {
      setError(err.message);
    }
  };

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]:
        name === "pretZi" || name === "anFabricatie" || name === "categorieID"
          ? Number(value)
          : value,
    }));
  };

  return (
    <>
      <div className={styles.overlay}>
        <div className={styles.modal}>
          <h2 className={styles.title}>
            {masinaDeEditat ? "Editare mașină" : "Adăugare mașină nouă"}
          </h2>

          {error && (
            <div className={styles.error}>
              <strong>Eroare:</strong> {error}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className={styles.formGroup}>
              <label className={styles.label}>Marcă</label>
              <input
                name="marca"
                className={styles.input}
                value={formData.marca}
                onChange={handleChange}
                placeholder="ex: Dacia"
              />
            </div>

            <div className={styles.formGroup}>
              <label className={styles.label}>Model</label>
              <input
                name="model"
                className={styles.input}
                value={formData.model}
                onChange={handleChange}
                placeholder="ex: Logan"
              />
            </div>

            <div style={{ display: "flex", gap: "15px" }}>
              <div className={styles.formGroup} style={{ flex: 1 }}>
                <label className={styles.label}>An fabricație</label>
                <input
                  type="number"
                  name="anFabricatie"
                  className={styles.input}
                  value={formData.anFabricatie}
                  onChange={handleChange}
                />
              </div>
              <div className={styles.formGroup} style={{ flex: 1 }}>
                <label className={styles.label}>Preț/Zi(RON)</label>
                <input
                  type="number"
                  name="pretZi"
                  className={styles.input}
                  value={formData.pretZi}
                  onChange={handleChange}
                  //min="1"
                  step="1"
                />
              </div>
            </div>

            <div className={styles.formGroup}>
              <label className={styles.label}>Număr înmatriculare</label>
              <input
                name="numarInmatriculare"
                className={styles.input}
                value={formData.numarInmatriculare}
                onChange={handleChange}
                placeholder="ex: B123XYZ"
              />
            </div>

            <div className={styles.formGroup}>
              <label className={styles.label}>Categorie</label>
              <div style={{ display: "flex", gap: "10px" }}>
                <select
                  name="categorieID"
                  className={styles.input}
                  value={formData.categorieID}
                  onChange={handleChange}
                >
                  {categorii.map((cat) => (
                    <option key={cat.categorieID} value={cat.categorieID}>
                      {cat.denumire}
                    </option>
                  ))}
                </select>

                <button
                  type="button"
                  onClick={() => setIsCatModalOpen(true)}
                  className={styles.plusBtn}
                  title="Adaugă categorie nouă"
                >
                  +
                </button>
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
                {masinaDeEditat ? "Salvează modificările" : "Adaugă mașină"}
              </button>
            </div>
          </form>
        </div>
      </div>

      <CategorieModal
        isOpen={isCatModalOpen}
        onClose={() => setIsCatModalOpen(false)}
        onSuccess={fetchCategories}
      />
    </>
  );
};
