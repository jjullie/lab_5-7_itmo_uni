package CommandsProvider.Commands;

import java.util.LinkedHashSet;
import CommandsProvider.Command;
import MyClass.*;

public class CountGreaterThanHouse implements Command {
    private final LinkedHashSet<MyClass> collection;

    public CountGreaterThanHouse(LinkedHashSet<MyClass> collection) {
        this.collection = collection;
    }

    @Override
    public String execute(Object[] args, Object data) {
        if (args.length < 2) {
            return "Использование: count_greater_than_house number";
        }
        if (collection == null){
            return "Коллекция не инициализирована";
        }
        if (collection.isEmpty()){
            return "Коллекция пуста";
        }

        try {
            int houseNumber = Integer.parseInt((String) args[1]);
            House comparisonHouse = new House();
            comparisonHouse.SetYear(houseNumber);

            long count = collection.stream()
                    .filter(obj -> obj.getHouse() != null && obj.getHouse().compareTo(comparisonHouse) > 0)
                    .count();

            return "Количество элементов с house > " + houseNumber + ": " + count;

        } catch (NumberFormatException e) {
            return "Ошибка: номер дома должен быть числом";
        } catch (IllegalArgumentException e) {
            return "Ошибка: " + e.getMessage();
        }
    }

    @Override
    public String getDescription(){
        return "count_greater_than_house:  Вывести количество элементов, значение поля house которых больше заданного";
    }

}
