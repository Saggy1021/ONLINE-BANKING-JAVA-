package com.beko.DemoBank_v1.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailConfig {

    @Value("${app.mail.host:localhost}")
    private String host;

    @Value("${app.mail.port:25}")
    private int port;

    @Value("${app.mail.username:}")
    private String username;

    @Value("${app.mail.password:}")
    private String password;

    @Bean
    public JavaMailSenderImpl mailSender() {
        JavaMailSenderImpl emailConfig = new JavaMailSenderImpl();
        Properties props = emailConfig.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", username != null && !username.isEmpty() ? "true" : "false");
        props.put("mail.smtp.starttls.enable", "true");

        emailConfig.setHost(host);
        emailConfig.setPort(port);
        emailConfig.setUsername(username);
        emailConfig.setPassword(password);

        return emailConfig;
    }
}
