package CommandsProvider.Commands;

import java.util.LinkedHashSet;

import CommandsProvider.Command;
import MyClass.MyClass;

public class MaxByCoordinates implements Command {
    private final LinkedHashSet<MyClass> collection;

    public MaxByCoordinates(LinkedHashSet<MyClass> collection) {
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

        MyClass maxAreaElement = null;
        for (MyClass element : collection) {
            if (maxAreaElement == null || element.getArea() > maxAreaElement.getArea()) {
                maxAreaElement = element;
            }
        }

        if (maxAreaElement != null) {
            return "Элемент с максимальным area:\n" + maxAreaElement;
        } else {
            return "Не удалось найти элемент с максимальным area";
        }
    }


    @Override
    public String getDescription(){
        return "max_by_coordinates:  Вывести любой объект из коллекции, значение поля coordinates которого является максимальным";
    }
}
