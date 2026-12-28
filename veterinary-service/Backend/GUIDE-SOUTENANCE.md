# Soutenance Web distribuée — PetConnect MS3 V5

## Présentation (30 secondes)
Mon microservice est Veterinary Service. Le propriétaire réserve un créneau; la secrétaire confirme, annule ou reporte; le vétérinaire consulte son planning et enregistre une consultation; l'administrateur gère les vétérinaires et les statistiques. Angular communique avec Spring Boot via API REST. MariaDB contient quatre entités. Le service peut être découvert par Eureka, routé via Gateway et consulter User Service par Feign.

## Chapitre 1 — Architectures distribuées
Monolithe : même unité de déploiement. N-tiers : couches ou tiers de présentation, logique métier et données. SOA : services métiers via contrats, fréquemment avec infrastructure de médiation. Microservices : petites unités autonomes par domaine, déployables indépendamment; réseau, latence et pannes partielles à gérer.
Chez MS3 : Angular, Controller, Service, Repository, DB. Comparer séparation logique des couches et séparation physique des services.
Question : pourquoi microservices ? Autonomie des équipes et déploiement indépendant, au prix de complexité distribuée.

## Chapitre 2 — REST
Client-serveur, stateless, ressources et URI, interface uniforme, représentation JSON. Cache et système en couches selon besoin. REST est un style d'architecture et non un protocole.
VeterinaryController.java : @RestController, @RequestMapping, @GetMapping, @PostMapping, @PutMapping, @PatchMapping, @DeleteMapping, @Valid.
GET /api/veterinaires; POST /api/veterinaires (admin); PUT /api/veterinaires/{id}; DELETE /api/veterinaires/{id}; PATCH /api/rendez-vous/{id}/confirmer.
GET lecture, POST création, PUT remplacement/modification complète, PATCH modification partielle, DELETE suppression. GET/PUT/DELETE sont définies comme idempotentes par HTTP, POST et PATCH ne sont pas garanties idempotentes.
Codes : 200 succès, 201 création, 204 succès sans corps, 400 invalide, 401 non authentifié, 403 interdit, 404 absent, 409 conflit, 503 service distant indisponible.
Swagger UI : http://localhost:8083/swagger-ui/index.html ; OpenAPI est le contrat, Swagger UI le visualise et permet Try it out.
Démontrer GET /api/veterinaires, puis POST /api/rendez-vous avec le créneau réel et l'identifiant animal, confirmer avec secrétaire. Vérifier 409 sur tentative de double réservation.

## Chapitre 3 — Migration vers microservices
Découper selon domaine métier : comptes, vétérinaire, adoption, animaux perdus. La base vétérinaire garde ses propres entités. Les identifiants des utilisateurs sont des références, pas des jointures vers la DB distante. Défis : communication, sécurité, pannes, cohérence distribuée.
VeterinaryService.java : logique métier, @Transactional, verrou pessimiste du vétérinaire, contrainte reservation_active_id unique. Une annulation libère le créneau futur, un report remet le RDV en attente. Pas de transaction distribuée avec User Service; Feign vérifie le compte avant l'enregistrement.
Question : pourquoi ne pas mettre toutes les données dans une seule base ? Couplage et dépendance au schéma des autres services.

## Chapitre 4 — Discovery Server
Eureka tient un registre dynamique des services. L'instance s'enregistre, renouvelle son bail par heartbeat; elle se désenregistre à l'arrêt propre, ou le registre peut l'évincer après expiration. La self-preservation protège contre des pannes réseau et peut retarder une éviction.
Découverte côté client : le consommateur récupère les instances, LoadBalancer en choisit une. Côté serveur : un intermédiaire (gateway) résout l'instance.
application.yml : spring.application.name=veterinary-service, eureka.client.service-url.defaultZone, healthcheck.enabled. Le profil XAMPP désactive Eureka.
Actuator expose health (UP), info (nom et version) et metrics (admin). Observabilité aide à détecter les incidents; ne pas exposer secrets et données internes. Test démonstration sur :8761 après démarrage du serveur commun. Tests health/metrics, enregistrement UP et heartbeat sur Eureka local réalisés; environnement commun à valider.

## Chapitre 5 — Gateway
Un point d'entrée pour le frontend, route vers les services, peut appliquer CORS et autres politiques communes. lb://veterinary-service résout les instances via LoadBalancer/discovery. Le préfixe /api/veterinary/** est réécrit en /api/**, évitant conflit avec User Service. Le backend vérifie toujours le JWT et les permissions.
Gateway local optionnel : gateway-local/src/main/resources/application.yml. Montrer la route et appeler GET http://localhost:8080/api/veterinary/veterinaires avec un JWT légitime. Gateway local testé avec JWT et découverte statique. Validation avec le Gateway de l'équipe à effectuer.

## Chapitre 6 — Communication synchrone
Feign envoie une requête HTTP et attend une réponse. Le fournisseur user-service expose GET /api/users/{id}, consommateur veterinary-service. UserClient.java : @FeignClient(name="user-service"), @GetMapping et @PathVariable. DirectoryConfig vérifie que les comptes existent, sont actifs et ont le rôle requis; timeout ou service indisponible -> 503; mauvais identifiant -> 400. Authorization Bearer est transmis par RequestInterceptor. Aucun URL/port fournisseur codé en dur.
Test réalisé avec serveur simulant le contrat réel, en mode non-demo et JWT HS256. Eureka et User Service réels à intégrer. L'authentification HS256 actuelle utilise userId et role; USER->OWNER, VETERINARIAN->VET. SECRETARY doit être ajouté par le groupe. La validation de l'identifiant/propriété de l'animal reste à intégrer auprès du service responsable.
Question : que se passe-t-il si User Service tombe ? La vérification distante échoue, MS3 refuse cette nouvelle opération avec 503 plutôt que créer un RDV non vérifié.

## Diagramme d'architecture cible
```mermaid
flowchart TD
 A[Angular commun] --> G[Gateway commun]
 G --> V[Veterinary Service]
 G --> U[User Service]
 V -->|Feign REST| U
 V --> D[(MariaDB MS3)]
 U --> D2[(DB utilisateurs)]
 E[Eureka] -. registre .-> V
 E -. registre .-> U
 E -. découverte .-> G
```

## Entités
```mermaid
erDiagram
 VETERINAIRE ||--o{ DISPONIBILITE : possède
 VETERINAIRE ||--o{ RENDEZ_VOUS : reçoit
 DISPONIBILITE ||--o{ RENDEZ_VOUS : historique
 DISPONIBILITE o|--o| RENDEZ_VOUS : reservation_active
 RENDEZ_VOUS ||--o| CONSULTATION : produit
```
Relations @ManyToOne, @OneToMany, @OneToOne. DTO Api.java et ApiMapper.java empêchent références circulaires et limitent la réponse. JpaRepository fournit CRUD et JPQL. BigDecimal pour prix.

## Séquence de réservation intégrée
```mermaid
sequenceDiagram
 participant P as Propriétaire
 participant A as Angular
 participant G as Gateway
 participant V as MS3
 participant U as User Service
 participant D as DB MS3
 P->>A: sélection créneau
 A->>G: POST /api/veterinary/rendez-vous + JWT
 G->>V: POST /api/rendez-vous + JWT
 V->>V: validation identité, rôle
 V->>U: Feign GET /api/users/{id}
 U-->>V: compte actif et rôle
 V->>D: verrou, créneau libre, sauvegarde
 D-->>V: rendez-vous EN_ATTENTE
 V-->>G: 201 + JSON
 G-->>A: 201 + JSON
```
En mode autonome les appels au User Service sont désactivés; les comptes fictifs sont uniquement à fins de test. La secrétaire confirme; le vétérinaire enregistre le soin, qui passe TERMINE.

## Démonstration devant le professeur
1. Démarrer XAMPP, puis START-WINDOWS.bat.
2. Montrer admin, créer profil et disponibilités; propriétaire réserve; secrétaire confirme; vétérinaire voit le RDV et son planning.
3. Swagger : GET annuaire, 201 POST réservation, 409 double réservation.
4. Actuator /health puis /metrics avec admin.
5. Si les services collectifs sont disponibles, montrer Eureka, Gateway, JWT commun et Feign.
6. Expliquer les limites honnêtement : aucun login réimplémenté, pas de notifications/avis, contrats de groupe et vraie base XAMPP à valider.

## Autres questions
Pourquoi Spring Security ? Authentifier et autoriser côté serveur, pas uniquement masquer boutons.
Pourquoi JWT ? Identité et rôle signés vérifiables, sans session de serveur. JWT doit être vérifié et expire; ne pas mettre secret dans Git.
Pourquoi OpenFeign ? Client déclaratif réduit le code HTTP; il reste synchrone et soumis aux pannes réseau.
Pourquoi Actuator ? Supervision, état et métriques.
Pourquoi DTO ? Contrat API, validation et limitation des données exposées.
Pourquoi supprimer un vétérinaire avec historique est interdit ? Préserver l'intégrité et l'historique médical.
