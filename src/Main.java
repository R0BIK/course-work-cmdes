import sim.ModelSimulator;
import sim.ResultPrinter;
import sim.SimulationResult;

import java.util.Locale;
import java.util.logging.LogManager;

/**
 * Головний клас для запуску базового демонстраційного зразка моделі
 * з номінальними параметрами (один прогін, T_mod = 100 000 мс).
 */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        LogManager.getLogManager().reset();

        try {
            double simTime = 100000.0;

            ModelSimulator simulator = new ModelSimulator();
            SimulationResult result = simulator.run(simTime);

            ResultPrinter.print(result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
