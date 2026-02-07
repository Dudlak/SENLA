package task.Properties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

@Configuration  // ← Говорим Spring: "Это класс с настройками"
@PropertySource("classpath:config.properties")  // ← Говорим: "Читай настройки из этого файла"
@ComponentScan(basePackages = "task")  // ← Говорим: "Ищи компоненты в этой папке"
public class AppConfig {
    private static final String PATH = "resources/";

    public static void updateProperty(String configName, String key, String value) throws IOException {
        String filePath = "src/" + PATH + configName;
        Properties props = new Properties();

        try (FileInputStream input = new FileInputStream(filePath)) {
            props.load(input);
        }

        props.setProperty(key, value);

        try (FileOutputStream output = new FileOutputStream(filePath)) {
            props.store(output, "Updated by application");
        }
    }
}
