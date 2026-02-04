package task;

import task.Hotel.Hotel;
import task.Menu.*;
import task.Properties.Config;

import java.util.Random;

/*
    TODO:
*/

public class Main {
    public static Random random = new Random();
    public static Config config = new Config();
    public static Hotel hotel;

    public static void main(String[] args) throws Exception {
        hotel = new Hotel();

        MenuController controller = new MenuController();
        DI.injectDependencies(controller);

        controller.run();
    }

    public static void setTestHotel(Hotel hotel) {
        Main.hotel = hotel;
    }
}
