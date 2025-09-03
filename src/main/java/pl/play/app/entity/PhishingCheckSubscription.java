package pl.play.app.entity;

import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "phishing_check_subscriptions")
public class PhishingCheckSubscription {

    @Id
    @Column(unique = true, nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private boolean active;

    private LocalDateTime activatedAt;

    private LocalDateTime deactivatedAt;
}
