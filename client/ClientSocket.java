package client;


import MyClass.*;
import client.CommandWrapper;
import server.PasswordHasher;
import server.Response;
import server.Server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientSocket {
    private static final Logger logger = Logger.getLogger(ClientSocket.class.getName());
    private static final int TIMEOUT_MS = 10000;
    private static String username;
    private static String password;
    private static String salt;

    public static void main(String[] args) {
        try {
            new ClientSocket().start();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Клиент завершил работу с ошибкой", e);
        }
    }

    public void start() throws IOException {
        Scanner scanner = new Scanner(System.in);

        String choice;
        while (true) {
            System.out.println("Выберите действие: (1) Войти (2) Зарегистрироваться");
            choice = scanner.nextLine().trim();

            if ("1".equals(choice) || "2".equals(choice)) {
                break;
            }
            System.out.println("Некорректный ввод. Пожалуйста, введите 1 или 2");
        }

        try (SocketChannel channel = SocketChannel.open()) {
            channel.configureBlocking(true);
            channel.socket().setSoTimeout(TIMEOUT_MS);

            if (!channel.connect(new InetSocketAddress("127.0.0.1", Server.port))) {
                System.out.println("Не удалось подключиться к серверу");
                return;
            }

            CommandSender sender = new CommandSender(channel);

            if ("2".equals(choice)) {
                handleRegistration(sender, scanner);
            } else {
                handleLogin(sender, scanner);
            }

            if (username != null && password != null) {
                interactWithServer(sender, scanner);
            }
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleRegistration(CommandSender sender, Scanner scanner) throws IOException, NoSuchAlgorithmException {
        System.out.println("Введите username для регистрации");
        String newUsername = scanner.nextLine();
        System.out.println("Введите password для регистрации");
        String inputPassword = scanner.nextLine();

        this.salt = PasswordHasher.generateSalt();
        String hashedPassword = PasswordHasher.hashPassword(inputPassword, salt);

        CommandWrapper registerCommand = new CommandWrapper(
                "register",
                new String[]{},
                null,
                newUsername,
                hashedPassword,
                salt
        );

        sender.sendCommand(registerCommand);
        Response response = sender.receiveResponse();
        System.out.println(response.getData());

        if (response.getData().toString().contains("успешно")) {
            this.username = newUsername;
            this.password = inputPassword;
        }

        handleLogin(sender, scanner);
    }

    private void handleLogin(CommandSender sender, Scanner scanner) throws IOException, NoSuchAlgorithmException {
        System.out.println("Введите username");
        this.username = scanner.nextLine();
        System.out.println("Введите password");
        this.password = scanner.nextLine();

        // Получаем соль для пользователя
        CommandWrapper getSaltCommand = new CommandWrapper(
                "get_salt",
                new String[]{username},
                null,
                username,
                "",
                ""
        );
        sender.sendCommand(getSaltCommand);
        Response saltResponse = sender.receiveResponse();
        this.salt = saltResponse.getData().toString();

        if (salt == null || salt.isEmpty()) {
            System.out.println("Пользователь не найден");
            return;
        }

        // аут
        String hashedPassword = PasswordHasher.hashPassword(password, salt);
        CommandWrapper authCommand = new CommandWrapper(
                "auth",
                new String[]{},
                null,
                username,
                hashedPassword,
                salt
        );
        sender.sendCommand(authCommand);
        Response authResponse = sender.receiveResponse();
        System.out.println(authResponse.getData());
    }

    private void interactWithServer(CommandSender sender, Scanner scanner) throws IOException, NoSuchAlgorithmException {
        System.out.println("Подключено к серверу. Команды: (help, exit, info, show, update_id, remove_by_id, clear, " +
                "add, remove_greater, add_if_max, max_by_coordinates, count_less_than_house, " +
                "count_greater_than_house, execute_script, history)");

        String hashedPassword = PasswordHasher.hashPassword(password, salt);

        while (true) {
            System.out.print("> ");
            String userInput = scanner.nextLine().trim();
            if (userInput.isEmpty()) continue;

            String[] parts = userInput.split("\\s+");
            String commandName = parts[0];
            String[] args = parts.length > 1 ? Arrays.copyOfRange(parts, 1, parts.length) : new String[0];

            /**
             String[] parts = userInput.split(" ");
             String commandName = parts[0];
             String[] args = Arrays.copyOfRange(parts, 1, parts.length);**/

            if (commandName.equalsIgnoreCase("exit")) {
                break;
            }

            Object data = null;
            if (commandName.equalsIgnoreCase("add")) {
                data = createObjectForAddCommand(scanner);
            }

            CommandWrapper command = new CommandWrapper(
                    commandName,
                    args,
                    data,
                    username,
                    hashedPassword,
                    salt
            );

            try {
                sender.sendCommand(command);
                Response response = sender.receiveResponse();
                System.out.println(response.getData());
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Ошибка при обмене данными с сервером", e);
                break;
            }
        }
    }

    private Object createObjectForAddCommand(Scanner scanner) {
        MyClass newObject = new MyClass();
        new Filler().Fill(newObject, scanner);
        return newObject;
    }
}