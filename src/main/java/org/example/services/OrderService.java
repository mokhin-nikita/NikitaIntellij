package org.example.services;

import org.example.payments.PaymentStrategy;

public final class OrderService {
    private final PaymentStrategy paymentStrategy;
    public OrderService(PaymentStrategy paymentStrategy){
        this.paymentStrategy = paymentStrategy;
    }
    public void checkout(double amount) {
        paymentStrategy.pay(amount);
    }
}
