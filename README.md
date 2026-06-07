# LogSandbox Platform

LogSandbox est une plateforme moderne d'analyse et de surveillance de logs basée sur le Web, construite en Java EE et connectée à une base de données PostgreSQL. Elle permet d'ingérer, d'analyser, de visualiser, de rechercher et d'exporter des logs système.

---

## 🚀 Fonctionnalités Clés

*   **📊 Tableau de bord interactif** : Visualisation en temps réel de la répartition des niveaux de log et des tendances des erreurs à l'aide de Chart.js (thème sombre haute lisibilité).
*   **📤 Upload & Ingestion de logs** : Prise en charge du téléversement de fichiers de logs avec détection automatique de format (Apache, Nginx, Log4J) ou via expressions régulières (Regex) personnalisées.
*   **🔍 Recherche avancée** : Interface de recherche rapide filtrable par sévérité (INFO, WARN, ERROR, FATAL), mot-clé et intervalle de temps, avec pagination dynamique.
*   **📅 Rapports planifiés** : Génération de rapports périodiques exportables en formats **CSV** (via OpenCSV) et **PDF** (via Apache PDFBox) propulsée par Quartz Scheduler.
*   **🔒 Sécurité & Contrôle d'accès (RBAC)** : Gestion des rôles (Admin, Analyst, Viewer) avec hachage sécurisé des mots de passe avec **BCrypt**.
*   **🔌 Services Web REST** : APIs REST intégrées (Jersey JAX-RS) pour récupérer les statistiques et ingérer des logs de manière automatisée.
*   **🛡️ Journalisation d'audit** : Audit automatique de toutes les actions sensibles stockées dans la table `audit_logs`.

---

## 🛠️ Stack Technique

*   **Langage & Runtime** : Java 11 (Java EE 8 / Espace de noms `javax`)
*   **Frameworks & Librairies** :
    *   **Servlets & JSP** : Java Servlet API 4.0.1, JSTL 1.2
    *   **API REST** : Jersey JAX-RS (2.39)
    *   **Traitement JSON** : Jackson Databind (2.15.2)
    *   **Pool de Connexions** : HikariCP (4.0.3)
    *   **Ordonnanceur** : Quartz Scheduler (2.3.2)
    *   **Formats d'export** : OpenCSV (5.7.1), Apache PDFBox (3.0.0)
    *   **Cryptographie** : BCrypt (Spring Security Crypto 5.8.5)
*   **Frontend** : HTML5, CSS personnalisé (Premium Dark Mode & Glassmorphism), Bootstrap 5, Chart.js
*   **Base de Données** : PostgreSQL 15+
*   **Outil de Build** : Maven

---

## 📁 Structure du Projet

```text
src/
├── main/
│   ├── java/
│   │   ├── dao/          # Data Access Objects (UserDAO, LogEntryDAO, LogFileDAO, etc.)
│   │   ├── filters/      # Filtres de sécurité (AuthFilter, RoleFilter) et Audit (LoggingFilter)
│   │   ├── model/        # Modèles de données (User, LogEntry, LogFile, Report)
│   │   ├── service/      # Logique métier (LogParserService, AnalysisService, ExportService)
│   │   ├── servlets/     # Contrôleurs MVC (LoginServlet, LogoutServlet, DashboardServlet, etc.)
│   │   ├── util/         # Outils (DBConnection, SessionUtil, RegexUtil)
│   │   └── webservices/  # Ressources REST API (StatsAPI, LogIngestionAPI)
│   └── webapp/
│       ├── WEB-INF/
│       │   ├── jsp/      # Pages JSP sécurisées (dashboard, search, upload, reports, admin, login)
│       │   └── web.xml   # Configuration du conteneur de servlets (filtres et mappings)
│       ├── css/          # Styles (bootstrap.min.css configuré en thème sombre premium)
│       ├── js/           # Scripts JavaScript & wrappers graphiques Chart.js
│       └── index.jsp     # Redirection vers la page de login
```

---

## ⚙️ Configuration & Installation de la Base de Données

Le projet est préconfiguré pour fonctionner avec **PostgreSQL**.

### 1. Initialisation de la Base de Données (pgAdmin ou psql)
1. Ouvrez votre client PostgreSQL (comme **pgAdmin**) sur votre base de données nommée `postgres`.
2. Ouvrez l'outil Query Tool sur cette base de données et exécutez le script SQL complet contenu dans [schema.sql](file:///c:/Users/ansac/OneDrive/Bureau/Log_Sandbox_project-main/schema.sql).
   * Ce script crée les tables requises : `users`, `log_sources`, `log_files`, `log_entries`, `reports` et `audit_logs`.
   * Il insère également les utilisateurs de test initiaux avec leurs empreintes de mot de passe BCrypt valides.

### 2. Configuration des Accès (dans le code)
Les informations de connexion à la base de données sont définies dans [DBConnection.java](file:///c:/Users/ansac/OneDrive/Bureau/Log_Sandbox_project-main/src/main/java/util/DBConnection.java) :
```java
HikariConfig config = new HikariConfig();
config.setJdbcUrl("jdbc:postgresql://localhost:5432/postgres");
config.setUsername("postgres");
config.setPassword("salah"); // Configuré pour votre accès
```
*(Ajustez le mot de passe et l'URL si vos paramètres PostgreSQL locaux diffèrent).*

---

## 🏃 Démarrage & Exécution

### 1. Compiler et exécuter avec Maven
Vous pouvez lancer directement le serveur de développement Jetty intégré avec Maven :
```bash
mvn clean compile jetty:run
```
Le serveur démarrera sur le port **`9090`**.

### 2. Accéder à l'application
Ouvrez votre navigateur et accédez à : **[http://localhost:9090/](http://localhost:9090/)**.

Vous serez redirigé vers l'interface de connexion. Utilisez les identifiants par défaut suivants :

|        Rôle        | Nom d'utilisateur | Mot de passe |
| :----------------- | :-----------------| :----------- |
| **Administrateur** |      `admin`      |    `admin`   |
|     **Analyste**   |     `analyste`    |  `analyste`  |
|   **Observateur**  |      `viewer`     |   `viewer`   |
|   **Observateur**  |      `user1`      |    `user1`   |
|    **Analyste**    |      `user2`      |    `user2`   |

---

## 🛠️ Résumé des modifications récentes

1. **Raccordement complet à PostgreSQL** : Remplacement des mocks par des appels de requêtes JDBC natifs avec pool de connexions HikariCP.
2. **Correctif de connexion & BCrypt** : Génération d'empreintes de hachage valides en base pour permettre la connexion réussie avec les identifiants par défaut.
3. **Implémentation de la déconnexion** : Création du servlet [LogoutServlet.java](file:///c:/Users/ansac/OneDrive/Bureau/Log_Sandbox_project-main/src/main/java/servlets/LogoutServlet.java) et enregistrement dans le descripteur [web.xml](file:///c:/Users/ansac/OneDrive/Bureau/Log_Sandbox_project-main/src/main/webapp/WEB-INF/web.xml) pour permettre une déconnexion sécurisée.
4. **Optimisation graphique & lisibilité** : 
   * Mise en place d'un style sombre avec verre dépoli (glassmorphic) sur l'ensemble de l'interface.
   * Ajustement de Chart.js pour rendre le texte des légendes et axes visible en blanc sur fond sombre.
   * Amélioration du contraste des étiquettes statistiques sur le Dashboard.
