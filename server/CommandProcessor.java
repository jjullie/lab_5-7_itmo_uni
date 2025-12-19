package server;

import CommandsProvider.CommandManager;
import client.CommandWrapper;

import java.util.logging.*;

public class CommandProcessor {
    private static final Logger logger = Logger.getLogger(CommandProcessor.class.getName());
    private final CommandManager commandManager;
    private DatabaseManager dbManager;

    public CommandProcessor(CommandManager commandManager, DatabaseManager dbManager) {
        this.commandManager = commandManager;
        this.dbManager = dbManager;
    }

    public Response process(CommandWrapper commandWrapper) {
        try {
            User user = dbManager.authenticate(
                    commandWrapper.getUserName(),
                    commandWrapper.getPasswordHash()
            );

            if (user == null){
                return new Response("Ошибка аутентификации");
            }

            // Получаем результат выполнения команды
            String result = commandManager.SearchCommand(
                    commandWrapper.getCommandName(),
                    commandWrapper.getArgs(),
                    commandWrapper.getData(),
                    null
            );
            return new Response(result); // Возвращаем реальный результат
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Ошибка обработки команды", e);
            return new Response("Ошибка" + e.getMessage());
        }

    }

}
