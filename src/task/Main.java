package task;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import task.Hotel.HotelService;
import task.Menu.*;
import task.Properties.AppConfig;

import java.util.Random;

/*
    TODO:
*/

public class Main {
    public static Random random = new Random();
    public static HotelService hotel;

    public static void main(String[] args) throws Exception {

        ApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);


        hotel = context.getBean(HotelService.class);
        MenuController controller = context.getBean(MenuController.class);

        controller.run();
    }

    public static void setTestHotel(HotelService hotel) {
        Main.hotel = hotel;
    }
}
