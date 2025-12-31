import React, { useState, useEffect } from "react";
import type { Masina } from "../types/Masina";
import styles from "./PersonModal.module.css";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  masina: Masina | null;
  onConfirm: (start: string, end: string) => Promise<void>;
}

export const RentModal: React.FC<Props> = ({
  isOpen,
  onClose,
  masina,
  onConfirm,
}) => {
  const now = new Date();
  now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
  const today = now.toISOString().slice(0, 16);

  const tomorrowDate = new Date();
  tomorrowDate.setDate(tomorrowDate.getDate() + 1);
  tomorrowDate.setMinutes(
    tomorrowDate.getMinutes() - tomorrowDate.getTimezoneOffset()
  );
  const tomorrow = tomorrowDate.toISOString().slice(0, 16);

  const [dataInceput, setDataInceput] = useState(today);
  const [dataFinal, setDataFinal] = useState(tomorrow);
  const [pretEstimat, setPretEstimat] = useState(0);
  const [eroare, setEroare] = useState<string | null>(null);

  useEffect(() => {
    if (isOpen) {
      setEroare(null);
      calculeazaPret(dataInceput, dataFinal);
    }
  }, [isOpen, masina]);

  const calculeazaPret = (startStr: string, endStr: string) => {
    if (!masina) return;

    const start = new Date(startStr).getTime();
    const end = new Date(endStr).getTime();

    if (end <= start) {
      setEroare("Data de returnare trebuie să fie după data preluării!");
      setPretEstimat(0);
      return;
    }

    const diffTime = Math.abs(end - start);
    const diffHours = diffTime / (1000 * 60 * 60);
    let zile = Math.ceil(diffHours / 24.0);
    if (zile < 1) zile = 1;

    setPretEstimat(zile * masina.pretZi);
    setEroare(null);
  };

  const handleDateChange = (type: "start" | "end", value: string) => {
    if (type === "start") {
      setDataInceput(value);
      calculeazaPret(value, dataFinal);
    } else {
      setDataFinal(value);
      calculeazaPret(dataInceput, value);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (eroare) return;

    await onConfirm(dataInceput, dataFinal);
    onClose();
  };

  if (!isOpen || !masina) return null;

  return (
    <div className={styles.overlay}>
      <div className={styles.modal} style={{ maxWidth: "500px" }}>
        <h2 className={styles.title} style={{ marginBottom: "10px" }}>
          Închiriază {masina.marca} {masina.model}
        </h2>

        <div
          style={{
            textAlign: "center",
            marginBottom: "20px",
            color: "#7f8c8d",
          }}
        >
          Preț pe zi:{" "}
          <span style={{ color: "#2c3e50", fontWeight: "bold" }}>
            {masina.pretZi} RON
          </span>
        </div>

        {eroare && <div className={styles.error}>{eroare}</div>}

        <form onSubmit={handleSubmit}>
          <div className={styles.grid} style={{ gridTemplateColumns: "1fr" }}>
            {" "}
            {/* O singura coloana */}
            <div className={styles.formGroup}>
              <label className={styles.label}>Data și ora preluării</label>
              <input
                type="datetime-local"
                className={styles.input}
                value={dataInceput}
                onChange={(e) => handleDateChange("start", e.target.value)}
                required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Data și ora returnării</label>
              <input
                type="datetime-local"
                className={styles.input}
                value={dataFinal}
                onChange={(e) => handleDateChange("end", e.target.value)}
                required
              />
            </div>
          </div>

          <div
            style={{
              backgroundColor: "#f8f9fa",
              padding: "15px",
              borderRadius: "8px",
              marginTop: "15px",
              textAlign: "center",
              border: "1px solid #e9ecef",
            }}
          >
            <span
              style={{
                display: "block",
                fontSize: "0.9rem",
                color: "#6c757d",
                marginBottom: "5px",
              }}
            >
              Total estimat de plată
            </span>
            <span
              style={{
                fontSize: "1.8rem",
                fontWeight: "bold",
                color: "#27ae60",
              }}
            >
              {pretEstimat} RON
            </span>
          </div>

          <div className={styles.actions} style={{ marginTop: "20px" }}>
            <button
              type="button"
              className={styles.cancelBtn}
              onClick={onClose}
            >
              Anulează
            </button>
            <button
              type="submit"
              className={styles.saveBtn}
              style={{ backgroundColor: "#27ae60" }} // Verde pentru confirmare
              disabled={!!eroare}
            >
              Confirmă rezervarea
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
