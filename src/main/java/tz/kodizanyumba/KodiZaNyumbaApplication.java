package tz.kodizanyumba;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KodiZaNyumbaApplication {
    public static void main(String[] args) { SpringApplication.run(KodiZaNyumbaApplication.class, args); }
}
