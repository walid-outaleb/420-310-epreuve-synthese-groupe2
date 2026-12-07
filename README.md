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

**8. Caractéristiques et espèces des héros**

Le module `hero/domain` distingue les valeurs choisies (entre 3 et 18 inclus)
des valeurs finales après les ajustements d'espèce. Les six caractéristiques
sont la Force, la Dextérité, la Constitution, l'Intelligence, la Sagesse et le
Charisme.

| Espèce | Ajustements |
|---|---|
| Humain | +1 aux six caractéristiques |
| Elfe | +2 Dextérité, +1 Intelligence |
| Nain | +2 Constitution, +1 Force |
| Orc | +2 Force, +1 Constitution, -1 Intelligence |

Une valeur finale supérieure à 20 est refusée. Le modificateur se calcule avec
`Math.floorDiv(valeur - 10, 2)` : par exemple, 9 donne -1 et 7 donne -2.

Décisions provisoires à confirmer avec le client : l'Intelligence d'un Orc
peut descendre à 2 après sa pénalité ; un dépassement de 20 est refusé plutôt
que plafonné (aucun des bonus actuels ne permet de dépasser 20 à partir de 18).
Les tests du domaine couvrent les quatre espèces, les bornes et les modificateurs.
La route de création des héros relève des issues #9 et #12.

**9. Classes et statistiques initiales des héros**

| Classe | PV de base | Magie maximale | Arme initiale | Armure initiale |
|---|---:|---:|---|---|
| Guerrier | 12 | 0 | Épée longue | Mailles |
| Rôdeur | 10 | 0 | Arc | Cuir |
| Mage | 6 | 10 | Bâton | Aucune |
| Clerc | 10 | 8 | Masse | Mailles |

`HeroClass.initialStatistics(AbilityScores)` calcule les PV maximum au
niveau 1 : `max(1, PV de base + modificateur de Constitution)`. La Constitution
utilisée est celle obtenue après l'ajustement d'espèce. Les PV et la magie
actuels commencent à leur maximum, avec un niveau de 1 et 0 XP.

`EquipmentRestrictions` représente les armes et armures autorisées et
valide un choix d'équipement. **Provisoirement**, seules les combinaisons
initiales explicitement connues sont autorisées. La liste complète des armes
et armures permises par classe doit être confirmée avec le document du client
avant d'utiliser cette règle pour le changement d'équipement en jeu.
La question de savoir si les objets initiaux sont déjà équipés et comment ils
sont comptés dans l'inventaire reste à clarifier. Ce module ne gère pas encore
l'inventaire ni la création du héros par API (#9).

**10. Créer un héros**

Créer d'abord un joueur avec `POST /players` et récupérer son identifiant.
Envoyer ensuite `POST /players/{playerId}/heroes` avec le type de contenu
`application/json` et le corps suivant :

```json
{
  "name": "Ada du Nord",
  "species": "DWARF",
  "heroClass": "WARRIOR",
  "abilityScores": {
    "strength": 10, "dexterity": 10, "constitution": 16,
    "intelligence": 10, "wisdom": 10, "charisma": 10
  }
}
```

Espèces acceptées : `HUMAN`, `ELF`, `DWARF`, `ORC`. Classes acceptées :
`WARRIOR`, `RANGER`, `MAGE`, `CLERIC`. Toutes les valeurs de caractéristiques
sont requises et doivent être des entiers de 3 à 18 avant ajustement.
Le serveur calcule les caractéristiques finales, les PV et la magie, le niveau,
l'XP et l'équipement initial. Le nom comporte 2 à 30 lettres ou espaces
(sans espace initial ou final) et est unique dans tout le système. Provisoirement,
la casse et les espaces intérieurs sont significatifs ; les accents sont acceptés
et les formes Unicode équivalentes sont normalisées en NFC. À confirmer avec le client.

Réponse `201 Created` avec un en-tête `Location: /players/{playerId}/heroes/{heroId}`
et un objet JSON contenant `id`, `playerId`, `name`, `species`, `heroClass`,
`abilityScores` (finales), `level`, `xp`, `health`, `maxHealth`, `magic`,
`maxMagic` et `equipment`. La consultation de cette adresse est décrite à la section 11.
Les erreurs de création ont le format `{"error":"...","description":"..."}` :

- `400 INVALID_REQUEST` : identifiant, corps ou règle de création invalide.
- `404 PLAYER_NOT_FOUND` : le joueur n'existe pas.
- `409 HERO_NAME_TAKEN` : nom déjà attribué, même à un autre joueur.

Le héros est conservé en mémoire. La création exige un jeton Bearer valide
correspondant au joueur indiqué dans la route (voir section 13). Un autre
compte existant retourne `403 FORBIDDEN`.

**11. Lister et consulter les héros**

- `GET /players/{playerId}/heroes` retourne `200 OK` et un tableau des héros
  appartenant au joueur, dans l'ordre de création. Un joueur existant sans
  héros reçoit `[]`.
- `GET /players/{playerId}/heroes/{heroId}` retourne `200 OK` et le héros
  complet. L'adresse reçue dans `Location` après la création est utilisable.
  La représentation est identique à celle de la création, y compris les PV,
  la magie et l'équipement.

Les deux routes lisent le même dépôt en mémoire que la création ; elles ne
modifient pas les héros. Les réponses d'erreur ont le format
`{"error":"...","description":"..."}` :

- `400 INVALID_REQUEST` : identifiant de joueur ou de héros mal formé.
- `404 PLAYER_NOT_FOUND` : le joueur n'existe pas.
- `404 HERO_NOT_FOUND` : le héros n'existe pas pour le joueur indiqué.
  Cela couvre aussi un identifiant de héros associé à un autre joueur.

Les deux routes exigent un jeton Bearer valide. Le compte authentifié doit
correspondre au `playerId` de la route ; un autre compte existant retourne
`403 FORBIDDEN`.
La sélection de héros dans les lobbys reste dans #20 : le dépôt partagé
`HeroRepository` expose `findById` et `findByPlayerId` ; le futur adaptateur
`HeroGateway` pourra s'appuyer sur le même dépôt dans `ApplicationContext`.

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

Le joueur peut créer puis consulter ses héros avec l'identifiant de compte.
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

**15. Catalogue d'équipement (E1, E2)**

Le module `equipment` fournit un catalogue fixe de neuf objets du jeu, enregistré en mémoire. `GET /equipment` retourne le catalogue et `GET /equipment/{equipmentId}` retourne la fiche de l'objet. Les deux routes nécessitent un jeton Bearer. Un objet inconnu retourne `404 EQUIPMENT_NOT_FOUND`; sans jeton valide, `401 NOT_AUTHENTICATED`. Le catalogue n'est pas modifiable par les joueurs.

Les exemples de requêtes figurent dans `requests.http`. Les autres fonctionnalités des héros seront adaptées au catalogue dans les lots suivants.
