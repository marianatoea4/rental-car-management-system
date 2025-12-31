/*export interface IUser {
  utilizatorID: number;
  email: string;
  parola: string;
  rol: string;
  clientID: number;
  angajatID: number;
}*/
export interface IUser {
  utilizatorID: number;
  email: string;
  rol: string;
  clientID: number | null;
  angajatID: number | null;
  nume: string;
  prenume: string;
}
