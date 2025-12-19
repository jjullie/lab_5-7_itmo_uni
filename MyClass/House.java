package MyClass;

import java.io.Serializable;

public class House implements Serializable, Comparable<House>{
    private static final long serialVersionUID = -4701922104748011818L;

    private Integer year;
    private long numberOfFloors;
    private int numberOfFlatsOnFloor;
    private long numberOfLifts;
    private String name;

    public void SetYear(Integer year) {
        if (year <= 0 || year > 292) {
            throw new IllegalArgumentException("Должно быть больше 0 и не больше 292");
        }
        this.year = year;
    }

    public void SetNumberOfFloors(long numberOfFloors) {
        if (numberOfFloors <= 0) {
            throw new IllegalArgumentException("Должно быть больше 0");
        }
        this.numberOfFloors = numberOfFloors;
    }

    public void SetNumberOfFlatsOnFloor(int numberOfFlatsOnFloor) {
        if (numberOfFlatsOnFloor <= 0) {
            throw new IllegalArgumentException("Должно быть больше 0");
        }
        this.numberOfFlatsOnFloor = numberOfFlatsOnFloor;
    }

    public void SetNumberOfLifts(long numberOfLifts) {
        if (numberOfLifts <= 0) {
            throw new IllegalArgumentException("Должно быть больше 0");
        }
        this.numberOfLifts = numberOfLifts;
    }

    public void setName(String name){
        this.name = name;
    }

    public Integer getYear() {
        return year;
    }

    public long getNumberOfFloors() {
        return numberOfFloors;
    }

    public int getNumberOfFlatsOnFloor() {
        return numberOfFlatsOnFloor;
    }

    public long getNumberOfLifts() {
        return numberOfLifts;
    }

    public String getName() { return name; }

    public int compareTo(House other) {
        return Integer.compare(this.year, other.year);
    }

    @Override
    public String toString() {
        return "Имя дома: "  + " year  " + year + " numberOfFloors  " + numberOfFloors + " numberOfFlatsOnFloors  " + numberOfFlatsOnFloor + " numberOfLifts  " + numberOfLifts + "\n";
    }

}
