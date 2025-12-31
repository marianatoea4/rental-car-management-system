import type { Angajat } from "../types/Angajat";
import { getLoggedUser } from "./authService";

const API_URL = "http://localhost:8080/api/angajati";

export const employeeService = {
  getAll: async (
    search: string = "",
    sort: string = ""
  ): Promise<Angajat[]> => {
    try {
      const params = new URLSearchParams();
      if (search) params.append("search", search);
      if (sort) params.append("sort", sort);

      const response = await fetch(`${API_URL}?${params.toString()}`);
      if (!response.ok) return [];
      return await response.json();
    } catch (error) {
      console.error("Eroare fetch angajati:", error);
      return [];
    }
  },

  addAngajat: async (angajat: Partial<Angajat>): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(API_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "MANAGER",
      },
      body: JSON.stringify(angajat),
    });

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },

  deleteAngajat: async (id: number): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(`${API_URL}/${id}`, {
      method: "DELETE",
      headers: {
        "X-User-Role": user?.rol || "MANAGER",
      },
    });
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },
};
