// Interfaces TypeScript = copie des DTO Java (le "contrat" JSON de l'API).

export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';
export type StatutStage = 'PLANIFIE' | 'EN_COURS' | 'TERMINE' | 'ANNULE' | 'INTERROMPU';
export type StatutProgression = 'EN_ATTENTE' | 'VALIDEE' | 'A_CORRIGER';
export type StatutSoutenance = 'NON_PLANIFIEE' | 'PLANIFIEE' | 'REALISEE' | 'ANNULEE';

export interface UtilisateurConnecte {
  id: number; nom: string; prenom: string; email: string; role: Role;
}

export interface Personne { id: number; nom: string; prenom: string; }

export interface Etudiant {
  id?: number; nom: string; prenom: string; email: string;
  matricule: string; filiere: string; niveau: string; motDePasse?: string;
}

export interface Enseignant {
  id?: number; nom: string; prenom: string; email: string;
  specialite: string; motDePasse?: string;
}

export interface Entreprise {
  id?: number; nom: string; adresse: string; email?: string; telephone?: string;
}

export interface Stage {
  id: number; sujet: string; description?: string;
  dateDebut: string; dateFin: string; statut: StatutStage;
  etudiant: Personne; entreprise: Entreprise; encadrant: Personne | null;
  encadrementAccepte: boolean;
  dateSoutenance: string | null; statutSoutenance: StatutSoutenance;
}

export interface StageRequest {
  sujet: string; description?: string; dateDebut: string; dateFin: string;
  etudiantId?: number | null; entrepriseId: number | null;
}

export interface Reunion {
  id: number; dateHeure: string; objet: string; compteRendu?: string; stageId: number;
}

export interface Progression {
  id: number; titre: string; description: string; statut: StatutProgression;
  dateDeclaration: string; dateDerniereModification: string | null; stageId: number;
}

export interface Livrable {
  id: number; titre: string; description?: string; lien?: string;
  dateDepot: string; stageId: number; progressionId: number | null;
}

export interface Observation {
  id: number; contenu: string; dateCreation: string; auteur: Personne;
  cible: 'STAGE' | 'PROGRESSION' | 'LIVRABLE';
  progressionId: number | null; livrableId: number | null;
}

export interface SuiviStage {
  stage: Stage; suiviAccessible: boolean;
  reunions: Reunion[]; progressions: Progression[];
  livrables: Livrable[]; observations: Observation[];
}

export interface Erreur {
  status: number; message: string; date: string; champs: Record<string, string>;
}
