# Gestion des étudiants — Servlet + JDBC

Mini-projet (TP) de gestion des étudiants en **Java EE**, réalisé avec une **Servlet** et **JDBC**, sans framework, sans JSP et sans architecture MVC. Le HTML est généré directement côté serveur par la servlet.

## Fonctionnalités

- Afficher la liste des étudiants
- Ajouter un étudiant
- Modifier un étudiant
- Supprimer un étudiant (avec confirmation)

## Technologies

| Technologie | Utilisation |
|---|---|
| Java 17+ | Langage |
| Servlet (Jakarta EE) | Contrôle des requêtes et génération du HTML |
| JDBC | Accès à la base de données |
| MySQL | Base de données |
| Apache Tomcat 10+ | Serveur d'application |

## Structure du projet

```
GestionEtudiants/
├── sql/
│   └── database.sql
└── src/main/
    ├── java/
    │   ├── models/Etudiant.java
    │   └── servlets/EtudiantServlet.java
    └── webapp/
        ├── index.html
        └── WEB-INF/
            ├── web.xml
            └── lib/            ← placer ici le driver MySQL
```

## Installation

1. **Cloner le dépôt**
   ```bash
   git clone https://github.com/<votre-utilisateur>/GestionEtudiants.git
   ```
2. **Créer la base de données** : exécuter le script `sql/database.sql` dans MySQL.
3. **Ajouter le driver JDBC** : télécharger `mysql-connector-j` et copier le `.jar` dans `src/main/webapp/WEB-INF/lib/`.
4. **Configurer la connexion** : modifier `URL`, `USER` et `PASS` dans `EtudiantServlet.java`.
5. **Déployer sur Tomcat** (via Eclipse : *Dynamic Web Project* → *Run on Server*).
6. **Ouvrir** : <http://localhost:8080/GestionEtudiants/etudiants>

> Avec Tomcat 9 ou moins, remplacer `jakarta.servlet` par `javax.servlet` dans la servlet.

## Points techniques

- `PreparedStatement` pour éviter les injections SQL
- Échappement du HTML (`esc()`) pour éviter les failles XSS
- Redirection après POST (`sendRedirect`) pour empêcher le double envoi du formulaire
- Ressources JDBC fermées automatiquement avec `try-with-resources`

## Modèle de données

| Champ | Type | Contrainte |
|---|---|---|
| id | INT | Clé primaire, auto-incrément |
| nom | VARCHAR(50) | Obligatoire |
| prenom | VARCHAR(50) | Obligatoire |
| email | VARCHAR(100) | Optionnel |

## Auteur

**Votre Nom** — TP Java EE, <Votre établissement / filière>, 2026
