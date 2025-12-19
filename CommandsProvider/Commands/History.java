package CommandsProvider.Commands;

import CommandsProvider.Command;

import java.util.LinkedList;
import java.util.Queue;

public class History implements Command {
    private static final int MAX_HISTORY_SIZE = 6;
    private static final Queue<String> commandHistory = new LinkedList<>();


    public static void addToHistory(String commandName) {
        if (commandHistory.size() >= MAX_HISTORY_SIZE) {
            commandHistory.poll(); // Удаляем самую старую команду
        }
        commandHistory.offer(commandName); // Добавляем новую команду
    }

    @Override
    public String execute(Object[] args, Object data) {
        if (commandHistory.isEmpty()) {
            return "История команд пуста";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Последние выполненные команды (").append(commandHistory.size())
                .append(" из ").append(MAX_HISTORY_SIZE).append("):\n");

        int counter = 1;
        for (String command : commandHistory) {
            sb.append(counter++).append(". ").append(command).append("\n");
        }

        return sb.toString();
    }


    @Override
    public String getDescription() {
        return "history: выводит историю выполненных команд (последние 6 команд)";
    }
}