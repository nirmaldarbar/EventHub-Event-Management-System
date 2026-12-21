package com.eventmanagement.controller;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import java.util.*;
@RestController @RequestMapping("/api/v1/payments") public class PaymentController{
 @PostMapping("/create-payment-intent") public ResponseEntity<?> stripe(){return ResponseEntity.status(503).body(Map.of("success",false,"error","Stripe is not configured. Set STRIPE_SECRET_KEY."));}
 @PostMapping("/create-paypal-order") public ResponseEntity<?> paypal(){return ResponseEntity.status(503).body(Map.of("success",false,"error","PayPal integration is not configured."));}
}
