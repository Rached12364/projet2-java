# 🦷 DentaCare — Gestion d'un cabinet dentaire (Java / JavaFX)

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![SQLite](https://img.shields.io/badge/SQLite-JDBC-003B57?logo=sqlite)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven)
![IA](https://img.shields.io/badge/IA-Gemini%20%7C%20OpenAI-8A2BE2)

Une application de bureau pour gérer un cabinet dentaire : les patients, les rendez-vous, les traitements, les médicaments, les rapports et les notifications. Elle ajoute aussi un **module d'aide à l'analyse de radiographies dentaires par IA**.

C'est un projet du module **Programmation Orientée Objet** (ENICarthage, 2ᵉ année, 2025–2026). Les besoins ont été recueillis auprès d'une **étudiante en médecine dentaire (FMDM Monastir)**.

![Tableau de bord](docs/tableau_de_bord.jpg)

## ✨ Fonctionnalités

| Module | Ce qu'il fait |
|---|---|
| 👥 **Patients** | Création, recherche et suppression. CIN de 8 chiffres vérifié pendant la saisie et unique dans la base. Allergies et antécédents. |
| 📅 **Rendez-vous** | Planification uniquement à une date future, dans les heures d'ouverture, avec détection des conflits. Liste triée par date. |
| 💊 **Traitements** | Actes typés (détartrage, plombage, extraction, blanchiment, orthodontie, consultation), coût et statut. |
| 📦 **Médicaments** | Inventaire du stock. |
| 📊 **Rapports** | Patients par mois, chiffre d’affaires mensuel et statistiques médicales, avec graphiques JavaFX. |
| 🔔 **Notifications** | Alertes (annulation, patient en attente…), avec un niveau de priorité. |
| 💬 **Dentiste ↔ secrétaire** | Messagerie interne pour décider ensemble. |
| 🤖 **Analyse IA** | Import d'une radiographie panoramique, puis analyse par un modèle multimodal (Gemini ou OpenAI) : observations, niveau d'urgence, recommandations et historique. Un **mode simulation** fonctionne sans clé API. |
| 🧊 **3D** | Modèle dentaire 3D interactif (Three.js dans une WebView JavaFX). |

> ⚠️ L'analyse IA est une **aide pédagogique**. Elle ne remplace pas le diagnostic d'un chirurgien-dentiste.

## 🖼️ Captures

| Patients | Rendez-vous |
|---|---|
| ![](docs/patients.jpg) | ![](docs/rendez_vous.jpg) |
| **Rapports** | **Médicaments** |
| ![](docs/rapports.jpg) | ![](docs/medicaments.jpg) |
| **Notifications** | **Chat secrétaire** |
| ![](docs/notifications.jpg) | ![](docs/chat_secretaire.jpg) |

**Analyse radiologique par IA**

![Analyse IA](docs/analyse_ia.jpg)

## 🏗️ Architecture

```mermaid
flowchart LR
  UI["Vues FXML + CSS<br/>(presentation/controllers)"] --> S["Services<br/>Auth · IA · Rapports"]
  UI --> DAO["DAO<br/>Patient · RendezVous · Traitement"]
  DAO --> DB[("SQLite<br/>~/cabinet_dentaire_data")]
  S --> AI["API IA<br/>Gemini / OpenAI / simulation"]
  M["Modèles métier<br/>Patient · RendezVous · Traitement · TypeActe"] -.-> UI
  M -.-> DAO
```

```
src/main/java/com/example/cabinetdentaire/
├── models/          # Entités + interface scellée TypeActe (Java 17)
├── database/        # DatabaseManager + DAO (JDBC, requêtes préparées)
├── services/        # Authentification, services IA (Gemini, OpenAI, simulation)
└── presentation/    # Application JavaFX + contrôleurs des vues
src/main/java/rapport/   # Génération des rapports (patient, financier, médical)
src/main/resources/      # Vues FXML, CSS, icônes, scène 3D (Three.js)
```

### Notions de POO mises en œuvre
- **Interface scellée** `sealed interface TypeActe permits Detartrage, Plombage, Extraction, …` : la liste des actes est fermée et vérifiée par le compilateur.
- **Polymorphisme**: chaque acte définit son `code()`, son `coutBase()` et sa `dureeMinutes()`.
- **Exceptions métier** (`ModelsException`, `RapportException`, `GenerationException`).
- **Pattern DAO** : les accès à la base sont séparés de l'interface (MVC avec FXML et contrôleurs).

Le diagramme des classes est dans [`docs/diagramme_classes.jpg`](docs/diagramme_classes.jpg). Le rapport complet est dans [`Projet_java_Rached_ILAHI_2D.pdf`](Projet_java_Rached_ILAHI_2D.pdf).

## 🚀 Lancer le projet

Prérequis : **JDK 17 ou plus**. Maven est inclus avec le wrapper.

```bash
# Windows
mvnw.cmd javafx:run
# Linux / macOS
./mvnw javafx:run
```

Pour créer un JAR exécutable :

```bash
./mvnw package
java -jar target/cabinet-dentaire-1.0-SNAPSHOT.jar
```

- La base SQLite est créée automatiquement dans `~/cabinet_dentaire_data/`.
- Compte de démonstration : `rached` / `123`.

### Activer l'analyse IA (optionnel)
Sans clé, l'IA tourne en **mode simulation**. Pour utiliser Gemini, définis la clé dans une **variable d'environnement**. Ne l'écris jamais dans le code.

```powershell
# PowerShell
$env:GEMINI_API_KEY="ta_cle"; .\mvnw.cmd javafx:run
```

## 🔭 Améliorations prévues
- Mots de passe hachés (BCrypt) et utilisateurs stockés en base.
- Tests unitaires (JUnit 5) pour les DAO et les règles de validation.
- Rôles (dentiste / secrétaire) appliqués à chaque écran.

## 👨‍💻 Auteur

**Rached ILAHI**, élève ingénieur en génie informatique, ENICarthage
Encadrant : M. Iyed Ben Slimen · Module POO Java · 2025–2026
[GitHub](https://github.com/Rached12364)
