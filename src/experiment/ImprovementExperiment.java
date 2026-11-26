package experiment;

import net.CourseNet;
import sim.ModelSimulator;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Розділ 5 (підрозділ 5.3): порівняльна експериментальна перевірка вдосконалених
 * параметрів балансового керування ресурсом всередині мережі Петрі та архітектурних рекомендацій.
 */
public class ImprovementExperiment {

    private record ModeSpec(String code, String label, double arrMean, double arrDev, double chTime) {}

    private record NetStrategySpec(String code, String label, int lossWeight, int successWeight) {}

    private record ArchConfigSpec(String code, String label, double arrMean, double arrDev, double chTime,
                                  double boostTime, int lossWeight, int successWeight) {}

    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);

        System.out.printf("Виконання експериментів Розділу 5 (T_mod = %.0f мс, p = %d прогонів)...\n", simTime, pReplications);

        ModeSpec[] modes = {
                new ModeSpec("NOM", "Номінальний (T_arr=6.0±3.0, T_ch=5.0)", 6.0, 3.0, 5.0),
                new ModeSpec("PEAK", "Пік перемикань (T_arr=6.0±3.0, T_ch=5.25)", 6.0, 3.0, 5.25),
                new ModeSpec("STRESS", "Навантажений (T_arr=5.0±3.0, T_ch=5.5)", 5.0, 3.0, 5.5)
        };

        // Варіанти порогу втрат у мережі Петрі через кратність дуг балансу:
        // D/(D+S) > p/q  <=>  (q - p)*D > p*S
        NetStrategySpec[] strategies = {
                new NetStrategySpec("THR_30", "Базовий поріг 30% (14:6)", 14, 6),
                new NetStrategySpec("THR_25", "Упереджувальний 25% (3:1)", 3, 1),
                new NetStrategySpec("THR_20", "Знижений поріг 20% (4:1)", 4, 1)
        };

        try (PrintWriter csv = new PrintWriter(new FileWriter("improvement_controllers.csv"))) {
            csv.println("ModeCode,ModeLabel,CtrlCode,CtrlLabel,P_drop,P_drop_std,P_res,P_res_std,N_act,K_res,T_sys,Q_1,Q_2");

            for (ModeSpec mode : modes) {
                for (NetStrategySpec strat : strategies) {
                    ModelSimulator simulator = new ModelSimulator(
                            CourseNet.DEFAULT_BOOST_TIME, strat.lossWeight(), strat.successWeight(), true);
                    AggregatedMetrics m = AggregatedMetrics.evaluate(simulator, pReplications, simTime,
                            mode.arrMean(), mode.arrDev(), mode.chTime());

                    csv.printf(Locale.US, "%s,\"%s\",%s,\"%s\",%.5f,%.5f,%.5f,%.5f,%.2f,%.5f,%.4f,%.5f,%.5f\n",
                            mode.code(), mode.label(), strat.code(), strat.label(),
                            m.dropMean(), m.dropStd(), m.pResMean(), m.pResStd(),
                            m.activationsMean(), m.kResMean(), m.tSysMean(), m.q1Mean(), m.q2Mean());
                }
            }
        }

        ArchConfigSpec[] archConfigs = {
                new ArchConfigSpec("ARCH_BASE", "Базова система (6.0±3.0, T_ch=5.0, T_boost=4.0, 30%)", 6.0, 3.0, 5.0, 4.0, 14, 6),
                new ArchConfigSpec("ARCH_THR25", "Упереджувальний поріг у мережі (6.0±3.0, T_ch=5.0, 25%)", 6.0, 3.0, 5.0, 4.0, 3, 1),
                new ArchConfigSpec("ARCH_BOOST", "Прискорений ресурс (6.0±3.0, T_ch=5.0, T_boost=3.5, 30%)", 6.0, 3.0, 5.0, 3.5, 14, 6),
                new ArchConfigSpec("ARCH_JITTER", "Згладжування джитеру (6.0±1.5, T_ch=5.0, T_boost=4.0, 30%)", 6.0, 1.5, 5.0, 4.0, 14, 6),
                new ArchConfigSpec("ARCH_CHAN", "Прискорення каналів (6.0±3.0, T_ch=4.5, T_boost=4.0, 30%)", 6.0, 3.0, 4.5, 4.0, 14, 6),
                new ArchConfigSpec("ARCH_COMBO", "Комплексна модернізація (6.0±1.5, T_ch=4.5, T_boost=3.5, 25%)", 6.0, 1.5, 4.5, 3.5, 3, 1),
                new ArchConfigSpec("STRESS_BASE", "Стрес-режим база (5.0±3.0, T_ch=5.5, T_boost=4.0, 30%)", 5.0, 3.0, 5.5, 4.0, 14, 6),
                new ArchConfigSpec("STRESS_OPT", "Стрес-режим + ресурс 3.5 + поріг 25%", 5.0, 3.0, 5.5, 3.5, 3, 1)
        };

        try (PrintWriter csv = new PrintWriter(new FileWriter("improvement_architecture.csv"))) {
            csv.println("Code,ConfigLabel,T_arr,T_dev,T_ch,T_boost,P_drop,P_res,N_act,K_res,T_sys,Q_1,Q_2");

            for (ArchConfigSpec cfg : archConfigs) {
                ModelSimulator simulator = new ModelSimulator(
                        cfg.boostTime(), cfg.lossWeight(), cfg.successWeight(), true);
                AggregatedMetrics m = AggregatedMetrics.evaluate(simulator, pReplications, simTime,
                        cfg.arrMean(), cfg.arrDev(), cfg.chTime());

                csv.printf(Locale.US, "%s,\"%s\",%.2f,%.2f,%.2f,%.2f,%.5f,%.5f,%.2f,%.5f,%.4f,%.5f,%.5f\n",
                        cfg.code(), cfg.label(), cfg.arrMean(), cfg.arrDev(), cfg.chTime(), cfg.boostTime(),
                        m.dropMean(), m.pResMean(), m.activationsMean(),
                        m.kResMean(), m.tSysMean(), m.q1Mean(), m.q2Mean());
            }
        }

        System.out.println("Результати збережено у файли: improvement_controllers.csv та improvement_architecture.csv");
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();
        run(20, 30000.0);
    }
}
