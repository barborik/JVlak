package cz.sigsegv.jvlak.shared;

public class Clock {
    private final double TICK_TIME;
    private long last;
    private double deltaTick;

    /**
     * Evaluate whether the clock ticked or not.
     * Should be called periodically since ticks can accumulate.
     *
     * @return True if the clock ticked, false otherwise.
     */
    public boolean tick() {
        long now = System.nanoTime();
        deltaTick += (now - last) / TICK_TIME;
        last = now;

        if (deltaTick >= 1) {
            deltaTick--;
            return true;
        }

        return false;
    }

    public Clock(float tps) {
        TICK_TIME = 1_000_000_000.0d / tps;
        this.last = System.nanoTime();
    }
}
