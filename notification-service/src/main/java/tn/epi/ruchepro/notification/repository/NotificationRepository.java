package tn.epi.ruchepro.notification.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.epi.ruchepro.notification.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByEventId(UUID eventId);

    List<Notification> findAllByOrderByDateCreationDesc();

    List<Notification> findByDestinataireOrderByDateCreationDesc(String destinataire);
}
