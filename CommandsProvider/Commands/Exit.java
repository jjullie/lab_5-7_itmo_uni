package CommandsProvider.Commands;

import CommandsProvider.Command;
import DataProvider.DataProvider;
import MyClass.*;
import java.util.LinkedHashSet;

public class Exit implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final DataProvider dataProvider;
    private final String filename;


    public Exit(LinkedHashSet<MyClass> collection, DataProvider dataProvider, String filename) {
        this.collection = collection;
        this.dataProvider = dataProvider;
        this.filename = filename;
    }

    @Override
    public String execute(Object[] args, Object data) {
        try {
            // Сохраняем коллекцию перед выходом
            dataProvider.Save(collection, filename);
            String message = "Данные сохранены в " + filename + ". Завершение работы.";
            System.exit(0);
            return message; // Хотя System.exit() завершит программу, это нужно для компиляции
        } catch (Exception e) {
            return "Ошибка при сохранении данных: " + e.getMessage();
        }
    }

    @Override
    public String getDescription() {
        return "exit:  Завершить программу";
    }
}