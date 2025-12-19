package CommandsProvider.Commands;

import CommandsProvider.*;
import java.util.Map;


public class Help implements Command {
        private final CommandManager commandManager;


        public Help(CommandManager commandManager) {
            this.commandManager = commandManager;
        }

    @Override
    public String execute(Object[] args, Object data) {
        StringBuilder sb = new StringBuilder("Доступные команды:\n");
        commandManager.getCommands().forEach((name, cmd) -> {
            sb.append(name).append(" - ").append(cmd.getDescription()).append("\n");
        });
        return sb.toString();
    }

        @Override
        public String getDescription () {
            return "help : вывести справку по доступным командам";
        }
}

