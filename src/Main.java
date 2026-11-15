import sim.ModelSimulator;
import sim.ResultPrinter;
import sim.SimulationResult;

import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Розділ 3 (підрозділ 3.4): демонстраційна точка входу для одиночного запуску
 * імітаційної моделі з номінальними параметрами та виведення статистики в консоль.
 */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        try {
            double simTime = 100000.0;
            double arrMean = 6.0;
            double arrDev = 3.0;
            double chTime = 5.0;

            ModelSimulator simulator = new ModelSimulator();
            SimulationResult result = simulator.run(simTime, arrMean, arrDev, chTime, chTime);

            ResultPrinter.print(result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
