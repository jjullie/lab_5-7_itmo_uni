package CommandsProvider.Commands;
import CommandsProvider.Command;
import MyClass.*;
import server.DatabaseManager;
import server.User;

import java.util.LinkedHashSet;

public class Clear implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final DatabaseManager dbManager;

    public Clear(LinkedHashSet<MyClass> collection, DatabaseManager dbManager) {
        this.collection = collection;
        this.dbManager = dbManager;
    }

    @Override
    public String execute(Object[] args, Object data) {
        try {
            User user = (User) args[0];
            dbManager.clearCollection(user.getId(), user.getusername());

            // Безопасная проверка на null
            collection.removeIf(obj ->
                    obj != null &&
                            obj.getusername() != null &&
                            obj.getusername().equals(user.getusername())
            );

            return "Ваши объекты успешно удалены";
        } catch (Exception e) {
            return "Ошибка при очистке коллекции: " + e.getMessage();
        }
    }

    @Override
    public String getDescription() {
        return "clear: Очистить коллекцию (только ваши элементы)";
    }
}
/**
public class Clear implements Command {
    private final LinkedHashSet<MyClass> collection;

    public Clear(LinkedHashSet<MyClass> collection) {
        this.collection = collection;
    }

    @Override
    public String execute(Object[] args, Object data) {
        if (collection == null) {
            return "Коллекция не инициализирована";
        }

        if (collection.isEmpty()) {
            return "Коллекция пуста";
        }

        collection.clear();
        return "Коллекция очищена";
    }

    @Override
    public String getDescription(){
        return "clear:  Очистить коллекцию";
    }
}**/