package ru.tren.test_task_for_softmoushn;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import ru.tren.test_task_for_softmoushn.service.DbUpdateService;

import java.util.Scanner;

@SpringBootApplication
public class TestTaskForSoftmoushnApplication implements CommandLineRunner {

    private final DbUpdateService dbUpdateService;

    public TestTaskForSoftmoushnApplication(DbUpdateService dbUpdateService) {
        this.dbUpdateService = dbUpdateService;
    }

    public static void main(String[] args) {
        SpringApplication.run(TestTaskForSoftmoushnApplication.class, args);
    }


    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Хотите обновить все таблицы? (да/нет)");
        String updateAllInput = scanner.nextLine().trim().toLowerCase();
        if (updateAllInput.equals("да")) {
            System.out.println("Обновляем все таблицы...");
            dbUpdateService.update();
        }

        System.out.println("Хотите обновить конкретную таблицу? (currency/categories/offers/exit)");
        String input = scanner.nextLine().trim().toLowerCase();

        while (!input.equals("exit")) {
            if (dbUpdateService.getTableNames().contains(input)) {
                dbUpdateService.update(input);
                System.out.println("Таблица " + input + " обновлена.");
            } else {
                System.out.println("Неизвестная таблица: " + input);
            }
            System.out.println("Введите название таблицы, которую хотите обновить или exit для выхода:");
            input = scanner.nextLine().trim().toLowerCase();
        }

        System.out.println("Программа завершена.");
    }
}
