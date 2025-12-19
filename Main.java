/**import CommandsProvider.CommandManager;
import DataProvider.DataProvider;
import MyClass.*;

import java.util.*;


public class Main {
    public static void main(String[] args) {
        DataProvider dp = new DataProvider(); //сохранение и загрузка данных
        //String filename = "data.xml";
        // Получаем имя файла из переменной окружения "FILENAME"
        String filename = System.getenv("FILENAME");
        if (filename == null || filename.isEmpty()) {
            filename = "data.xml"; // Значение по умолчанию
            System.out.println("Переменная FILENAME не задана. Используется файл по умолчанию: " + filename);
        }
        LinkedHashSet<MyClass> link = dp.Load(filename);
        Scanner scanner = new Scanner(System.in);
        Date initializationDate = new Date();
        int id = 0;
        CommandManager cm = new CommandManager(initializationDate, link, dp, filename, id);

        while (true) {
            System.out.println("Команда: (help, exit, info, show, update_id, remove_by_id, clear, save, add, remove_greater, " +
                    "add_if_max, max_by_coordinates, count_less_than_house, count_greater_than_house, execute_script, history)");
            String userLine = scanner.nextLine();  //чтение команды
            cm.SearchCommand(userLine);  //выполнение команды
        }
    }
}
**/
