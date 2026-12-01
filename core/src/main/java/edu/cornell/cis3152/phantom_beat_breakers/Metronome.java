package edu.cornell.cis3152.phantom_beat_breakers;

public class Metronome {
    /** Duration of a single beat in ms*/
    private final long beatDuration;
    /** music time of the next beat in ms */
    private long scheduledBeat;
    /** System time for when the user SHOULD tap in ns */
    private long idealTapAt;
    /** music time of the last beat in ms */
    private long lastBeat;
    /** delay from latency */
    private long delay;



    private static final long HIT_WINDOW = 180L;



    /**
     * Schedules the next cue (should be called after the update method of this class (see below) is called)
     * @param offset latency compensation in ms
     */
    private void schedule() {
        scheduledBeat += beatDuration;
        idealTapAt = scheduledBeat + delay;
    }

    //Hi ashley here. i don't think this plays anything?
    /**
     * updated every frame (this method should be called in one of the main game loop's update or render methods)
     * Plays the sound cue if system time reaches scheduledAt
     * @param musicPosition the current position in the music track
     * @return true if a cue was fired and needs to be tapped
     */
    public void update(long musicPosition) {
        if (musicPosition >= scheduledBeat) {
            lastBeat = scheduledBeat;
            schedule();
        }
    }

    public void resync(long musicPosition, long initialOffset) {
        lastBeat = musicPosition - (musicPosition % beatDuration);
        scheduledBeat = lastBeat + beatDuration + initialOffset;
    }

    /**
     * Checks if the given music position is inside the hit window or not
     * @param musicPosition the current position in the music track
     * @return true if musicPosition is inside the hit window
     */
    public boolean isInWindow(long musicPosition) {
        long distanceFromNext = Math.abs(musicPosition - (scheduledBeat + delay)); //incase music position hasnt reached scheduled beat yet
        long distanceFromLast = Math.abs(musicPosition - (lastBeat + delay)); //incase music position crossed scheduledBeat, thus updating it to the next beat
        return distanceFromLast <= HIT_WINDOW || distanceFromNext <= HIT_WINDOW;
    }

    /**
     * Returns the beat center associated with the current hit window.
     * When outside the hit window, this returns whichever beat is nearest.
     *
     * @param musicPosition the current position in the music track
     * @return the nearest beat center in milliseconds
     */
    public long getClosestBeat(long musicPosition) {
        long distanceFromNext = Math.abs(musicPosition - scheduledBeat + delay);
        long distanceFromLast = Math.abs(musicPosition - lastBeat + delay);
        return distanceFromLast <= distanceFromNext ? lastBeat : scheduledBeat;
    }

    /**
     * Tighter window for enemy audio cues.
     * @param musicPosition
     * @return
     */
    public boolean isExactWindow(long musicPosition) {
        long distance = musicPosition - scheduledBeat;
        return distance <= 250L && distance >= -250L;
    }

    /**LOL I need these LMAO*/
    public long getScheduledBeat() {return scheduledBeat;}
    public long getLastBeat() {return lastBeat;}
    public long getUnStunPos(){return scheduledBeat + beatDuration + HIT_WINDOW;}

    public long getIdealTapAt() { return idealTapAt; }

    public float getBeatDuration() { return beatDuration; }

    /**
     * returns feedback based on how late or early the tap was
     */
    public String getFeedback(long musicPosition) {
        long distanceFromLast = musicPosition - getLastBeat();
        long distanceFromNext = getScheduledBeat() - musicPosition;


        if (distanceFromLast < 50 || distanceFromNext < 50) {
            return "PERFECT";
        }
        if (distanceFromLast < distanceFromNext) {
            // closer to last beat — they were late
            return "LATE";
        } else {
            // closer to next beat — they were early
            return "EARLY";
        }
    }

    /**
     * Sets up new metronome
     * @param bpm beats per minute of the metronome
     * @param initialOffset how much time before the music actually starts (the metronome will count down then)
     */
    public Metronome(int bpm, long initialOffset, long delay) {
        beatDuration = 60000L/bpm;
        scheduledBeat = beatDuration + initialOffset;
        idealTapAt = scheduledBeat;
        this.delay = delay;
        //i added this lol..
        lastBeat = 0;
    }
}
