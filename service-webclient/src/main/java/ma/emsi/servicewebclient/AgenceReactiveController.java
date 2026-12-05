package ma.emsi.servicewebclient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Appels non bloquants (WebClient + Reactor) vers SERVICE-CLIENT et SERVICE-VOITURE.
 */
@RestController
@RequestMapping("/agence")
public class AgenceReactiveController {

    private final WebClient clientService;
    private final WebClient voitureService;

    public AgenceReactiveController(WebClient.Builder builder) {
        this.clientService = builder.baseUrl("http://service-client").build();
        this.voitureService = builder.baseUrl("http://service-voiture").build();
    }

    @GetMapping("/clients")
    public Flux<Map<String, Object>> clients() {
        return clientService.get().uri("/clients")
                .retrieve()
                .bodyToFlux(Map.class)
                .map(m -> (Map<String, Object>) m);
    }

    @GetMapping("/clients/{id}")
    public Mono<Map<String, Object>> client(@PathVariable Long id) {
        return clientService.get().uri("/clients/{id}", id)
                .retrieve()
                .bodyToMono(Map.class)
                .map(m -> (Map<String, Object>) m);
    }

    /** Agregation reactive : zip du client et des voitures (2 appels en parallele). */
    @GetMapping("/dossier/{clientId}")
    public Mono<Map<String, Object>> dossier(@PathVariable Long clientId) {
        Mono<Map<String, Object>> client = clientService.get().uri("/clients/{id}", clientId)
                .retrieve().bodyToMono(Map.class).map(m -> (Map<String, Object>) m);
        Mono<List<Map<String, Object>>> voitures = voitureService.get().uri("/voitures")
                .retrieve().bodyToFlux(Map.class)
                .map(m -> (Map<String, Object>) m)
                .filter(v -> String.valueOf(clientId).equals(String.valueOf(v.get("clientId"))))
                .collectList();
        return Mono.zip(client, voitures)
                .map(t -> Map.of("client", t.getT1(), "voitures", t.getT2()));
    }
}
