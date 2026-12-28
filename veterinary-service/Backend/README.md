# PetConnect — MS3 Veterinary Service (V5)

Spring Boot 3.4.5, Java 17, JPA/Hibernate, MariaDB/MySQL et OpenAPI. Le service utilise le port 8083 et peut s'enregistrer auprès d'Eureka.

- Propriétaire : annuaire, filtres dynamiques, réservation, report, annulation, historique médical.
- Secrétaire : gestion des créneaux et des rendez-vous, confirmation, transmission du planning.
- Vétérinaire : tableau de bord, planning, consultations à venir et terminées.
- Administrateur : statistiques et CRUD des vétérinaires.
- Un nouveau profil peut recevoir un planning initial configurable par le secrétariat.

## Démarrage en développement

Créer une base dédiée (voir database/init.sql), configurer DB_URL, DB_USER, DB_PASSWORD et EUREKA_URL selon l'environnement. Pour la démonstration autonome uniquement, définir SPRING_PROFILES_ACTIVE=demo,standalone et EUREKA_ENABLED=false. Lancer `mvn spring-boot:run`. Pour la base MariaDB XAMPP existante compatible avec l'ancienne version, le profil xampp applique la migration additive. Ne jamais utiliser les comptes fictifs en production.

Swagger : http://localhost:8083/swagger-ui/index.html.

## Intégration avec le groupe

Ne pas activer les profils demo et standalone dans le mode intégré. Configurer PETCONNECT_JWT_SECRET avec le secret HS256 commun hors Git. Le service attend userId numérique et role (contrat réel User Service). Les liens compteId utilisent userId en chaîne. Vérifier GUIDE-INTEGRATION.md pour les dépendances et rôles communs. Le frontend se trouve dans ../Frontend. Il n'y a pas de page login MS3.

## Tests

Tests JUnit : `mvn test`. Tests HTTP et navigateur complémentaires dans tests/ ; ils nécessitent des services de démonstration et bases de test isolés, et certains utilisent un scénario de migration V4.1. Les tests manuels de l'environnement intégré sont à effectuer avec les autres microservices.

## Nouveautés V5
Actuator sécurisé, OpenFeign UserClient, configuration Gateway optionnelle et JWT compatible avec le contrat User Service actuel. Voir GUIDE-SOUTENANCE.md, GUIDE-INTEGRATION.md et RAPPORT-TESTS.md.
