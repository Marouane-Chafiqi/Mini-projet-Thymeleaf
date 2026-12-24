# Gestion de Bibliothèque

## Installation
1. Installer JDK 17 ou plus.
2. Ouvrir le dossier dans IntelliJ IDEA (Open > pom.xml), attendre le téléchargement des dépendances.
3. Lancer `BiblioApplication`.
   Avec Maven installé : `mvn spring-boot:run`
4. Ouvrir http://localhost:8080

Internet est nécessaire au premier lancement. La base H2 est créée dans `data/`.
Taux de retard = retours en retard / total des retours.
Port occupé : changer `server.port` dans application.properties.
