package edu.cornell.cis3152.phantom_beat_breakers.Models;


import com.badlogic.gdx.audio.Sound;

public class CueScheduler {
    private final Sound cue;
    /** System time at which sound is cued in ns */
    private long scheduledAt;
    /** System time for when the user SHOULD tap in ns */
    private long idealTapAt;
    /** Whether we're waiting for the player to press something. This is really only here so that the sound cue doesn't play infinitely */
    private boolean isCuePlayed;
    public static final long LOWER_BOUND = -200L;
    public static final long UPPER_BOUND = 500L;

    /**
     * Schedules the next cue
     * @param interval interval before firing in ms (time between beats)
     * @param offset latency compensation in ms
     */
    public void schedule(long interval, long offset) {
        scheduledAt += (interval * 1000000L);
        idealTapAt = scheduledAt + (offset * 1000000L);
        isCuePlayed = false;
    }


    /**
     * updated every frame
     * Plays the sound cue if system time reaches scheduledAt
     * @return true if the sound was played and needs user input
     */
    public boolean update() {
        long systemTime = System.nanoTime();
        if (!isCuePlayed && systemTime >= scheduledAt) {
            cue.play();
            isCuePlayed = true;
            return true;
        }
        return false;
    }

    /**
     * Measure difference in tap time and scheduled time
     * @return difference in tap time and scheduled time in ms
     */
    public long measureDelta() {
        long tap = System.nanoTime();
        return (tap - idealTapAt) / 1000000L;
    }

    public boolean isWaiting() { return isCuePlayed; }

    public long getScheduledAt() { return scheduledAt; }

    public void reset() { isCuePlayed = false; }

    public boolean isInWindow() {
        long distance = (System.nanoTime() - scheduledAt)/ 1_000_000L;
        return distance <= UPPER_BOUND && distance >= LOWER_BOUND;
    }

    /**
     * Sets up new cue scheduler. Initially, scheduledAt and idealTapAt are the same.
     * @param cue
     */
    public CueScheduler(Sound cue) {
        isCuePlayed = false;
        this.cue = cue;
        scheduledAt = System.nanoTime() + 1000;
        idealTapAt = scheduledAt;


    }
}
