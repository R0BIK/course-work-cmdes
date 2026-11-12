package net;

import java.io.Serializable;

/**
 * Оптимізований перехід мережі Петрі.
 * Повністю усуває ймовірнісні розрахунки, відключає надлишковий збір статистики для переходів
 * та оптимізує генерацію затримок (без повільних рядкових порівнянь та зайвих винятків).
 */
public class PetriT extends ua.stetsenkoinna.petriobj.PetriT implements Cloneable, Serializable {

    public PetriT(String n, double tS) {
        super(n, tS);
    }

    @Override
    public PetriT clone() throws CloneNotSupportedException {
        return (PetriT) super.clone();
    }

    @Override
    public double generateTimeServ() {
        double dev = getParamDeviation();
        double mean = getParameter(); // використовуємо getParameter(), щоб уникнути взаємної рекурсії з getTimeServ()
        // Якщо дисперсія 0 (детерміновані канали/таймер/декодер) – миттєве повернення без генерації
        if (dev == 0.0) {
            return mean;
        }
        // Швидка генерація рівномірного розподілу [mean - dev, mean + dev] в 1 операцію CPU
        return (mean - dev) + Math.random() * (2.0 * dev);
    }

    @Override
    public void changeMean(double a) {
        // Порожня заглушка: статистика переходів не потрібна, завантаження каналів рахується через позиції
    }

    @Override
    public void setProbability(double p) {
        // Порожня заглушка: у системі діють абсолютні детерміновані пріоритети замість ймовірностей
    }

    @Override
    public void setProbabilityParam(String paramName) {
        // Порожня заглушка
    }
}
