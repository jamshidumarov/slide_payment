package com.example.slide_payment.service;

import com.example.slide_payment.entity.*;
import com.example.slide_payment.model.ClickCompleteRequest;
import com.example.slide_payment.model.ClickPrepareRequest;
import com.example.slide_payment.model.ClickCompleteResponse;
import com.example.slide_payment.model.ClickPrepareResponse;
import com.example.slide_payment.repository.ClickCommandRepository;
import com.example.slide_payment.repository.ClientRepository;
import com.example.slide_payment.repository.TransactionRepository;
import com.example.slide_payment.utils.Util;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

import static com.example.slide_payment.utils.ClickConstant.*;

@Service
@RequiredArgsConstructor
@SuppressWarnings("all")
public class ClickService {

    private final ClientRepository clientRepository;
    private final ObjectMapper objectMapper;
    private final ClickCommandRepository clickCommandRepository;
    private final TransactionService transactionService;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    @Value("${click.secret.key}")
    private String secretKey;

    public ClickPrepareResponse errorP(Integer code, String msg) {
        return ClickPrepareResponse
                .builder()
                .error(code)
                .error_note(msg)
                .build();
    }

    public ClickCompleteResponse errorC(Integer code, String msg) {
        return ClickCompleteResponse
                .builder()
                .error(code)
                .error_note(msg)
                .build();
    }

    public ResponseEntity<?> prepare(ClickPrepareRequest request) {
        var response = prepareProcess(request);

        try {
            clickCommandRepository.save(
                    ClickCommand
                            .builder()
                            .request(objectMapper.writeValueAsString(request))
                            .response(objectMapper.writeValueAsString(response))
                            .localTransactionId(response.getMerchant_prepare_id())
                            .method("prepare")
                            .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (response.getError() == 0)
            return ResponseEntity.ok(response);
        else return ResponseEntity.status(500).body(response);

    }

    public ResponseEntity<?> complete(ClickCompleteRequest request) {
        var response = completeProcess(request);

        try {
            clickCommandRepository.save(
                    ClickCommand
                            .builder()
                            .request(objectMapper.writeValueAsString(request))
                            .response(objectMapper.writeValueAsString(response))
                            .localTransactionId(response.getMerchant_confirm_id())
                            .method("complete")
                            .localTransactionId(response.getMerchant_confirm_id())
                            .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (response.getError() == 0)
            return ResponseEntity.ok(response);
        else return ResponseEntity.status(500).body(response);

    }

    public ClickPrepareResponse prepareProcess(ClickPrepareRequest request) {

        if (request == null)
            return errorP(ERROR_REQUEST, "Error in request from click");

        if (!Objects.equals(request.action(), 0))
            return errorP(ACTION_NOT_FOUND, "Action not found");

        String sign = Util.md5(
                "" + request.click_trans_id() +
                        request.service_id() +
                        secretKey +
                        request.merchant_trans_id() +
                        request.amount() +
                        request.action() +
                        request.sign_time()
        );

        if (sign == null || !sign.equals(request.sign_string()))
            return errorP(ERROR_SIGN, "SIGN CHECK FAILED!");

        Float amount = null;
        try {
            amount = Float.parseFloat(request.amount());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (amount == null || amount <= 0)
            return errorP(INCORRECT_AMOUNT, "Incorrect parameter 'amount'");

        Client client = null;
        try {
            client = clientRepository.findByChatId(Long.valueOf(request.merchant_trans_id())).orElse(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (client == null)
            return errorP(USER_NOT_FOUND, "User does not exist");


        Transaction transaction = null;
        try {
            transaction = transactionService.create(client.getChatId(), TransactionType.PAYMENT_CLICK, request.amount());
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (transaction == null)
            return errorP(FAILED_UPDATE_USER, "Failed to update user");

        ClickPrepareResponse retVal = new ClickPrepareResponse();
        retVal.setError(SUCCESS);
        retVal.setError_note("Success");
        retVal.setClick_trans_id(request.click_trans_id());
        retVal.setMerchant_trans_id(request.merchant_trans_id());
        retVal.setMerchant_prepare_id(transaction.getId());

        return retVal;
    }

    public ClickCompleteResponse completeProcess(ClickCompleteRequest request) {

        if (request == null)
            return errorC(ERROR_REQUEST, "Error in request from click");

        if (!Objects.equals(request.action(), 1))
            return errorC(ACTION_NOT_FOUND, "Action not found");

        String sign = Util.md5(
                "" + request.click_trans_id() +
                        request.service_id() +
                        secretKey +
                        request.merchant_trans_id() +
                        request.merchant_prepare_id() +
                        request.amount() +
                        request.action() +
                        request.sign_time()
        );

        if (sign == null || !sign.equals(request.sign_string()))
            return errorC(ERROR_SIGN, "SIGN CHECK FAILED!");

        Float amount = null;
        try {
            amount = Float.parseFloat(request.amount());
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (amount == null || amount <= 0)
            return errorC(INCORRECT_AMOUNT, "Incorrect parameter 'amount'");

        Client client = null;
        try {
            client = clientRepository.findByChatId(Long.valueOf(request.merchant_trans_id())).orElse(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (client == null)
            return errorC(USER_NOT_FOUND, "User does not exist");

        Transaction transaction = null;
        try {
            transaction = transactionRepository.findById(request.merchant_prepare_id()).orElse(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (transaction == null)
            return errorC(TRANSACTION_NOT_FOUND, "Transaction does not exist");

        if (TransactionStatus.CONFIRM.equals(transaction.getStatus()))
            return errorC(ALREADY_PAID, "Already paid");

        if (TransactionStatus.CANCEL.equals(transaction.getStatus()))
            return errorC(TRANSACTION_CANCELLED, "Transaction cancelled");


        try {
            transaction = transactionService.changeStatus(transaction, TransactionStatus.CONFIRM, "Success", transaction.getAmount());

            BigDecimal value = new BigDecimal(transaction.getAmount());
            client.setBalance(new BigDecimal(client.getBalance()).add(value).toString());
            clientRepository.save(client);

            notificationService.create(client, amount, transaction.getId());
        } catch (Exception e) {
            e.printStackTrace();
            return errorC(FAILED_UPDATE_USER, "Failed to update user");
        }

        ClickCompleteResponse retVal = new ClickCompleteResponse();
        retVal.setError(SUCCESS);
        retVal.setError_note("Success");
        retVal.setMerchant_trans_id(request.merchant_trans_id());
        retVal.setClick_trans_id(request.click_trans_id());
        retVal.setMerchant_confirm_id(transaction.getId());
        return retVal;

    }

}
