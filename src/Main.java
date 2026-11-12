import sim.ModelSimulator;
import sim.ResultPrinter;
import sim.SimulationResult;

public static void main(String[] args) {
    try {
        double simTime = 100000.0;

        ModelSimulator simulator = new ModelSimulator();
        SimulationResult result = simulator.run(simTime);

        ResultPrinter.print(result);

    } catch (Exception e) {
        e.printStackTrace();
    }
}
