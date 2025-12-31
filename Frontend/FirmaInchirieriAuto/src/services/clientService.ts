import type { Client } from "../types/Client";
import { getLoggedUser } from "./authService";

const API_URL = "http://localhost:8080/api/clienti";

export const clientService = {
  getAll: async (search: string = "", sort: string = ""): Promise<Client[]> => {
    try {
      const params = new URLSearchParams();
      if (search) params.append("search", search);
      if (sort) params.append("sort", sort);

      const response = await fetch(`${API_URL}?${params.toString()}`);
      if (!response.ok) return [];
      return await response.json();
    } catch (error) {
      console.error("Eroare fetch clienti:", error);
      return [];
    }
  },

  addClient: async (client: Partial<Client>): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(API_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "AGENT",
      },
      body: JSON.stringify(client),
    });

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },

  deleteClient: async (id: number): Promise<void> => {
    const response = await fetch(`${API_URL}/${id}`, {
      method: "DELETE",
    });
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },

  getMyProfile: async (id: number): Promise<Client> => {
    const response = await fetch(`${API_URL}/${id}`);
    if (!response.ok) throw new Error("Nu am putut încărca profilul.");
    return await response.json();
  },

  updateProfile: async (id: number, data: Partial<Client>): Promise<void> => {
    const user = getLoggedUser();
    const response = await fetch(`${API_URL}/${id}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        "X-User-Role": user?.rol || "CLIENT",
      },
      body: JSON.stringify(data),
    });

    if (!response.ok) {
      const txt = await response.text();
      throw new Error(txt);
    }
  },
};
