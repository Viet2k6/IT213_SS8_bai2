package com.example.it213_ss8_bai2;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.context.ApplicationContext;

@Component
public class BeanLogger implements CommandLineRunner {

    private final ApplicationContext applicationContext;

    public BeanLogger(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=========================================");
        System.out.println("Kiểm tra đăng ký TextSplitter Beans:");
        System.out.println("1. tokenTextSplitter: " + applicationContext.getBean("tokenTextSplitter"));
        System.out.println("2. headerBasedTextSplitter: " + applicationContext.getBean("headerBasedTextSplitter"));
        System.out.println("=========================================");
    }
}
