package tn.epi.ruchepro.notification.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.epi.ruchepro.notification.dto.NotificationResponse;
import tn.epi.ruchepro.notification.service.NotificationService;
import tn.epi.ruchepro.notification.service.UtilisateurCourant;

/** Pas de POST : une notification ne peut naître que d'un message RabbitMQ. */
@RestController
@RequestMapping("/api/notifications")
@SecurityRequirement(name = "jwt")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> lister(Authentication auth) {
        return notificationService.lister(UtilisateurCourant.depuis(auth));
    }

    @PatchMapping("/{id}/lue")
    public NotificationResponse marquerLue(@PathVariable Long id, Authentication auth) {
        return notificationService.marquerLue(id, UtilisateurCourant.depuis(auth));
    }
}
