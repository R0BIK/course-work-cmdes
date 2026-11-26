package net;

import ua.stetsenkoinna.petriobj.ArcIn;
import ua.stetsenkoinna.petriobj.ArcOut;
import ua.stetsenkoinna.petriobj.ExceptionInvalidNetStructure;
import ua.stetsenkoinna.petriobj.ExceptionInvalidTimeDelay;
import ua.stetsenkoinna.petriobj.PetriNet;
import ua.stetsenkoinna.petriobj.PetriP;
import ua.stetsenkoinna.petriobj.PetriT;

import java.util.ArrayList;

/**
 * Топологія стохастичної мережі Петрі системи передачі цифрової інформації (варіант В8).
 * Вся логіка обслуговування, контролю таймера (10.001 мс) та балансового керування
 * ресурсом (поріг втрат 30% через ваги 14:6) повністю інкапсульована в самій мережі.
 */
public class CourseNet {

    public static final double DEFAULT_BOOST_TIME = 4.0;
    public static final double DEFAULT_TIMER_LIMIT = 10.001;
    public static final int DEFAULT_LOSS_WEIGHT = 14;
    public static final int DEFAULT_SUCCESS_WEIGHT = 6;
    public static final int DEFAULT_BALANCE_OFFSET = 1;

    public static PetriNet createNet(double arrMean, double arrDev, double ch1Time, double ch2Time)
            throws ExceptionInvalidNetStructure, ExceptionInvalidTimeDelay {
        return createNet(
                arrMean, arrDev,
                ch1Time, ch2Time,
                DEFAULT_BOOST_TIME, DEFAULT_BOOST_TIME,
                DEFAULT_LOSS_WEIGHT, DEFAULT_SUCCESS_WEIGHT, DEFAULT_BALANCE_OFFSET,
                DEFAULT_TIMER_LIMIT, true
        );
    }

    public static PetriNet createNet(double arrMean, double arrDev, double chTime, double boostTime,
                                     boolean resourceControlEnabled)
            throws ExceptionInvalidNetStructure, ExceptionInvalidTimeDelay {
        return createNet(
                arrMean, arrDev,
                chTime, chTime,
                boostTime, boostTime,
                DEFAULT_LOSS_WEIGHT, DEFAULT_SUCCESS_WEIGHT, DEFAULT_BALANCE_OFFSET,
                DEFAULT_TIMER_LIMIT, resourceControlEnabled
        );
    }

    public static PetriNet createNet(double arrMean, double arrDev,
                                     double ch1Time, double ch2Time,
                                     double boost1Time, double boost2Time,
                                     int lossWeight, int successWeight, int balanceOffset,
                                     double timerLimit, boolean resourceControlEnabled)
            throws ExceptionInvalidNetStructure, ExceptionInvalidTimeDelay {

        resetLibraryCounters();

        ArrayList<PetriP> d_P = new ArrayList<>();
        ArrayList<PetriT> d_T = new ArrayList<>();
        ArrayList<ArcIn> d_In = new ArrayList<>();
        ArrayList<ArcOut> d_Out = new ArrayList<>();

        // Позиції мережі (19 шт.: 14 базових + 5 балансового керування ресурсом)
        d_P.add(new PetriP("Пакет прийшов", 0));                                   // 0
        d_P.add(new PetriP("Видалення таймерів", 0));                              // 1
        d_P.add(new PetriP("Активацій ресурсу", 0));                               // 2
        d_P.add(new PetriP("Нові пакети", 0));                                     // 3 (Буфер 1)
        d_P.add(new PetriP("Погашено балансу", 0));                                // 4
        d_P.add(new PetriP("Генерація пакетів", 1));                               // 5
        d_P.add(new PetriP("Баланс успіху", resourceControlEnabled ? balanceOffset : 0)); // 6
        d_P.add(new PetriP("Вільний 1", 1));                                       // 7
        d_P.add(new PetriP("Баланс втрат", 0));                                    // 8
        d_P.add(new PetriP("Вільний 2", 1));                                       // 9
        d_P.add(new PetriP("Кінець таймера", 0));                                  // 10
        d_P.add(new PetriP("Черга", 0));                                           // 11 (Буфер 2)
        d_P.add(new PetriP("Ресурс", 0));                                          // 12
        d_P.add(new PetriP("Ресурс вимкнено", 1));                                 // 13
        d_P.add(new PetriP("Видалено таймерів", 0));                               // 14
        d_P.add(new PetriP("Таймер", 0));                                          // 15
        d_P.add(new PetriP("Прийшло", 0));                                         // 16
        d_P.add(new PetriP("Видалено пакетів", 0));                                // 17
        d_P.add(new PetriP("Успішних пакетів", 0));                                // 18

        // Переходи мережі (12 шт.) з оптимізованим підкласом OptimizedPetriT
        PetriT tCh1 = new OptimizedPetriT("Канал 1", ch1Time);
        tCh1.setPriority(1);
        d_T.add(tCh1);                                                             // 0

        PetriT tDrop = new OptimizedPetriT("Видалити пакет", 0.0);
        tDrop.setPriority(1);
        d_T.add(tDrop);                                                            // 1

        PetriT tCh2 = new OptimizedPetriT("Канал 2", ch2Time);
        tCh2.setPriority(1);
        d_T.add(tCh2);                                                             // 2

        PetriT tSuccess = new OptimizedPetriT("Успішно", 0.0);
        tSuccess.setPriority(0);
        d_T.add(tSuccess);                                                         // 3

        PetriT tResOn = new OptimizedPetriT("Увімкнути ресурс", 0.0);
        tResOn.setPriority(2);
        d_T.add(tResOn);                                                           // 4

        PetriT tResOff = new OptimizedPetriT("Вимкнути ресурс", 0.0);
        tResOff.setPriority(2);
        d_T.add(tResOff);                                                          // 5

        PetriT tDelTimer = new OptimizedPetriT("Видалити таймер", 0.0);
        tDelTimer.setPriority(2);
        d_T.add(tDelTimer);                                                        // 6

        PetriT tCh1Boost = new OptimizedPetriT("Канал 1 покращ", boost1Time);
        tCh1Boost.setPriority(1);
        d_T.add(tCh1Boost);                                                        // 7

        PetriT tTimer = new OptimizedPetriT("Запуск таймера", timerLimit);
        tTimer.setPriority(0);
        d_T.add(tTimer);                                                           // 8 (детермінований)

        PetriT tBalance = new OptimizedPetriT("Баланс критерію", 0.0);
        tBalance.setPriority(3);
        d_T.add(tBalance);                                                         // 9

        PetriT tCh2Boost = new OptimizedPetriT("Канал 2 покращ", boost2Time);
        tCh2Boost.setPriority(1);
        d_T.add(tCh2Boost);                                                        // 10

        PetriT tArrival = new OptimizedPetriT("Надходження пакетів", arrMean);
        tArrival.setDistribution("unif", arrMean);
        tArrival.setParamDeviation(arrDev);
        tArrival.setPriority(0);
        d_T.add(tArrival);                                                         // 11

        // Вхідні дуги (звичайні та інформаційні)
        d_In.add(new ArcIn(d_P.get(3), d_T.get(0), 1));
        d_In.add(new ArcIn(d_P.get(7), d_T.get(0), 1));
        addInfArc(d_In, d_P.get(13), d_T.get(0));

        d_In.add(new ArcIn(d_P.get(0), d_T.get(1), 1));
        d_In.add(new ArcIn(d_P.get(10), d_T.get(1), 1));

        d_In.add(new ArcIn(d_P.get(11), d_T.get(2), 1));
        d_In.add(new ArcIn(d_P.get(9), d_T.get(2), 1));
        addInfArc(d_In, d_P.get(13), d_T.get(2));

        d_In.add(new ArcIn(d_P.get(0), d_T.get(3), 1));

        d_In.add(new ArcIn(d_P.get(13), d_T.get(4), 1));
        addInfArc(d_In, d_P.get(8), d_T.get(4));

        d_In.add(new ArcIn(d_P.get(12), d_T.get(5), 1));
        addInfArc(d_In, d_P.get(6), d_T.get(5));

        d_In.add(new ArcIn(d_P.get(10), d_T.get(6), 1));
        d_In.add(new ArcIn(d_P.get(1), d_T.get(6), 1));

        d_In.add(new ArcIn(d_P.get(7), d_T.get(7), 1));
        d_In.add(new ArcIn(d_P.get(3), d_T.get(7), 1));
        addInfArc(d_In, d_P.get(12), d_T.get(7));

        d_In.add(new ArcIn(d_P.get(15), d_T.get(8), 1));

        d_In.add(new ArcIn(d_P.get(6), d_T.get(9), 1));
        d_In.add(new ArcIn(d_P.get(8), d_T.get(9), 1));

        d_In.add(new ArcIn(d_P.get(9), d_T.get(10), 1));
        d_In.add(new ArcIn(d_P.get(11), d_T.get(10), 1));
        addInfArc(d_In, d_P.get(12), d_T.get(10));

        d_In.add(new ArcIn(d_P.get(5), d_T.get(11), 1));

        // Вихідні дуги
        d_Out.add(new ArcOut(d_T.get(0), d_P.get(11), 1));
        d_Out.add(new ArcOut(d_T.get(0), d_P.get(7), 1));

        d_Out.add(new ArcOut(d_T.get(1), d_P.get(17), 1));
        if (resourceControlEnabled && lossWeight > 0) {
            d_Out.add(new ArcOut(d_T.get(1), d_P.get(8), lossWeight));
        }

        d_Out.add(new ArcOut(d_T.get(2), d_P.get(0), 1));
        d_Out.add(new ArcOut(d_T.get(2), d_P.get(9), 1));

        d_Out.add(new ArcOut(d_T.get(3), d_P.get(18), 1));
        d_Out.add(new ArcOut(d_T.get(3), d_P.get(1), 1));
        if (resourceControlEnabled && successWeight > 0) {
            d_Out.add(new ArcOut(d_T.get(3), d_P.get(6), successWeight));
        }

        d_Out.add(new ArcOut(d_T.get(4), d_P.get(12), 1));
        d_Out.add(new ArcOut(d_T.get(4), d_P.get(2), 1));

        d_Out.add(new ArcOut(d_T.get(5), d_P.get(13), 1));
        d_Out.add(new ArcOut(d_T.get(6), d_P.get(14), 1));

        d_Out.add(new ArcOut(d_T.get(7), d_P.get(7), 1));
        d_Out.add(new ArcOut(d_T.get(7), d_P.get(11), 1));

        d_Out.add(new ArcOut(d_T.get(8), d_P.get(10), 1));
        d_Out.add(new ArcOut(d_T.get(9), d_P.get(4), 1));

        d_Out.add(new ArcOut(d_T.get(10), d_P.get(9), 1));
        d_Out.add(new ArcOut(d_T.get(10), d_P.get(0), 1));

        d_Out.add(new ArcOut(d_T.get(11), d_P.get(5), 1));
        d_Out.add(new ArcOut(d_T.get(11), d_P.get(3), 1));
        d_Out.add(new ArcOut(d_T.get(11), d_P.get(15), 1));
        d_Out.add(new ArcOut(d_T.get(11), d_P.get(16), 1));

        PetriNet d_Net = new PetriNet("CourseNet", d_P, d_T, d_In, d_Out);
        resetLibraryCounters();

        return d_Net;
    }

    private static void addInfArc(ArrayList<ArcIn> arcs, PetriP place, PetriT transition) {
        ArcIn arc = new ArcIn(place, transition, 1);
        arc.setInf(true);
        arcs.add(arc);
    }

    private static void resetLibraryCounters() {
        PetriP.initNext();
        PetriT.initNext();
        ArcIn.initNext();
        ArcOut.initNext();
    }
}
