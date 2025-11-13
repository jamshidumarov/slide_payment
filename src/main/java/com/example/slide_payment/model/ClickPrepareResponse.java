package com.example.slide_payment.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClickPrepareResponse {
    private Long click_trans_id;
    private String merchant_trans_id;
    private Integer merchant_prepare_id;
    private Integer error;
    private String error_note;
}
