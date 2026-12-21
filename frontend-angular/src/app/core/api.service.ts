import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import {
  Enseignant, Entreprise, Etudiant, Livrable, Observation, Progression,
  Reunion, Stage, StageRequest, SuiviStage,
} from './models';

/**
 * Tous les appels à l'API REST, regroupés par rôle.
 * Les URL sont relatives (/api/...) : en développement, le proxy Angular
 * (proxy.conf.json) les transmet à Spring Boot sur le port 8081.
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  // ===================== ADMIN =====================
  admin = {
    statistiques: () => this.http.get<Record<string, number>>('/api/admin/statistiques'),

    etudiants: () => this.http.get<Etudiant[]>('/api/admin/etudiants'),
    creerEtudiant: (e: Etudiant) => this.http.post<Etudiant>('/api/admin/etudiants', e),
    modifierEtudiant: (id: number, e: Etudiant) => this.http.put<Etudiant>(`/api/admin/etudiants/${id}`, e),
    supprimerEtudiant: (id: number) => this.http.delete<void>(`/api/admin/etudiants/${id}`),

    enseignants: () => this.http.get<Enseignant[]>('/api/admin/enseignants'),
    creerEnseignant: (e: Enseignant) => this.http.post<Enseignant>('/api/admin/enseignants', e),
    modifierEnseignant: (id: number, e: Enseignant) => this.http.put<Enseignant>(`/api/admin/enseignants/${id}`, e),
    supprimerEnseignant: (id: number) => this.http.delete<void>(`/api/admin/enseignants/${id}`),

    entreprises: () => this.http.get<Entreprise[]>('/api/admin/entreprises'),
    creerEntreprise: (e: Entreprise) => this.http.post<Entreprise>('/api/admin/entreprises', e),
    modifierEntreprise: (id: number, e: Entreprise) => this.http.put<Entreprise>(`/api/admin/entreprises/${id}`, e),
    supprimerEntreprise: (id: number) => this.http.delete<void>(`/api/admin/entreprises/${id}`),

    stages: () => this.http.get<Stage[]>('/api/admin/stages'),
    stage: (id: number) => this.http.get<SuiviStage>(`/api/admin/stages/${id}`),
    creerStage: (s: StageRequest) => this.http.post<Stage>('/api/admin/stages', s),
    modifierStage: (id: number, s: StageRequest) => this.http.put<Stage>(`/api/admin/stages/${id}`, s),
    supprimerStage: (id: number) => this.http.delete<void>(`/api/admin/stages/${id}`),
    affecter: (id: number, enseignantId: number) =>
      this.http.post<Stage>(`/api/admin/stages/${id}/affecter`, { enseignantId }),
    annuler: (id: number) => this.http.post<Stage>(`/api/admin/stages/${id}/annuler`, {}),
    interrompre: (id: number) => this.http.post<Stage>(`/api/admin/stages/${id}/interrompre`, {}),
    programmerSoutenance: (id: number, dateSoutenance: string) =>
      this.http.post<Stage>(`/api/admin/stages/${id}/soutenance`, { dateSoutenance }),
    annulerSoutenance: (id: number) => this.http.post<Stage>(`/api/admin/stages/${id}/soutenance/annuler`, {}),
    confirmerSoutenance: (id: number) => this.http.post<Stage>(`/api/admin/stages/${id}/soutenance/confirmer`, {}),
  };

  // ===================== ENSEIGNANT =====================
  enseignant = {
    stages: () => this.http.get<Stage[]>('/api/enseignant/stages'),
    stage: (id: number) => this.http.get<SuiviStage>(`/api/enseignant/stages/${id}`),
    accepter: (id: number) => this.http.post<Stage>(`/api/enseignant/stages/${id}/accepter`, {}),
    refuser: (id: number) => this.http.post<Stage>(`/api/enseignant/stages/${id}/refuser`, {}),
    terminer: (id: number) => this.http.post<Stage>(`/api/enseignant/stages/${id}/terminer`, {}),

    creerReunion: (id: number, r: Partial<Reunion>) =>
      this.http.post<Reunion>(`/api/enseignant/stages/${id}/reunions`, r),
    modifierReunion: (id: number, rid: number, r: Partial<Reunion>) =>
      this.http.put<Reunion>(`/api/enseignant/stages/${id}/reunions/${rid}`, r),
    supprimerReunion: (id: number, rid: number) =>
      this.http.delete<void>(`/api/enseignant/stages/${id}/reunions/${rid}`),

    validerProgression: (id: number, pid: number) =>
      this.http.post<Progression>(`/api/enseignant/stages/${id}/progressions/${pid}/valider`, {}),
    corrigerProgression: (id: number, pid: number) =>
      this.http.post<Progression>(`/api/enseignant/stages/${id}/progressions/${pid}/corriger`, {}),

    ajouterObservation: (id: number, o: { contenu: string; progressionId?: number | null; livrableId?: number | null }) =>
      this.http.post<Observation>(`/api/enseignant/stages/${id}/observations`, o),
  };

  // ===================== ÉTUDIANT =====================
  etudiant = {
    stages: () => this.http.get<Stage[]>('/api/etudiant/stages'),
    stage: (id: number) => this.http.get<SuiviStage>(`/api/etudiant/stages/${id}`),
    declarer: (id: number, p: { titre: string; description: string }) =>
      this.http.post<Progression>(`/api/etudiant/stages/${id}/progressions`, p),
    modifier: (id: number, pid: number, p: { titre: string; description: string }) =>
      this.http.put<Progression>(`/api/etudiant/stages/${id}/progressions/${pid}`, p),
    deposer: (id: number, l: { titre: string; description?: string; lien?: string; progressionId?: number | null }) =>
      this.http.post<Livrable>(`/api/etudiant/stages/${id}/livrables`, l),
    associer: (id: number, lid: number, pid: number) =>
      this.http.put<Livrable>(`/api/etudiant/stages/${id}/livrables/${lid}/progression/${pid}`, {}),
  };
}
