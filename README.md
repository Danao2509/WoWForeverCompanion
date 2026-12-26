# WoW Forever Companion — prototype 0.1.0

Première base Android Kotlin + Jetpack Compose, indépendante d'AstroGuide. La première cible est WoW Forever EU, recherche par prénom + nom. Aucun BattleTag, aucune connexion de compte joueur.

## État de cette version

- Interface Android : fiche personnage, armurerie 19 emplacements, statistiques, métiers/spécialisations.
- Profil de démonstration prérempli : **Elonye Holylight**, EU, Prêtre, niveau 33.
- Les informations non vérifiées (race, faction, guilde, équipement, statistiques, professions, talents, portrait) sont explicitement marquées « à récupérer » : elles ne sont pas inventées.
- Backend Node.js fourni : obtention du jeton Blizzard côté serveur, appels au profil Forever et aux sous-routes, cache de 5 minutes et remontée des sous-routes indisponibles.
- Workflow GitHub Actions pour compiler et publier l'APK debug en artefact.

## Structure

- `app/` : application Android Kotlin / Compose.
- `backend/` : service privé qui conserve le secret Blizzard hors de l'APK.
- `.github/workflows/android.yml` : compilation APK automatisée.

## Démarrer le backend

1. Créer un client API sur https://develop.battle.net/.
2. Copier `backend/.env.example` vers `backend/.env` et renseigner les identifiants. Ne jamais committer `.env`.
3. Dans `backend/`, lancer `npm install`, puis définir les variables d'environnement et lancer `npm start`.
4. Tester `GET /health`, puis `GET /api/character?first=Elonye&surname=Holylight&region=eu`.

Le backend appelle `profile-forever-eu`. Les profils Forever peuvent ne pas être visibles tant que le personnage n'a pas atteint le niveau 10 et quitté le jeu. Les données dépendent de la disponibilité de l'API Blizzard, qui n'est pas encore documentée officiellement et peut évoluer.

## Construire l'APK

Ouvrir le dossier dans Android Studio (JDK 17, Android SDK 35), synchroniser Gradle puis lancer `:app:assembleDebug`. Le workflow GitHub Actions effectue cette compilation après push sur `main`/`master` ou lancement manuel.

## À faire ensuite

1. Connecter l'écran Compose au backend déployé et transformer le JSON Blizzard en modèles Kotlin.
2. Afficher l'avatar / rendu 3D de `character-media` et les vraies icônes d'objets.
3. Dessiner les statistiques et l'arbre de talents depuis les réponses réelles.
4. Ajouter états de chargement, erreur 404, cache et bouton actualiser.
5. Tester avec Elonye Holylight puis valider les données exactes.

La première maquette n'est pas encore un APK fonctionnel connecté à Blizzard : l'URL du backend et les identifiants API doivent être configurés avant l'intégration live.


## Déployer l'API Blizzard Forever

1. Créer une application API sur le portail développeur Blizzard et récupérer son Client ID et son Client Secret.
2. Déployer ce dépôt sur Render en utilisant le fichier `render.yaml` à la racine.
3. Renseigner `BLIZZARD_CLIENT_ID` et `BLIZZARD_CLIENT_SECRET` dans les variables d'environnement du service Render.
4. Vérifier `https://<ton-service>.onrender.com/health`.
5. Dans Android Studio, définir la propriété Gradle `WOW_API_BASE_URL=https://<ton-service>.onrender.com` pour intégrer l'adresse du serveur dans l'APK.

Les secrets Blizzard ne doivent jamais être placés dans l'application Android. L'API Forever peut ne pas exposer tous les sous-endpoints ou médias pour chaque personnage ; l'application affiche uniquement les données effectivement retournées.


## Companion tabs
The Armory, Stats and Professions tabs now request live Forever character data from the configured backend. Missing fields are shown as unavailable rather than fabricated.
