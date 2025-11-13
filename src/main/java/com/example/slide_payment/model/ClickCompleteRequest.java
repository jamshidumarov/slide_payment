package com.example.slide_payment.model;

public record ClickCompleteRequest(
        Long click_trans_id,
        Integer service_id,
        Long click_paydoc_id,
        String merchant_trans_id,
        String amount,
        Integer action,
        Integer error,
        String error_note,
        String sign_time,
        String sign_string,
        Integer merchant_prepare_id
) {
}
