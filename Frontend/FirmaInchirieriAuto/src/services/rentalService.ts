import type { InchiriereDTO } from "../types/Inchiriere";
import { getLoggedUser } from "./authService";

const API_URL = "http://localhost:8080/api/inchirieri";

export const rentalService = {
  getAll: async (statusFilter: string = ""): Promise<InchiriereDTO[]> => {
    try {
      const url = statusFilter ? `${API_URL}?status=${statusFilter}` : API_URL;
      const response = await fetch(url);
      if (!response.ok) return [];
      return await response.json();
    } catch (error) {
      console.error(error);
      return [];
    }
  },

  create: async (data: any): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(API_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "CLIENT",
      },
      body: JSON.stringify(data),
    });

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },

  /*
  finalizeaza: async (id: number): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(`${API_URL}/${id}/finalizeaza`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "MANAGER",
      },
    });
    if (!response.ok) throw new Error("Nu s-a putut finaliza.");
  }, */

  finalizeaza: async (id: number): Promise<void> => {
    const user = getLoggedUser();

    const userId =
      user?.utilizatorID ||
      (user as any)?.angajatID ||
      (user as any)?.utilizatorID;

    const response = await fetch(`${API_URL}/${id}/finalizeaza`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "MANAGER",
        "X-User-ID": userId.toString(),
      },
    });
    if (!response.ok) throw new Error("Nu s-a putut finaliza.");
  },

  getMyHistory: async (clientId: number): Promise<InchiriereDTO[]> => {
    try {
      const response = await fetch(`${API_URL}/client/${clientId}`);
      if (!response.ok) return [];
      return await response.json();
    } catch (error) {
      console.error(error);
      return [];
    }
  },
};
