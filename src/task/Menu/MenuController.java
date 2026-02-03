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
        System.out.print("Загрузить настройки из файла? (д/н) ");
        String choice = scanner.next().toLowerCase();

        System.out.println();

        if (choice.equals("д") || choice.equals("y")){
            config.loadConfiguration(hotel);
        } else if (choice.equals("н") || choice.equals("n")) {
            config.loadDefaultConfiguration(hotel);
        } else {
            System.out.println("Неверный ввод. Установлены значения по умолчанию");
            config.loadDefaultConfiguration(hotel);
        }
        System.out.println();
    }
}