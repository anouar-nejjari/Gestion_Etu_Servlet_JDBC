# Gestion des étudiants

Application Java Servlet + JDBC, sans JSP ni framework. Elle utilise Jakarta Servlet
et est destinée à Tomcat 10.1+.

## Prérequis

- JDK 11 ou plus récent
- Apache Tomcat 10.1+
- MySQL

Le connecteur MySQL est fourni dans `src/main/webapp/WEB-INF/lib/`.

## Base de données

Exécuter `sql/database.sql` dans MySQL, puis adapter `URL`, `USER` et `PASS` dans
`src/main/java/servlets/EtudiantServlet.java`.

## Lancer avec Tomcat

Depuis la racine du projet, définir `TOMCAT` au chemin de l'installation Tomcat,
puis exécuter :

```sh
TOMCAT="/chemin/vers/apache-tomcat-10.1"
APP="$TOMCAT/webapps/GestionEtudiants"
mkdir -p "$APP/WEB-INF/classes"
cp -a src/main/webapp/. "$APP/"
javac -encoding UTF-8 \
  -cp "$TOMCAT/lib/servlet-api.jar" \
  -d "$APP/WEB-INF/classes" \
  src/main/java/models/Etudiant.java \
  src/main/java/servlets/EtudiantServlet.java
"$TOMCAT/bin/catalina.sh" run
```

Ouvrir ensuite <http://localhost:8080/GestionEtudiants/etudiants>. Arrêter Tomcat
avec `Ctrl+C`.
