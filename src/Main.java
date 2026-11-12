import experiment.ExperimentRunner;
import sim.ModelSimulator;
import sim.ResultPrinter;
import sim.SimulationResult;
import verification.VerificationRunner;

public static void main(String[] args) {
    runNominalSimulation();
    runVerification();
    runExperiments();
}

/**
 * Запуск базової імітації системи з номінальними параметрами (один прогін).
 */
private static void runNominalSimulation() {
    try {
        double simTime = 100000.0;

        ModelSimulator simulator = new ModelSimulator();
        SimulationResult result = simulator.run(simTime);

        ResultPrinter.print(result);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

/**
 * Запуск серії тестів верифікації моделі (Розділ 3, підрозділ 3.5).
 */
private static void runVerification() {
    try {
        VerificationRunner.runAll();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

/**
 * Запуск комплексу експериментальних досліджень умов моделювання (Розділ 4).
 */
private static void runExperiments() {
    try {
        ExperimentRunner.runAll();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
