\# Gestion des stages



\## 1. Présentation du projet



Application web de gestion et de suivi des stages

universitaires permettant de gérer :



\- Les étudiants, enseignants et entreprises.

\- L'affectation et l'encadrement des stages.

\- Les progressions et les livrables.

\- Les observations et les réunions.

\- La validation des stages et les soutenances.

\- Les statistiques administratives.



\### Équipe de réalisation



\- Zayneb Rekik : Backend, couche métier et Dockerisation.

\- Ahlem Sfaxi : Interface SSR avec Thymeleaf et MVC.

\- Nour : Interface CSR avec Angular, REST et DTO.



Formation : 3 ARSI — IIT Sfax.



\## 2. Technologies utilisées



\- Java 21

\- Spring Boot

\- Spring Data JPA

\- Spring Security

\- Thymeleaf (SSR)

\- Angular (CSR)

\- MySQL 8.4

\- Maven

\- Nginx

\- Docker et Docker Compose



\## 3. Architecture Docker



Le projet est composé de trois services :



| Service | Rôle | Port |

|---|---|---|

| mysql | Gestion et persistance des données | 3306 interne |

| backend | Logique métier, API REST et SSR | 8081 |

| frontend | Application Angular et reverse proxy Nginx | 4200 |



Communication entre les composants :



Navigateur -> Angular/Nginx -> Spring Boot -> MySQL



L'interface SSR Thymeleaf est directement servie

par Spring Boot.



Les trois services communiquent via un réseau Docker

privé nommé gestion-network dans Docker Compose.



\## 4. Structure du projet



```text

gestion-stages/

├── src/

│   ├── main/

│   │   ├── java/

│   │   └── resources/

│   │       ├── application.properties

│   │       └── application-docker.properties

│   └── test/

├── frontend-angular/

│   ├── src/

│   ├── Dockerfile

│   ├── .dockerignore

│   └── nginx.conf

├── database/

│   └── gestion\_stages.sql

├── Dockerfile

├── .dockerignore

├── compose.yaml

├── .env

├── .env.example

├── .gitignore

├── pom.xml

└── README.md

```



Les fichiers `.env` et SQL peuvent être absents

du dépôt pour des raisons de sécurité.



\## 5. Prérequis pour l'exécution avec Docker



Installer :



\- Git.

\- Docker Desktop ou Docker Engine.

\- Docker Compose v2.



Vérifier leur installation :



```bash

git --version

docker --version

docker compose version

docker info

```



Il n'est pas nécessaire d'installer localement Java,

Maven, Node.js ou MySQL pour l'exécution avec Docker.



Docker prend en charge ces dépendances.



\## 6. Installation du projet



\### 6.1. Récupération du dépôt



Cloner le dépôt Git de l'équipe :



```bash

git clone URL\_DU\_DEPOT

```



Se placer dans le dossier contenant compose.yaml.



Si le projet est déjà cloné, récupérer les mises à jour :



```bash

git pull

```



\### 6.2. Configuration des variables d'environnement



Le fichier .env contient les paramètres nécessaires

au démarrage des services.



Sous Windows CMD :



```cmd

copy .env.example .env

```



Sous Linux ou Git Bash :



```bash

cp .env.example .env

```



Compléter ensuite le fichier .env :



```dotenv

MYSQL\_DATABASE=gestion\_stages

MYSQL\_USER=gestion\_app

MYSQL\_PASSWORD=VOTRE\_MOT\_DE\_PASSE

MYSQL\_ROOT\_PASSWORD=VOTRE\_MOT\_DE\_PASSE\_ROOT



ADMIN\_EMAIL=VOTRE\_EMAIL\_ADMIN

ADMIN\_PASSWORD=VOTRE\_MOT\_DE\_PASSE\_ADMIN

```



Signification des variables :



| Variable | Description |

|---|---|

| MYSQL\_DATABASE | Nom de la base de données |

| MYSQL\_USER | Utilisateur MySQL de l'application |

| MYSQL\_PASSWORD | Mot de passe de cet utilisateur |

| MYSQL\_ROOT\_PASSWORD | Mot de passe administrateur MySQL |

| ADMIN\_EMAIL | Email du premier administrateur de l'application |

| ADMIN\_PASSWORD | Mot de passe du premier administrateur |



Les variables ADMIN\_EMAIL et ADMIN\_PASSWORD servent

au mécanisme d'initialisation de l'administrateur.



Si un compte administrateur existe déjà dans la base

importée, utiliser les identifiants de ce compte.



Ne jamais publier le fichier .env sur Git.



\### 6.3. Initialisation de la base de données



Créer le dossier database s'il est absent.



Récupérer le fichier SQL fourni par l'équipe et

le placer à l'emplacement suivant :



```text

database/gestion\_stages.sql

```



Ce fichier permet d'importer les tables et les données

existantes dans MySQL lors du premier démarrage.



Le fichier SQL doit être présent avant le lancement

de Docker Compose.



Si le fichier n'est pas disponible dans Git,

le demander à un membre de l'équipe.



\## 7. Démarrage des services



\### 7.1. Vérification de la configuration



```bash

docker compose config --quiet

```



\### 7.2. Construction et démarrage



```bash

docker compose up -d --build

```



Cette commande effectue automatiquement :



1\. Le téléchargement des images nécessaires.

2\. La compilation du backend avec Maven.

3\. La compilation du frontend avec Node.js.

4\. La construction des images applicatives.

5\. La création du réseau Docker.

6\. La création du volume MySQL.

7\. L'importation initiale du fichier SQL.

8\. Le démarrage des trois services.



Le premier démarrage peut prendre plusieurs minutes.



\### 7.3. Vérification



```bash

docker compose ps

```



Les trois services doivent être démarrés.

Le service mysql doit être healthy.



\## 8. Accès à l'application



| Application | Adresse |

|---|---|

| SSR Thymeleaf | http://localhost:8081 |

| CSR Angular | http://localhost:4200 |



Les deux interfaces utilisent le même backend

et la même base de données.



\## 9. Procédure après une modification du code



\### 9.1. Modification du backend ou de Thymeleaf



```bash

docker compose up -d --build backend

```



\### 9.2. Modification d'Angular ou de Nginx



```bash

docker compose up -d --build frontend

```



\### 9.3. Modification des deux applications



```bash

docker compose up -d --build

```



Il n'est pas nécessaire de supprimer les images

ou les volumes avant chaque reconstruction.



Les modifications du code source nécessitent une

reconstruction de l'image concernée.



\## 10. Commandes Docker utiles



| Commande | Rôle |

|---|---|

| docker compose ps | Vérifier l'état des services |

| docker compose logs | Consulter les journaux |

| docker compose logs -f backend | Suivre les journaux Spring Boot |

| docker compose logs -f frontend | Suivre les journaux Nginx |

| docker compose logs -f mysql | Suivre les journaux MySQL |

| docker compose stop | Arrêter les services |

| docker compose start | Redémarrer les services arrêtés |

| docker compose restart | Redémarrer les services |

| docker compose down | Supprimer les conteneurs et le réseau |

| docker compose up -d | Recréer ou démarrer les services |



\## 11. Accès à la base MySQL



Pour accéder directement au client MySQL

du conteneur :



```bash

docker compose exec mysql mysql -u gestion\_app -p gestion\_stages

```



Renseigner le mot de passe MYSQL\_PASSWORD.



Exemples de requêtes :



```sql

SHOW TABLES;



SELECT COUNT(\*) FROM utilisateur;

```



Pour quitter :



```sql

EXIT;

```



Si MYSQL\_USER ou MYSQL\_DATABASE ont été modifiés,

adapter la commande de connexion.



\## 12. Persistance des données



Le volume Docker mysql-data conserve les données

de la base MySQL.



La commande suivante ne supprime pas les données :



```bash

docker compose down

```



Attention :



La commande docker compose down -v supprime le

volume MySQL et entraîne la perte des données

enregistrées dans celui-ci.



Le fichier SQL d'initialisation est exécuté

uniquement lorsque le volume MySQL est vide.



Modifier le fichier SQL ne déclenche pas

automatiquement une nouvelle importation.



\## 13. Profils Spring Boot



Deux configurations sont disponibles :



\- application.properties : exécution locale.

\- application-docker.properties : exécution Docker.



En environnement local, Spring Boot utilise

MySQL sur localhost.



Dans Docker, Spring Boot utilise le nom de

service mysql pour accéder à la base.



Le profil docker est automatiquement activé

par la configuration Docker.



\## 14. Configuration Nginx



Nginx assure deux fonctions :



\- Servir les fichiers Angular compilés.

\- Rediriger vers Spring Boot les requêtes

&#x20; destinées aux routes /api, /login et /logout.



Les requêtes sont transmises au service backend

sur le port interne 8081.



Le routage Angular permet également d'actualiser

directement les pages internes.



\## 15. Sécurité de l'environnement Docker



Les mesures suivantes sont appliquées :



\- Exécution du backend avec un utilisateur non-root.

\- Utilisation d'un compte MySQL dédié à l'application.

\- Absence de publication du port MySQL sur l'hôte.

\- Réseau Docker privé pour les communications.

\- Externalisation des identifiants dans .env.

\- Exclusion du fichier .env du dépôt Git.

\- Utilisation de fichiers .dockerignore.

\- Construction des images avec des Dockerfiles

&#x20; multi-stage.



Les ports 8081 et 4200 sont accessibles

uniquement depuis la machine hôte.



Cet environnement est destiné au développement

et à la démonstration du mini-projet.

Il ne constitue pas un déploiement de production.



\## 16. Résolution des problèmes courants



\### Port déjà utilisé



Vérifier les conteneurs actifs :



```bash

docker ps

```



Arrêter les applications locales utilisant

les ports 4200 ou 8081.



\### Erreur de connexion MySQL



```bash

docker compose logs mysql

docker compose logs backend

```



Vérifier les variables du fichier .env.



\### Erreur 502 Bad Gateway



Vérifier le démarrage du backend :



```bash

docker compose ps

docker compose logs backend

```



Attendre la fin du démarrage de Spring Boot.



\### Modifications du code non visibles



Reconstruire le service concerné :



```bash

docker compose up -d --build

```



\## 17. Tests et validation



Tests réalisés :



\- 168 tests unitaires du backend validés.

\- Démarrage des trois conteneurs.

\- Authentification SSR.

\- Authentification CSR.

\- Communication Angular et Spring Boot.

\- Connexion Spring Boot et MySQL.

\- Importation des données SQL.

\- Persistance après recréation des conteneurs.



\## 18. Conclusion



La dockerisation permet aux membres de l'équipe

d'exécuter le projet dans un environnement

homogène, reproductible et indépendant de leurs

configurations locales.



Le démarrage de l'application complète est

centralisé dans Docker Compose.

