package CommandsProvider.Commands;

import CommandsProvider.Command;
import MyClass.MyClass;
import server.DatabaseManager;
import server.User;

import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.Scanner;

public class UpdateId implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final DatabaseManager dbManager;
    private final Scanner scanner;

    public UpdateId(LinkedHashSet<MyClass> collection, DatabaseManager dbManager) {
        this.collection = collection;
        this.dbManager = dbManager;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public String execute(Object[] args, Object data) {
        try {

            if (args == null || args.length < 2) {
                return "Ошибка: Необходимо указать ID объекта и пользователя";
            }

            int id;
            try {
                id = Integer.parseInt(args[0].toString());
            } catch (NumberFormatException e) {
                return "Ошибка: Неверный формат ID";
            }


            if (!(args[1] instanceof User)) {
                return "Ошибка: Неверные данные пользователя";
            }
            User user = (User) args[1];


            if (!(data instanceof MyClass)) {
                return "Ошибка: Неверный формат данных для обновления";
            }
            MyClass updatedObj = (MyClass) data;


            MyClass existingObj = collection.stream()
                    .filter(obj -> obj.getId() == id)
                    .findFirst()
                    .orElse(null);

            if (existingObj == null) {
                return "Объект с ID " + id + " не найден";
            }


            if (!existingObj.getusername().equals(user.getusername())) {
                return "Ошибка: Вы не можете обновлять чужие объекты";
            }


            updatedObj.setId(id);
            updatedObj.setusername(user.getusername());
            updatedObj.SetCreationDate(existingObj.getCreationDate()); // Сохраняем оригинальную дату создания


            if (!dbManager.updateObj(updatedObj, user.getId(), user.getusername())) {
                return "Ошибка: Не удалось обновить объект в базе данных";
            }

            collection.remove(existingObj);
            collection.add(updatedObj);

            return "Объект с ID " + id + " успешно обновлен";

        } catch (SQLException e) {
            return "Ошибка базы данных: " + e.getMessage();
        } catch (Exception e) {
            return "Ошибка при обновлении объекта: " + e.getMessage();
        }
    }


    @Override
    public String getDescription() {
        return "update_id id {element}: Обновить значение элемента коллекции по ID (только ваши элементы)";
    }
}