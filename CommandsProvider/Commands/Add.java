package CommandsProvider.Commands;

import CommandsProvider.Command;
import MyClass.MyClass;
import server.DatabaseManager;
import server.User;

import java.util.LinkedHashSet;

public class Add implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final DatabaseManager dbManager;

    public Add(LinkedHashSet<MyClass> collection, DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.collection = collection;
    }

    @Override
    public String execute(Object[] args, Object data) {
        try {

            if (!(data instanceof MyClass)) {
                return "Ошибка: Ожидался объект типа MyClass";
            }
            MyClass obj = (MyClass) data;
            User user = (User) args[0];


            if (obj.getName() == null || obj.getName().isEmpty()) {
                return "Ошибка: Не указано имя объекта";
            }

            if (dbManager.addObject(obj, user.getId(), user.getusername())) {
                collection.add(obj);
                return "Объект успешно добавлен";
            }
            return "Не удалось добавить объект";
        } catch (ClassCastException e) {
            return "Ошибка: Неверный тип данных объекта";
        } catch (Exception e) {
            return "Ошибка при добавлении объекта: " + e.getMessage();
        }
    }

    @Override
    public String getDescription() {
        return "add: Добавить новый элемент в коллекцию";
    }
}