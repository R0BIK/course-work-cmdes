package sim;

/**
 * Клас для збереження та передачі результатів імітаційного моделювання (DTO).
 */
public class SimulationResult {

    public final double simTime;
    public final int generatedPackets;
    public final int totalProcessed;
    public final int successPackets;
    public final int droppedPackets;
    public final double dropRate;
    public final int resourceActivations;
    public final double pRes;
    public final double kRes;
    public final double rho1;
    public final double rho2;
    public final double q1;
    public final double q2;
    public final double meanTimeInSystem;

    public SimulationResult(double simTime, int generatedPackets, int totalProcessed,
                            int successPackets, int droppedPackets, double dropRate,
                            int resourceActivations, double pRes, double kRes,
                            double rho1, double rho2, double q1, double q2, double meanTimeInSystem) {
        this.simTime = simTime;
        this.generatedPackets = generatedPackets;
        this.totalProcessed = totalProcessed;
        this.successPackets = successPackets;
        this.droppedPackets = droppedPackets;
        this.dropRate = dropRate;
        this.resourceActivations = resourceActivations;
        this.pRes = pRes;
        this.kRes = kRes;
        this.rho1 = rho1;
        this.rho2 = rho2;
        this.q1 = q1;
        this.q2 = q2;
        this.meanTimeInSystem = meanTimeInSystem;
    }
}
