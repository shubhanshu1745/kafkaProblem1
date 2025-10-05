package com.example.kafkaproblem1;

import com.example.kafkaproblem1.entity.Account;
import com.example.kafkaproblem1.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableKafka
@EnableTransactionManagement
public class KafkaProblem1Application implements CommandLineRunner {

    @Autowired
    private AccountRepository accountRepository;


    public static void main(String[] args) {
        SpringApplication.run(KafkaProblem1Application.class, args);

    }

    @Override
    public void run(String... args) throws Exception {
        if (accountRepository.count() == 0) {
            Account alice = new Account("ACC-001", "Alice Johnson", 1000.0);
            Account bob = new Account("ACC-002", "Bob Smith", 500.0);

            accountRepository.save(alice);
            accountRepository.save(bob);

            System.out.println("✅ Test accounts created:");
            System.out.println("   Alice (ID: 1) - Balance: $1000");
            System.out.println("   Bob (ID: 2) - Balance: $500");
        }

    }
}
