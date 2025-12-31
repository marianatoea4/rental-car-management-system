import type { Categorie } from "../types/Categorie";

const API_URL = "http://localhost:8080/api/categorii";

export const categoryService = {
  getAllCategories: async (): Promise<Categorie[]> => {
    try {
      const response = await fetch(API_URL);
      if (!response.ok) return [];
      return await response.json();
    } catch (error) {
      console.error(error);
      return [];
    }
  },

  addCategory: async (cat: {
    denumire: string;
    descriere: string;
  }): Promise<void> => {
    const response = await fetch(API_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(cat),
    });

    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(errorText);
    }
  },
};
