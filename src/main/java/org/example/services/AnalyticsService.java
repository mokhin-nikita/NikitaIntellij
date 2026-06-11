package org.example.services;

import org.example.products.*;

import java.util.*;

public final class AnalyticsService {
    private AnalyticsService() {

    }
    public static void revenueByCategory(Map<String, Double> pr) {
        pr.forEach(
                (category, prize) -> System.out.printf("PAID → %s → %.0f₽%n", category, prize)
        );
    }
    public static void topSkuByQuantity(Product[] products) {
        Arrays.sort(
                products, Comparator.comparing(Product::getQuantity)
                        .reversed()
                        .thenComparing(Product::getName)
        );
        Arrays.stream(products).forEach(
                p -> System.out.println("PAID - " + p.getName() + " - " + p.getQuantity())
        );
    }
    public static void writeAnalyticCategories(List<Product> products){
        var foods = products.stream().filter(p -> p instanceof Food).map(Product::toString).toList();
        var electronics = products.stream().filter(p -> p instanceof Electronic).map(Product::toString).toList();
        System.out.println(foods.isEmpty() ? "No foods" : "Foods:\n" + String.join("\n", foods));
        System.out.println(foods.isEmpty() ? "No electronics" : "Electronics:\n" + String.join("\n", electronics));
    }
}