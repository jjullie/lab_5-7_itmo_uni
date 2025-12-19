package server;
import CommandsProvider.CommandManager;
import MyClass.MyClass;
import client.CommandWrapper;

import java.net.*;
import java.io.*;
import java.nio.*;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.*;


public class Server {
    public final static int port = 8808;
    private final static Logger logger = Logger.getLogger(Server.class.getName());
    private final ExecutorService requestReaderPool;
    private final ExecutorService requestProcessorPool;
    private CommandManager commandManager;
    private LinkedHashSet<MyClass> collection;
    private DatabaseManager dbManager;

    public static void main(String[] args) {
        try{
            new Server().start();
        }catch(IOException | SQLException e){
            logger.log(Level.SEVERE, "Сервер завершил работу с ошибкой", e);
        }
    }

    public Server() throws IOException, SQLException {
        this.dbManager = new DatabaseManager("jdbc:postgresql://localhost:5432/collection_db",
                "s467023",
                "QCNh)8592");
        this.collection = DatabaseManager.loadCollection();
        this.commandManager = new CommandManager(new Date(), collection, dbManager);


        this.requestReaderPool = Executors.newCachedThreadPool();
        this.requestProcessorPool = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors()
        );

        /**
         String filename = System.getenv("FILENAME");
         if (filename == null || filename.isEmpty()) {
         filename = "data.xml"; // Значение по умолчанию
         logger.log(Level.INFO, "Использустя файл по умолчанию");
         }
         DataProvider dp = new DataProvider();
         this.collection = dp.Load(filename).stream()
         .sorted(Comparator.comparing(MyClass::getName))
         .collect(Collectors.toCollection(LinkedHashSet::new));

         this.commandManager = new CommandManager(new Date(), collection, dp, filename, 0);
         **/


    }

    public void start() throws IOException {
        try (ServerSocketChannel serverChannel = ServerSocketChannel.open()) {
            serverChannel.bind(new InetSocketAddress(port));
            ///Переводит сервер в неблокирующий режим (configureBlocking(false)).
            serverChannel.configureBlocking(false);
            logger.log(Level.INFO, "Сервер запущен на порту " + port);

            Selector selector = Selector.open();
            ///Регистрирует в Selector для обработки событий (OP_ACCEPT).
            ///указывает, что мы хотим получать уведомления, когда канал готов принять новое подключение
            serverChannel.register(selector, SelectionKey.OP_ACCEPT);

            while (true) {
                selector.select();  ///ожидает активности (новые подключения или данные).
                Set<SelectionKey> selectedKeys = selector.selectedKeys();
                Iterator<SelectionKey> iter = selectedKeys.iterator();

                while (iter.hasNext()) {
                    SelectionKey key = iter.next();
                    iter.remove();

                    if (key.isAcceptable()) {
                        SocketChannel client = serverChannel.accept();
                        client.configureBlocking(false);
                        /// Регистрируем клиентский канал для чтения
                        client.register(selector, SelectionKey.OP_READ);
                        logger.log(Level.INFO, "Новое подключение: " + client.getRemoteAddress());
                    }

                    if (key.isReadable()) {
                        handleClient(key);  /// Передаем SelectionKey вместо Socket
                    }
                }
            }
        }
    }

    ///обрабатывает входящие команды от клиента
    public void handleClient(SelectionKey key) throws IOException {
        SocketChannel client = (SocketChannel) key.channel();
        try {
            CommandWrapper command = readCommand(client);
            if (command == null) {
                client.close();
                return;
            }

            Response response = processCommand(command);
            sendResponse(client, response);
        } catch (Exception e) {
            logger.log(Level.WARNING, "Ошибка обработки команды", e);
            client.close();
        }
    }


    private CommandWrapper readCommand(SocketChannel client) throws IOException, ClassNotFoundException {
        try {
            // Читаем размер команды
            ByteBuffer sizeBuffer = ByteBuffer.allocate(4);
            while (sizeBuffer.hasRemaining()) {
                if (client.read(sizeBuffer) == -1) {
                    return null;
                }
            }
            sizeBuffer.flip();
            int size = sizeBuffer.getInt();

            // Читаем саму команду
            ByteBuffer commandBuffer = ByteBuffer.allocate(size);
            while (commandBuffer.hasRemaining()) {
                if (client.read(commandBuffer) == -1) {
                    return null;
                }
            }
            commandBuffer.flip();

            // Десериализуем команду
            ObjectInputStream ois = new ObjectInputStream(
                    new ByteArrayInputStream(commandBuffer.array(), 0, commandBuffer.limit()));
            return (CommandWrapper) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            logger.log(Level.WARNING, "Ошибка чтения команды", e);
            throw e;
        }
    }

    private Response processCommand(CommandWrapper command) {
        try {

            if ("get_salt".equalsIgnoreCase(command.getCommandName())) {
                String salt = dbManager.getUserSalt(command.getUserName());
                return new Response(salt != null ? salt : "");
            }


            if ("register".equalsIgnoreCase(command.getCommandName())) {
                try {
                    if (dbManager.registerUser(command.getUserName(),
                            command.getPasswordHash(),
                            command.getSalt())) {
                        return new Response("OK");
                    }
                } catch (SQLException e) {
                    return new Response("ERROR: " + e.getMessage());
                }
            }

            if ("auth".equalsIgnoreCase(command.getCommandName())) {
                User user = dbManager.authenticate(
                        command.getUserName(),
                        command.getPasswordHash()
                );
                if (user != null) {
                    return new Response("Аутентификация успешна");
                } else {
                    return new Response("Ошибка аутентификации: неверные учетные данные");
                }
            }

            // аут
            User user = dbManager.authenticate(
                    command.getUserName(),
                    command.getPasswordHash()
            );

            if (user == null) {
                return new Response("Ошибка аутентификации: неверные учетные данные");
            }

            if (command.getCommandName().equalsIgnoreCase("add")) {
                try {
                    MyClass obj = (MyClass) command.getData(); // Проверка здесь
                    dbManager.addObject(obj, user.getId(), user.getusername());
                } catch (ClassCastException e) {
                    return new Response("Ошибка: Неверный тип данных для добавления");
                }
            }

            // рез
            synchronized (collection) {
                String result = commandManager.SearchCommand(
                        command.getCommandName(),
                        command.getArgs(),
                        command.getData(),
                        user
                );

                if (isModifyingCommand(command.getCommandName())) {
                    collection = dbManager.loadCollection();
                }
                return new Response(result);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Ошибка обработки команды", e);
            return new Response("Ошибка: " + e.getMessage());
        }
    }

    private boolean isModifyingCommand(String commandName) {
        return commandName.equals("add") || commandName.equals("update_id") ||
                commandName.equals("remove_by_id") || commandName.equals("clear") ||
                commandName.equals("remove_greater") || commandName.equals("add_if_max");
    }


    private void sendResponse(SocketChannel client, Response response) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(response);
        oos.flush();
        byte[] data = baos.toByteArray();

        ByteBuffer sizeBuf = ByteBuffer.allocate(4).putInt(data.length);
        sizeBuf.flip();
        while (sizeBuf.hasRemaining()) {
            client.write(sizeBuf);
        }

        ByteBuffer dataBuf = ByteBuffer.wrap(data);
        while (dataBuf.hasRemaining()) {
            client.write(dataBuf);
        }
    }
}