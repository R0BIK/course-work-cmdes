package net;

import ua.stetsenkoinna.petriobj.PetriT;

import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Оптимізований перехід мережі Петрі.
 * Усуває накладні витрати на рядкове розпізнавання розподілів (швидка генерація unif),
 * відключає обчислення зайвої статистики на рівні переходів та блокує ймовірнісні ваги.
 */
public class OptimizedPetriT extends PetriT implements Cloneable, Serializable {

    public OptimizedPetriT(String n, double tS) {
        super(n, tS);
    }

    @Override
    public OptimizedPetriT clone() throws CloneNotSupportedException {
        OptimizedPetriT copy = new OptimizedPetriT(getName(), getParameter());
        copy.setDistribution(getDistribution(), getParameter());
        copy.setPriority(getPriority());
        copy.setNumber(getNumber());
        copy.setBuffer(getBuffer());
        copy.setParamDeviation(getParamDeviation());
        return copy;
    }

    @Override
    public double generateTimeServ() {
        double dev = getParamDeviation();
        double mean = getParameter(); // використовуємо getParameter(), щоб уникнути взаємної рекурсії з getTimeServ()
        if (dev <= 0.0) {
            return mean;
        }
        return ThreadLocalRandom.current().nextDouble(mean - dev, mean + dev);
    }

    @Override
    public void changeMean(double a) {
        // Порожня заглушка: завантаження каналів і ресурсу обчислюється через маркери позицій PetriP
    }

    @Override
    public void setProbability(double p) {
        // Порожня заглушка: конфлікти в моделі розв'язуються детерміновано за пріоритетами переходів
    }

    @Override
    public void setProbabilityParam(String paramName) {
        // Порожня заглушка
    }
}
