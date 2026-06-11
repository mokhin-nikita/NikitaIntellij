package org.example.util;

@FunctionalInterface
public interface Compileable<T> {
    void run(T act);
}