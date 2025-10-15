package cn.xysfxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.authorization.method.SecuredAuthorizationManager;

@SpringBootApplication(exclude = SecuredAuthorizationManager.class)
public class ElectronVue3TsViteListeningChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElectronVue3TsViteListeningChatApplication.class, args);
    }

}
