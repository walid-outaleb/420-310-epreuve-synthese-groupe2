# 420-310-epreuve-synthese-groupe2
Répartition du projet API RPG pour quatre personnes

Les membres sont désignés par A, B, C et D. Chaque tâche comprend les règles métier, les routes API nécessaires, la gestion des erreurs, les tests et la documentation correspondante.

**1. Répartition par sprint**

Les quatre sprints ci-dessous représentent un ordre de réalisation proposé. Leur durée doit être adaptée à l’échéance du cours.

| Étape | walid | walid | Akli | Akli |
|---|---|---|---|---|
| **Sprint 1 — Préparer une partie** | Création des joueurs et des héros : nom, unicité, caractéristiques et espèces. | Classes, calcul des PV et de la magie, équipement initial et restrictions par classe. | Création, entrée et sortie des lobbys, sélection des héros, limite de quatre joueurs et lancement de la partie. | Mise en place du dépôt, vérifications automatiques et structure du stockage en mémoire. Consultation de l’état des parties. |
| **Sprint 2 — Jouer un premier combat** | Bestiaire, création des créatures et comportements automatiques du Gobelin, de l’Orc et du Troll. | Rencontres disponibles, démarrage du combat, initiative, rounds, participant actif et fin du tour. | Attaques, cibles valides, dégâts, critiques, défense et vérification de la fin du combat. | Inventaire, armes, armures, calcul de la CA, potions et changement d’arme. Intégration de ces actions au combat. |
| **Sprint 3 — Compléter l’aventure** | Sorts du Mage et du Clerc : coûts, cibles, dégâts, soins et Bénédiction. | Expérience, répartition des XP, niveaux jusqu’à 5 et augmentation des PV maximum. | Récompenses, attribution des objets, repos et interdiction de rejouer une rencontre remportée. Fin de partie lorsque tous les héros sont vaincus. | Effets temporaires : poison, étourdissement et expiration des bonus de défense. Journal des événements et consultation par API. |
| **Sprint 4 — Étendre et livrer** | Première User Story originale et ses tests. | Deuxième User Story originale et ses tests. | Troisième User Story originale et ses tests. | Tests du parcours complet, vérification de la conservation de l’état entre appels et préparation de la version finale. |

Pendant le sprint 4, A, B et C participent également aux corrections et aux tests d’intégration. D révise les extensions et contribue à leur intégration. On ajuste la charge selon les estimations, car le nombre de tâches ne reflète pas leur difficulté.

**2. Décisions à prendre ensemble avant de coder**

- Définir les principaux concepts et leurs responsabilités : héros, inventaire, partie, rencontre, combat, action et effet.
- Convenir des routes API, des formats JSON et des réponses d’erreur.
- Définir une façon commune de lancer les dés, avec des résultats contrôlables dans les tests.
- Convenir des interfaces du stockage en mémoire et du bestiaire. Chaque membre implémente ensuite les besoins de ses fonctionnalités.
- Préparer les questions au client sur les règles ambiguës, par exemple les égalités d’initiative ou le cumul des effets.

Le serveur applique les règles. Une route permet d’attaquer ou de lancer un sort; elle ne permet pas au client de fixer librement les PV d’une cible.

**3. Transformer la répartition en issues GitHub**

Epic commun : « Permettre à un groupe de vivre une aventure RPG au tour par tour par API ».

Chaque cellule du tableau regroupe plusieurs tâches. Il faut la découper en issues d’environ quelques heures à deux jours, avec **une seule personne responsable par issue**.

Exemple de User Story :

> En tant que joueur, je veux créer un héros afin de pouvoir le sélectionner pour une aventure.

Critères d’acceptation :

- Le nom contient de 2 à 30 caractères, uniquement des lettres et des espaces, sans espace au début ou à la fin.
- Un nom déjà utilisé est refusé.
- Les caractéristiques choisies sont comprises entre 3 et 18 avant les ajustements d’espèce et ne dépassent jamais 20.
- Le héros commence au niveau 1, avec 0 XP et ses PV et points de magie au maximum.

Tâches associées :

| Tâche | Responsable initial |
|---|---|
| Valider le nom et son unicité | A |
| Appliquer les caractéristiques et les bonus d’espèce | A |
| Calculer les statistiques initiales selon la classe | B |
| Exposer la création par API et tester les réponses | A |
| Réviser l’ensemble et vérifier les critères | C |

Chaque issue reçoit une description, des critères d’acceptation, une estimation, ses dépendances, un label et un milestone de sprint.

Tableau Kanban : **À faire → En cours → En revue → Terminé**.

**4. Collaboration Git conforme au PowerPoint**

1. Conserver `main` stable et utiliser `develop` pour intégrer le travail.
2. Créer une branche courte par tâche depuis `develop`, par exemple `feature/12-creation-heros`. Remplacer 12 par le véritable numéro de l’issue.
3. Faire de petits commits : `feat(heros): ajoute la validation du nom`, `test(combat): couvre les coups critiques`.
4. Mettre sa branche à jour avec `develop` avant la revue. Ne jamais faire de rebase sur `main`, `develop` ou une branche partagée.
5. Ouvrir une PR vers `develop`, avec le besoin, les changements, les étapes de test et le lien vers l’issue.
6. Obtenir au moins une approbation d’un autre membre et des vérifications réussies avant la fusion. Privilégier le squash pour les PR de fonctionnalités.
7. Préparer une branche `release/*` pour la livraison, puis intégrer la version dans `main` et `develop` et poser un tag.

Le mot-clé `Closes #12` ferme automatiquement l’issue lorsque les conditions de fusion vers la branche par défaut sont remplies. Ne pas supposer qu’une fusion vers `develop` la fermera si la branche par défaut est `main`.

Rotation proposée des réviseurs :

| Sprint | PR de A | PR de B | PR de C | PR de D |
|---|---|---|---|---|
| 1 et 3 | B révise | C révise | D révise | A révise |
| 2 et 4 | C révise | D révise | A révise | B révise |

**5. Trois User Stories originales**

Pistes à présenter au client avant leur développement :

- **A : bouclier temporaire**, qui absorbe des dégâts avant de diminuer les PV.
- **B : fuite d’un combat**, avec des conditions de réussite et des conséquences sur la partie.
- **C : boss à plusieurs phases**, dont le comportement change selon ses PV.

Ce sont des propositions, pas des exigences du PDF. L’équipe doit préciser les règles, les interactions et les critères d’acceptation avec le client. Leur charge totale visée est d’environ neuf heures, conformément au projet; réduire leur portée si les estimations dépassent ce budget.

**6. Quand une tâche est-elle terminée?**

Une tâche est terminée lorsque ses critères d’acceptation sont satisfaits, ses tests passent, la PR est approuvée, la documentation est à jour et la fonctionnalité a été vérifiée dans la version intégrée.

Au début de chaque sprint, l’équipe estime et répartit les issues. Un point quotidien de 15 minutes sert à signaler l’avancement et les blocages. Chaque sprint se termine par une démonstration et une rétrospective.

Chaque membre doit pouvoir expliquer l’architecture générale et les interactions entre les modules. La réflexion individuelle reste le travail de chacun.

**7. Démarrer et tester l'API**

Prérequis : JDK 25 et Maven. Depuis la racine du projet :

```bash
mvn test       # compile le projet et exécute les tests automatisés
mvn exec:java  # démarre l'API sur http://localhost:8080
```

Le stockage est en mémoire : les données disparaissent lorsque le serveur s'arrête.
Les exemples de requêtes sont dans `requests.http`.

Pour créer un compte joueur, envoyer `POST /players` avec un corps JSON
contenant `pseudonym`, `email` et `password` (voir section 12). La réponse
`201 Created` contient son adresse dans l'en-tête `Location` et les champs
`id`, `pseudonym` et `email`. La consultation par `GET /players/{id}` exige un jeton Bearer (section 13)
et retourne `id`, `pseudonym` et `email` au propriétaire (section 14). Un identifiant mal formé
retourne `400`, un autre compte existant `403` et un joueur inconnu `404`.

**8. Héros : création (H1)**

`POST /heroes` avec un jeton Bearer valide et `Content-Type: application/json`.
Le héros appartient au joueur authentifié.

```json
{
  "name": "Thorin",
  "species": "DWARF",
  "heroClass": "WARRIOR",
  "abilities": {
    "strength": 15, "dexterity": 12, "constitution": 14,
    "intelligence": 8, "wisdom": 10, "charisma": 10
  }
}
```

- Espèces : `HUMAN` (+1 partout), `ELF` (+2 DEX, +1 INT), `DWARF` (+1 FOR, +2 CON), `ORC` (+2 FOR, +1 CON, -1 INT).
- Classes : `WARRIOR` (PV de base 12, épée longue et cotte de mailles) et `RANGER` (PV de base 10, arc et armure de cuir).
- Caractéristiques choisies entre 3 et 18, bonus d'espèce ajoutés, plafond 20, modificateur = `floor((score - 10) / 2)`.
- PV maximum = PV de base + modificateur de constitution (minimum 1). Le héros commence au niveau 1, 0 XP, PV au maximum.
- L'équipement de départ est équipé et compte dans l'inventaire (maximum 10 objets, doublons permis).
- Le nom compte 2 à 30 lettres ou espaces (accents permis), sans espace au début ni à la fin, unique sans tenir compte de la casse pour tous les joueurs.

Réponse `201 Created` avec `Location: /heroes/{heroId}` et la fiche du héros.

Erreurs `{"error":"...","description":"..."}` :

- `400 INVALID_REQUEST` : JSON invalide, champ manquant, type invalide, espèce ou classe inconnue.
- `401` : jeton absent ou invalide.
- `409 HERO_NAME_TAKEN` : nom déjà utilisé.
- `422 INVALID_HERO_NAME` : nom invalide.
- `422 INVALID_ABILITY_SCORE` : caractéristique hors de 3 à 18.

**9. Héros : liste (H2)**

`GET /heroes` retourne `200 OK` et un tableau `[{id, name, species, heroClass, level}]`
des héros du joueur authentifié, du plus ancien au plus récent (`[]` s'il n'en a pas).

**10. Héros : fiche (H3)**

`GET /heroes/{heroId}` retourne `200 OK` et la fiche :
`id`, `playerId`, `name`, `species`, `heroClass`, `level`, `experience`,
`abilities` (`strength`, `dexterity`, `constitution`, `intelligence`, `wisdom`, `charisma`,
chacune `{score, modifier}`), `hitPoints {current, max}`, `weapon {id, name}` ou `null`,
`armor {id, name}` ou `null` et `inventory [{id, name}]`.

- `403 FORBIDDEN` : le héros appartient à un autre joueur.
- `404 HERO_NOT_FOUND` : héros inconnu ou identifiant mal formé.

**10 bis. Héros : ajouter à l'inventaire (H10)**

`POST /heroes/{heroId}/inventory` avec `{"equipmentId": "healing-potion"}` ajoute un équipement du
catalogue à la fin de l'inventaire (maximum 10 objets, doublons permis) et retourne `201 Created` avec la fiche.

- `400 INVALID_REQUEST` : corps invalide ou `equipmentId` manquant.
- `403 FORBIDDEN` : héros d'un autre joueur.
- `404 HERO_NOT_FOUND` / `404 EQUIPMENT_NOT_FOUND`.
- `409 INVENTORY_FULL` : l'inventaire contient déjà 10 objets.

**10 ter. Héros : équiper et retirer (H7, H8)**

- `PUT /heroes/{heroId}/weapon` et `PUT /heroes/{heroId}/armor` avec `{"equipmentId": "axe"}` équipent un objet déjà dans l'inventaire et retournent `200 OK` avec la fiche. L'objet reste dans l'inventaire.
- `DELETE /heroes/{heroId}/weapon` et `DELETE /heroes/{heroId}/armor` retirent l'objet équipé (idempotent, `200 OK` avec la fiche, l'objet reste dans l'inventaire).
- Armes du Guerrier : épée longue, hache, masse, dague, bâton ; armures : cuir, cotte de mailles. Armes du Rôdeur : arc, dague, épée longue ; armure : cuir.

Erreurs : `400 INVALID_REQUEST`, `403 FORBIDDEN`, `404 HERO_NOT_FOUND`, `404 EQUIPMENT_NOT_FOUND`,
`409 ITEM_NOT_IN_INVENTORY` (objet absent de l'inventaire), `422 EQUIPMENT_NOT_ALLOWED` (interdit pour la classe ou mauvais type).

**10 quater. Héros : utiliser une potion (H6)**

`POST /heroes/{heroId}/item-uses` avec `{"equipmentId": "healing-potion"}` consomme une potion de
l'inventaire et soigne `2d4 + 2` points de vie, sans dépasser le maximum. Réponse `200 OK` :
`{"equipmentId", "healed", "hitPoints": {"current", "max"}}` où `healed` est le nombre de PV réellement rendus.
Les dés passent par le port `Dice` (implémentation aléatoire `RandomDice`, remplaçable dans les tests).

Erreurs : `400 INVALID_REQUEST`, `403 FORBIDDEN`, `404 HERO_NOT_FOUND`, `404 EQUIPMENT_NOT_FOUND`,
`409 HERO_OUT_OF_COMBAT` (0 PV), `409 ITEM_NOT_IN_INVENTORY`, `422 ITEM_NOT_USABLE` (l'objet n'est pas une potion).

**10 quinquies. Progression des héros (H4)**

Le domaine attribue 300 XP pour chaque élimination validée par les règles du jeu.
Les seuils de niveau sont 0, 300, 900, 2700 et 6500 XP. Au-delà du niveau 5,
l'expérience continue de s'accumuler. À chaque niveau gagné, les PV maximaux
et actuels augmentent ensemble, selon la classe et la Constitution finale,
avec un minimum de 1 PV. La fiche et la liste utilisent les valeurs courantes.

Il n'existe aucune route publique permettant d'attribuer de l'expérience.
Cette règle est raccordée à H9 : `AttackUseCase` attribue l'expérience à chaque élimination (section 10 sexies).

**10 sexies. Attaquer un héros (H9) et fin de partie (P2)**

`POST /heroes/{heroId}/attacks` avec `{"targetHeroId": "..."}` ; `heroId` est l'attaquant et il appartient au joueur connecté.
C'est chacun pour soi : il n'y a pas de tour, et tout autre héros de la même partie en cours est une cible valide.

- Jet d'attaque = `1d20` + modificateur de la caractéristique de l'arme + 2 (maîtrise, fixe à tous les niveaux). Sans arme : poings, `1d4` + modificateur de Force.
- Classe d'armure de la cible : 10 + modificateur de Dextérité sans armure, 11 + ce modificateur avec le cuir, 16 avec les mailles.
- L'attaque touche si le jet total est supérieur ou égal à la classe d'armure. Un 1 rate toujours (`CRITICAL_MISS`), un 20 touche toujours (`CRITICAL_HIT`, nombre de dés doublé, pas le bonus).
- Dégâts : dé de l'arme + même modificateur (jamais négatifs). Les points de vie de la cible ne descendent pas sous 0 ; à 0 elle est éliminée.
- Une élimination donne 300 points d'expérience (H4) et une potion de soin dans l'inventaire de l'attaquant, perdue si l'inventaire contient déjà 10 objets.
- Quand il ne reste qu'un héros debout, la partie passe à `FINISHED`, ce héros est le gagnant, tous les héros de la partie récupèrent tous leurs points de vie (ils gardent expérience et niveau), le lobby est fermé et les héros peuvent être sélectionnés dans un autre lobby. Plus aucune attaque n'est possible dans une partie terminée.
- Les dés passent par le port `Dice` ; `GET /games/{gameId}` lit toujours le niveau et les points de vie actuels des héros.

Réponse `200 OK` : `attackerId`, `targetId`, `roll`, `attackTotal`, `targetArmorClass`, `outcome` (`HIT`, `MISS`, `CRITICAL_HIT`, `CRITICAL_MISS`), `damage` (0 si raté), `targetHitPoints {current, max}` (au moment de l'attaque), `targetDefeated`, `experienceGained`, `itemGained` (`{id, name}` ou `null`) et `gameState` (`IN_PROGRESS` ou `FINISHED`).

Erreurs : `400 INVALID_REQUEST`, `403 FORBIDDEN`, `404 HERO_NOT_FOUND`, `404 TARGET_NOT_FOUND`,
`409 HERO_NOT_IN_GAME`, `409 TARGET_NOT_IN_SAME_GAME`, `409 HERO_OUT_OF_COMBAT` (attaquant à 0 PV),
`409 TARGET_OUT_OF_COMBAT` (cible à 0 PV), `422 INVALID_TARGET` (le héros s'attaque lui-même).

**11. Héros et lobbys**

Le module `lobby` accède aux héros par le port `HeroGateway` (adaptateur `RegisteredHeroGateway`)
et le module `game` par son propre `HeroGateway` (adaptateur `HeroModuleGateway`) ; les deux
s'appuient sur le même `HeroRepository` dans `ApplicationContext`. Le module `hero` lit le
catalogue d'équipement par le port `EquipmentGateway`.

**12. Créer un compte joueur (J1)**

Envoyer `POST /players` avec `Content-Type: application/json` :

```json
{
  "pseudonym": "joueur_1",
  "email": "joueur1@example.test",
  "password": "example-password"
}
```

La réponse `201 Created` contient `Location: /players/{id}` et les champs
`id`, `pseudonym` et `email` (jamais le mot de passe ni son hachage).
Le pseudonyme comporte 3 à 20 lettres, chiffres ou caractères `_`. Le courriel
doit avoir une syntaxe valide ; le pseudonyme et le courriel sont uniques
sans tenir compte de la casse. Le mot de passe contient au moins huit caractères.

Les erreurs ont le format `{"error":"...","description":"..."}` :

- `400 INVALID_REQUEST` : champ manquant, type invalide, pseudonyme ou courriel invalide.
- `409 PSEUDONYM_TAKEN` : pseudonyme déjà utilisé.
- `409 EMAIL_TAKEN` : courriel déjà utilisé.
- `422 PASSWORD_TOO_SHORT` : mot de passe trop court.

Le domaine dépend du port `PasswordHasher`. L'implémentation d'infrastructure
utilise Argon2id via `de.mkammerer:argon2-jvm:2.12`, avec sel aléatoire et
les paramètres 19 Mio, 2 itérations, 1 degré de parallélisme (référence OWASP :
https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html).
Le dépôt en mémoire ne conserve que le hachage du mot de passe. Maven doit
pouvoir télécharger cette nouvelle dépendance lors du premier build.

Le joueur crée et consulte ses héros avec son jeton Bearer.
L'authentification Bearer est décrite à la section 13 et la consultation du
profil à la section 14. Ne pas exposer l'API sans transport sécurisé.

**13. Se connecter (J2)**

Après la création du compte, envoyer `POST /sessions` :

```json
{
  "email": "joueur1@example.test",
  "password": "example-password"
}
```

La réponse `201 Created` contient `{"playerId":"...","token":"..."}`.
Utiliser le jeton dans l'en-tête HTTP `Authorization: Bearer <jeton>` lors
de chaque requête protégée. Seuls `POST /players` et `POST /sessions`
sont publics. L'ancien en-tête `Player` n'est plus accepté pour identifier
un joueur ; le lobby utilise désormais l'identité authentifiée et le
pseudonyme réellement enregistré.

- `400 INVALID_REQUEST` : champ manquant ou JSON invalide.
- `401 INVALID_CREDENTIALS` : courriel inconnu ou mot de passe incorrect.
  Le courriel est comparé sans tenir compte de la casse.
- `401 NOT_AUTHENTICATED` : absence de jeton Bearer valide.
- `403 FORBIDDEN` : tentative d'accès au compte d'un autre joueur.

La vérification du mot de passe utilise le port `PasswordHasher` et Argon2id.
Les jetons opaques sont générés aléatoirement, puis leurs empreintes sont
conservées en mémoire associées aux identifiants. Les sessions disparaissent
au redémarrage ; expiration et déconnexion sont hors portée de J2.
Pour les tests locaux, utiliser les comptes fictifs de `requests.http`.
Le serveur écoute par défaut sur l'interface locale. Ne pas commiter de jetons réels.
Ne jamais transmettre de vrais mots de passe ou de jetons hors d'une connexion
sécurisée. Un environnement public nécessite HTTPS, une limite de tentatives
et une politique de durée de vie de session.

**14. Consulter son profil (J3)**

Après connexion, envoyer `GET /players/{playerId}` avec l'en-tête
`Authorization: Bearer <jeton>`. Le propriétaire reçoit `200 OK` et uniquement
les champs `id`, `pseudonym` et `email`. Le mot de passe et son hachage
ne sont jamais renvoyés. La réponse n'est pas mise en cache (`Cache-Control: no-store`).

- `400 INVALID_REQUEST` : identifiant mal formé.
- `401 NOT_AUTHENTICATED` : jeton absent ou invalide.
- `403 FORBIDDEN` : compte existant appartenant à un autre joueur.
- `404 PLAYER_NOT_FOUND` : compte inexistant.

**15. Rejoindre un lobby (L3)**

Envoyer `POST /lobbies/{lobbyId}/players` sans corps, avec l'en-tête
`Authorization: Bearer <jeton>` : c'est le joueur connecté qui rejoint.
La réponse `201 Created` contient `Location: /lobbies/{lobbyId}/players/{playerId}`
et la représentation du lobby à jour.

- `401 NOT_AUTHENTICATED` : jeton absent ou invalide.
- `404 LOBBY_NOT_FOUND` : lobby inexistant.
- `409 LOBBY_FULL` : le lobby compte déjà quatre joueurs.
- `409 ALREADY_MEMBER` : le joueur est déjà membre de ce lobby.
- `409 ALREADY_IN_LOBBY` : le joueur est membre d'un autre lobby ouvert.
- `409 GAME_ALREADY_STARTED` : la partie est déjà lancée.

**16. Catalogue d'équipement (E1, E2)**

Le module `equipment` fournit un catalogue fixe de neuf objets du jeu, enregistré en mémoire. `GET /equipment` retourne le catalogue et `GET /equipment/{equipmentId}` retourne la fiche de l'objet. Les deux routes nécessitent un jeton Bearer. Un objet inconnu retourne `404 EQUIPMENT_NOT_FOUND`; sans jeton valide, `401 NOT_AUTHENTICATED`. Le catalogue n'est pas modifiable par les joueurs.

Les exemples de requêtes figurent dans `requests.http`. Les autres fonctionnalités des héros seront adaptées au catalogue dans les lots suivants.

**17. Remise**

Stories livrées dans `main`, avec leur route ou leur module. Les routes protégées exigent un jeton Bearer obtenu avec `POST /sessions`.

| Story | Fonctionnalité | Route ou module |
|---|---|---|
| J1 | Créer un compte joueur | `POST /players`, module `player` |
| J2 | Se connecter | `POST /sessions`, module `session` |
| J3 | Consulter son profil | `GET /players/{id}`, module `player` |
| L1 | Créer un lobby | `POST /lobbies`, module `lobby` |
| L2 | Lister et consulter les lobbys | `GET /lobbies`, `GET /lobbies/{lobbyId}` |
| L3 | Rejoindre un lobby | `POST /lobbies/{lobbyId}/players` |
| L4 | Quitter un lobby | `DELETE /lobbies/{lobbyId}` |
| L5 | Sélectionner un héros | `PUT /lobbies/{lobbyId}/players/{playerId}/hero` |
| L6 | Lancer la partie et la consulter | `POST /lobbies/{lobbyId}/game`, `GET /games/{gameId}`, module `game` |
| H1 | Créer un héros | `POST /heroes`, module `hero` |
| H2 | Lister ses héros | `GET /heroes` |
| H3 | Consulter un héros | `GET /heroes/{heroId}` |
| H4 | Expérience et progression | 300 XP par élimination, attribués par `AttackUseCase` (aucune route dédiée) |
| H6 | Utiliser une potion | `POST /heroes/{heroId}/item-uses` |
| H7 | Équiper une arme ou une armure | `PUT /heroes/{heroId}/weapon`, `PUT /heroes/{heroId}/armor` |
| H8 | Retirer une arme ou une armure | `DELETE /heroes/{heroId}/weapon`, `DELETE /heroes/{heroId}/armor` |
| H9 | Attaquer un héros | `POST /heroes/{heroId}/attacks`, `AttackUseCase` |
| H10 | Ajouter à l'inventaire | `POST /heroes/{heroId}/inventory` |
| E1 | Catalogue d'équipement | `GET /equipment`, module `equipment` |
| E2 | Fiche d'un équipement | `GET /equipment/{equipmentId}` |
| P1 | Lancer une partie | `POST /lobbies/{lobbyId}/game`, `game/api/LobbyGameResource.java`, `StartGameUseCase` |
| P2 | Fin de partie | `FinishGameUseCase`, déclenché par `AttackUseCase` au dernier héros debout |
| P3 | Au moins deux joueurs pour lancer une partie | `POST /lobbies/{lobbyId}/game` (`game/api/LobbyGameResource.java`, `StartGameUseCase`), erreur `NOT_ENOUGH_PLAYERS` |

Démarrage : `mvn exec:java` (port 8080, ou la variable d'environnement `PORT`). Tests : `mvn clean test`.
