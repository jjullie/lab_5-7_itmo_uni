package CommandsProvider;

import CommandsProvider.Commands.*;
import DataProvider.DataProvider;
import MyClass.*;
import server.DatabaseManager;
import server.User;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Map;


public class CommandManager {
    //полня
    private final Map<String, Command> commands = new HashMap<>();
    private final Date initializationDate;
    private final LinkedHashSet<MyClass> collection;
    private DataProvider dataProvider;
    private String filename;
    private int id;
    private DatabaseManager dbManager;

    public CommandManager(Date initializationDate, LinkedHashSet<MyClass> collection,
                          DataProvider dataProvider, String filename,
                          int id) {
        this.initializationDate = initializationDate;
        this.collection = collection;
        this.dataProvider = dataProvider;
        this.filename = filename;
        this.id = id;
        initializeCommands();
    }

    public CommandManager(Date initializationDate, LinkedHashSet<MyClass> collection, DatabaseManager dbManager) {
        this.initializationDate = initializationDate;
        this.collection = collection;
        this.dbManager = dbManager;
        initializeCommands();
    }

    /**метод создает экземпляры классов команд и передает им необходимые зависимости.
    каждая команда получает только то, что ей действительно нужно.**/
    private void initializeCommands() {
        commands.put("help", new Help(this));
        commands.put("exit", new Exit(collection, dataProvider, filename)); // Передаем зависимости
        commands.put("add", new Add(collection, dbManager));
        commands.put("show", new Show(collection));
        commands.put("info", new Info(collection, initializationDate));
        commands.put("update_id", new UpdateId(collection, dbManager));
        if (dbManager != null) {
            commands.put("save", new Save(collection, dbManager));
        } else if (dataProvider != null) {
            commands.put("save", new Save(collection, filename, dataProvider));
        }
        commands.put("remove_by_id", new RemoveById(collection, dbManager));
        commands.put("add_if_max", new AddIfMax(collection, dbManager));
        commands.put("clear", new Clear(collection, dbManager));
        commands.put("count_less_than_house", new CountLessThanHouse(collection));
        commands.put("count_greater_than_house", new CountGreaterThanHouse(collection));
        commands.put("remove_greater", new RemoveGreater(collection,id));
        commands.put("max_by_coordinates", new MaxByCoordinates(collection));
        commands.put("history", new History());
        commands.put("execute_script", new ExecuteScript(collection, initializationDate));


    }

    public String SearchCommand(String commandName, Object[] args, Object data, User user) {
        // Нормализуем имя команды (убираем лишние пробелы)
        commandName = commandName.trim().toLowerCase();

        if (!commands.containsKey(commandName)) {
            return "Команда не найдена. Введите 'help' для списка команд.";
        }

        History.addToHistory(commandName);

        // Создаем новый массив аргументов с учетом пользователя
        Object[] commandArgs;
        if (requiresUser(commandName)) {
            commandArgs = new Object[args != null ? args.length + 1 : 1];
            if (args != null) {
                System.arraycopy(args, 0, commandArgs, 0, args.length);
            }
            commandArgs[commandArgs.length - 1] = user;  // Добавляем пользователя в конец
        } else {
            commandArgs = args != null ? args : new Object[0];  // Если команда не требует пользователя
        }

        try {
            return commands.get(commandName).execute(commandArgs, data);
        } catch (Exception e) {
            return "Ошибка выполнения команды: " + e.getMessage();
        }
    }

    // Проверяем, требует ли команда передачи пользователя
    private boolean requiresUser(String commandName) {
        return commandName.equals("add") ||
                commandName.equals("update_id") ||
                commandName.equals("remove_by_id") ||
                commandName.equals("clear") ||
                commandName.equals("remove_greater");
    }

    /**
    public String SearchCommand(String commandName, Object[] args, Object data, User user) {
        //String[] wordsInLine = userLine.split(" ");
        //String commandName = wordsInLine[0];
        if (!commands.containsKey(commandName.toLowerCase())) {
            return "Команда не найдена. Введите 'help' для списка команд.";
        }

        History.addToHistory(commandName);

        if (commands.containsKey(commandName)) {
            try {
                // Возвращаем результат выполнения команды
                return commands.get(commandName).execute(args, data);
            } catch (Exception e) {
                return "Ошибка выполнения команды: " + e.getMessage();
            }
        } else {
            return "Команда не найдена. Введите 'help' для списка команд.";
        }
    }
     **/

    public Map<String, Command> getCommands() {
        return commands;
    }
}





