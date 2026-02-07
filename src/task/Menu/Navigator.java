package task.Menu;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;
import org.springframework.stereotype.Component;

import java.util.Scanner;
import java.util.Stack;

import static task.Main.hotel;


@Component
public class Navigator {
    private Menu currentMenu = null;
    private final Stack<Menu> menuHistory = new Stack<>(); // Стек для хранения истории
    public static Scanner scanner = new Scanner(System.in);

    private static final Logger logger = (Logger) LogManager.getLogger(Navigator.class);

    public Navigator(){}

    public void printMenu() {
        if (currentMenu != null) {
            System.out.println("\n=== " + currentMenu.getName() + " ===\tDay: " + hotel.getDAY());
            if (!menuHistory.isEmpty()) {
                System.out.println("0. Back\n"); // Добавляем опцию "Назад"
            }
            MenuItem[] items = currentMenu.getMenuItems();
            for (int i = 0; i < items.length; i++) {
                System.out.println((i + 1) + ". " + items[i].getTitle());
            }
        }
    }

    public void navigate(Integer index) {
        if (index == null || currentMenu == null) return;

        MenuItem[] items = currentMenu.getMenuItems();

        // Возврат назад
        if (index == 0) {
            logger.info("Выполнение команды: Возврат в предыдущее меню");
            if (!menuHistory.isEmpty()) {
                currentMenu = menuHistory.pop(); // Извлекаем предыдущее меню
                System.out.println("Возвращение в " + currentMenu.getName());
                logger.info("-Успех");
            } else {
                System.out.println("Это главное меню. Невозможно вернуться назад");
                logger.warn("Не удалось перейти в предыдущее меню");
            }
            return;
        }

        MenuItem selectedItem = items[index - 1];
        try {
            logger.info("Выполнение команды: {}", selectedItem.toString());
            selectedItem.doAction(); // Выполняем действие

            // Если есть следующее меню — запоминаем текущее и переходим
            if (selectedItem.getNextMenu() != null) {
                menuHistory.push(currentMenu); // Сохраняем текущее меню в историю
                currentMenu = selectedItem.getNextMenu();
            }
            logger.info("-Успех");
        } catch (Throwable e) {
            logger.error("Ошибка при обработке команды: {}", selectedItem, e);
            logger.error("Детали ошибки: {}", e.getMessage(), e);

            System.out.println("Неверный ввод (" + e + ")");
            scanner.next();
        }
    }

    public void setCurrentMenu(Menu rootMenu) {
        currentMenu = rootMenu;
    }
}