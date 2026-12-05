package ma.emsi.servicewebclient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * TP21 : microservice reactif consommant les autres services via WebClient.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ServiceWebClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceWebClientApplication.class, args);
    }

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
