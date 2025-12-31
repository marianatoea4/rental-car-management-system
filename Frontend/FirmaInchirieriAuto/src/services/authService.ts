import { apiFetch } from "./api";
import type { IUser } from "../types/User";
import type { ISignupPayload } from "../types/Signup";

const STORAGE_KEY = "loggedUser";

// apelez backend-ul /api/login
export async function login(email: string, parola: string): Promise<IUser> {
  const user = await apiFetch<IUser>("/api/login", {
    method: "POST",
    body: JSON.stringify({ email, parola }),
  });

  // salvare user in localStorage
  localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
  return user;
}

export async function signup(payload: ISignupPayload): Promise<IUser> {
  const user = await apiFetch<IUser>("/api/login/signup", {
    method: "POST",
    body: JSON.stringify(payload),
  });
  // ii dau login direct dupa crearea contului:
  localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
  return user;
}

export function logout() {
  localStorage.removeItem(STORAGE_KEY);
}

export function getLoggedUser(): IUser | null {
  const raw = localStorage.getItem(STORAGE_KEY);
  return raw ? (JSON.parse(raw) as IUser) : null;
}

export function isAuthenticated(): boolean {
  return !!getLoggedUser();
}
