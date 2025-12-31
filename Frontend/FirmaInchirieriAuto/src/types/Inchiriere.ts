export interface InchiriereDTO {
  inchiriereID: number;
  numeClient: string;
  prenumeClient: string;
  marca: string;
  model: string;
  numarInmatriculare: string;
  dataInceput: string;
  dataFinal: string;
  pretTotal: number;
  status: string; // 'Activ' sau 'Finalizat'
  numeAngajat?: string;
}
