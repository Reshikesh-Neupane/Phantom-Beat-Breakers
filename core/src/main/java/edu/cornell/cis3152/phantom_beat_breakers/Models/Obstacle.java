package edu.cornell.cis3152.phantom_beat_breakers.Models;


import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;
import edu.cornell.gdiac.graphics.SpriteSheet;

import java.util.Queue;

/**
 * A stationary attack source that marks tiles as dangerous.
 */
public class Obstacle extends Character {


    /**
     * Types of obstacle attack patterns.
     */
    public enum ObstacleType {
        LINE,
        CLOUD
    }

    /**
     * Attack RANGE or radius in tiles. capped at three.
     */
    private static final int RANGE = 3;

    private static final int HALF_WINDOW = 200;
    private static final int ATTACK_ANIMATION_FRAMES = 24;

    /**
     * JSON data for this obstacle
     */
    private final JsonValue constants;
    /**
     * Texture used to draw this obstacle
     */
    private final Texture asset;
    /**
     * Animation played once per attack phase
     */
    private final SpriteSheet attackAnimation;
    /**
     * whether or not animating.
     */
    private boolean animating;

    private long animStart;
    /**
     * Attack pattern for this obstacle
     */
    private final ObstacleType type;
    /**
     * Number of beats this obstacle waits before its attack cycle begins
     */
    private final int offsetBeats;
    /**
     * Number of beats this obstacle stays idle after attacking
     */
    private final int resetBeats;

    private final int phaseBeats;
    /**
     * if the obstacle is within HALF_WINDOW ms after just changing the state.
     */
    private boolean firstXMS;
    /**
     * if the obstacle is within HALF_WINDOW ms of changing to the next state.
     */
    private boolean lastXMS;

    /**
     * if the obstacle has already indicated that it is about to change phases this phase.
     */
    private boolean soundPlayedThisPhase;

    /**
     * Current attack phase, or 0 if idle
     */
    private int currentPhase;
    /**
     * Current frame of the attack animation
     */
    private int animationFrame;
    /** Current position within the cloud attack cycle */
    private long attackPositionMs;
    /** Current duration of one cloud attack phase */
    private long currentPhaseLengthMs;

    /** The code that should be sent to GameScene to determine which tutorial we are in. */
    private int code = -1;

    /** Was the code already sent to game scene */
    private boolean sent = false;

    /**
     * the MOST important field for collision controller (dare i say the only relevant one) true if
     * this obstacle at this moment is enabling harmony to dash.
     */
    private boolean canDash;

    private float steam;

    //CONSTRCUTORS, ACCESSORS ----------------------------------------------------------------------

    /**
     * Creates a new obstacle from map data.
     *
     * @param start        obstacle position
     * @param obstacleInfo JSON data for this obstacle
     * @param asset        texture used to draw this obstacle
     */
    public Obstacle(Vector2 start, JsonValue obstacleInfo, Texture asset, SpriteSheet attackAnimation) {
        super(start, -1);
        constants = obstacleInfo;
        this.asset = asset;
        this.attackAnimation = attackAnimation;
        //passing in angle to character constructor.
        super.setAngle(getIntProperty("angle", 90));
        offsetBeats = Math.max(0, getIntProperty("offset", 4));
        resetBeats = Math.max(0, getIntProperty("cooldownBeats", 6));
        phaseBeats = Math.max(0, getIntProperty("phaseDurationBeats", 6));
        currentPhase = 0;
        animationFrame = 23;
        attackPositionMs = 0L;
        currentPhaseLengthMs = 1L;
        soundPlayedThisPhase = false;
        animating = false;
        animStart = 0;
        try {
            code = findProperty(constants.get("properties"), "code").getInt("value");
        } catch (Exception ignored) {
            code = -1;
        }

        steam = 0;
        //TODO: make this jsonable? theres a lot we could do json wise for loading things.
//        audioCue = Gdx.audio.newSound(Gdx.files.internal("cues/Cue_LibraryObstacleTemp.wav")); not needed anymore
        type = parseType(getTypeName(obstacleInfo));
    }

    /**
     * Returns the obstacle texture.
     *
     * @return obstacle texture
     */
    public Texture getAsset() {
        return asset;
    }

    public boolean isAnimating() {
        return animating;
    }

    public SpriteSheet getAnimationFrame() {
        attackAnimation.setFrame(animationFrame);
        return attackAnimation;
    }

    public boolean isCloud() {
        return type == ObstacleType.CLOUD;
    }

    public boolean isLine() {
        return type == ObstacleType.LINE;
    }

    public int getActiveCloudPhase() {
        return isCloud() ? getActiveSteamPhase() : 0;
    }

    public int getActiveSteamPhase() {
        return currentPhase > 0 ? currentPhase : 0;
    }

    public float getCloudPhaseProgress() {
        return isCloud() ? getSteamPhaseProgress() : 0f;
    }

    public float getSteamPhaseProgress() {
        if (currentPhase == 0 || currentPhaseLengthMs <= 0L) {
            return 0f;
        }
        long phasePositionMs = attackPositionMs % currentPhaseLengthMs;
        return Math.min(1f, Math.max(0f,
            phasePositionMs / (float) currentPhaseLengthMs));
    }

    public int getSteamFrame(){
        return (int)steam;
    }
    /*
    gettttter
     */
    public boolean canDashFromThis() {
        return canDash;
    }

    //VITALS, UPDATE, ATTACK, DASH AVAILABILITY-----------------------------------------------------

    /**
     * Updates the current attack phase of this obstacle.
     *
     * @param musicPosition current music position in milliseconds
     * @param beatDuration  duration of one beat in milliseconds
     */
    public void update(long musicPosition, float beatDuration, Vector2 playerPosition, Queue<String> sfxQueue) {
        //reset the two time checks...
        firstXMS = false;
        lastXMS = false;
        long beatDurationMs = Math.max(1L, Math.round(beatDuration));
        long correctedMusicPos = Math.max(0L, musicPosition - offsetBeats * beatDurationMs);
        //the +1 is something david did for the residuals. i don't like it but i don't hate it and
        // honestly i can't think of a better way to refactor rn
        long totalCycleMs = (resetBeats + (RANGE + 1) * phaseBeats) * beatDurationMs;
        //time in ms obstacle stays in a single phase.
        long phaseLengthMs = phaseBeats * beatDurationMs;
        currentPhaseLengthMs = phaseLengthMs;
        //the position in the attack cycle...okay.
        long cyclePosition = Math.floorMod(correctedMusicPos, totalCycleMs);
        //number milliseconds the reset is... we calc
        long resetMs = resetBeats * beatDurationMs;

        //not attacking yet, check if we need to indicate and if we are in the tile change window.
        if (cyclePosition < resetMs) {
            currentPhase = 0;
            attackPositionMs = 0L;
            animationFrame = 23;
            //currently still in "cooldown", but need to check if we play the sound
            if (resetMs - 2 * beatDurationMs <= cyclePosition && !soundPlayedThisPhase) {
                if(getPosition().dst(playerPosition) < 640) { //only play the sound if player is close enough
                    sfxQueue.add("obstacle");
                    soundPlayedThisPhase = true;
                    animating = true;
                    animStart = correctedMusicPos;
                }
            }
            //check if in last HALF_WINDOW ms of offset, aka during the tile change window.
            lastXMS = inLastXMS(cyclePosition, currentPhase, phaseLengthMs, resetMs);
            if(animating){
                setFrame(correctedMusicPos, animStart, beatDurationMs);
            }
            else{
                animationFrame = 23;
            }
            return;
        }

        //uh sure
        long attackPosition = cyclePosition - resetMs;
        attackPositionMs = attackPosition;

        //going over, reset? i literally don't think this can ever be called because of. floor mod?
        if (cyclePosition >= totalCycleMs) {
            currentPhase = 0;
            animationFrame = 23;
            soundPlayedThisPhase = false;
            return;
        }
        //what phase are we at now? and what do we need to check because of it? sound and window.
        int setNewPhase = (int) (attackPosition / (phaseLengthMs)) + 1;
        if (setNewPhase == currentPhase && currentPhase < RANGE) {
            //phase didn't change, check if we play sound!
            if (cyclePosition
                >= resetMs + currentPhase * phaseLengthMs - 2 * beatDurationMs
                && !soundPlayedThisPhase) {
                if(getPosition().dst(playerPosition) < 640) { //only play the sound if player is close enough
                    sfxQueue.add("obstacle");
                }
                animating = true;
                animStart = correctedMusicPos;
                soundPlayedThisPhase = true;
            }
        } else {
            //the phase did change, reset the sound counter.
            if(setNewPhase > RANGE + 1){
                setNewPhase = 0;
            }
            currentPhase = setNewPhase;
            soundPlayedThisPhase = false;
        }
        if(animating){
            setFrame(correctedMusicPos, animStart, beatDurationMs);
        }
        else{
            animationFrame = 23;
        }
        //do reaction window checks.
        firstXMS = inFirstXMS(cyclePosition, currentPhase, phaseLengthMs, resetMs);
        lastXMS = inLastXMS(cyclePosition, currentPhase, phaseLengthMs, resetMs);
    }

    public void newUpdate(long musicPosition, float beatDuration, Vector2 playerPosition, Queue<String> sfxQueue){
        firstXMS = false;
        lastXMS = false;
        long beatDurationMs = Math.max(1L, Math.round(beatDuration));
        long correctedMusicPos = Math.max(0L, musicPosition - offsetBeats * beatDurationMs);

        long totalCycleMs = (resetBeats + phaseBeats) * beatDurationMs;
        //millisecond versions of things
        long activeLengthMs = phaseBeats * beatDurationMs;
        long resetMs = resetBeats * beatDurationMs;
        //the position in the attack cycle...okay.
        long cyclePosition = Math.floorMod(correctedMusicPos, totalCycleMs);
        currentPhaseLengthMs = activeLengthMs;

        //not attacking yet
        if (cyclePosition < resetMs) {
            currentPhase = 0;
            attackPositionMs = 0L;
            animationFrame = 23;
            //currently still in "cooldown", but need to check if we play the sound
            if (resetMs - 2 * beatDurationMs <= cyclePosition && !soundPlayedThisPhase) {
                if(getPosition().dst(playerPosition) < 640) { //only play the sound if player is close enough
                    sfxQueue.add("obstacle");
                    soundPlayedThisPhase = true;
                    animating = true;
                    animStart = correctedMusicPos;
                }
                steam = 0;
            }
            //check if in last HALF_WINDOW ms of reset, aka during the tile change window.
            lastXMS = inLastXMS(cyclePosition, currentPhase, activeLengthMs, resetMs);
            if(animating){
                setFrame(correctedMusicPos, animStart, beatDurationMs);
            }
            else{
                animationFrame = 23;
            }
        }
        else{
            steam++;
            //need attackPositionMs for steam i think.
            long attackPosition = cyclePosition - resetMs;
            attackPositionMs = attackPosition;
            if (currentPhase == 0){
                soundPlayedThisPhase = false;
            }
            currentPhase = 1;
            firstXMS = inFirstXMS(cyclePosition, currentPhase, activeLengthMs, resetMs);
            if(animating){
                setFrame(correctedMusicPos, animStart, beatDurationMs);
            }
            else{
                animationFrame = 23;
            }
        }
    }
    private void setFrame(long musicPos, long startOfAnimation, long beatDurationMs){
        long elapsedTime = musicPos - startOfAnimation;
        long frameMs = (beatDurationMs * 4L)/ATTACK_ANIMATION_FRAMES;
        animationFrame = (int) (elapsedTime / frameMs);
        if(animationFrame >= 23){
            animationFrame = 23;
            animating = false;
        }
    }

    /**
     * Marks the tiles attacked by this obstacle.
     *
     * @param room room receiving the attack pattern
     */
    public void processAttackAndReaction(Room room, Harmony player) {
        canDash = false;
        //if not attacking, only check for dashing
        if (currentPhase == 0) {
            switch (type) {
                case LINE ->{
                    makeLine(room, player, false);
                }
                case CLOUD ->{
                    //fix this lol
                    makeLine(room, player, false);
                }
            }
        } else {
            //else, obstacle might be about to attack.
            switch (type) {
                case LINE -> {
                    makeLine(room, player, true);
                }
                case CLOUD -> {
                    makeLine(room, player, true);
                }
            }
        }
    }


    //NEW ERA---------------------------------------------------------------------------------------
    private void makeLine(Room room, Harmony player, boolean applyDamage){
        int startX = room.screenToBoard(getX());
        int startY = room.screenToBoard(getY());
        int dx = 0;
        int dy = 0;
        float angle = super.getAngle();
        if (angle == 0f) {
            dx = 1;
        } else if (angle == 180f) {
            dx = -1;
        } else if (angle == 90f) {
            dy = 1;
        } else if (angle == 270f) {
            dy = -1;
        }
        for(int i = 0; i < RANGE; i++){
            startX += dx;
            startY += dy;
            // in bounds
            if(!room.inBounds(startX, startY)) {
                return;
            }
            // obstructed
            Room.Tile tile = room.getTile(startX, startY);
            if (tile.isWall() || tile.isObstacle() || tile.isPit()){
                return;
            }
            //why are these different..
            if(applyDamage) {
                tile.setDamage(true);
                room.setSteamDamage(startX, startY, true);
            }
            if(lastXMS || firstXMS){
                if (room.screenToBoard(player.getX()) == startX
                    && room.screenToBoard(player.getY()) == startY) {
                    if (tutorialQueue != null && !sent && code != -1){
                        tutorialQueue.add(code);
                        sent = true;
                    }
                    canDash = true;
                    return;
                }
            }
        }
    }


    //HELPERS, LINE---------------------------------------------------------------------------------

    /**
     * marks a single tile *phase* tiles away from the obstacle in the current direction.
     *
     * @param room room receiving the attack pattern
     */
    private void applyLineAttack(Room room, int phase) {
        int startX = room.screenToBoard(getX());
        int startY = room.screenToBoard(getY());
        int dx = 0;
        int dy = 0;
        //pull from super.
        float angle = super.getAngle();

        if (angle == 0f) {
            dx = 1;
        } else if (angle == 180f) {
            dx = -1;
        } else if (angle == 90f) {
            dy = 1;
        } else if (angle == 270f) {
            dy = -1;
        }
        int x = startX + dx * phase;
        int y = startY + dy * phase;

        if (!room.inBounds(x, y)) {
            return;
        }

        Room.Tile tile = room.getTile(x, y);
        if (tile != null && tile.isWall()) {
            return;
        }
        room.setSteamDamage(x, y, true);
    }


    /**
     * For a specific phase, check if Harmony is on any of the damage tiles at that phase.
     *
     * @param room   Room.
     * @param phase  the set of tiles *PHASE* away we are checking to see if Harmony is standing at,
     *               might not be the actual obstacle phase dw.
     * @param player Harmony
     */
    private void checkLineDash(Room room, int phase, Harmony player) {
        int startX = room.screenToBoard(getX());
        int startY = room.screenToBoard(getY());
        int dx = 0;
        int dy = 0;
        //pull from super.
        float angle = super.getAngle();

        if (angle == 0f) {
            dx = 1;
        } else if (angle == 180f) {
            dx = -1;
        } else if (angle == 90f) {
            dy = 1;
        } else if (angle == 270f) {
            dy = -1;
        }
        int x = startX + dx * phase;
        int y = startY + dy * phase;

        if (!room.inBounds(x, y)) {
            return;
        }

        Room.Tile tile = room.getTile(x, y);
        if (tile != null && tile.isWall()) {
            return;
        }
        for (int i = 1; i < 4; i++) {
            x = startX + dx * i;
            y = startY + dy * i;
            if (room.screenToBoard(player.getX()) == x
                && room.screenToBoard(player.getY()) == y && !sent && tutorialQueue != null && code != -1) {
                sent = true;
                tutorialQueue.add(code);
            }
        }

        x = startX + dx * phase;
        y = startY + dy * phase;
        //check if harmony is on this tile.
        if (room.screenToBoard(player.getX()) == x
            && room.screenToBoard(player.getY()) == y) {
            canDash = true;
        }
    }

    //HELPERS, CLOUD--------------------------------------------------------------------------------

    /**
     * marks a ring of damage tiles @phase away from the obstacle.
     *
     * @param room room receiving the attack pattern
     */
    private void applyCloudAttack(Room room, int phase) {
        int centerX = room.screenToBoard(getX());
        int centerY = room.screenToBoard(getY());
        for (int dx = -phase; dx <= phase; dx++) {
            for (int dy = -phase; dy <= phase; dy++) {
                int x = centerX + dx;
                int y = centerY + dy;

                if (!room.inBounds(x, y)) {
                    continue;
                }

                int distance = Math.abs(dx) + Math.abs(dy);

                if (distance != phase) {
                    continue;
                }
                Room.Tile tile = room.getTile(x, y);
                //TOOD: double check...is this the only check we need to make?
                if (tile != null && tile.isWall()) {
                    continue;
                }
                room.setCloudDamage(x, y, true);
            }
        }
    }

    /**
     * Checks if Harmony would be damaged by the damage tiles created when entering this phase.
     *
     * @param room Room
     * @param phase the phase of affected tiles that we are checking Harmony's position to.
     * @param player Harmony
     */
    private void checkCloudDash(Room room, int phase, Harmony player) {
        int centerX = room.screenToBoard(getX());
        int centerY = room.screenToBoard(getY());
        for (int dx = -phase; dx <= phase; dx++) {
            for (int dy = -phase; dy <= phase; dy++) {
                int x = centerX + dx;
                int y = centerY + dy;

                if (!room.inBounds(x, y)) {
                    continue;
                }

                int distance = Math.abs(dx) + Math.abs(dy);

                if (distance != phase) {
                    continue;
                }

                Room.Tile tile = room.getTile(x, y);
                if (tile != null && tile.isWall()) {
                    continue;
                }

                if (room.screenToBoard(player.getX()) == x
                    && room.screenToBoard(player.getY()) == y) {
                    if (tutorialQueue != null && !sent && code != -1){
                        tutorialQueue.add(code);
                        sent = true;
                    }
                    canDash = true;
                    return;
                }
            }
        }
    }

    //INTERNALS (?)---------------------------------------------------------------------------------

    /**
     * Looks up a numeric property on this obstacle.
     *
     * @param property     property name
     * @param defaultValue fallback value
     * @return property value or fallback
     */
    private int getIntProperty(String property, int defaultValue) {
        JsonValue result = findProperty(constants.get("properties"), property);
        return result == null ? defaultValue : result.getInt("value");
    }

    /**
     * Looks up a property on this obstacle.
     *
     * @param properties obstacle properties array
     * @param property   property name
     * @return matching property or null
     */
    private JsonValue findProperty(JsonValue properties, String property) {
        if (properties == null) {
            return null;
        }
        for (int i = 0; i < properties.size; i++) {
            if (properties.get(i).getString("name").equals(property)) {
                return properties.get(i);
            }
        }
        return null;
    }

    /**
     * Converts a JSON type string into an obstacle type.
     *
     * @param typeName type string from JSON
     * @return obstacle type enum
     */
    private ObstacleType parseType(String typeName) {
        return switch (typeName.toLowerCase()) {
            case "cloud", "cloudobstacle" -> ObstacleType.CLOUD;
            case "line", "lineobstacle" -> ObstacleType.LINE;
            default -> ObstacleType.LINE;
        };
    }

    private String getTypeName(JsonValue obstacleInfo) {
        String className = obstacleInfo.getString("class", null);
        if (className != null && !className.isEmpty()) {
            return className;
        }
        return obstacleInfo.getString("type", "line");
    }

    //REACTION WINDOW HELPERS-----------------------------------------------------------------------

    /**
     * checks if current time is in the first HALF_WINDOW ms after a phase change.
     *
     * @param cyclePos
     * @param currentPhase
     * @param phaseDurationMs
     * @param resetMs
     * @return
     */

    private boolean inFirstXMS(long cyclePos, int currentPhase, long phaseDurationMs,
        long resetMs) {
        //has been less than HALF_WINDOW ms since we got to this phase
        return ((currentPhase - 1) * phaseDurationMs + resetMs + HALF_WINDOW >= cyclePos
            && cyclePos >= (currentPhase - 1) * phaseDurationMs + resetMs);

    }

    /**
     * checks if current time is in the last HALF_WINDOW ms before a phase change.
     * @param cyclePos
     * @param currentPhase
     * @param phaseDurationMs
     * @param resetMs
     * @return
     */
    private boolean inLastXMS(long cyclePos, int currentPhase, long phaseDurationMs,
        long resetMs) {
        return (currentPhase < RANGE
            && currentPhase * phaseDurationMs + resetMs - HALF_WINDOW <= cyclePos
            && cyclePos <= currentPhase * phaseDurationMs + resetMs);
    }

}
