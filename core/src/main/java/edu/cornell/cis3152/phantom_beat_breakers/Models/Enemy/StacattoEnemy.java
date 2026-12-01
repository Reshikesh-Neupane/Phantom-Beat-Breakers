package edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;
import edu.cornell.cis3152.phantom_beat_breakers.Metronome;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Room;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.graphics.SpriteSheet;

import java.util.Queue;
import java.util.Random;

public class StacattoEnemy extends Enemy {
    // Constants
    /** has enemy caught player yet? */
    private boolean lastIdle;

    /** indicates that the attack is complete */
    private boolean attackComplete;

    /** Frame left before we randomly change the angle of the enemy*/
    private int lastRandomChange = 0;

    /** Determins if we are counterclockwise, false, or clockwise, true.*/
    private boolean clockWise = true;

    /** Determins if we are returning from out of bounds. The bounds being 3 and 5*/
    private boolean returning = false;

    /** How the enemy must travel inorder to get to the desire location
     * -1 indicates that there isn't a position picked */
     private float distanceNeeded = -1;

     /** How many frames to keep moving after hitting a wall */
     private int wallHitFrames = 0;

    /** indicates it's time to play the audio cue */
     private boolean playCue;

    /** enemy can drop collectible */
    private boolean collectibleDropped;

    /** is it collected? */
    private boolean collectibleCollected;
    /** stops multiple collectible drops */
    private boolean dontReiterate;

    private Vector2 DamageSpace;

    private SpriteSheet sheet;

    private SpriteSheet musicSheet;

    private int currentFrame = 0;

    private int frameSinceMusicMoved = -60;

    private boolean forwardPass = true;

    /**
     * The angle between the enemy and the book.
     */
    private int collectableAngle;

    /**
     * Determines how much the book has fallen since it died as well as how much to get back up as
     * it revives.
     */
    private float driftY = 0;

    private float opacity = 1f;

    private boolean processComboDamage;


    private float CHARGE_LENGTH = 2500f;

    /**randomizer for enemy cooldown time  */
    private Random random;



    public StacattoEnemy(Vector2 start, JsonValue enemyInfo, int MAX_HP, int moveDistince,long musicPosition, SpriteSheet sheet,
            SpriteSheet musicSheet) {
        super(enemyInfo, start, MAX_HP, moveDistince, musicPosition);
        this.lastIdle = false;
        this.sheet = sheet;
        sheet.setFrame(0);
        this.musicSheet = musicSheet;
        respawn = (findProperty(enemyInfo.get("properties"), "respawn").getBoolean("value"));
        respawnRate = (findProperty(enemyInfo.get("properties"), "RespawnRate").getLong("value"));
        collectibleDropped =  (findProperty(enemyInfo.get("properties"), "CollectibleDropped").getBoolean("value"));
        collectibleCollected = false;
        playCue = false;
        dontReiterate = !collectibleDropped;
        DamageSpace = new Vector2(-1, -1);
        random = new Random();
        collectableAngle = (int) (Math.random()*360);
        //TODO At the moment, the Json stores property as string. I cannot change this as Tiled doesn't let me.
        //TODO This why I have to convert to an Integer, someone else who can change the property in Tiled should change this.

        //The move distance is just one tile distince which is just how big the tile is. This is stored in the Json.
    }


    /** Attack for dash-type enemy. Called throughout attack state*/
    public Vector2 attack() {
        Vector2 temp = new Vector2(getX(), getY());
        if (getAngle() == 180.0f) {
            temp.set(getX() - getMovementDistance(), temp.y);
        } else if (getAngle() == 0.0f) {
            temp.set(getX() + getMovementDistance(), temp.y);
        } else if (getAngle() == 90.0f) {
            temp.set(temp.x, getY() + getMovementDistance());
        } else {
            temp.set(temp.x, getY() - getMovementDistance());
        }
        return temp;
    }


    /**
     * Makes the enemy advance in the direction it's facing
     */
    public Vector2 returnAttack() {
        Vector2 temp = new Vector2(getX(), getY());
        if (getAngle() == 180.0f) {
            temp.set(getX() + getMovementDistance(), temp.y);
        } else if (getAngle() == 0.0f) {
            temp.set(getX() - getMovementDistance(), temp.y);
        } else if (getAngle() == 90.0f) {
            temp.set(temp.x, getY() - getMovementDistance());
        } else {
            temp.set(temp.x, getY() + getMovementDistance());
        }
        return temp;
    }


    //Convert from degrees to radients
    private double convertAngle() {
        return getAngle()*Math.PI/180;
    }

    /**
     * Retrieves action of the enemy based on current state.
     */
    @Override
    public Vector2 getAction(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue) {
        switch (enemyState) {
            case IDLE -> {
                setDamaging(false);
                canCounter = false;
                canDash = false;
            }
            case CHARGE -> {
                setDamaging(false);
                //Some distance stuff. I could be able to use vector2.dst() but I only found that later

                Vector2 playerLocation = player.getPosition();
                double diffX = Math.pow((playerLocation.x - getX()) / getMovementDistance(), 2);
                double diffY = Math.pow((playerLocation.y - getY()) / getMovementDistance(), 2);
                double distance = Math.sqrt(diffX + diffY);


                int sign = clockWise ? -1 : 1;

                //This is how much the book moves in a frame, Change the constant to change the speed
                float moveIncrement = (getMovementDistance() / 10) * bps;
                if (wallHitFrames != 0){
                    return processWallHits(bps, moveIncrement);
                }
                if (!returning) {
                    //If the book isn't returning, pick a random direction between -15 and 15 degress of it current
                    //angle and pick a new random frame to pick a new direction
                    if (lastRandomChange == 0) {
                        int sigh = (Math.random() > .5f) ? -1 : 1;
                        setAngle(getAngle() + (float) (sigh * Math.random() * 30));
                        lastRandomChange = (int) Math.max(Math.random() * 45, 30);
                    } else {


                        lastRandomChange--;
                    }

                        //Check if it is in bounds and processes it accordingly
                    if (distance < 3) {
                        setAngle(getAngle() - 90 * sign);
                        returning = true;
                    } else if (distance > 5) {
                        setAngle(getAngle() + 90 * sign);
                        returning = true;
                    }
                } else {
                    //If the enemy is returning, pick the shortest distance to get within bounds
                    float newAngle = Vector2.angleDeg(playerLocation.x - getX(), playerLocation.y - getY());
                    if (distance < 3) {
                        if (wallHitFrames == 0) {
                            if (newAngle >= 180) {
                                setAngle(newAngle - 180);
                            } else {
                                setAngle(180 + newAngle);
                            }
                        } else {
                            wallHitFrames--;
                        }
                    } else if (distance > 5)
                        setAngle(newAngle);
                    else {
                        returning = false;
                        lastRandomChange = 0;
                    }
                }

                return new Vector2((float) (getX() + moveIncrement * Math.cos(convertAngle())),
                    (float) (getY() + moveIncrement * Math.sin(convertAngle())));
            }
            case ATTACK -> {

                canDash = true;
                canCounter = true;

                if ((musicPosition - switchTime) >= (398 / bps)) {

                    canCounter = false;
                }
                if ((musicPosition - switchTime) >= (450 / bps)) {
                    canDash = false;

                }
                //determine time based off bpm; stub for now

                //If we are in the first loop get the angle for the fastest path and pick the spot
                //that is in the same spot on the other side of harmony.
                if (distanceNeeded == -1) {
                    setAngle(Vector2.angleDeg(player.getX() - getX() + getMovementDistance() / 2,
                        player.getY() - getY() + getMovementDistance() / 2));
                    distanceNeeded = getPosition().dst(player.getX(), player.getY()) * 2;
                }

                //Determins the speed of the charge, change the constant to change the speed
                float moveIncrement = getMovementDistance() / 2 * bps;

                //if we reach the distance, do nothing

                if (distanceNeeded < moveIncrement) {
                    if (wallHitFrames != 0){
                        wallHitFrames = 0;
                    }
                    return getPosition();
                } else {
                    distanceNeeded -= moveIncrement;
                    if (wallHitFrames != 0){
                        return processWallHits(bps, moveIncrement);
                    }
                    return new Vector2((float) (getX() + moveIncrement * Math.cos(convertAngle())),
                        (float) (getY() + moveIncrement * Math.sin(convertAngle())));
                }
            }
            case FAKEOUT -> {

                return getPosition();

            }
            case RETREATING -> {
                setDamaging(false);
                canCounter = false;
                canDash = false;
                Vector2 playerLocation = player.getPosition();
                double diffX = Math.pow((playerLocation.x - getX()) / getMovementDistance(), 2);
                double diffY = Math.pow((playerLocation.y - getY()) / getMovementDistance(), 2);
                double distance = Math.sqrt(diffX + diffY);
                float moveIncrement = (getMovementDistance() / 10) * bps;

                if (wallHitFrames != 0){
                    return processWallHits(bps, moveIncrement);
                }

                if (distance < 5) {
                    float newAngle = Vector2.angleDeg(playerLocation.x - getX(), playerLocation.y - getY());
                    if (newAngle >= 180) {
                        setAngle(newAngle - 180);
                    } else {
                        setAngle(180 + newAngle);
                    }
                    return new Vector2((float) (getX() + moveIncrement * Math.cos(convertAngle())),
                            (float) (getY() + moveIncrement * Math.sin(convertAngle())));
                }
                return getPosition();
            }
            case COOLDOWN -> {

                //determine time based off bpm; stub for now
                if (musicPosition - lastCooldown >= ((.2f * 1000) / (bps))) {
                    lastCooldown += (long) (200f / bps);
                    //return returnAttack();
                }
            }
            case DAMAGED, DYING, REVIVING -> {
                setDamaging(false);
                canDash = false;
                canCounter = false;
            }
            default -> {}
        }
            return getPosition();
    }


    private boolean checkOverlapTimingStaccato(long positionInCharge, float bps){
        return (positionInCharge > 3950/bps && positionInCharge < 4050/bps);
    }

    private boolean checkOverlapTimingLegato(long positionInCharge, float bps){
        return ((positionInCharge > 950/bps && positionInCharge < 1050/bps) ||
            (positionInCharge > 1950/bps && positionInCharge < 2050/bps));
    }

    @Override
    /**
     * Changes the state of enemy based on current conditions
     */
    public void changeStateIfApplicable(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue, boolean canCharge) {
        //TODO: Changed switchTime = musicPosition to switchTime += 1000f/bps (hardcoded for now)
        // The method updates "switchTime" everytime it crosses 1000ms, but sometimes that ends up being 1016ms
        // because sometimes the beat can land between frames
        switch(enemyState){
            case IDLE -> {if((musicPosition - switchTime) >= (250/bps)){
                switchTime += (long) (250/bps);
                //System.out.println(musicPosition%(2000f/bps));
                //TODO: when first trying to attack, the enemy also checks if its on beat (idfk why but metronome.isExactWindow just doesnt work so i just did musicPosition % 2000
                if (withinAttackMarker(musicPosition, bps)) {
//                    switchTime = musicPosition;
                    /**
                     * This send a code saying that we are initiating a tutorial. I am thinking of making it
                     * so that it just read from the json and send whatever value is there into here.
                     */

                    if (tutorialQueue != null && !sent && code != -1){
                        tutorialQueue.add(code);
                        sent = true;
                    }
                    enemyState = EnemyState.CHARGE;
                    sfxQueue.add("book2");
                    combosDone = 0;
                   // System.out.println("switched to attacking at: " + musicPosition);

                    legalOverlapStacatto = false;
                    legalOverlapLegato = false;
                    }
                }
            }
            case CHARGE -> {
                if((musicPosition - switchTime) >= (CHARGE_LENGTH/bps)){
                 //   System.out.println(musicPosition%(2000f/bps));
                //once this is turned on the enemy will keep following the player even when idle!
                    lastIdle = true;
                    switchTime += (long) (CHARGE_LENGTH/bps);
    //                switchTime = musicPosition;
                    offset = 0;
                    setDamaging(true);
    //                if (Math.random() < .9) {
    //                    enemyState = EnemyState.ATTACK;
    //                } else {
    //                    enemyState = EnemyState.FAKEOUT;
    //                }
                    enemyState = EnemyState.ATTACK;
                    //switch out of charge, all things legal with this book.
                    legalOverlapStacatto = true;
                    legalOverlapLegato = true;
                    lastAttack = musicPosition;
                }
                distanceNeeded = -1;
                if(getHP() == 0){
                    setDamaging(false);
                    enemyState = EnemyState.DYING;
                    opacity = 1f;
                    //TODO: some sort of dying sound effect
                    if(!dontReiterate) {
                        collectibleCollected = true;
                    }
                    canCounter = false;
                }
                legalOverlapStacatto = checkOverlapTimingStaccato(musicPosition-switchTime, bps);
                legalOverlapLegato = checkOverlapTimingLegato(musicPosition-switchTime, bps);
            }
            case ATTACK, RETREATING, FAKEOUT -> {
                if (processComboDamage && (musicPosition - switchTime) >= (100)) {
                    processComboDamage = false;
                    setKillHarmony(false);
                }
                if((musicPosition - switchTime) >= (500/bps)){
                 //   System.out.println(musicPosition%(2000f/bps));
                    combosDone++;
                    switchTime += (long) (500f/bps);
//                    switchTime = musicPosition;
                        //you'll need to label attack as complete once executed for state switches.

                    if(isDamaging()){
                       setKillHarmony(true);
                    }


                    setDamaging(false);
                    if (enemyState == EnemyState.ATTACK && combosDone < comboMax) {
                        processComboDamage = true;
                        setAngle(Vector2.angleDeg(player.getX() - getX() + getMovementDistance() / 2,
                            player.getY() - getY() + getMovementDistance() / 2));
                        distanceNeeded = Math.max(getPosition().dst(player.getX(), player.getY()) * 2, 128*4);
                        enemyState = EnemyState.COMBOWAITING;
                    } else {
                        if(combosDone<comboMax){
                            enemyState = EnemyState.COMBOWAITING;
                        }
                        else{
                            processComboDamage = false;
                            System.out.println("ping");
                            enemyState = EnemyState.COOLDOWN;
                            lastCooldown = musicPosition;
                            setCooldown(true);
                        }
                    }
                }
                //enemy is dead
                if(getHP() == 0){

                    setKillHarmony(false);

                    setDamaging(false);
                    //TODO: some sort of dying sound effect
                    if(!dontReiterate) {
                        collectibleCollected = true;
                    }
                    enemyState = EnemyState.DYING;
                    opacity = 1f;
                    canCounter = false;
                }
            }

            case COMBOWAITING -> {
                if((musicPosition - switchTime) >= (500/bps)){
                    switchTime += (long) (500/bps);
                    enemyState = EnemyState.ATTACK;
                    sfxQueue.add("crash");
                }
            }

            case COOLDOWN -> {

                    if ((musicPosition - switchTime) >= (100)) {
                        setKillHarmony(false);
                    }
                    if ((musicPosition - switchTime) >= (500 / bps)) {
                     //   System.out.println(musicPosition%(2000f/bps));
                        switchTime += (long) (500 / bps);
                        //Stub: we don't need cooldown for these enemies they just idle again.
                            enemyState = EnemyState.IDLE;
                            legalOverlapStacatto = true;
                            legalOverlapLegato = true;
                    }
                    //only for this demo as enemies don't have animations
                    if (getHP() == 0) {
                        setDamaging(false);
                        enemyState = EnemyState.DYING;
                        opacity = 1f;
                    }

            }
            case DAMAGED -> {
                if ((musicPosition - switchTime) >= (1000f/bps)*(respawnRate - 2) && respawn) {
                  //  System.out.println(musicPosition%(2000f/bps));

                    switchTime += (long) (1000f/bps)*((respawnRate - 2));
                    enemyState = EnemyState.REVIVING;
                    setHP(getMaxHP());
                }
            } case DYING -> {
               // System.out.println(musicPosition%(2000f/bps));
                driftY -= (enemyState == EnemyState.DYING) ? getMovementDistance()/60 : -getMovementDistance()/60;
                //driftY = Math.max(Math.min(0, driftY),-getMovementDistance()/2);
                if ((musicPosition - switchTime) >= (1000f/bps)) {
                    switchTime += (long) (1000f/bps);
                    driftY = (enemyState == EnemyState.DYING) ? driftY : 0;
                    if (enemyState == EnemyState.REVIVING)
                        opacity = 1f;
                    enemyState = (enemyState == EnemyState.DYING) ? EnemyState.DAMAGED : EnemyState.IDLE;
                    legalOverlapStacatto = true;
                    legalOverlapLegato = true;
                }
            }
            case REVIVING -> {
                //    System.out.println(musicPosition%(2000f/bps));
                    driftY -= (enemyState == EnemyState.DYING) ? getMovementDistance()/60 : -getMovementDistance()/60;
                    //driftY = Math.max(Math.min(0, driftY),-getMovementDistance()/2);
                    if ((musicPosition - switchTime) >= (1500f/bps)) {
                        switchTime += (long) (1500f/bps);
                        driftY = (enemyState == EnemyState.DYING) ? driftY : 0;
                        sfxQueue.add("book2");
                        enemyState = (enemyState == EnemyState.DYING) ? EnemyState.DAMAGED : EnemyState.CHARGE;



                        legalOverlapStacatto = true;
                        legalOverlapLegato = true;
                    }
            }
            default -> {}
            }
        }


    private boolean withinPlayerDistance(Room room, Harmony player){
            Vector2 playerLocation = player.getPosition();
            double diffX = Math.pow((playerLocation.x - getX())/getMovementDistance(), 2);
            double diffY = Math.pow((playerLocation.y - getY())/getMovementDistance(), 2);
            double distance = Math.sqrt(diffX + diffY);
            return distance <= 5;
        }

    @Override
    public long getMetronomeIndicatorTime(float bps) {
        if (bps <= 0f) {
            return -1L;
        }
        return switch (enemyState) {
            case CHARGE -> switchTime + (long)(CHARGE_LENGTH / bps);
            case ATTACK, RETREATING, FAKEOUT -> switchTime;
            default -> -1L;
        };
    }

    @Override
    /**
     *
     */
    public void processHit(){
        //System.out.println("YOU GOT HIT BUW WHAT");
        if (getHP() <= 0f) {
            setKillHarmony(false);
            setDamaging(false);
            canCounter = false;
            canDash = false;
            if (!dontReiterate) {
                collectibleCollected = true;
            }
            enemyState = EnemyState.DYING;
            return;
        }
        enemyState = EnemyState.RETREATING;
    }
    public boolean getCounter(Room room, Harmony player) {
        return canCounter;
    }
    /**
     * Harmony can dash because of this enemy.
     * */
    public boolean getDash(Room room, Harmony player) {
        return canDash;
    }

    @Override
    public boolean hasCollectible() {
        return collectibleDropped;
    }

    @Override
    public boolean hasCollectibleCollected() {
        return hasCollectible() && collectibleCollected;
    }
    public void setEnemyCollectible(boolean b) {
        collectibleCollected = b;
        dontReiterate = true;
    }

    public Vector2 getDamageSpace() {
        return DamageSpace;
    }

    @Override
    public void draw(SpriteBatch spriteBatch) {
        //This makes it so that as you are dying or reviving you become less or more opaque over time up to a certain point.
        if (getEnemyState() == EnemyState.DYING || getEnemyState() == EnemyState.REVIVING){
            opacity += (getEnemyState() == EnemyState.REVIVING) ? .02f : -.02f;
            opacity = Math.max(Math.min(opacity, 1f), .6f);
            spriteBatch.setColor(1f, 1f, 1f, opacity);
        }
        else {spriteBatch.setColor(1f, 1f, 1f, 1f);}
        spriteBatch.draw(getFrame(),
            getX() - getMovementDistance()/2, getY() - getMovementDistance()/2 + driftY, getMovementDistance(),
            getMovementDistance() * 2);
        spriteBatch.setColor(1f, 1f, 1f, 1f);
        //This draws the note overlay over the enemy
        if (!dontReiterate) {
            musicSheet.setFrame(currentFrame/8);
            spriteBatch.draw(musicSheet,
                getX() - getMovementDistance()/2, getY() - getMovementDistance()/2 + driftY, getMovementDistance(),
                getMovementDistance() * 2);
        }
    }

    private SpriteSheet getFrame() {
        /**
         * The reason currentFrame is being divided and added by different values, is to have the book change frames
         * faster depending on what they are doing. As in, as the book dies, it slowly goes down while if it is attacking,
         * it will change every frame
         */
        switch (enemyState) {
            case DYING,DAMAGED -> {
                if (currentFrame/8 > 0){
                    sheet.setFrame(currentFrame / 8);
                    currentFrame--;
                } else {
                    sheet.setFrame(0);
                }
            }
            case CHARGE,RETREATING,COOLDOWN,REVIVING,IDLE,COMBOWAITING -> {
                sheet.setFrame(currentFrame / 8);
                if (forwardPass) {
                    currentFrame += 2;
                } else {
                    currentFrame -= 2;
                }
                if (currentFrame < 0) {
                    forwardPass = true;
                    currentFrame = 0;
                } else if (currentFrame / 8 > 6) {
                    forwardPass = false;
                    currentFrame = 6*8;
                }
            }
            case ATTACK -> {
                sheet.setFrame(currentFrame / 8);
                if (forwardPass) {
                    currentFrame = currentFrame + 8;
                } else {
                    currentFrame = currentFrame - 8;
                }
                if (currentFrame < 0) {
                    forwardPass = true;
                    currentFrame = 0;
                } else if (currentFrame / 8 > 6) {
                    forwardPass = false;
                    currentFrame = 6*8;
                }
            }
        }
        return sheet;
    }

    public void setWallHitFrames(int wallHitFrames) {
        this.wallHitFrames = wallHitFrames;
    }

    public int getWallHitFrames() {
        return wallHitFrames;
    }

    private Vector2 processWallHits(float bps, float moveIncrement){
        wallHitFrames--;
        return new Vector2((float) (getX() + moveIncrement * Math.cos(convertAngle())),
            (float) (getY() + moveIncrement * Math.sin(convertAngle())));
    }
}
