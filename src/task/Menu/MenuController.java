package task.Menu;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.Scanner;

import static task.Main.hotel;

@Controller
public class MenuController {
    @Autowired
    private Builder builder;
    @Autowired
    private Navigator navigator;

    public Scanner scanner = new Scanner(System.in);

    public MenuController() {};

    public void run() {
        System.out.println();
        builder.buildMenu();
        navigator.setCurrentMenu(builder.getRootMenu());

        int choice;
        while (true) {
            try {
                hotel.update();
                navigator.printMenu();
                System.out.print("Выберите пункт: ");
                choice = scanner.nextInt();
                System.out.println();
                navigator.navigate(choice);
            } catch (Exception e) {
                System.out.println("Ошибка: " + e);
                scanner.next();
            }

            System.out.println(); // Разделитель
        }
    }
}