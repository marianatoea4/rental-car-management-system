import { useState } from "react";
import { useNavigate } from "react-router-dom";
import styles from "./Signup.module.css";
import { signup } from "../services/authService";
import type { ISignupPayload } from "../types/Signup";

function Signup() {
  const [form, setForm] = useState<ISignupPayload>({
    email: "",
    parola: "",
    nume: "",
    prenume: "",
    cnp: "",
    dataNasterii: "",
    numarTelefon: "",
    strada: "",
    numar: "",
    oras: "",
    judet: "",
    sector: "",
    tara: "",
  });

  const [eroare, setEroare] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async () => {
    setEroare("");
    setLoading(true);

    /*
    if (
      !form.email ||
      !form.parola ||
      !form.nume ||
      !form.prenume ||
      !form.cnp ||
      !form.numarTelefon ||
      !form.dataNasterii
    ) {
      setEroare("Completează toate câmpurile obligatorii marcate cu *.");
      setLoading(false);
      return;
    } */

    try {
      await signup(form);
      //navigate("/clienti");
      navigate("/dashboard-client");
    } catch (err) {
      setEroare((err as Error).message || "Eroare la crearea contului.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.signupContainer}>
      <div className={styles.signupCard}>
        <img
          src="/src/assets/car_rental.svg"
          alt="Logo Firma"
          className={styles.img}
        />
        <h2 className={styles.h2}>Creare cont client</h2>

        <label className={styles.label}>Email*:</label>
        <input
          className={styles.input}
          type="email"
          name="email"
          value={form.email}
          onChange={handleChange}
          placeholder="ex: prenume.nume@email.com"
        />

        <label className={styles.label}>Parolă*:</label>
        <input
          className={styles.input}
          type="password"
          name="parola"
          value={form.parola}
          onChange={handleChange}
          placeholder="Alege o parolă"
        />

        <label className={styles.label}>Nume*:</label>
        <input
          className={styles.input}
          name="nume"
          value={form.nume}
          onChange={handleChange}
        />

        <label className={styles.label}>Prenume*:</label>
        <input
          className={styles.input}
          name="prenume"
          value={form.prenume}
          onChange={handleChange}
        />

        <label className={styles.label}>CNP*:</label>
        <input
          className={styles.input}
          name="cnp"
          value={form.cnp}
          onChange={handleChange}
          placeholder="ex: 1234567890123"
        />

        <label className={styles.label}>Data nașterii*:</label>
        <input
          className={styles.input}
          name="dataNasterii"
          type="date"
          value={form.dataNasterii}
          onChange={handleChange}
        />

        <label className={styles.label}>Număr de telefon*:</label>
        <input
          className={styles.input}
          name="numarTelefon"
          value={form.numarTelefon}
          onChange={handleChange}
          placeholder="ex: 0712345678"
        />

        <label className={styles.label}>Adresa:</label>
        <input
          className={styles.input}
          name="strada"
          value={form.strada}
          onChange={handleChange}
          placeholder="Strada"
        />
        <input
          className={styles.input}
          name="numar"
          value={form.numar}
          onChange={handleChange}
          placeholder="Număr"
        />
        <input
          className={styles.input}
          name="oras"
          value={form.oras}
          onChange={handleChange}
          placeholder="Oraș"
        />
        <input
          className={styles.input}
          name="judet"
          value={form.judet}
          onChange={handleChange}
          placeholder="Județ"
        />
        <input
          className={styles.input}
          name="tara"
          value={form.tara}
          onChange={handleChange}
          placeholder="Țară"
        />

        <button
          className={styles.button}
          onClick={handleSubmit}
          disabled={loading}
        >
          {loading ? "Se creează..." : "Creează cont"}
        </button>

        {eroare && <p className={styles.error}>{eroare}</p>}

        <p className={styles.p}>
          Ai deja cont?{" "}
          <a href="/" className={styles.a}>
            Autentifică-te
          </a>
        </p>
      </div>
    </div>
  );
}

export default Signup;
