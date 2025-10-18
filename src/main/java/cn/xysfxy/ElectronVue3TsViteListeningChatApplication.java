package cn.xysfxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.security.authorization.method.SecuredAuthorizationManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(exclude = SecurityAutoConfiguration.class)
@EnableTransactionManagement
public class ElectronVue3TsViteListeningChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElectronVue3TsViteListeningChatApplication.class, args);
    }

}
