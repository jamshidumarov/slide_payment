package com.example.slide_payment.entity;

import com.example.slide_payment.enums.Actions;
import com.example.slide_payment.enums.Language;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "chat_id",unique = true)
    private Long chatId;

    @Column
    private String fio;

    @Enumerated(EnumType.STRING)
    private Language language;

    @Enumerated(EnumType.STRING)
    private Actions lastAction;

    @Column(columnDefinition = "text")
    private String lastActionData;
    private int freeLimit;
    @ManyToOne
    private Client referrer;
    @CreationTimestamp
    private Date createdAt;
    private boolean registered;
    private boolean joined;
    private boolean subscribed;
    private Date endOfSubscription;
    private Date endOfFreeLimitOfGPT;
    private Long referrerChatId;
    private String balance;
    private String mediaGroupId;
}
