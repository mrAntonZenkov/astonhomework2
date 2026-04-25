package org.example;

import org.example.controller.UserController;
import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.exception.GlobalExceptionHandler;
import org.example.repository.UserRepository;
import org.example.repository.UserRepositoryImpl;
import org.example.service.UserService;
import org.example.util.HibernateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static final Scanner scanner = new Scanner(System.in);
    private static final UserController controller;

    static {
        UserRepository repository = new UserRepositoryImpl();
        UserService service = new UserService(repository);
        controller = new UserController(service);
    }
    public static void main(String[] args) {
        log.info("Запуск User-Service...");
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("➤ Выберите действие: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> executeCreate();
                    case "2" -> executeGetById();
                    case "3" -> executeGetAll();
                    case "4" -> executeUpdate();
                    case "5" -> executeDelete();
                    case "0" -> { running = false; log.info("Завершение работы..."); }
                    default -> System.out.println("Неверный ввод.");
                }
            } catch (NumberFormatException e) {
                System.out.println(GlobalExceptionHandler.handle(new IllegalArgumentException("Введите корректное число")));
            } catch (Exception e) {
                System.out.println(GlobalExceptionHandler.handle(e));
            }
        }
        HibernateUtil.shutdown();
        scanner.close();
    }

    private static void executeCreate() {
        System.out.print("Имя: "); String name = scanner.nextLine();
        System.out.print("Email: "); String email = scanner.nextLine();
        System.out.print("Возраст: "); int age = Integer.parseInt(scanner.nextLine());
        UserResponse resp = controller.create(new UserCreateRequest(name, email, age));
        System.out.println("Создан: " + resp);
    }

    private static void executeGetById() {
        System.out.print("ID: "); Long id = Long.parseLong(scanner.nextLine());
        UserResponse resp = controller.getById(id);
        System.out.println("👤 " + resp);
    }

    private static void executeGetAll() {
        List<UserResponse> list = controller.getAll();
        if (list.isEmpty()) System.out.println("📭 Список пуст.");
        else list.forEach(u -> System.out.println("👤 " + u));
    }

    private static void executeUpdate() {
        System.out.print("ID: "); Long id = Long.parseLong(scanner.nextLine());
        System.out.print("Новое имя (пусто=без изм.): "); String n = readOptional();
        System.out.print("Новый email (пусто=без изм.): "); String e = readOptional();
        Integer age = null;
        System.out.print("Новый возраст (пусто=без изм.): ");
        String ageStr = scanner.nextLine().trim();
        if (!ageStr.isEmpty()) age = Integer.parseInt(ageStr);
        UserResponse resp = controller.update(new UserUpdateRequest(id, n, e, age));
        System.out.println("Обновлен: " + resp);
    }

    private static void executeDelete() {
        System.out.print("ID: "); Long id = Long.parseLong(scanner.nextLine());
        controller.delete(id);
        System.out.println("🗑 Удалено успешно.");
    }

    private static String readOptional() {
        String val = scanner.nextLine().trim();
        return val.isEmpty() ? null : val;
    }

    private static void printMenu() {
        System.out.println("\n === User Service ===\n" +
                "1. Создать пользователя\n" + "2. Найти по ID\n" +
                "3. Показать всех\n" + "4. Обновить\n" + "5. Удалить\n" + "0. Выход");
    }
}