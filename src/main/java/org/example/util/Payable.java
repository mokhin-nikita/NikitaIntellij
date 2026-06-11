package org.example.util;

public interface Payable {
    double getFinalPrize();
    void pay();
    boolean isPaid();
}