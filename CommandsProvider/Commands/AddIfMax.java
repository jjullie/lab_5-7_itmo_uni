package CommandsProvider.Commands;

import CommandsProvider.Command;
import MyClass.Filler;
import MyClass.MyClass;
import server.DatabaseManager;
import server.User;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Scanner;


public class AddIfMax implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final DatabaseManager dbManager;
    private Scanner scanner;

    public AddIfMax(LinkedHashSet<MyClass> collection, DatabaseManager dbManager) {
        this.collection = collection;
        this.dbManager = dbManager;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public String execute(Object[] args, Object data) {
        try {
            User user = (User) args[0];
            Filler filler = new Filler();
            MyClass newElement = new MyClass();
            filler.Fill(newElement, scanner);

            Optional<MyClass> maxElement = collection.stream()
                    .max((e1, e2) -> Integer.compare(e1.getId(), e2.getId()));

            if (!maxElement.isPresent()) {
                if (dbManager.addObject(newElement, user.getId(), user.getusername())) {
                    collection.add(newElement);
                    return "Коллекция пуста\nЭлемент добавлен, так как коллекция пуста";
                }
            } else if (newElement.getId() > maxElement.get().getId()) {
                if (dbManager.addObject(newElement, user.getId(), user.getusername())) {
                    collection.add(newElement);
                    return "Элемент добавлен, так как его id больше максимального";
                }
            }
            return "Элемент не добавлен, так как его id не превышает максимальный";
        } catch (Exception e) {
            return "Ошибка при добавлении элемента: " + e.getMessage();
        }
    }

    @Override
    public String getDescription() {
        return "add_if_max: Добавить новый элемент в коллекцию, если его значение превышает значение наибольшего элемента этой коллекции";
    }
}