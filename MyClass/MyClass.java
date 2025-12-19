package MyClass;

import java.io.Serializable;
import java.time.ZonedDateTime;

public class MyClass implements Serializable {
    private int id;
    private String name;
    private double area;
    private Coordinates coordinates;
    private ZonedDateTime creationDate;
    private int numberOfRooms;
    private Furnish furnish;
    private View view;
    private Transport transport;
    private House house;


    public MyClass() {
        this.id = generateId();
        this.creationDate = ZonedDateTime.now();
    }

    private static int lastId = 0;
    private int generateId(){
        return ++lastId;
    }


    public static void setlastId(int id){
        lastId = id;
    }

    public static int getlastId(){
        return lastId;
    }


    public void SetName(String name) {
        if (name == null || name.trim().isEmpty()){  //удаляет пробелы
            throw new IllegalArgumentException("Имя не может быть null или пустым");
        }
        this.name = name;
    }

    public void SetCoordinates(Coordinates coordinates){
        if (coordinates == null){
            throw new IllegalArgumentException("Coordinates не может быть пустым");
        }
        this.coordinates = coordinates;
    }

    public void SetArea(float area){
        if (area <= 0){
            throw new IllegalArgumentException("Площаль должны быть больше 0");
        }
        this.area = area;
    }

    public void SetnumberOfRooms(Integer numberOfRooms){
        if (numberOfRooms <= 0 || numberOfRooms == null){
            throw new IllegalArgumentException("Количество комнат должно быть больше 0");
        }
        this.numberOfRooms = numberOfRooms;
    }

    public void Furnish(Furnish furnish){
        if (furnish == null){
            throw new IllegalArgumentException("Furnish не должно быть пустым");
        }
        this.furnish = furnish;
    }

    public void setView(View view) {
        if (view == null) {
            throw new IllegalArgumentException("View не может быть null");
        }
        this.view = view;
    }


    public void setTransport(Transport transport) {
        if (transport == null){
            throw new IllegalArgumentException("Transport не может быть null");
        }
        this.transport = transport;
    }

    public void setHouse(House house) {
        if (house == null) {
            throw new IllegalArgumentException("House не может быть null");
        }
        this.house = house;
    }

    public void SetCreationDate(ZonedDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Coordinates getCoordinates() { return coordinates; }
    public ZonedDateTime getCreationDate() { return creationDate; }
    public float getArea() { return (float) area; }
    public int getNumberOfRooms() { return numberOfRooms; }
    public Furnish getFurnish() { return furnish; }
    public View getView() { return view; }
    public Transport getTransport() { return transport; }
    public House getHouse() { return house; }

    public void setName(String name) {
        this.name = name;
    }

    public void setId(int id) {
        this.id = id;
    }


    public enum Furnish implements Serializable{
        DESIGNER, NONE, FINE, BAD, LITTLE;
    }

    public enum View implements Serializable {
        STREET, YARD, PARK, BAD, TERRIBLE
    }

    public enum Transport implements Serializable {
        FEW, NONE, NORMAL
    }

    private String ownerUsername;


    public String getusername() {
        return ownerUsername;
    }

    public void setusername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }


    @Override
    public String toString() {
        return "Элемент: \n" +
                "id=" + id + ",\n" +
                "name='" + name + '\'' + ",\n" +
                "area=" + area + ",\n" +
                "coordinates=" + coordinates + ",\n" +
                "creationDate=" + creationDate + ",\n" +
                "numberOfRooms=" + numberOfRooms + ",\n" +
                "furnish=" + furnish + ",\n" +
                "view=" + view + ",\n" +
                "transport=" + transport + ",\n" +
                "house " + house;
    }
}
