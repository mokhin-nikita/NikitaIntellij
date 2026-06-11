package org.example.util;

import org.example.exceptions.*;
import org.example.payments.*;
import org.example.products.Product;
import org.example.services.OrderService;

import java.util.*;

public interface MenuTypes {
    Bank bank = new Bank();
    String shop_menu = String.join("\n", List.of(
            "Введите номер команды",
            "1 - баланс",
            "2 - добавить продукт",
            "3 - удалить продукт",
            "4 - отмена",
            "5 - оплатить",
            "6 - статус",
            "7 - список продуктов",
            "8 - поиск по имени",
            "9 - сортировка по имени",
            "10 - баланс",
            "11 - история",
            "12 - перевод в банк",
            "13 - перевод с банка"
    )), payment_menu = String.join("\n", List.of(
            "Введите тип оплаты:",
            "card - банковская карта",
            "money - наличные",
            "при некорректном типе - повтор"
    ));
   Map<Integer, Compileable<Person>> functions = new HashMap<>(){{
        put(0, _ -> {});
        put(1, p ->

                System.out.printf("Баланс: %.0f₽%n", p.checkBalance())
        );
        put(2, p -> {
            Scanner scanner = new Scanner(System.in);
            String name = scanner.nextLine();
            double prize = Double.parseDouble(scanner.nextLine());
            String type = scanner.nextLine();
            p.addProduct(name, prize, type);
        });
        put(3, p -> {
            Scanner scanner = new Scanner(System.in);
            String name = scanner.nextLine();
            double prize = Double.parseDouble(scanner.nextLine());
            String type = scanner.nextLine();
            p.deleteProduct(name, prize, type);
        });
        put(4, Person::cancel);
        put(5, p -> {
            Scanner scanner = new Scanner(System.in);
            boolean bonusActive = false;
            var finalPrize = p.getShop().getFinalPrize();
            if(finalPrize == 0) return;
            String payType;
            do {
                System.out.println(MenuTypes.payment_menu);
                payType = scanner.nextLine();
                switch (payType) {
                    case "money":
                    case "card":
                        break;
                    case "bonus":
                        int precent = Integer.parseInt(scanner.nextLine());
                        if(!bonusActive) {
                            try{
                                BonusManager manager = BonusManager.createBonus(finalPrize);
                                finalPrize = manager.checkBonus(precent);
                                bonusActive = true;
                            } catch (Exception e) {
                                break;
                            }
                        }
                        break;
                    default:
                        System.out.println("\033[31mWrong Type\033[0m");
                }

            }while (!payType.equals("money") && !payType.equals("card"));
            try {
                OrderService service = new OrderService(
                        PaymentFromType(
                                moneyTypeFromString(payType)
                        )
                );
                p.pay(service, finalPrize);
            }catch (Exception e) {
                System.out.println(e.getMessage());
            }
        });
        put(6, p -> System.out.println(p.getFinanceStatus()));
        put(7, p -> System.out.println(p.getShop()));
        put(8, p -> {
            Scanner scanner = new Scanner(System.in);
            String field = scanner.nextLine();
            try {
                System.out.println(p.getShop().showSearched(field));
            }catch (Exception e) {
                System.out.println(e.getMessage());
            }
        });
        put(9, p -> {
            var products = new Product[p.getShop().getProducts().size()];
            Arrayable<Product> arrayable = List::toArray;
            arrayable.toArray(p.getShop().getProducts(), products);
            p.getShop().getProducts().toArray(products);
            Arrays.sort(products, Product::compareName);
            Arrays.stream(products).toList().forEach(System.out::println);
        });
        put(10, p -> {
            Scanner scanner = new Scanner(System.in);
            double am = Double.parseDouble(scanner.nextLine());
            p.deposit(am);
        });
        put(11, Person::printActions);
        put(12, p -> {
            Scanner scanner = new Scanner(System.in);
            double am = Double.parseDouble(scanner.nextLine());
            try {
                p.transfer(am, bank, false);
            }
            catch (Exception e) {
                System.out.println(e.getMessage());
            }
        });
        put(13, p -> {
            Scanner scanner = new Scanner(System.in);
            double am = Double.parseDouble(scanner.nextLine());
            try {
                p.transfer(am, bank, true);
            }catch (Exception e) {
                System.out.println(e.getMessage());
            }
        });
    }};
    static Compileable<Person> runFromKey(int key) throws FilterException {
        var keyFound = new ArrayList<>(functions.keySet())
                .stream()
                .anyMatch(k -> k == key);
        if(keyFound) return functions.get(key);
        else throw new ChooseException("Wrong Command");
    }
    private static MoneyType moneyTypeFromString(String type) throws FilterException {
        return switch(type) {
            case "card" -> MoneyType.CARD;
            case "money" -> MoneyType.CASH;
            default -> throw new InvalidPaymentTypeException("Wrong");
        };
    }
    private static PaymentStrategy PaymentFromType(MoneyType type) {
        return switch (type) {
            case CARD -> new CardPayment();
            case CASH -> new CashPayment();
        };
    }
}
