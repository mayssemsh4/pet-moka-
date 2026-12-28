# Rapport de validation MS3 V5
Environnement : Java 21 hôte avec compilation ECJ cible 17, Spring Boot 3.4.5, Angular 19, H2 2.3.232 mode MySQL, Chromium 131. La base MariaDB réelle de l'utilisateur n'a pas été modifiée.

| Vérification | Résultat |
|---|---|
| Compilation Java 17 (ECJ) | Réussie; avertissements d'imports inutilisés préexistants |
| Build Angular final | Réussi |
| JUnit 5 + MockMvc + contrat JWT | 14/14 |
| HTTP REST régression | 69/69 |
| Actuator et OpenAPI | 6/6 requêtes, health UP, metrics admin only |
| Chromium régression V4 | 10/10 |
| Chromium filtres V4.1 | 9/9 |
| Chromium V4.2 nouveau vétérinaire et ancien profil sans planning | 10/10 après préparation d'une fixture sur schéma H2 V4.1; premier essai sans fixture échoué, puis réussi |
| OpenFeign réel + Spring Cloud LoadBalancer + H2 | 9 requêtes réussies, fournisseur HTTP *simulé* selon le contrat réel; découverte statique de test; JWT secrétaire synthétique |
| Spring Cloud Gateway réactif réel | 7 requêtes réussies (200, 401, 403, 404, CORS, forwarding JWT); découverte statique pour le test |
| Eureka serveur réel local + client MS3 | UP, heartbeat renouvelé, retrait après arrêt propre (3 contrôles) |
| Arrêt brutal/éviction automatique | Non exécuté; expliqué dans le guide |
| Maven test complet | Tenté; résolution Maven distante trop lente dans cet environnement. Tests JUnit exécutés directement avec les dépendances Java correspondantes; ne pas confondre avec mvn test réussi. |
| XAMPP MariaDB utilisateur | À vérifier sur le PC avec sauvegarde |
| Intégration groupe | À effectuer ensemble; user-service actuel ne possède ni rôle SECRETARY ni client Eureka; contrat JWT et endpoints analysés en lecture seule. |

Aucune modification de branche distante; les cinq HEAD GitHub vérifiés sont identiques avant/après. Le push volontairement non exécuté est également bloqué précédemment par les droits GitHub 403.

## Changements
- Backend/pom.xml : Actuator, OpenFeign, Spring Cloud LoadBalancer.
- Backend/Dockerfile : JVM 17.
- Backend/src/main/resources/application.yml et application-demo.yml : Actuator, Feign, Eureka.
- Backend/src/main/java/.../security/SecurityConfig.java : JWT HS256 réel, userId, mapping rôle, supervision.
- Backend/src/main/java/.../integration : UserClient, AccountDirectory, DirectoryConfig.
- Backend/src/main/java/.../service/VeterinaryService.java : contrôle du compte distant avant création/réservation hors demo.
- Backend/src/main/java/.../controller/VeterinaryController.java : résumés OpenAPI.
- Backend/src/test/... : tests JWT et Actuator.
- Backend/eureka-local et gateway-local : modules optionnels de laboratoire, jamais imposés au groupe.
- Backend/tests : contrat HTTP mock et instructions.
- Frontend/src/app/features/veterinary/services/api.ts : identité userId, normalisation ROLE, préfixe Gateway optionnel limité aux routes MS3.
- Guides et README.

Le design, les boutons, les entités, les règles de rendez-vous et le schéma SQL V4.2 sont conservés. Aucun compte réel, secret ou token réel ajouté.
