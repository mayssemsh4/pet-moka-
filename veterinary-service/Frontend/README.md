# PetConnect — Interface vétérinaire MS3 (V5)

Angular 19.2.15. Le backend doit écouter sur le port 8083 en développement. Depuis ce dossier :
```
npm ci
npm start
```
Le proxy des API est configuré dans proxy.conf.json. Compilation : `npm run build`.

En mode démo autonome, le sélecteur de comptes fictifs permet de tester les quatre espaces. Pour intégrer le module, importer les composants, services, modèles et routes de src/app/features/veterinary, pas le shell AppComponent. Le login est fourni par l'équipe user-service. Appeler disableDemo puis setCommonSession avec userId numérique, subject (email), role, accessToken et facultativement nom/prenom. Appeler clearCommonSession à la déconnexion. Appeler configureVeterinaryGateway('/api/veterinary') si le Gateway commun utilise ce préfixe. Adapter le routage Angular commun. La compatibilité des versions Angular et des claims JWT est à vérifier lors de l'intégration.
