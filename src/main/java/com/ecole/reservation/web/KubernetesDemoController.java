package com.ecole.reservation.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Profile("k8s-demo")
public class KubernetesDemoController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "application", "SmartCampus",
                "mode", "k8s-demo",
                "database", "disabled"
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
