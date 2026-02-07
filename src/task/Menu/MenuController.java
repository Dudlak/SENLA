package task.Menu;

import java.util.Scanner;

import task.Annotations.Inject;
import static task.Main.config;
import static task.Main.hotel;

public class MenuController {
    @Inject
    private Builder builder;
    @Inject
    private Navigator navigator;
    public Scanner scanner = new Scanner(System.in);

    public MenuController() {};

    public void run() {
        System.out.println();

        loadConfiguration();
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

    public void loadConfiguration() {
        config.loadConfiguration(hotel);
    }
}