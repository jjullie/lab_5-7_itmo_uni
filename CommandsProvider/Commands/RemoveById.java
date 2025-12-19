package CommandsProvider.Commands;
import CommandsProvider.Command;
import MyClass.MyClass;
import server.DatabaseManager;
import server.User;

import java.util.Iterator;
import java.util.LinkedHashSet;
public class RemoveById implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final DatabaseManager dbManager;

    public RemoveById(LinkedHashSet<MyClass> collection, DatabaseManager dbManager) {
        this.collection = collection;
        this.dbManager = dbManager;
    }

    @Override
    public String execute(Object[] args, Object data) {
        try {
            int idToRemove = Integer.parseInt(args[0].toString());
            User user = (User) args[1];

            if (dbManager.removeObj(idToRemove, user.getId(), user.getusername())) {
                collection.removeIf(element -> element.getId() == idToRemove);
                return "Элемент с ID " + idToRemove + " успешно удален";
            } else {
                return "Элемент с ID " + idToRemove + " не найден или не принадлежит вам";
            }
        } catch (Exception e) {
            return "Ошибка при удалении элемента: " + e.getMessage();
        }
    }

/**
public class RemoveById implements Command {
    private final LinkedHashSet<MyClass> collection;

    public RemoveById(LinkedHashSet<MyClass> collection) {
        this.collection = collection;
    }

    @Override
    public String execute(Object[] args, Object data) {
        if (args.length < 2) {
            return "Использование: remove_by_id id";
        }
        if (collection == null) {
            return "Коллекция не инициализирована";
        }
        if (collection.isEmpty()) {
            return "Коллекция пуста";
        }

        try {
            int idToRemove = Integer.parseInt((String) args[1]);
            Iterator<MyClass> iterator = collection.iterator();
            while (iterator.hasNext()) {
                MyClass element = iterator.next();
                if (element.getId() == idToRemove) {
                    iterator.remove();
                    return "Элемент с ID " + idToRemove + " успешно удален";
                }
            }
            return "Элемент с ID " + idToRemove + " не найден";
        } catch (NumberFormatException e) {
            return "Ошибка: ID должен быть числом";
        }
    }
 **/

    @Override
    public String getDescription(){
        return "remove_by_id:  Удалить элемент из коллекции по его id";
    }
}
