package com.example.slide_payment.controller;

import com.example.slide_payment.model.ClickCompleteRequest;
import com.example.slide_payment.model.ClickPrepareRequest;
import com.example.slide_payment.service.ClickService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment/click")
@RequiredArgsConstructor
public class ClickController {

    private final ClickService clickService;

    @PostMapping(value = "/prepare", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> prepare(@ModelAttribute ClickPrepareRequest request) {
        return clickService.prepare(request);
    }

    @PostMapping(value = "/complete", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> complete(@ModelAttribute ClickCompleteRequest request) {
        return clickService.complete(request);
    }
}
