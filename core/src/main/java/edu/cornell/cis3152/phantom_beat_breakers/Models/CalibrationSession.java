package edu.cornell.cis3152.phantom_beat_breakers.Models;

import java.util.ArrayList;
import java.util.List;

public class CalibrationSession {
    /** lower bound limit for latency value in ms; values below this are ignored for pre-firing */
    private final long LOWER_BOUND;
    /** upper bound limit for latency value in ms; values above this are ignored for missed cues */
    private final long UPPER_BOUND;
    /** list of time (in ms) between when the sound was played and when a button was pressed */
    private final List<Long> deltas;
    /** averaged latency value */
    private long latency;
    /** deviation of latency values */
    private double sigma;
    /** Offset to apply to this calibration session. Obtained from the latency of last session */
    private long offset;


    public long getOffset() {
        return offset;
    }

    public long getLatency() {
        return latency;
    }

    public double getSigma() { return sigma; }

    public List<Long> getDeltas() {
        return deltas;
    }

    /**
     * Adds new value to the list of deltas.
     * @param newDelta new delta
     *
     */
    public void trackDelta(long newDelta) {
        deltas.add(newDelta);
    }

    /**
     * Calculates the average latency from the list.
     * @return average latency value
     */
    public long computeLatency() {
        long sum = 0;
        long squaredSum = 0;
        int count = 0;
        for (long delta : deltas) {
            if (delta >= LOWER_BOUND && delta <= UPPER_BOUND) {
                squaredSum += delta * delta;
                sum += (delta) ;
                count++;
            }
        }
        sigma = Math.sqrt((double) squaredSum /count - Math.pow((double) sum/count, 2));
        return count > 0 ? sum / count : 0;
    }

    /**
     * Sets up values for next session.
     * Average latency value is stored in `latency`.
     * Offset is incremented by `latency`, which will be used in the next session.
     */
    public void advance() {
        latency = computeLatency();
        offset += latency;
        latency = offset;
        reset();
    }
    /**
     * Clears the list of deltas for next session
     */
    public void reset() {
        deltas.clear();
    }

    /**
     * Constructor
     * @param lBound lower bound of accepted values
     * @param uBound upper bound of accepted values
     */
    public  CalibrationSession(long lBound, long uBound) {
        LOWER_BOUND = lBound;
        UPPER_BOUND = uBound;
        deltas = new ArrayList<>();
        latency = 0;
        offset = 0;
    }
}
