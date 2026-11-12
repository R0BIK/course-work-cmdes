package net;

import java.io.Serializable;

/**
 * Оптимізована позиція мережі Петрі.
 */
public class PetriP extends ua.stetsenkoinna.petriobj.PetriP implements Cloneable, Serializable {

    private int mark;
    private String name;
    private int number;
    private double mean;
    private static int next = 0;

    public PetriP(String n, int m) {
        super(n, m);
        name = n;
        mark = m;
        mean = 0;
        number = next++;
    }

    public static void initNext() {
        next = 0;
    }

    @Override
    public void changeMean(double a) {
        mean = mean + (mark - mean) * a;
    }

    @Override
    public double getMean() {
        return mean;
    }

    @Override
    public void increaseMark(int a) {
        mark += a;
    }

    @Override
    public void decreaseMark(int a) {
        mark -= a;
    }

    @Override
    public int getMark() {
        return mark;
    }

    @Override
    public void setMark(int a) {
        mark = a;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String a) {
        name = a;
    }

    @Override
    public int getNumber() {
        return number;
    }

    @Override
    public void setNumber(int n) {
        number = n;
    }

    @Override
    public PetriP clone() throws CloneNotSupportedException {
        return (PetriP) super.clone();
    }
}
