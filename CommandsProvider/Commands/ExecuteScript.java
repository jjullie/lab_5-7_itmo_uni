package CommandsProvider.Commands;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashSet;
import CommandsProvider.*;
import MyClass.MyClass;
import server.User;

public class ExecuteScript implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final Date initializationDate;
    private static final int MAX_RECURSION_DEPTH = 10;
    private static int currentRecursionDepth = 0;

    public ExecuteScript(LinkedHashSet<MyClass> collection, Date initializationDate) {
        this.collection = collection;
        this.initializationDate = initializationDate;
    }

    /*точка для входа команды
    передает аргумент с именем файла*/
    @Override
    public String execute(Object[] args, Object data) {
        if (args.length < 2) {
            return "Необходимо указать имя файла скрипта";
        }

        String fileName = (String) args[1];
        return executeScriptCommands(fileName, data);
    }

    private String executeScriptCommands(String fileName, Object data) {
        if (currentRecursionDepth >= MAX_RECURSION_DEPTH) {
            return "Ошибка: превышена максимальная глубина вложенности скриптов (" + MAX_RECURSION_DEPTH + ")";
        }

        currentRecursionDepth++;
        StringBuilder result = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    result.append(processCommand(line, data)).append("\n");
                }
            }
        } catch (IOException e) {
            result.append("Ошибка при чтении файла скрипта: ").append(e.getMessage());
        } finally {
            currentRecursionDepth--;
        }

        return result.toString();
    }

    private String processCommand(String command, Object data) {
        if (command.startsWith("execute_script")) {
            return "Ошибка: выполнение скриптов внутри скрипта запрещено!";
        }

        try {
            String[] parts = command.split(" ");
            String commandName = parts[0];
            String[] args = Arrays.copyOfRange(parts, 1, parts.length);
            CommandManager commandManager = new CommandManager(
                    initializationDate,
                    collection,
                    null, // dataProvider
                    null, // filename
                    0    // idToUpdate
            );
            User user = new User(-1, "script", "script_user", "");

            return commandManager.SearchCommand(commandName, args, data, user);
            //return commandManager.SearchCommand(commandName, args, data, username);
        } catch (Exception e) {
            return "Ошибка при выполнении команды '" + command + "': " + e.getMessage();
        }
    }

    @Override
    public String getDescription() {
        return "execute_script:  Cчитать и исполнить скрипт из указанного файла. В скрипте содержатся команды в таком же виде, в котором их вводит пользователь в интерактивном режиме.";
    }
}