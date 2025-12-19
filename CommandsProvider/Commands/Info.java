package CommandsProvider.Commands;
import CommandsProvider.Command;
import MyClass.MyClass;

import java.util.Date;
import java.util.LinkedHashSet;

public class Info implements Command {
    private  final LinkedHashSet<MyClass> collection;
    private final String initializationDate;

    public Info(LinkedHashSet<MyClass> collection, Date initializationDate){
        this.collection = collection;
        this.initializationDate = initializationDate.toString();

        }

    @Override
    public String execute(Object[] args, Object data) {
        StringBuilder sb = new StringBuilder();

        if (collection == null) {
            sb.append("Коллекция не инициализирована\n");
            return sb.toString();
        }

        sb.append("Тип коллекции: ").append(collection.getClass().getSimpleName()).append("\n");

        if (initializationDate != null) {
            sb.append("Дата инициализации: ").append(initializationDate).append("\n");
        } else {
            sb.append("Неизвестна дата инициализации\n");
        }

        sb.append("Количество элементов: ").append(collection.size()).append("\n");

        if (!collection.isEmpty()) {
            sb.append("Первый элемент: ").append(collection.iterator().next()).append("\n");
            MyClass last = null;
            for (MyClass item : collection) {
                last = item;
            }
            sb.append("Последний элемент: ").append(last).append("\n");
        } else {
            sb.append("Коллекция пуста\n");
        }

        return sb.toString();
    }


    @Override
    public String getDescription(){
        return "info:  Вывести в стандартный поток вывода информацию о коллекции (тип, дата инициализации, количество элементов и т.д.)";
    }
}
