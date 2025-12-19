package MyClass;

import java.util.Scanner;


//ввод команд пользователя
public class Filler {
    public void Fill(MyClass cl, Scanner scanner) {

        ///Scanner scanner = new Scanner(System.in);
        House house = new House();


        while (true){
            try{
                System.out.println("Введите имя");
                String name = scanner.nextLine().trim();
                if (name == null || name.trim().isEmpty()){
                    System.out.println("Неподходит");
                }else{
                    cl.SetName(name);
                    break;
                }

            }catch (NumberFormatException e){
                System.out.println("Вводить нужно string");
            }
        }

        while (true) {
            try {
                System.out.println("Введите координату X (<=918): ");
                Double x = Double.parseDouble(scanner.nextLine());

                if (x > 918) {
                    System.out.println("Введите координату <= 918");
                } else {
                    Coordinates coords = new Coordinates();
                    coords.SetX(x);
                    cl.SetCoordinates(coords);
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Неподходит");
            }
        }

        while (true){
            try {
                System.out.println("Введите координату y");
                Float y = Float.parseFloat(scanner.nextLine());
                // Получаем текущие координаты (если X уже установлен)
                Coordinates coords = cl.getCoordinates();
                if (coords == null) {
                    coords = new Coordinates();
                }
                coords.SetY(y);
                cl.SetCoordinates(coords);
                break;
            }catch (NumberFormatException e){
                System.out.println("Неподходит");
            }catch (IllegalArgumentException e){
                System.out.println("Ошибка: " + e.getMessage());
            }
        }

        while (true){
            try{
                System.out.println("Введите количество комнат");
                Integer numberOfRooms = Integer.parseInt(scanner.nextLine());
                if (numberOfRooms <= 0|| numberOfRooms == null){
                    System.out.println("Должно быть больше 0");
                }else{
                    cl.SetnumberOfRooms(numberOfRooms);
                    break;
                }
            }catch (NumberFormatException e){
                System.out.println("Неподходит");
            }
        }

        while (true) {
            try {
                System.out.println("Введите area: ");
                double area = Double.parseDouble(scanner.nextLine());
                if (area <= 0) {
                    System.out.println("Неподходит");
                } else {
                    cl.SetArea((float) area);
                    break;
                }
            } catch(NumberFormatException e){
            System.out.println("Вводить нужно float");
            }
        }

        while (true) {
            try {
                System.out.println("Введите год постройки дома (0 < год ≤ 292): ");
                int year = Integer.parseInt(scanner.nextLine());
                house.SetYear(year);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Вводить надо int");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        while (true) {
            try {
                System.out.println("Введите количество этажей: ");
                long floors = Long.parseLong(scanner.nextLine());
                house.SetNumberOfFloors(floors);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Вводить надо long");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        while (true) {
            try {
                System.out.println("Введите количество квартир на этаже: ");
                int flats = Integer.parseInt(scanner.nextLine());
                house.SetNumberOfFlatsOnFloor(flats);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Вводить надо int");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        while (true) {
            try {
                System.out.println("Введите количество лифтов: ");
                long lifts = Long.parseLong(scanner.nextLine());
                house.SetNumberOfLifts(lifts);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Вводить надо long");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        System.out.println("Введите furnish (DESIGNER, NONE, FINE, BAD, LITTLE): ");
        String furnishInput = scanner.nextLine().toUpperCase();
        try {
            MyClass.Furnish furnish = MyClass.Furnish.valueOf(furnishInput);
            cl.Furnish(furnish);
        } catch (IllegalArgumentException e) {
            System.out.println("Некорректное значение furnish, установлено значение по умолчанию: NONE");
            cl.Furnish(MyClass.Furnish.NONE);
        }

        System.out.println("Введите view (STREET, YARD, PARK, BAD, TERRIBLE): ");
        String viewInput = scanner.nextLine().toUpperCase();
        try {
            MyClass.View view = MyClass.View.valueOf(viewInput);
            cl.setView(view);
        } catch (IllegalArgumentException e) {
            System.out.println("Некорректное значение view, установлено значение по умолчанию: STREET");
            cl.setView(MyClass.View.STREET);
        }

        System.out.println("Введите transport (FEW, NONE, NORMAL): ");
        String transportInput = scanner.nextLine().toUpperCase();
        try {
            MyClass.Transport transport = MyClass.Transport.valueOf(transportInput);
            cl.setTransport(transport);
        } catch (IllegalArgumentException e) {
            System.out.println("Некорректное значение transport, установлено значение по умолчанию: NONE");
            cl.setTransport(MyClass.Transport.NONE);
        }
        cl.setHouse(house);
    }


}
