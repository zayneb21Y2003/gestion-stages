import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { messageErreur } from '../../core/erreur';
import { Enseignant, Entreprise, Etudiant } from '../../core/models';

type Onglet = 'etudiants' | 'enseignants' | 'entreprises';

/** Administrateur : CRUD des étudiants, enseignants et entreprises (un onglet chacun). */
@Component({
  selector: 'app-admin-referentiels',
  imports: [FormsModule],
  template: `
    <header class="entete-page"><div><h1>Référentiels</h1><p>Les étudiants, enseignants et entreprises d'accueil.</p></div></header>
    <div class="onglets">
      <button [class.actif]="onglet() === 'etudiants'" (click)="changer('etudiants')">Étudiants</button>
      <button [class.actif]="onglet() === 'enseignants'" (click)="changer('enseignants')">Enseignants</button>
      <button [class.actif]="onglet() === 'entreprises'" (click)="changer('entreprises')">Entreprises</button>
    </div>
    @if (message()) { <div class="alerte ok">{{ message() }}</div> }
    @if (erreur()) { <div class="alerte erreur">{{ erreur() }}</div> }

    <!-- ===== Formulaire (création ou modification) ===== -->
    <section class="carte">
      <h2>{{ idEdite ? 'Modifier' : 'Ajouter' }}</h2>
      <form class="formulaire" (ngSubmit)="enregistrer()">
        @switch (onglet()) {
          @case ('etudiants') {
            <label>Nom <input name="nom" [(ngModel)]="etudiant.nom" required /></label>
            <label>Prénom <input name="prenom" [(ngModel)]="etudiant.prenom" required /></label>
            <label>Email <input type="email" name="email" [(ngModel)]="etudiant.email" required /></label>
            <label>Matricule <input name="matricule" [(ngModel)]="etudiant.matricule" required /></label>
            <label>Filière <input name="filiere" [(ngModel)]="etudiant.filiere" required /></label>
            <label>Niveau <input name="niveau" [(ngModel)]="etudiant.niveau" required /></label>
            <label>Mot de passe {{ idEdite ? '(vide = inchangé)' : '' }}
              <input type="password" name="mdp" [(ngModel)]="etudiant.motDePasse" autocomplete="new-password" /></label>
          }
          @case ('enseignants') {
            <label>Nom <input name="nom" [(ngModel)]="enseignant.nom" required /></label>
            <label>Prénom <input name="prenom" [(ngModel)]="enseignant.prenom" required /></label>
            <label>Email <input type="email" name="email" [(ngModel)]="enseignant.email" required /></label>
            <label>Spécialité <input name="specialite" [(ngModel)]="enseignant.specialite" required /></label>
            <label>Mot de passe {{ idEdite ? '(vide = inchangé)' : '' }}
              <input type="password" name="mdp" [(ngModel)]="enseignant.motDePasse" autocomplete="new-password" /></label>
          }
          @case ('entreprises') {
            <label>Nom <input name="nom" [(ngModel)]="entreprise.nom" required /></label>
            <label>Adresse <input name="adresse" [(ngModel)]="entreprise.adresse" required /></label>
            <label>Email <input type="email" name="email" [(ngModel)]="entreprise.email" /></label>
            <label>Téléphone <input name="telephone" [(ngModel)]="entreprise.telephone" /></label>
          }
        }
        <div class="actions">
          <button type="submit">{{ idEdite ? 'Enregistrer' : 'Ajouter' }}</button>
          @if (idEdite) { <button type="button" class="secondaire" (click)="reinitialiser()">Annuler</button> }
        </div>
      </form>
    </section>

    <!-- ===== Liste ===== -->
    <section class="carte">
      <table>
        @switch (onglet()) {
          @case ('etudiants') {
            <tr><th>Nom</th><th>Email</th><th>Matricule</th><th>Filière / niveau</th><th></th></tr>
            @for (e of etudiants(); track e.id) {
              <tr><td>{{ e.prenom }} {{ e.nom }}</td><td>{{ e.email }}</td><td>{{ e.matricule }}</td>
                <td>{{ e.filiere }} · {{ e.niveau }}</td>
                <td class="actions">
                  <button class="petit secondaire" (click)="editerEtudiant(e)">Modifier</button>
                  <button class="petit danger" (click)="supprimer(e.id!, e.prenom + ' ' + e.nom)">Supprimer</button>
                </td></tr>
            } @empty { <tr><td colspan="5" class="liste-vide">Aucun étudiant.</td></tr> }
          }
          @case ('enseignants') {
            <tr><th>Nom</th><th>Email</th><th>Spécialité</th><th></th></tr>
            @for (e of enseignants(); track e.id) {
              <tr><td>{{ e.prenom }} {{ e.nom }}</td><td>{{ e.email }}</td><td>{{ e.specialite }}</td>
                <td class="actions">
                  <button class="petit secondaire" (click)="editerEnseignant(e)">Modifier</button>
                  <button class="petit danger" (click)="supprimer(e.id!, e.prenom + ' ' + e.nom)">Supprimer</button>
                </td></tr>
            } @empty { <tr><td colspan="4" class="liste-vide">Aucun enseignant.</td></tr> }
          }
          @case ('entreprises') {
            <tr><th>Nom</th><th>Adresse</th><th>Email</th><th>Téléphone</th><th></th></tr>
            @for (e of entreprises(); track e.id) {
              <tr><td>{{ e.nom }}</td><td>{{ e.adresse }}</td><td>{{ e.email || '—' }}</td><td>{{ e.telephone || '—' }}</td>
                <td class="actions">
                  <button class="petit secondaire" (click)="editerEntreprise(e)">Modifier</button>
                  <button class="petit danger" (click)="supprimer(e.id!, e.nom)">Supprimer</button>
                </td></tr>
            } @empty { <tr><td colspan="5" class="liste-vide">Aucune entreprise.</td></tr> }
          }
        }
      </table>
    </section>
  `,
})
export class AdminReferentiels {
  private api = inject(ApiService);

  onglet = signal<Onglet>('etudiants');
  etudiants = signal<Etudiant[]>([]);
  enseignants = signal<Enseignant[]>([]);
  entreprises = signal<Entreprise[]>([]);
  message = signal('');
  erreur = signal('');

  idEdite: number | null = null;
  etudiant: Etudiant = this.etudiantVide();
  enseignant: Enseignant = this.enseignantVide();
  entreprise: Entreprise = this.entrepriseVide();

  constructor() { this.charger(); }

  private etudiantVide(): Etudiant { return { nom: '', prenom: '', email: '', matricule: '', filiere: '', niveau: '', motDePasse: '' }; }
  private enseignantVide(): Enseignant { return { nom: '', prenom: '', email: '', specialite: '', motDePasse: '' }; }
  private entrepriseVide(): Entreprise { return { nom: '', adresse: '', email: '', telephone: '' }; }

  changer(o: Onglet) {
    this.onglet.set(o);
    this.reinitialiser();
    this.message.set('');
    this.erreur.set('');
    this.charger();
  }

  charger() {
    const ko = (e: unknown) => this.erreur.set(messageErreur(e));
    switch (this.onglet()) {
      case 'etudiants': this.api.admin.etudiants().subscribe({ next: (l) => this.etudiants.set(l), error: ko }); break;
      case 'enseignants': this.api.admin.enseignants().subscribe({ next: (l) => this.enseignants.set(l), error: ko }); break;
      case 'entreprises': this.api.admin.entreprises().subscribe({ next: (l) => this.entreprises.set(l), error: ko }); break;
    }
  }

  reinitialiser() {
    this.idEdite = null;
    this.etudiant = this.etudiantVide();
    this.enseignant = this.enseignantVide();
    this.entreprise = this.entrepriseVide();
  }

  editerEtudiant(e: Etudiant) { this.idEdite = e.id!; this.etudiant = { ...e, motDePasse: '' }; }
  editerEnseignant(e: Enseignant) { this.idEdite = e.id!; this.enseignant = { ...e, motDePasse: '' }; }
  editerEntreprise(e: Entreprise) { this.idEdite = e.id!; this.entreprise = { ...e }; }

  enregistrer() {
    const id = this.idEdite;
    let appel: Observable<unknown>;
    switch (this.onglet()) {
      case 'etudiants':
        appel = id ? this.api.admin.modifierEtudiant(id, this.etudiant) : this.api.admin.creerEtudiant(this.etudiant); break;
      case 'enseignants':
        appel = id ? this.api.admin.modifierEnseignant(id, this.enseignant) : this.api.admin.creerEnseignant(this.enseignant); break;
      default:
        appel = id ? this.api.admin.modifierEntreprise(id, this.entreprise) : this.api.admin.creerEntreprise(this.entreprise);
    }
    this.executer(appel, id ? 'Modification enregistrée.' : 'Ajout effectué.');
  }

  supprimer(id: number, nom: string) {
    if (!confirm(`Supprimer « ${nom} » ?`)) return;
    const appel = this.onglet() === 'etudiants' ? this.api.admin.supprimerEtudiant(id)
      : this.onglet() === 'enseignants' ? this.api.admin.supprimerEnseignant(id)
      : this.api.admin.supprimerEntreprise(id);
    this.executer(appel, 'Suppression effectuée.');
  }

  private executer(appel: Observable<unknown>, succes: string) {
    this.message.set('');
    this.erreur.set('');
    appel.subscribe({
      next: () => { this.message.set(succes); this.reinitialiser(); this.charger(); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
