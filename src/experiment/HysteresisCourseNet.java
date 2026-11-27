package experiment;

import net.CourseNet;
import net.OptimizedPetriT;
import ua.stetsenkoinna.petriobj.ArcIn;
import ua.stetsenkoinna.petriobj.ArcOut;
import ua.stetsenkoinna.petriobj.ExceptionInvalidNetStructure;
import ua.stetsenkoinna.petriobj.ExceptionInvalidTimeDelay;
import ua.stetsenkoinna.petriobj.PetriNet;
import ua.stetsenkoinna.petriobj.PetriP;
import ua.stetsenkoinna.petriobj.PetriT;

import java.util.ArrayList;

/**
 * Розділ 5 (підрозділи 5.2–5.3): фабрика модифікованої стохастичної мережі Петрі
 * з двопороговим гістерезисним контуром керування додатковим ресурсом (21 позиція, 13 переходів).
 * Побудована мережа сумісна з CourseNetContext і виконується тим самим ModelSimulator.
 */
public class HysteresisCourseNet {

    /**
     * Варіанти нижнього порогу вимкнення ресурсу через кратність двох вихідних дуг нижньої гілки.
     */
    public enum LowerThreshold {
        P25(3, 1),     // P_drop <= 25%  <=>  3*D <= 1*S
        P27(73, 27);   // P_drop <= 27%  <=>  73*D <= 27*S

        public final int lossWeight;
        public final int successWeight;

        LowerThreshold(int lossWeight, int successWeight) {
            this.lossWeight = lossWeight;
            this.successWeight = successWeight;
        }
    }

    public static PetriNet createNet(double arrMean, double arrDev,
                                     double chTime, double boostTime,
                                     LowerThreshold lowerThreshold)
            throws ExceptionInvalidNetStructure, ExceptionInvalidTimeDelay {
        return createNet(
                arrMean, arrDev,
                chTime, chTime,
                boostTime, boostTime,
                CourseNet.DEFAULT_LOSS_WEIGHT, CourseNet.DEFAULT_SUCCESS_WEIGHT,
                lowerThreshold.lossWeight, lowerThreshold.successWeight,
                CourseNet.DEFAULT_BALANCE_OFFSET, CourseNet.DEFAULT_TIMER_LIMIT
        );
    }

    public static PetriNet createNet(double arrMean, double arrDev,
                                     double ch1Time, double ch2Time,
                                     double boost1Time, double boost2Time,
                                     int onLossWeight, int onSuccessWeight,
                                     int offLossWeight, int offSuccessWeight,
                                     int balanceOffset, double timerLimit)
            throws ExceptionInvalidNetStructure, ExceptionInvalidTimeDelay {
        resetLibraryCounters();

        ArrayList<PetriP> d_P = new ArrayList<>();
        ArrayList<PetriT> d_T = new ArrayList<>();
        ArrayList<ArcIn> d_In = new ArrayList<>();
        ArrayList<ArcOut> d_Out = new ArrayList<>();

        // Позиції 0..18 збігаються з базовою CourseNet; 19..20 – нижня гілка гістерезису
        d_P.add(new PetriP("Пакет прийшов", 0));                   // 0
        d_P.add(new PetriP("Видалення таймерів", 0));              // 1
        d_P.add(new PetriP("Активацій ресурсу", 0));               // 2
        d_P.add(new PetriP("Нові пакети", 0));                     // 3
        d_P.add(new PetriP("Погашено балансу", 0));                // 4
        d_P.add(new PetriP("Генерація пакетів", 1));               // 5
        d_P.add(new PetriP("Баланс успіху", balanceOffset));       // 6
        d_P.add(new PetriP("Вільний 1", 1));                       // 7
        d_P.add(new PetriP("Баланс втрат", 0));                    // 8
        d_P.add(new PetriP("Вільний 2", 1));                       // 9
        d_P.add(new PetriP("Кінець таймера", 0));                  // 10
        d_P.add(new PetriP("Черга", 0));                           // 11
        d_P.add(new PetriP("Ресурс", 0));                          // 12
        d_P.add(new PetriP("Ресурс вимкнено", 1));                 // 13
        d_P.add(new PetriP("Видалено таймерів", 0));               // 14
        d_P.add(new PetriP("Таймер", 0));                          // 15
        d_P.add(new PetriP("Прийшло", 0));                         // 16
        d_P.add(new PetriP("Видалено пакетів", 0));                // 17
        d_P.add(new PetriP("Успішних пакетів", 0));                // 18
        d_P.add(new PetriP("Баланс успіху (ниж)", balanceOffset)); // 19
        d_P.add(new PetriP("Баланс втрат (ниж)", 0));              // 20

        // Переходи 0..11 – базові; 12 – взаємне погашення нижнього порогу
        PetriT tCh1 = new OptimizedPetriT("Канал 1", ch1Time);
        tCh1.setPriority(1);
        d_T.add(tCh1);                                             // 0

        PetriT tDrop = new OptimizedPetriT("Видалити пакет", 0.0);
        tDrop.setPriority(1);
        d_T.add(tDrop);                                            // 1

        PetriT tCh2 = new OptimizedPetriT("Канал 2", ch2Time);
        tCh2.setPriority(1);
        d_T.add(tCh2);                                             // 2

        PetriT tSuccess = new OptimizedPetriT("Успішно", 0.0);
        tSuccess.setPriority(0);
        d_T.add(tSuccess);                                         // 3

        PetriT tResOn = new OptimizedPetriT("Увімкнути ресурс", 0.0);
        tResOn.setPriority(2);
        d_T.add(tResOn);                                           // 4

        PetriT tResOff = new OptimizedPetriT("Вимкнути ресурс", 0.0);
        tResOff.setPriority(2);
        d_T.add(tResOff);                                          // 5

        PetriT tDelTimer = new OptimizedPetriT("Видалити таймер", 0.0);
        tDelTimer.setPriority(2);
        d_T.add(tDelTimer);                                        // 6

        PetriT tCh1Boost = new OptimizedPetriT("Канал 1 покращ", boost1Time);
        tCh1Boost.setPriority(1);
        d_T.add(tCh1Boost);                                        // 7

        PetriT tTimer = new OptimizedPetriT("Запуск таймера", timerLimit);
        tTimer.setPriority(0);
        d_T.add(tTimer);                                           // 8

        PetriT tBalanceHigh = new OptimizedPetriT("Баланс критерію", 0.0);
        tBalanceHigh.setPriority(3);
        d_T.add(tBalanceHigh);                                     // 9

        PetriT tCh2Boost = new OptimizedPetriT("Канал 2 покращ", boost2Time);
        tCh2Boost.setPriority(1);
        d_T.add(tCh2Boost);                                        // 10

        PetriT tArrival = new OptimizedPetriT("Надходження пакетів", arrMean);
        tArrival.setDistribution("unif", arrMean);
        tArrival.setParamDeviation(arrDev);
        tArrival.setPriority(0);
        d_T.add(tArrival);                                         // 11

        PetriT tBalanceLow = new OptimizedPetriT("Баланс нижній", 0.0);
        tBalanceLow.setPriority(3);
        d_T.add(tBalanceLow);                                      // 12

        // Вхідні дуги (27 шт.: 21 звичайна + 6 інформаційних)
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
        addInfArc(d_In, d_P.get(19), d_T.get(5));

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

        d_In.add(new ArcIn(d_P.get(20), d_T.get(12), 1));
        d_In.add(new ArcIn(d_P.get(19), d_T.get(12), 1));

        // Вихідні дуги (26 шт.)
        d_Out.add(new ArcOut(d_T.get(0), d_P.get(11), 1));
        d_Out.add(new ArcOut(d_T.get(0), d_P.get(7), 1));

        d_Out.add(new ArcOut(d_T.get(1), d_P.get(17), 1));
        d_Out.add(new ArcOut(d_T.get(1), d_P.get(8), onLossWeight));
        d_Out.add(new ArcOut(d_T.get(1), d_P.get(20), offLossWeight));

        d_Out.add(new ArcOut(d_T.get(2), d_P.get(0), 1));
        d_Out.add(new ArcOut(d_T.get(2), d_P.get(9), 1));

        d_Out.add(new ArcOut(d_T.get(3), d_P.get(18), 1));
        d_Out.add(new ArcOut(d_T.get(3), d_P.get(1), 1));
        d_Out.add(new ArcOut(d_T.get(3), d_P.get(6), onSuccessWeight));
        d_Out.add(new ArcOut(d_T.get(3), d_P.get(19), offSuccessWeight));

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

        d_Out.add(new ArcOut(d_T.get(12), d_P.get(4), 1));

        PetriNet net = new PetriNet("HysteresisCourseNet", d_P, d_T, d_In, d_Out);
        resetLibraryCounters();
        return net;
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
