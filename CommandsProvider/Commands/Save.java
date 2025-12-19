package CommandsProvider.Commands;
import CommandsProvider.Command;
import DataProvider.DataProvider;
import MyClass.MyClass;
import server.DatabaseManager;

import java.util.LinkedHashSet;

public class Save implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final String filename;
    private final DataProvider dataProvider;
    private final DatabaseManager dbManager;


    public Save(LinkedHashSet<MyClass> collection, String filename, DataProvider dataProvider) {
        this.collection = collection;
        this.filename = filename;
        this.dataProvider = dataProvider;
        this.dbManager = null;
    }


    public Save(LinkedHashSet<MyClass> collection, DatabaseManager dbManager) {
        this.collection = collection;
        this.dbManager = dbManager;
        this.dataProvider = null;
        this.filename = null;
    }

    @Override
    public String execute(Object[] args, Object data) {
        if (collection == null) {
            return "Коллекция не инициализирована";
        }
        if (collection.isEmpty()) {
            return "Коллекция пуста";
        }

        if (dbManager != null) {
            return "Данные сохраняются в базу данных автоматически";
        } else if (dataProvider != null) {
            String saveFilename = (args != null && args.length > 0) ? (String) args[0] : filename;
            dataProvider.Save(collection, saveFilename);
            return "Коллекция успешно сохранена в файл: " + saveFilename;
        } else {
            return "Не настроен способ сохранения (нет DataProvider или DatabaseManager)";
        }
    }

    @Override
    public String getDescription() {
        if (dbManager != null) {
            return "save: Данные сохраняются в базу данных автоматически";
        } else {
            return "save [filename]: Сохранить коллекцию в файл (по умолчанию: " + filename + ")";
        }
    }
}
/**
public class Save implements Command {
    private final LinkedHashSet<MyClass> collection;
    private final String filename;
    private final DataProvider dataProvider;

    public Save(LinkedHashSet<MyClass> collection, String filename, DataProvider dataProvider) {
        this.collection = collection;
        this.filename = filename;
        this.dataProvider = dataProvider;
    }

    @Override
    public String execute(Object[] args, Object data) {
        if (collection == null) {
            return "Коллекция не инициализирована";
        }
        if (collection.isEmpty()) {
            return "Коллекция пуста";
        }

        String saveFilename = (args.length > 1) ? (String) args[1] : filename;
        dataProvider.Save(collection, saveFilename);
        return "Коллекция успешно сохранена в файл: " + saveFilename;
    }

    @Override
    public String getDescription() {
        return "save [filename]: Сохранить коллекцию в файл (по умолчанию: " + filename + ")";
    }
}
**/