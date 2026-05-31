# LogSandbox MVP

Plateforme web d'analyse de logs (Java EE) — version MVP fonctionnelle.

## Fonctionnalités MVP

- **Connexion** avec rôles (Admin, Analyste)
- **Upload** de fichiers `.log` / `.txt` avec parsing Log4j, Apache/Nginx
- **Dashboard** : statistiques, graphiques Chart.js, top erreurs
- **Recherche** : filtre par mot-clé, niveau, dates, pagination
- **Export CSV** depuis la page recherche ou rapports
- **API REST** : `GET /api/stats`, `GET /api/health`
- **Admin** : gestion des utilisateurs (rôle Admin uniquement)

## Comptes par défaut

| Utilisateur | Mot de passe | Rôle    |
|-------------|--------------|---------|
| admin       | admin123     | ADMIN   |
| analyst     | analyst123   | ANALYST |

## Base de données

H2 en mémoire (aucune installation MySQL requise). Les données sont réinitialisées à chaque redémarrage du serveur.

## Build & déploiement

### Prérequis

- Java 11+
- Maven 3.6+
- Apache Tomcat 9.0+

### Compiler

```bash
mvn clean package
```

Le fichier `target/LogSandboxMVP.war` est généré.

### Déployer sur Tomcat

1. Copier `LogSandboxMVP.war` dans `TOMCAT_HOME/webapps/`
2. Démarrer Tomcat
3. Ouvrir : `http://localhost:8080/LogSandboxMVP/`

### Tester avec le fichier exemple

1. Se connecter avec `admin` / `admin123`
2. Aller sur **Upload**
3. Choisir le format **Log4j** et uploader `sample.log` à la racine du projet
4. Consulter le **Dashboard** et la **Recherche**

## Structure

```
src/main/java/
  entity/      # Modèles JPA (User, LogEntry, LogFile)
  dao/         # Accès données
  service/     # Parsing, analyse, export
  servlets/    # Contrôleurs web
  filters/     # Auth & rôles
  listeners/   # Initialisation (utilisateurs par défaut)
  webservices/ # API REST Jersey
src/main/webapp/
  WEB-INF/jsp/ # Vues JSP
```

## Eclipse

Le projet contient `.project` — importez comme **Existing Maven Project**, puis déployez sur un serveur Tomcat configuré dans Eclipse.
