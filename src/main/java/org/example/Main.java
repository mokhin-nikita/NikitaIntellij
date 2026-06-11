package org.example;

import org.example.util.MenuTypes;
import org.example.util.Person;

import java.util.*;

public class Main {

    public static void main(String[] args) {
        Person person = new Person("Nikita", "Mokhin");
        int command;
        System.out.println(MenuTypes.shop_menu);
        Scanner scanner = new Scanner(System.in);

        do {

            command = Integer.parseInt(scanner.nextLine());
            try{
                MenuTypes.runFromKey(command).run(person);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }

        }while (command != 0);
    }

}