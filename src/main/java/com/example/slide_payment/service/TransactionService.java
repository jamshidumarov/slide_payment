package com.example.slide_payment.service;

import com.example.slide_payment.entity.Transaction;
import com.example.slide_payment.entity.TransactionStatus;
import com.example.slide_payment.entity.TransactionType;
import com.example.slide_payment.repository.ClientRepository;
import com.example.slide_payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final ClientRepository clientRepository;

    public Transaction changeStatus(Transaction transaction, TransactionStatus newStatus, String message, String amount){
        transaction.setStatus(newStatus);
        transaction.setMessage(message);
        transaction.setAmount(amount);
        return transactionRepository.save(transaction);
    }

    public Transaction create(Long clientChatId, TransactionType type, String amount){
        return transactionRepository.save(
                Transaction
                        .builder()
                        .status(TransactionStatus.CREATED)
                        .type(type)
                        .client(clientRepository.findByChatId(clientChatId).orElseThrow())
                        .amount(amount)
                        .build()
        );
    }


}
