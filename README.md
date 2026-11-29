# Kit participant — Arène Superfight

Ce kit contient les **DTO** et un **client HTTP** pour l'atelier. Il ne contient
ni contrôleur de combat, ni vérification des tokens entrants, ni stratégie :
ces parties restent à réaliser dans votre application.

## Installation

1. Téléchargez le ZIP de la branche `kit-arene-participant` depuis GitHub et
   décompressez-le, ou clonez uniquement cette branche :

   ```bash
   git clone --single-branch --branch kit-arene-participant \
     https://github.com/tal0si/talosi-spring-training.git
   ```

2. Copiez le dossier `src/main/java/com/talosi/superfight/arena/` dans votre
   projet. Le client se trouve dans `com.talosi.superfight.arena.client` et les
   DTO dans `com.talosi.superfight.arena.dto`. Si votre package racine diffère,
   adaptez les déclarations `package` et les imports. Ne remplacez pas des
   classes existantes sans les comparer.
3. Le kit utilise Java 21+, Spring Boot 4 avec `spring-boot-starter-webmvc` et
   Lombok, comme le projet de l'atelier. Activez le traitement des annotations
   Lombok dans votre IDE et votre build.

Conservez le `pom.xml` de votre application : cette branche ne contient que
les classes à intégrer et ce guide.

## Réseau avec ngrok

1. Installez [ngrok](https://ngrok.com/docs/start) et connectez votre compte
   avec votre authtoken personnel. Ne le partagez pas.
2. Configurez votre application pour écouter sur `127.0.0.1:9090`, puis lancez
   `ngrok http 9090`. Gardez ce terminal ouvert : l'URL HTTPS affichée est
   **votre URL de callback**.
3. Demandez au formateur l'**URL de l'arène** et, s'il est activé, le code
   d'inscription. Ne confondez pas cette URL avec celle de votre callback.
4. Configurez votre application avec ces valeurs, sans secrets dans Git ou les
   logs. Exemple pour votre propre configuration :

   ```bash
   export ARENA_URL='https://arene-exemple.ngrok-free.app'
   export ARENA_CALLBACK_URL='https://joueur-exemple.ngrok-free.app'
   ```

Ces variables ne sont pas lues automatiquement par le kit : votre application
doit les injecter ou les lire. `ArenaClient` attend l'URL de base de l'arène,
sans chemin. Les exemples ci-dessus sont fictifs.

Un tunnel expose toutes les routes de l'application : conservez les protections
du module 09, utilisez des données fictives et respectez les règles de votre
organisation. Une URL de tunnel n'est pas un secret. Arrêtez le tunnel à la fin.
Sur l'offre gratuite, validez au besoin l'avertissement ngrok dans le navigateur.

## Inscription depuis votre application

Chargez d'abord le joueur existant en base, puis construisez sa requête. Dans
l'atelier, `name` correspond à `prenom` et `lastname` à `nom`. Les variables
`player`, `arenaUrl`, `callbackUrl` et `joinCode` ci-dessous sont à obtenir dans
votre application ; `joinCode` peut être `null` si le formateur ne l'utilise pas.

```java
ArenaClient arena = new ArenaClient(arenaUrl);
ArenaRegisterRequest request = new ArenaRegisterRequest(
        player.getAlias(), player.getLastname(), player.getName(),
        player.getPower(), callbackUrl);
ArenaRegisterResponse registration = arena.register(request, joinCode);

String participantToken = registration.getToken();
String arenaCallToken = registration.getArenaCallToken();
```

Le code facultatif est transmis à l'inscription dans `X-Join-Code`. L'arène
renvoie les deux tokens **une seule fois** : conservez-les de manière privée
avant toute demande de ping. Ne les affichez, ne les journalisez et ne les
committez jamais.

- `participantToken` est le Bearer utilisé par votre client pour `/api/me`.
- `arenaCallToken` est le secret à vérifier dans `X-Arena-Token` lorsque
  l'arène appelle **votre** application. La vérification est à implémenter.

Le client ne s'inscrit pas automatiquement et ne relance pas les requêtes. En
cas de réponse d'inscription perdue, elle a pu réussir : demandez au formateur
de vérifier et, si nécessaire, supprimer l'inscription avant de réessayer.
Une réponse HTTP non `2xx` lève `ArenaApiException` avec son statut, sans exposer
le corps. Les erreurs réseau restent des exceptions Spring à traiter.
Les redirections ne sont pas suivies.

## API proposées par le client

| Méthode Java | Appel vers l'arène |
|---|---|
| `register(request, joinCode)` | `POST /api/participants` |
| `participants()` | `GET /api/participants` |
| `fights()` | `GET /api/fights` |
| `fight(fightId)` | `GET /api/fights/{fightId}` |
| `me(participantToken)` | `GET /api/me` |
| `updateCallback(participantToken, callbackUrl)` | `PUT /api/me/callback` |
| `ping(participantToken)` | `POST /api/me/ping` facultatif |
| `unregister(participantToken)` | `DELETE /api/me` |

`ping` demande à l'arène de tester votre `GET /arena/ping` ; il ne le remplace
pas. L'arène effectue elle-même ce contrôle avant un combat normal. Après un
changement d'URL ngrok, utilisez `updateCallback` hors combat. Le kit ne couvre
ni les API d'administration du formateur ni le flux SSE `/api/events`.

Les DTO `ArenaTurn`, `ArenaFighter`, `ArenaHistory` et `ArenaAnswer` décrivent
les corps de votre futur `POST /arena/turn`. Ils ne créent pas la route :
implémentez aussi `GET /arena/ping`, la protection `X-Arena-Token` et votre
stratégie, conformément à `<URL-arène>/participant-api.yaml`. Répondez dans le
délai annoncé et renvoyez le `turnId` reçu.

## Exemples de vérification HTTP

Depuis votre poste, avec les URL réelles :

```bash
# Consulter les participants, sans token
curl "$ARENA_URL/api/participants"

# Après inscription : demander un test de votre route GET /arena/ping
# Lire le Bearer sans le saisir dans l'historique du terminal.
read -rs -p 'Token participant : ' ARENA_TOKEN; echo
curl -X POST -H "Authorization: Bearer $ARENA_TOKEN" "$ARENA_URL/api/me/ping"
unset ARENA_TOKEN
```

Ce ping exige que votre route et sa vérification du token soient déjà
implémentées. L'arène renvoie `reachable`, `httpStatus`, `latencyMs` et
éventuellement `error`. Un ping participant est autorisé toutes les deux
secondes. Ne partagez pas de capture ou de logs contenant vos secrets ; avec
`curl`, l'en-tête peut être visible temporairement dans la liste des processus.

