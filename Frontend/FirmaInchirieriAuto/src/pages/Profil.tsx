import React, { useEffect, useState } from "react";
import { getLoggedUser } from "../services/authService";
import { clientService } from "../services/clientService";
import type { Client } from "../types/Client";
import styles from "./Profil.module.css";

export default function Profil() {
  const user = getLoggedUser();

  const userId = (user as any)?.clientID;

  const [formData, setFormData] = useState<Partial<Client>>({});
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState<{
    type: "success" | "error";
    text: string;
  } | null>(null);

  useEffect(() => {
    if (userId) {
      loadProfile();
    }
  }, [userId]);

  const loadProfile = async () => {
    try {
      setLoading(true);
      const data = await clientService.getMyProfile(userId);
      setFormData(data);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);
    try {
      await clientService.updateProfile(userId, formData);
      setMessage({
        type: "success",
        text: "Datele au fost salvate cu succes!",
      });

      setTimeout(() => setMessage(null), 3000);
    } catch (err: any) {
      setMessage({ type: "error", text: "Eroare: " + err.message });
    }
  };

  if (!user)
    return <div className={styles.container}>Trebuie să te autentifici.</div>;
  if (loading)
    return <div className={styles.container}>Se încarcă profilul...</div>;

  if (!userId)
    return <div className={styles.container}>Profilul nu este disponibil.</div>;

  return (
    <div className={styles.container}>
      <div className={styles.card}>
        <h1 className={styles.title}>Profilul meu</h1>

        {message && (
          <div
            className={`${styles.message} ${
              message.type === "success" ? styles.success : styles.error
            }`}
          >
            {message.text}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {/* SECTIUNEA 1: IDENTITATE */}
          <div className={styles.sectionTitle}>Date personale</div>

          <div className={styles.grid}>
            <div className={styles.formGroup}>
              <label className={styles.label}>Nume</label>
              <input
                name="nume"
                value={formData.nume || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Prenume</label>
              <input
                name="prenume"
                value={formData.prenume || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Email</label>
              <input
                name="email"
                type="email"
                value={formData.email || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Telefon</label>
              <input
                name="numarTelefon"
                value={formData.numarTelefon || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>CNP</label>
              <input
                value={formData.cnp || ""}
                className={`${styles.input} ${styles.disabledInput}`}
                disabled
                title="CNP-ul nu poate fi modificat"
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Data nașterii</label>
              <input
                value={formData.dataNasterii?.toString() || ""}
                className={`${styles.input} ${styles.disabledInput}`}
                disabled
              />
            </div>
          </div>

          {/* SECTIUNEA 2: ADRESA */}
          <div className={styles.sectionTitle}>Adresă</div>

          <div className={styles.grid}>
            <div className={styles.formGroup}>
              <label className={styles.label}>Oraș</label>
              <input
                name="oras"
                value={formData.oras || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Județ</label>
              <input
                name="judet"
                value={formData.judet || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Stradă</label>
              <input
                name="strada"
                value={formData.strada || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Număr</label>
              <input
                name="numar"
                value={formData.numar || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Sector</label>
              <input
                name="sector"
                value={formData.sector || ""}
                onChange={handleChange}
                className={styles.input}
                placeholder="Opțional"
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.label}>Țară</label>
              <input
                name="tara"
                value={formData.tara || ""}
                onChange={handleChange}
                className={styles.input}
                //required
              />
            </div>
          </div>

          <div className={styles.actions}>
            <button type="submit" className={styles.saveBtn}>
              Salvează modificările
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
