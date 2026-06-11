package org.example.util;

import org.example.exceptions.NotEnoughMoneyException;
import org.example.exceptions.TransferException;
import org.example.payments.*;
import org.example.products.*;
import org.example.services.AnalyticsService;
import org.example.services.OrderService;

import java.time.LocalDateTime;
import java.util.*;

import static org.example.payments.FinanceStatus.*;

@SuppressWarnings("all")
public final class Person implements Financable {
    private String name, surname;
    private Shop shop;
    private double balance;
    private ArrayList<String> actions;
    private double finalPrize = 0;
    private Map<String, Double> tools = new HashMap<>();

    public Person(String name, String surname) {
        this.name = name;
        this.surname = surname;
        balance = 1000;
        shop = new Shop();
        actions = new ArrayList<>();
    }
    public void transfer(double amount, Bank bank, boolean toEnd) throws TransferException {
        if(toEnd) {
            boolean result = bank.removeBalance(amount);
            if(result) balance += amount;
            else throw new TransferException("Wrong");
            return;
        }
        if(balance < amount) throw new TransferException("Error");
        balance -= amount;
        bank.addBalance(amount);
    }
    @Override
    public double checkBalance() {
        return balance;
    }

    @Override
    public boolean HasEnoughMoney() {
        return balance >= finalPrize;
    }

    @Override
    public String getFinanceStatus() {
        return switch(shop.getFinanceStatus()){
            case EXPENSE -> "Расход";
            case INCOME -> "Доход";
            case TOTAL -> "Итого";
            default -> "Ничего";
        };
    }
    public void pay(OrderService service, double finalPrize) throws NotEnoughMoneyException {
        this.finalPrize = finalPrize;
        if(HasEnoughMoney()) {
            shop.pay();
            service.checkout( this.finalPrize);
            balance -=  this.finalPrize;
            actions.add(String.format("%s -%.0f₽ - (%s)", getFinanceStatus(), this.finalPrize, DateStringFormatter.Format(LocalDateTime.now())));
            AnalyticsService.revenueByCategory(tools);
            Product[] products = new Product[getShop().getProducts().size()];
            Arrayable<Product> arrayable = List::toArray;
            arrayable.toArray(getShop().getProducts(), products);
            AnalyticsService.topSkuByQuantity(products);
            AnalyticsService.writeAnalyticCategories(getShop().getProducts());
        }else{
            throw new NotEnoughMoneyException("Недостаточно средств");
        }
    }
    @SuppressWarnings("all")
    public void addProduct(String name, double prize, String type) {
        Product product = getProduct(name, prize, type);
        shop.addProduct(product);
        actions.add(String.format("%s -%.0f₽ - (%s)", getFinanceStatus(), product.getPrize(), DateStringFormatter.Format(LocalDateTime.now())));
        var found = new ArrayList<>(tools.keySet()).stream().anyMatch(t -> Objects.equals(t, type));
        if(found) {
            double p = tools.get(type);
            tools.put(type, p + prize);
        }else {
            tools.put(type, prize);
        }
    }
    private Product getProduct(String name, double prize, String type) {
        return switch (type){
            case "Electronic" -> new Electronic(name, prize);
            case "Food" -> new Food(name, prize);
            default -> throw new IllegalArgumentException("Wrong Type");
        };
    }
    @SuppressWarnings("all")
    public void deleteProduct(String name, double prize, String type){
        Product product = getProduct(name, prize, type);
        shop.deleteProduct(product);
        actions.add(String.format("%s %+.0f₽ - (%s)", getFinanceStatus(), product.getPrize(), DateStringFormatter.Format(LocalDateTime.now())));
        var found = new ArrayList<>(tools.keySet()).stream().anyMatch(t -> Objects.equals(t, type));
        if(found) {
            double p = tools.get(type);
            tools.put(type, p - prize);
            if(tools.get(type) == 0) tools.remove(type);
        }
    }
    public void cancel() {
        shop.cancel();
    }

    @Override
    public String toString() {
        return String.format("%s %s", name, surname);
    }

    public Shop getShop() {
        return shop;
    }

    public void deposit(double amount) {
        if(amount < 0) throw new IllegalArgumentException("No");
        balance += amount;
        shop.setFinanceStatus(INCOME);
        actions.add(String.format("%s %+.0f₽ - (%s)", getFinanceStatus(), amount, DateStringFormatter.Format(LocalDateTime.now())));
    }

    public void printActions() {
        actions.forEach(System.out::println);
    }


}