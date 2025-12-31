import type { Masina } from "../types/Masina";
import { getLoggedUser } from "./authService";

const API_URL = "http://localhost:8080/api/masini";

export const carService = {
  getAllCars: async (
    sortBy: string = "",
    onlyAvailable: boolean = false
  ): Promise<Masina[]> => {
    try {
      const params = new URLSearchParams();

      if (sortBy) params.append("sort", sortBy);
      params.append("available", onlyAvailable.toString());

      const response = await fetch(`${API_URL}?${params.toString()}`);
      if (!response.ok) throw new Error("Eroare la preluarea mașinilor");
      return await response.json();
    } catch (error) {
      console.error(error);
      return [];
    }
  },

  deleteCar: async (id: number): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(`${API_URL}/${id}`, {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "MANAGER",
      },
    });
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText || "Nu am putut șterge mașina.");
    }
  },

  createCar: async (masina: Partial<Masina>): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(API_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "MANAGER",
      },
      body: JSON.stringify(masina),
    });

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },

  updateCar: async (id: number, masina: Partial<Masina>): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(`${API_URL}/${id}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "MANAGER",
      },
      body: JSON.stringify(masina),
    });

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },

  getCategories: async (): Promise<any[]> => {
    try {
      const response = await fetch(`${API_URL}/categorii`);
      if (!response.ok) throw new Error("Nu am putut încărca categoriile");
      return await response.json();
    } catch (error) {
      console.error(error);
      return [];
    }
  },
};
