package experiment;

import sim.ModelSimulator;
import sim.controller.AdaptiveController;
import sim.controller.HysteresisController;
import sim.controller.ResourceController;
import sim.controller.WindowHysteresisController;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Розділ 5 (підрозділ 5.3): порівняльна експериментальна перевірка вдосконалених
 * стратегій керування ресурсом та архітектурно-параметричних рекомендацій.
 */
public class ImprovementExperiment {

    private record ModeSpec(String code, String label, double arrMean, double arrDev, double chTime) {}

    private record ControllerSpec(String code, String label, ResourceController controller) {}

    private record ArchConfigSpec(String code, String label, double arrMean, double arrDev, double chTime,
                                  ResourceController controller) {}

    public static void run(int pReplications, double simTime) throws Exception {
        Locale.setDefault(Locale.US);

        System.out.printf("Виконання експериментів Розділу 5 (T_mod = %.0f мс, p = %d прогонів)...\n", simTime, pReplications);

        ModeSpec[] modes = {
                new ModeSpec("NOM", "Номінальний (T_arr=6.0±3.0, T_ch=5.0)", 6.0, 3.0, 5.0),
                new ModeSpec("PEAK", "Пік перемикань (T_arr=6.0±3.0, T_ch=5.25)", 6.0, 3.0, 5.25),
                new ModeSpec("DOE6", "Режим ПФЕ №6 (T_arr=7.0±2.0, T_ch=5.5)", 7.0, 2.0, 5.5)
        };

        ControllerSpec[] controllers = {
                new ControllerSpec("BASE", "Базовий (0.30)", new AdaptiveController(0.30)),
                new ControllerSpec("HYST", "Гістерезис (0.27–0.30)", new HysteresisController(0.30, 0.27, 30)),
                new ControllerSpec("WIN_HYST", "Віконно-гіст. (W=200, 0.20–0.28)", new WindowHysteresisController(200, 0.28, 0.20, 40))
        };

        try (PrintWriter csv = new PrintWriter(new FileWriter("improvement_controllers.csv"))) {
            csv.println("ModeCode,ModeLabel,CtrlCode,CtrlLabel,P_drop,P_drop_std,P_res,P_res_std,N_act,K_res,T_sys,Q_1,Q_2");

            for (ModeSpec mode : modes) {
                for (ControllerSpec ctrl : controllers) {
                    ModelSimulator simulator = new ModelSimulator(ctrl.controller());
                    AggregatedMetrics m = AggregatedMetrics.evaluate(simulator, pReplications, simTime,
                            mode.arrMean(), mode.arrDev(), mode.chTime());

                    csv.printf(Locale.US, "%s,\"%s\",%s,\"%s\",%.5f,%.5f,%.5f,%.5f,%.2f,%.5f,%.4f,%.5f,%.5f\n",
                            mode.code(), mode.label(), ctrl.code(), ctrl.label(),
                            m.dropMean(), m.dropStd(), m.pResMean(), m.pResStd(),
                            m.activationsMean(), m.kResMean(), m.tSysMean(), m.q1Mean(), m.q2Mean());
                }
            }
        }

        ArchConfigSpec[] archConfigs = {
                new ArchConfigSpec("ARCH_BASE", "Базова система (6.0±3.0, T_ch=5.0, Base)", 6.0, 3.0, 5.0, new AdaptiveController(0.30)),
                new ArchConfigSpec("ARCH_WIN", "Лише віконно-гіст. контролер (6.0±3.0, T_ch=5.0)", 6.0, 3.0, 5.0, new WindowHysteresisController(200, 0.28, 0.20, 40)),
                new ArchConfigSpec("ARCH_JITTER", "Згладжування джитеру (6.0±1.5, T_ch=5.0, WinHyst)", 6.0, 1.5, 5.0, new WindowHysteresisController(200, 0.28, 0.20, 40)),
                new ArchConfigSpec("ARCH_CHAN", "Прискорення каналу (6.0±3.0, T_ch=4.5, WinHyst)", 6.0, 3.0, 4.5, new WindowHysteresisController(200, 0.28, 0.20, 40)),
                new ArchConfigSpec("ARCH_COMBO", "Комплексна модернізація (6.0±1.5, T_ch=4.5, WinHyst)", 6.0, 1.5, 4.5, new WindowHysteresisController(200, 0.28, 0.20, 40)),
                new ArchConfigSpec("DOE3_BASE", "Стрес ПФЕ №3 база (5.0±4.0, T_ch=4.5, Base)", 5.0, 4.0, 4.5, new AdaptiveController(0.30)),
                new ArchConfigSpec("DOE3_OPT", "Стрес ПФЕ №3 + шейпінг (5.0±2.0, T_ch=4.5, WinHyst)", 5.0, 2.0, 4.5, new WindowHysteresisController(200, 0.28, 0.20, 40))
        };

        try (PrintWriter csv = new PrintWriter(new FileWriter("improvement_architecture.csv"))) {
            csv.println("Code,ConfigLabel,T_arr,T_dev,T_ch,P_drop,P_res,N_act,K_res,T_sys,Q_1,Q_2");

            for (ArchConfigSpec cfg : archConfigs) {
                ModelSimulator simulator = new ModelSimulator(cfg.controller());
                AggregatedMetrics m = AggregatedMetrics.evaluate(simulator, pReplications, simTime, cfg.arrMean(), cfg.arrDev(), cfg.chTime());

                csv.printf(Locale.US, "%s,\"%s\",%.2f,%.2f,%.2f,%.5f,%.5f,%.2f,%.5f,%.4f,%.5f,%.5f\n",
                        cfg.code(), cfg.label(), cfg.arrMean(), cfg.arrDev(), cfg.chTime(),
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
