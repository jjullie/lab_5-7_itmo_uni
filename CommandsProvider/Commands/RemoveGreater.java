package CommandsProvider.Commands;

import CommandsProvider.Command;
import MyClass.MyClass;

import java.util.Iterator;
import java.util.LinkedHashSet;

public class RemoveGreater implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final int id;

    public RemoveGreater(LinkedHashSet<MyClass> collection, int id) {
        this.collection = collection;
        this.id = id;
    }

    @Override
    public String execute(Object[] args, Object data) {
        if (args.length < 2) {
            return "Ошибка: Не указан id. Использование: remove_greater <id>";
        }

        try {
            int inputId = Integer.parseInt((String) args[1]);
            if (inputId < 0) {
                return "Ошибка: id должно быть положительным числом";
            }
            if (collection == null) {
                return "Ошибка: Коллекция не инициализирована";
            }
            if (collection.isEmpty()) {
                return "Коллекция пуста";
            }

            Iterator<MyClass> iterator = collection.iterator();
            int removedCount = 0;
            while (iterator.hasNext()) {
                MyClass element = iterator.next();
                if (element.getId() > inputId) {
                    iterator.remove();
                    removedCount++;
                }
            }

            return "Удалено элементов: " + removedCount;
        } catch (NumberFormatException e) {
            return "Ошибка: id должен быть целым числом";
        }
    }
    @Override
    public String getDescription() {
        return "remove_greater: Удалить из коллекции все элементы, превышающие заданный";
    }
}