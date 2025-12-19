package CommandsProvider.Commands;

import CommandsProvider.Command;
import MyClass.MyClass;
import java.util.LinkedHashSet;

public class Show implements Command {

    private final LinkedHashSet<MyClass> collection;

    public Show(LinkedHashSet<MyClass> collection) {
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

        StringBuilder sb = new StringBuilder("Элементы коллекции:\n");
        for (MyClass element : collection) {
            sb.append(element).append("\n");
        }
        return sb.toString();
    }

    @Override
    public String getDescription() {
        return "show:  Вывести в стандартный поток вывода все элементы коллекции в строковом представлении";
    }
}
