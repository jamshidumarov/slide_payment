package com.example.slide_payment.service;

import com.example.slide_payment.entity.Client;
import com.example.slide_payment.entity.Notification;
import com.example.slide_payment.enums.NotificationStatus;
import com.example.slide_payment.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public void create(Client client, Float amount, Integer transactionId) {
        try {
            notificationRepository.save(
                    Notification
                            .builder()
                            .status(NotificationStatus.CREATED)
                            .amount(BigDecimal.valueOf(amount))
                            .client(client)
                            .transactionId(transactionId)
                            .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
