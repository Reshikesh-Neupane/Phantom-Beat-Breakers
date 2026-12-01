package edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;
import edu.cornell.cis3152.phantom_beat_breakers.Metronome;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Character;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Room;
import edu.cornell.gdiac.graphics.SpriteBatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public abstract class Enemy extends Character {




    /**
     * State of an enemy
     */
    public static enum EnemyState{
        IDLE,
        //Enemy is charging up attack
        CHARGE,
        //For Swarm Enemy; surrounds the player
        SURROUND,
        //Enemy is Attacking
        ATTACK,
        //Enemy is waiting in the combo attack
        COMBOWAITING,
        //Enemy is a fake out
        FAKEOUT,
        //Enemy is returning to initial position
        COOLDOWN,
        //Enemy got hit and is process the hit
        RETREATING,
        //Enemy is in the process of dying
        DYING,
        //Enemy is damaged and/or dead
        DAMAGED,
        //Enemy is in the process of reviving
        REVIVING
    }

    /** the enemy's state in the FSM */
    EnemyState enemyState;
    /** length of tile */
    private static float MOVEMENT_DISTANCE;
    /** constants for enemy */
    private final JsonValue constants;
    /** is enemy cooling off */
    private boolean cooldown;
    /** time when the last attack happened */
    long lastAttack;
    /** time when the last attack happened */
    long lastMovement;
    public boolean inTutorialLoop;
    /** time when the last cooldown happened */
    long lastCooldown;
    /** time when the state last switched */
    long switchTime;
    /** the time which the enemy is offset by in beats */
    float offset;
    /** This enemy can be countered */
    boolean canCounter;
    /** Harmony can dash due to this enemy */
    boolean canDash;
    /** just took damage */
    private boolean tookDamage;
    private boolean givesDamage;
    private boolean killHarmony;
    private boolean chase;
    /** enemy can respawn */
    protected boolean respawn;
    /** rate enemy can respawn */
    protected long respawnRate;

    //if true, other enemies can start their attack during this enemy's attack for now lol.
    protected boolean legalOverlapStacatto;
    protected boolean legalOverlapLegato;

    /** enemy can drop collectible */
    private boolean collectibleDropped;

    /** is it collected? */
    private boolean collectibleCollected;

    protected int code = -1;

    /** Did we already send a tutorial */
    protected boolean sent;

    protected boolean showHpBar;

    protected boolean constantAttacking = false;

    protected ArrayList<Float> attacksMarkers;

    protected Integer NextAttackIndex = 0;

    protected boolean inWindow = false;

    protected boolean didChange = false;

    protected int comboMax = 10;

    protected int combosDone = 0;
    /**
     * This is the baseline for all enemies. All new enemy classes should extend this class and overide
     * getAction and changeStateIfApplicable. Everything else is mostly getters and setters.
     * @param constants the json the enemy is based off of
     * @param start where the enemy starts
     * @param MAX_HP the starting hp of the enemy
     * @param moveDistince how far the enemy moves per action
     */

    public Enemy(JsonValue constants, Vector2 start, int MAX_HP,  int moveDistince, long musicPosition) {
        super(start,MAX_HP);
        setHP((findProperty(constants.get("properties"), "HP").getInt("value")));
        super.setMaxHP(findProperty(constants.get("properties"), "HP").getInt("value"));
        MOVEMENT_DISTANCE = moveDistince;
        this.constants = constants;
        cooldown = false;
        setAngle(findProperty(constants.get("properties"), "angle").getInt("value"));
        offset = (findProperty(constants.get("properties"), "offset").getFloat("value"));
        try {
            code = findProperty(constants.get("properties"), "code").getInt("value");
        } catch (Exception ignored) {
            code = -1;
        }
        try {
            JsonValue temp = findProperty(constants.get("properties"), "markers").get("value");
            if (temp != null) {
                attacksMarkers = new ArrayList<>(temp.size);
                for (int i = 0; i < temp.size; i++) {
                    attacksMarkers.add(i, temp.get(i).getFloat("value"));
                }
            } else {
                constantAttacking = true;
            }
        } catch (Exception ignore) {}
        try {
            comboMax = Math.max(1, Math.min(4, findProperty(constants.get("properties"), "comboType").getInt("value")));
        } catch (Exception ignore) {}
        enemyState = EnemyState.IDLE;
        lastCooldown = musicPosition;
        lastMovement = musicPosition;
        lastAttack = musicPosition;
        givesDamage = false;
        switchTime = musicPosition;
        collectibleCollected = false;
        collectibleDropped = false;
        tookDamage = false;
        inTutorialLoop = false;

        //legaloverlap starts out as true because no enemies begin attacking.
        legalOverlapStacatto = true;
        legalOverlapLegato = true;

    }


    /**
     * Helper function that find the property of the enemy in the given Json.
     * @param enemyInfo The Json containing one particular enemy.
     * @param property The property you want to access.
     * @return
     */

    public JsonValue findProperty(JsonValue enemyInfo, String property) {
        for (int i = 0; i < enemyInfo.size; i++) {
            if (enemyInfo.get(i).getString("name").equals(property)){
                return enemyInfo.get(i);
            }
        }
        return null;
    }

    public static float getMovementDistance() {
        return MOVEMENT_DISTANCE;
    }

    /**
     * Returns if enemy is in cooldown
     * @return whethher the enemy is in cooldown
     */

    public boolean getCooldown() {
        return cooldown;
    }

    /**
     * Sets the cooldown to `cool`.
     * @param cool desired cooldown amount
     */
    public void setCooldown(boolean cool) {
        this.cooldown = cool;
    }

    /**
     * Gets the constants of the enemy
     * @return the JSON of constants
     */

    public JsonValue getConstants(){
        return constants;
    }

    /**
     * Gets the current state of the enemy
     * @return The state of the enemy
     */
    public EnemyState getEnemyState(){return enemyState;}

    /**
     * Sets the state of the enemy
     * @param enemyState the new state
     */
    public void setEnemyState(EnemyState enemyState) {
        this.enemyState = enemyState;
    }


    /**
     * This is one of the function to override. It returns the target position the enemy want to go to.
     * This target position is in terms of pixels.
     *
     * @param musicPosition Where you are in the music
     * @param bps           The bps of the song.
     * @param player
     * @return The target position.
     */
    public abstract Vector2 getAction(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue);

    /**
     * Changes the state of the enemy according to the position of the song.
     *
     * @param musicPosition Where you are in the song
     * @param bps           the bps of the song.
     * @param player
     */

    public abstract void changeStateIfApplicable(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue, boolean canCharge);

    /**
     *
     * @return if an enemy can be countered
     */
    public abstract boolean getCounter(Room room, Harmony harmony);

    /**
     *
     * @return if an enemy can allow dash
     */
    public abstract boolean getDash(Room room, Harmony harmony);

    public long getCounterPrecision(long musicPosition) {
        return Math.abs(musicPosition - switchTime);
    }

    public long getMetronomeIndicatorTime(float bps) {
        return -1L;
    }

    /**
     *
     * does enemy have collectible?
     */
    public abstract boolean hasCollectible();

    /**
     *
     * Is that collectable collected?
     */
    public abstract boolean hasCollectibleCollected();

    public abstract void setEnemyCollectible(boolean b);

    public boolean isTookDamage(){
        return tookDamage;
    }
    public void setTookDamage(boolean b){
        tookDamage = b;
    }

    public boolean isDamaging(){return givesDamage;}
    public void setDamaging(boolean b){givesDamage =b;}
    public boolean willKillHarmony(){return killHarmony;}
    public void setKillHarmony(boolean b){killHarmony = b;}
    public boolean getChase(){return chase;}
    public void setChase(boolean b){chase = b;}

    public boolean isFreezingHarmony(){
        return false;
    }

    public Vector2 getDamageSpace() {
        return new Vector2(-1,-1);
    }

    public abstract void draw(SpriteBatch spriteBatch);

    public boolean willRespawn(){
        return respawn;
    }

    public boolean getLegalOverlapStacatto(){return legalOverlapStacatto;}
    public boolean getLegalOverlapLegato(){return legalOverlapLegato;}

    public void setTutorialLoop(boolean b) {
        inTutorialLoop = b;
    }
    public boolean getTutorialLoop() {
        return inTutorialLoop;
    }
    public void concludeTutorial(){

    }
    public boolean dontDrain(){
        return false;
    }
    public void setShowHpBar(boolean showHpBar){
        this.showHpBar = showHpBar;
    }
    public boolean getShowHpBar(){
        return showHpBar;
    }

    protected boolean withinAttackMarker(long musicPosition, float bps) {
        if (attacksMarkers != null) {
            if (NextAttackIndex != attacksMarkers.size()) {
                float temp = (((musicPosition) * bps) / 1000);
                if (Math.abs(temp - attacksMarkers.get(NextAttackIndex)) <= .1) {
                    NextAttackIndex++;
                    return true;
                }
            }
            try {
            } catch (Exception ignore) {}
            return false;
        } else {
            return musicPosition%(2000f/bps) < 50;
        }
    }
}
