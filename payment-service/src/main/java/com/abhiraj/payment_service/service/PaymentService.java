package com.abhiraj.payment_service.service;

import com.abhiraj.payment_service.dto.PaymentRequest;
import com.abhiraj.payment_service.dto.PaymentResponse;
import com.abhiraj.payment_service.entity.Payment;
import com.abhiraj.payment_service.enums.PaymentStatus;
import com.abhiraj.payment_service.exception.PaymentNotFoundException;
import com.abhiraj.payment_service.repository.PaymentRespository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class PaymentService {
    private final PaymentRespository paymentRespository;

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request){
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setUserId(request.getUserId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        Payment savePayment = paymentRespository.save(payment);
        return mapToResponse(savePayment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id){
        Payment payment = paymentRespository.findById(id)
                            .orElseThrow(()->
                                    new PaymentNotFoundException("Payment with id "+ id + " is not found."));

        return mapToResponse(payment);
    }

    public List<PaymentResponse> getAllPayments(){
        return paymentRespository
                .findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PaymentResponse mapToResponse(Payment payment){
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getCreatedAt()
        );
    }
}
