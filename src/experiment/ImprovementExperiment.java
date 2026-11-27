package experiment;

import experiment.HysteresisCourseNet.LowerThreshold;
import net.CourseNet;
import sim.ModelSimulator;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Розділ 5 (підрозділ 5.3): порівняльна експериментальна перевірка гістерезисної
 * модифікації мережі Петрі (27–30% та 25–30%) та архітектурно-параметричних рішень
 * із виконанням усіх мереж через єдиний симулятор ModelSimulator.
 */
public class ImprovementExperiment {

    private record ModeSpec(String code, String label, double arrMean, double arrDev,
                            double chTime, double boostTime) {}

    private record NetStrategySpec(String code, String label, LowerThreshold lowerThreshold) {}

    private record ArchConfigSpec(String code, String label, double arrMean, double arrDev,
                                  double chTime, double boostTime, LowerThreshold lowerThreshold) {}

    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);

        ModelSimulator simulator = new ModelSimulator();

        System.out.println("\n================================================================================");
        System.out.println("   ЕКСПЕРИМЕНТАЛЬНА ПЕРЕВІРКА УДОСКОНАЛЕНЬ СИСТЕМИ (РОЗДІЛ 5, ПІДРОЗДІЛ 5.3)");
        System.out.println("================================================================================\n");
        System.out.printf("Умови моделювання: T_mod = %.0f мс, p = %d прогонів на точку.\n\n", simTime, pReplications);

        // Режими із розділу 4: номінальний (табл. 4.3), пік сканування T_ch (табл. 4.5), пік ПФЕ №4 (табл. 4.6)
        ModeSpec[] modes = {
                new ModeSpec("NOM", "Номінальний (6.0±3.0, T_ch=5.00, T_boost=4.00)", 6.0, 3.0, 5.0, 4.0),
                new ModeSpec("PEAK", "Пік перемикань (6.0±3.0, T_ch=5.25, T_boost=4.00)", 6.0, 3.0, 5.25, 4.0),
                new ModeSpec("PFE4", "Режим ПФЕ №4 (7.0±3.0, T_ch=5.25, T_boost=3.75)", 7.0, 3.0, 5.25, 3.75)
        };

        // Стратегії в мережі Петрі: null -> базова CourseNet (30%), P27 -> 27–30%, P25 -> 25–30%
        NetStrategySpec[] strategies = {
                new NetStrategySpec("BASE_30", "Базовий поріг 30% (14:6)", null),
                new NetStrategySpec("HYST_27_30", "Гістерезис 27–30% (14:6 / 73:27)", LowerThreshold.P27),
                new NetStrategySpec("HYST_25_30", "Гістерезис 25–30% (14:6 / 3:1)", LowerThreshold.P25)
        };

        System.out.println("--- 1. Порівняння стратегій керування в мережі Петрі ---");
        try (PrintWriter csv = new PrintWriter(new FileWriter("improvement_controllers.csv"))) {
            csv.println("ModeCode,ModeLabel,CtrlCode,CtrlLabel,P_drop,P_drop_std,P_res,P_res_std,N_act,K_res,T_sys,Q_1,Q_2");

            for (ModeSpec mode : modes) {
                for (NetStrategySpec strat : strategies) {
                    AggregatedMetrics.NetSupplier netSupplier = (strat.lowerThreshold() == null)
                            ? () -> CourseNet.createNet(mode.arrMean(), mode.arrDev(), mode.chTime(), mode.boostTime(), true)
                            : () -> HysteresisCourseNet.createNet(mode.arrMean(), mode.arrDev(), mode.chTime(), mode.boostTime(), strat.lowerThreshold());

                    AggregatedMetrics m = AggregatedMetrics.evaluate(simulator, pReplications, simTime, netSupplier);

                    System.out.printf("  %-4s | %-34s | P_drop=%.4f | P_res=%.4f | N_act=%7.2f | K_res=%.4f | T_sys=%.2f | Q1=%.4f\n",
                            mode.code(), strat.label(), m.dropMean(), m.pResMean(),
                            m.activationsMean(), m.kResMean(), m.tSysMean(), m.q1Mean());

                    csv.printf(Locale.US, "%s,\"%s\",%s,\"%s\",%.5f,%.5f,%.5f,%.5f,%.2f,%.5f,%.4f,%.5f,%.5f\n",
                            mode.code(), mode.label(), strat.code(), strat.label(),
                            m.dropMean(), m.dropStd(), m.pResMean(), m.pResStd(),
                            m.activationsMean(), m.kResMean(), m.tSysMean(), m.q1Mean(), m.q2Mean());
                }
            }
        }

        // Архітектурно-параметричні удосконалення спільно з гістерезисом 25–30% + стрес-режим ПФЕ №5
        ArchConfigSpec[] archConfigs = {
                new ArchConfigSpec("ARCH_BASE", "Базова система (6.0±3.0, T_ch=5.00, T_boost=4.00, 30%)",
                        6.0, 3.0, 5.0, 4.0, null),
                new ArchConfigSpec("ARCH_HYST", "Гістерезис у мережі (6.0±3.0, T_ch=5.00, T_boost=4.00, 25–30%)",
                        6.0, 3.0, 5.0, 4.0, LowerThreshold.P25),
                new ArchConfigSpec("ARCH_BOOST", "Прискорений ресурс (6.0±3.0, T_ch=5.00, T_boost=3.50, 25–30%)",
                        6.0, 3.0, 5.0, 3.5, LowerThreshold.P25),
                new ArchConfigSpec("ARCH_CHAN45", "Прискорення каналів на 10% (6.0±3.0, T_ch=4.50, T_boost=4.00, 25–30%)",
                        6.0, 3.0, 4.5, 4.0, LowerThreshold.P25),
                new ArchConfigSpec("ARCH_CHAN40", "Модернізація тракту (6.0±3.0, T_ch=4.00, T_boost=3.50, 25–30%)",
                        6.0, 3.0, 4.0, 3.5, LowerThreshold.P25),
                new ArchConfigSpec("STRESS_BASE", "Стрес ПФЕ №5 база (5.0±3.0, T_ch=4.75, T_boost=4.25, 30%)",
                        5.0, 3.0, 4.75, 4.25, null),
                new ArchConfigSpec("STRESS_OPT", "Стрес ПФЕ №5 + ресурс 3.50 + гістерезис 25–30%",
                        5.0, 3.0, 4.75, 3.5, LowerThreshold.P25)
        };

        System.out.println("\n--- 2. Оцінка архітектурно-параметричних удосконалень ---");
        try (PrintWriter csv = new PrintWriter(new FileWriter("improvement_architecture.csv"))) {
            csv.println("Code,ConfigLabel,T_arr,T_dev,T_ch,T_boost,P_drop,P_res,N_act,K_res,T_sys,Q_1,Q_2");

            for (ArchConfigSpec cfg : archConfigs) {
                AggregatedMetrics.NetSupplier netSupplier = (cfg.lowerThreshold() == null)
                        ? () -> CourseNet.createNet(cfg.arrMean(), cfg.arrDev(), cfg.chTime(), cfg.boostTime(), true)
                        : () -> HysteresisCourseNet.createNet(cfg.arrMean(), cfg.arrDev(), cfg.chTime(), cfg.boostTime(), cfg.lowerThreshold());

                AggregatedMetrics m = AggregatedMetrics.evaluate(simulator, pReplications, simTime, netSupplier);

                System.out.printf("  %-11s | P_drop=%.4f | P_res=%.4f | N_act=%7.2f | K_res=%.4f | T_sys=%.2f | Q1=%.4f\n",
                        cfg.code(), m.dropMean(), m.pResMean(),
                        m.activationsMean(), m.kResMean(), m.tSysMean(), m.q1Mean());

                csv.printf(Locale.US, "%s,\"%s\",%.2f,%.2f,%.2f,%.2f,%.5f,%.5f,%.2f,%.5f,%.4f,%.5f,%.5f\n",
                        cfg.code(), cfg.label(), cfg.arrMean(), cfg.arrDev(), cfg.chTime(), cfg.boostTime(),
                        m.dropMean(), m.pResMean(), m.activationsMean(),
                        m.kResMean(), m.tSysMean(), m.q1Mean(), m.q2Mean());
            }
        }

        System.out.println("\nРезультати збережено у файли: improvement_controllers.csv та improvement_architecture.csv\n");
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();
        run(20, 30000.0);
    }
}
