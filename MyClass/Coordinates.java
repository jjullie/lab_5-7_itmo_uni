package MyClass;

import java.io.Serializable;

public class Coordinates implements Serializable {
    private Double x;
    private Float y;

    public void SetX(Double x){
        if (x == null || x > 918){
            throw new IllegalArgumentException("X не может быть null или больше 918");
        }
        this.x = x;
    }

    public void SetY(Float y){
        if (y == null){
            throw new IllegalArgumentException("Y не может быть null");
        }
        this.y = y;
    }

    public double getX(){ return x ;}
    public float getY() {return y;}

    @Override
    public String toString(){
        return ("X:" + String.valueOf(x) + " Y:" + String.valueOf(y));
    }
}
