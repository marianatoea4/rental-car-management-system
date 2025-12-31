export interface ISignupPayload {
  // utilizator
  email: string;
  parola: string;

  // client
  nume: string;
  prenume: string;
  cnp: string;
  dataNasterii: string;
  numarTelefon: string;
  strada?: string;
  numar?: string;
  oras?: string;
  judet?: string;
  sector?: string;
  tara?: string;
}
