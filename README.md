# TP 21 — Architecture Micro-services avec WebClient

Consommation **réactive non bloquante** avec **WebClient `@LoadBalanced`** (Spring WebFlux + Reactor),
noms logiques résolus par **Eureka**.

## Eureka — services enregistrés

![Eureka](screenshots/01-eureka.png)

## Appels WebClient (Mono / Flux / zip)

![WebClient](screenshots/02-webclient-calls.png)

## Modules

| Module | Port | Rôle |
|---|---|---|
| `eureka-server` | 9861 | registre |
| `service-client` | 8288 | CRUD clients (H2) |
| `service-voiture` | 8289 | voitures |
| `service-webclient` | 8290 | **consommateur réactif WebClient** |

```java
@Bean
@LoadBalanced
public WebClient.Builder loadBalancedWebClientBuilder() { return WebClient.builder(); }

clientService.get().uri("/clients/{id}", id).retrieve().bodyToMono(Map.class);
Mono.zip(client, voitures)   // 2 appels exécutés en parallèle
```

| Endpoint (8290) | Type de retour |
|---|---|
| `/agence/clients` | `Flux<Map>` |
| `/agence/clients/{id}` | `Mono<Map>` |
| `/agence/dossier/{clientId}` | `Mono<Map>` agrégé via `zip` |

## Démarrage

```bash
mvn clean package
java -jar eureka-server/target/eureka-server.jar          # 9861
java -jar service-client/target/service-client.jar        # 8288
java -jar service-voiture/target/service-voiture.jar      # 8289
java -jar service-webclient/target/service-webclient.jar  # 8290

curl http://localhost:8290/agence/dossier/1
```
