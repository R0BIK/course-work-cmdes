package net;

import ua.stetsenkoinna.petriobj.ArcIn;
import ua.stetsenkoinna.petriobj.ArcOut;
import ua.stetsenkoinna.petriobj.ExceptionInvalidNetStructure;
import ua.stetsenkoinna.petriobj.ExceptionInvalidTimeDelay;
import ua.stetsenkoinna.petriobj.PetriNet;
import java.util.ArrayList;

/**
 * Структура стохастичної мережі Петрі системи передачі цифрової інформації.
 */
public class CourseNet {

    public static PetriNet createNet(double arrMean, double arrDev, double ch1Time, double ch2Time)
            throws ExceptionInvalidNetStructure, ExceptionInvalidTimeDelay {

        ua.stetsenkoinna.petriobj.PetriP.initNext();
        ua.stetsenkoinna.petriobj.PetriT.initNext();
        ArcIn.initNext();
        ArcOut.initNext();
        net.PetriP.initNext();

        ArrayList<ua.stetsenkoinna.petriobj.PetriP> d_P = new ArrayList<>();
        ArrayList<ua.stetsenkoinna.petriobj.PetriT> d_T = new ArrayList<>();
        ArrayList<ArcIn> d_In = new ArrayList<>();
        ArrayList<ArcOut> d_Out = new ArrayList<>();

        d_P.add(new PetriP("Прийшло", 0));
        d_P.add(new PetriP("Таймер", 0));
        d_P.add(new PetriP("Нові пакети", 0));
        d_P.add(new PetriP("Пакет прийшов", 0));
        d_P.add(new PetriP("Видалено таймерів", 0));
        d_P.add(new PetriP("Кінець таймеру", 0));
        d_P.add(new PetriP("Генерація пакетів", 1));
        d_P.add(new PetriP("Успішних пакетів", 0));
        d_P.add(new PetriP("Черга", 0));
        d_P.add(new PetriP("Видалено пакетів", 0));
        d_P.add(new PetriP("Видалити таймерів", 0));
        d_P.add(new PetriP("Вільний 1", 1));
        d_P.add(new PetriP("Вільний 2", 1));
        d_P.add(new PetriP("Ресурс", 0));

        d_T.add(new PetriT("Канал 1", ch1Time));
        d_T.get(0).setDistribution("unif", d_T.get(0).getTimeServ());
        d_T.get(0).setParamDeviation(0.0);
        d_T.get(0).setPriority(1);

        d_T.add(new PetriT("Канал 2", ch2Time));
        d_T.get(1).setDistribution("unif", d_T.get(1).getTimeServ());
        d_T.get(1).setParamDeviation(0.0);
        d_T.get(1).setPriority(1);

        d_T.add(new PetriT("Успішно", 0.0));
        d_T.get(2).setPriority(0);

        d_T.add(new PetriT("Видалити таймер", 0.0));
        d_T.get(3).setPriority(2);

        d_T.add(new PetriT("Видалити пакет", 0.0));
        d_T.get(4).setPriority(1);

        d_T.add(new PetriT("Запуск таймера", 10.001));
        d_T.get(5).setDistribution("unif", d_T.get(5).getTimeServ());
        d_T.get(5).setParamDeviation(0.0);
        d_T.get(5).setPriority(1);

        d_T.add(new PetriT("Надходження пакетів", arrMean));
        d_T.get(6).setDistribution("unif", d_T.get(6).getTimeServ());
        d_T.get(6).setParamDeviation(arrDev);
        d_T.get(6).setPriority(1);

        d_T.add(new PetriT("Канал 2 покращ", 4.0));
        d_T.get(7).setDistribution("unif", d_T.get(7).getTimeServ());
        d_T.get(7).setParamDeviation(0.0);
        d_T.get(7).setPriority(2);

        d_T.add(new PetriT("Канал 1 покращ", 4.0));
        d_T.get(8).setDistribution("unif", d_T.get(8).getTimeServ());
        d_T.get(8).setParamDeviation(0.0);
        d_T.get(8).setPriority(2);

        d_In.add(new ArcIn(d_P.get(2), d_T.get(0), 1));
        d_In.add(new ArcIn(d_P.get(11), d_T.get(0), 1));
        d_In.add(new ArcIn(d_P.get(8), d_T.get(1), 1));
        d_In.add(new ArcIn(d_P.get(12), d_T.get(1), 1));
        d_In.add(new ArcIn(d_P.get(3), d_T.get(2), 1));
        d_In.add(new ArcIn(d_P.get(5), d_T.get(3), 1));
        d_In.add(new ArcIn(d_P.get(10), d_T.get(3), 1));
        d_In.add(new ArcIn(d_P.get(3), d_T.get(4), 1));
        d_In.add(new ArcIn(d_P.get(5), d_T.get(4), 1));
        d_In.add(new ArcIn(d_P.get(1), d_T.get(5), 1));
        d_In.add(new ArcIn(d_P.get(6), d_T.get(6), 1));

        d_In.add(new ArcIn(d_P.get(2), d_T.get(8), 1));
        d_In.add(new ArcIn(d_P.get(11), d_T.get(8), 1));
        ArcIn inf1 = new ArcIn(d_P.get(13), d_T.get(8), 1);
        inf1.setInf(true);
        d_In.add(inf1);

        d_In.add(new ArcIn(d_P.get(8), d_T.get(7), 1));
        d_In.add(new ArcIn(d_P.get(12), d_T.get(7), 1));
        ArcIn inf2 = new ArcIn(d_P.get(13), d_T.get(7), 1);
        inf2.setInf(true);
        d_In.add(inf2);

        d_Out.add(new ArcOut(d_T.get(0), d_P.get(8), 1));
        d_Out.add(new ArcOut(d_T.get(0), d_P.get(11), 1));
        d_Out.add(new ArcOut(d_T.get(1), d_P.get(3), 1));
        d_Out.add(new ArcOut(d_T.get(1), d_P.get(12), 1));
        d_Out.add(new ArcOut(d_T.get(2), d_P.get(7), 1));
        d_Out.add(new ArcOut(d_T.get(2), d_P.get(10), 1));
        d_Out.add(new ArcOut(d_T.get(3), d_P.get(4), 1));
        d_Out.add(new ArcOut(d_T.get(4), d_P.get(9), 1));
        d_Out.add(new ArcOut(d_T.get(5), d_P.get(5), 1));
        d_Out.add(new ArcOut(d_T.get(6), d_P.get(6), 1));
        d_Out.add(new ArcOut(d_T.get(6), d_P.get(0), 1));
        d_Out.add(new ArcOut(d_T.get(6), d_P.get(1), 1));
        d_Out.add(new ArcOut(d_T.get(6), d_P.get(2), 1));
        d_Out.add(new ArcOut(d_T.get(7), d_P.get(3), 1));
        d_Out.add(new ArcOut(d_T.get(7), d_P.get(12), 1));
        d_Out.add(new ArcOut(d_T.get(8), d_P.get(8), 1));
        d_Out.add(new ArcOut(d_T.get(8), d_P.get(11), 1));

        PetriNet d_Net = new PetriNet("CourseNet", d_P, d_T, d_In, d_Out);
        ua.stetsenkoinna.petriobj.PetriP.initNext();
        ua.stetsenkoinna.petriobj.PetriT.initNext();
        ArcIn.initNext();
        ArcOut.initNext();

        return d_Net;
    }
}
