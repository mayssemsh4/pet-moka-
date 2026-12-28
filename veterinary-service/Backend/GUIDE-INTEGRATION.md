# PetConnect MS3 V5 — intégration avec le groupe

## Contrat constaté (branche user-service, lecture seule)
- Service : `user-service`, port autonome 8081.
- GET /api/users/{id} (Long) et GET /api/users/me sont déclarés dans UserController.
- UserResponse : id, firstName, lastName, email, phone, address, role, enabled...
- JWT HS256 : sub = email, userId = identifiant numérique stable, role = chaîne unique.
- Enum actuel : USER, SHELTER, VETERINARIAN, ADMIN. Il manque SECRETARY. Le User Service actuel ne déclare pas la dépendance Eureka client.
- Aucun contrat de gestion des animaux n'a été identifié dans ce service. MS3 conserve animalId et nomAnimal comme références et ne prétend pas vérifier leur propriété à distance.

## À convenir avec le groupe (ne pas modifier les branches des autres)
1. Faire ajouter SECRETARY au User Service, sans permettre l'auto-attribution de rôles privilégiés. Les rôles USER et VETERINARIAN sont convertis par MS3 en OWNER et VET, respectivement.
2. Faire enregistrer user-service dans le Discovery Server du groupe. Vérifier son état UP et sa résolution par nom.
3. Configurer le même secret HS256 (au moins 32 octets, variable PETCONNECT_JWT_SECRET côté MS3, valeur correspondant à jwt.secret côté User Service). Ne jamais partager ce secret dans Git. Ce mode correspond au contrat actuel; une migration commune vers une signature asymétrique avec issuer et JWKS est préférable pour un déploiement réel.
4. Associer Veterinaire.compteId au userId numérique (en chaîne) de son compte VETERINARIAN. Les anciens identifiants démo vet1/owner1 sont distincts des comptes réels. Ne pas convertir les données historiques sans table de correspondance validée.
5. Le Gateway commun doit router /api/veterinary/** vers lb://veterinary-service et réécrire vers /api/**. Ce préfixe évite les collisions avec /api/admin du User Service. Conserver le header Authorization; ne pas mettre de token dans l'URL. Configurer CORS avec l'origine réelle du frontend.
6. Dans le frontend commun, importer le module src/app/features/veterinary (pas le shell de démonstration). Désactiver demo puis appeler setCommonSession avec userId, subject (email), role, accessToken, nom/prenom facultatifs. Appeler configureVeterinaryGateway('/api/veterinary') et clearCommonSession à la déconnexion. Prévoir le guard du login commun; ne pas activer le sélecteur autonome.
7. Démarrer les services et tester sur des bases isolées avant d'utiliser des données réelles.

## Lancement
### Autonome XAMPP
Conserver l'ancien START-WINDOWS.bat et sa configuration DB. Les sources utilisent le profil demo,standalone,xampp et EUREKA_ENABLED=false. Le correctif exécutable ne nécessite pas Eureka/Feign.

### Intégré
Depuis Backend, avec une base de développement ou test:
- DB_URL (URL JDBC), DB_USER, DB_PASSWORD, PETCONNECT_JWT_SECRET
- EUREKA_URL=http://localhost:8761/eureka/ et EUREKA_ENABLED=true
- Ne PAS activer demo, standalone ou xampp en mode intégré.
- mvn spring-boot:run (Java 17+, Maven 3.9). Maven compile pour Java 17.
- Eureka : http://localhost:8761 ; Swagger direct : http://localhost:8083/swagger-ui/index.html
- Actuator : /actuator/health public (statut seul); /actuator/info et /actuator/metrics réservés à ADMIN. Les autres endpoints management sont non exposés.

### Modules de laboratoire optionnels
Le dossier eureka-local contient le Discovery Server déjà présent dans les sources initiales, aligné Java 17. gateway-local contient une application Gateway réactive séparée. Lancer chacun avec mvn spring-boot:run dans son dossier uniquement si le groupe n'a pas de serveur commun. Sinon reprendre seulement la route dans le gateway commun et ne pas déployer les modules locaux.
Pour une démonstration Eureka en mode demo sans profil xampp, lancer le service avec EUREKA_ENABLED=true (profil demo désactive par défaut). Ne pas utiliser demo en production.
Gateway local : http://localhost:8080/api/veterinary/veterinaires (avec JWT). Pour la documentation Swagger, utiliser directement MS3.
Le Gateway ne remplace pas le contrôle d'autorisation du MS3.

## Vérifications de groupe indispensables
- Eureka : enregistrement, UP, renouvellement du bail (heartbeat), arrêt propre et retrait, puis expiration/éviction d'une instance arrêtée brutalement selon les délais configurés (la self-preservation peut retarder le retrait).
- Gateway : route GET, POST, PATCH, CORS, JWT valide et invalide, 401/403, absence de route vers actuator.
- Feign : user-service réel, GET /api/users/{id}, utilisateur inaccessible/inactif, réponse 404, timeout, 503 sans réservation enregistrée.
- Vérifier la correspondance des rôles, le déploiement et les versions de Spring Cloud, la gestion des identifiants stables et les autorisations.
- Vérifier sur XAMPP réel, après sauvegarde. Les tests ici utilisent H2 mode MySQL.

## Publication exclusivement dans veterinary-service
Ce dossier est une livraison locale. Aucune opération GitHub d'écriture n'a été exécutée.
Si le clone existe déjà, vérifier git status -sb et git branch --show-current. Copier les fichiers des dossiers Backend et Frontend sur les mêmes dossiers du clone. Ne pas remplacer la racine du dépôt, ne pas effacer les autres dossiers. Vérifier git diff --stat, git add -- Backend Frontend, git diff --cached --stat. Commit avec votre identité Git locale. Faire le push seulement après vérification et accord :
`git push origin HEAD:refs/heads/veterinary-service`
Si la permission 403 persiste, demander au responsable du dépôt d'accorder les droits. Ne pas utiliser --force.
