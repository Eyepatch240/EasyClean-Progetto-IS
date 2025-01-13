package it.unisa.nc30.EasyClean.ApplicationLogic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {

    private String paymentId;
    private String status;
    private String message;
    private String sessionId;
    private String checkoutUrl;

}
