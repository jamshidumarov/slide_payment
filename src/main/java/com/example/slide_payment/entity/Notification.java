package com.example.slide_payment.entity;

import com.example.slide_payment.enums.NotificationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Table(
        indexes = {
                @Index(name = "idx_notification_status", columnList = "status"),

                @Index(name = "idx_notification_client", columnList = "client_id")
        }
)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    private Client client;

    private BigDecimal amount;

    private Integer transactionId;

    @Column(columnDefinition = "text")
    private String message;

    @Enumerated(value = EnumType.STRING)
    private NotificationStatus status;

    @CreationTimestamp
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;
}
