package edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;
import java.util.Queue;
import edu.cornell.cis3152.phantom_beat_breakers.Metronome;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Room;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.graphics.SpriteSheet;

import javax.swing.plaf.basic.BasicInternalFrameTitlePane;

public class LegatoEnemy extends Enemy{

    /** has enemy caught player yet? */
    private boolean lastIdle;

    /** indicates that the attack is complete */
    private boolean attackComplete;

    /** Frame left before we randomly change the angle of the enemy*/
    private int lastRandomChange = 0;

    /** Determins if we are counterclockwise, false, or clockwise, true.*/
    private int sign = 1;

    private int count;

    /** Determins if we are returning from out of bounds. The bounds being 3 and 5*/
    private boolean returning = false;

    /** How the enemy must travel inorder to get to the desire location
     * -1 indicates that there isn't a position picked */
    private float distanceNeeded = -1;

    /** indicates it's time to play the audio cue */
    private boolean playCue;

    /** enemy can drop collectible */
    private boolean collectibleDropped;

    /** is it collected? */
    private boolean collectibleCollected;
    /** stops multiple collectible drops */
    private boolean dontReiterate;

    /** How close is the enemy to harmony */
    private float aplitude;

    /** Vector2 of tile to damage */
    private Vector2 DamageSpace;

    private float decay;

    private int signMovement = 1;

    private int currentFrame = 13*4;

    private boolean forwardPass = false;

    private SpriteSheet sheet;

    private SpriteSheet musicSheet;

    private long musicPositionTemp;

    private float bps;

    private float driftY;

    private float opacity;

    /**
     * The angle between the enemy and the book.
     */
    private int collectableAngle;




    /**
     * This is the Legato enemy that spirals into the player.
     * @param enemyInfo    the json the enemy is based off of
     * @param start        where the enemy starts
     * @param MAX_HP       the starting hp of the enemy
     * @param moveDistince how far the enemy moves per action
     */
    public LegatoEnemy( Vector2 start, JsonValue enemyInfo, int MAX_HP, int moveDistince, long musicPosition, SpriteSheet sheet,
            SpriteSheet musicSheet) {
        super(enemyInfo, start, MAX_HP, moveDistince, musicPosition);
        this.lastIdle = false;
        this.sheet = sheet;
        this.sheet.setFrame(7);
        this.musicSheet = musicSheet;
        collectibleCollected = false;
        playCue = false;
        respawn = (findProperty(enemyInfo.get("properties"), "respawn").getBoolean("value"));
        collectibleDropped =  (findProperty(enemyInfo.get("properties"), "CollectibleDropped").getBoolean("value"));
        dontReiterate =  !collectibleDropped;
        collectableAngle = (int) (Math.random()*360);
        DamageSpace = new Vector2(-1, -1);
    }

    //Convert from degrees to radients
    private double convertAngle(double angle) {
        return angle*Math.PI/180;
    }

    @Override
    public Vector2 getAction(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue) {
        Vector2 playerLocation = player.getPosition();
        musicPositionTemp = musicPosition;
        this.bps = bps;
        float moveIncrement = (getMovementDistance() / 10) * bps;
        switch (enemyState) {
            case IDLE -> {
                setDamaging(false);
                canCounter = false;
                canDash = false;
            }
            case CHARGE, COMBOWAITING -> {
                setDamaging(false);
                if (aplitude <= room.getTileSize()*3)
                    signMovement = 1;
                else if (aplitude >= room.getTileSize()*5)
                    signMovement = -1;
                Vector2 temp =  new Vector2((float) (playerLocation.x + aplitude*Math.cos(convertAngle(getAngle())) + 64f),
                    (float) (playerLocation.y + aplitude*Math.sin(convertAngle(getAngle()))) + 64f);
                //How fast do you go around the circle, Angle was chosen arbitrarily.
                setAngle(getAngle() + 5f*sign);
                //How fast do you home in.
                // This value was chosen by dividing the number of pixels need to travel by the amount of frames we had
                // 5(number of tiles to travel) * 128 (pixels per tile) / 120 (number of frames the enemy is in charge)
                //aplitude -=  5.3f;
                aplitude += decay * signMovement;
                return temp;

            }
            case ATTACK -> {
                canCounter = true;
                canDash = true;

                if ((musicPosition - switchTime) >= (398 / bps)) {

                    canCounter = false;
                }
                if ((musicPosition - switchTime) >= (450 / bps)) {
                    canDash = false;

                }

                Vector2 temp =  new Vector2((float) (playerLocation.x + aplitude*Math.cos(convertAngle(getAngle())) + 64f),
                    (float) (playerLocation.y + aplitude*Math.sin(convertAngle(getAngle()))) + 64f);
                setAngle(getAngle() + 5f*sign);
                aplitude = (aplitude < 0) ? 0 : aplitude - decay;
                return temp;
            }
            case COOLDOWN -> {
                if (aplitude >= 640) {
                    return getPosition();
                }
                Vector2 temp =  new Vector2((float) (playerLocation.x + aplitude*Math.cos(convertAngle(getAngle()))),
                    (float) (playerLocation.y + aplitude*Math.sin(convertAngle(getAngle()))));
                //How fast do you go around the circle, Angle was chosen arbitrarily.
                setAngle(getAngle() - 5f*sign);
                // How fast do you want to retreat
                // This value was chosen by dividing the number of pixels need to travel by the amount of frames we had
                // 5(number of tiles to travel) * 128 (pixels per tile) / 94 ish (number of frames the enemy is in cooldown)
                aplitude += 6.784f;
                return temp;
            }


        }
        return getPosition();
    }

    //at the current point in this enemy's attack, true if other STACATTO enemies can begin attacking
    private boolean checkOverlapTimingStaccato(long positionInCharge, float bps){
        return ((positionInCharge > 1950/bps && positionInCharge < 2050/bps)
            || (positionInCharge > 2950/bps && positionInCharge < 3050/bps)
            || (positionInCharge > 3950/bps && positionInCharge < 4050/bps));
    }

    //at the current point in this enemy's attack, true if other LEGATO enemies can begin attacking
    private boolean checkOverlapTimingLegato(long positionInCharge, float bps){
        return ((positionInCharge > 1950/bps && positionInCharge < 2050/bps) ||
            (positionInCharge > 3950/bps && positionInCharge < 4050/bps));
    }

    @Override
    public void changeStateIfApplicable(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue, boolean canCharge) {
        count--;
        count = Math.max(count,0);
        switch(enemyState){
            case IDLE -> {if((musicPosition - switchTime) >= (250/bps)){
                switchTime += (long) (250f/bps);
                //TODO: when first trying to attack, the enemy also checks if its on beat (idfk why but metronome.isExactWindow just doesnt work so i just did musicPosition % 2000
                if (withinAttackMarker(musicPosition, bps) && (canAttackHarmony(player)  || lastIdle) && canCharge) {
//                    switchTime = musicPosition;

                    if (tutorialQueue != null && !sent && code != -1){
                        tutorialQueue.add(code);
                        sent = true;
                    }
                    enemyState = EnemyState.CHARGE;
                    legalOverlapStacatto = false;
                    legalOverlapLegato = false;
                    setAngle(new Vector2( -getX() + player.getX(), getY() - player.getY()).angleDeg() + 90f);
                    aplitude = player.getPosition().dst(getPosition());
                    sfxQueue.add("book3");
                    decay = aplitude/(60*bps);
                }
            }
            }
            case CHARGE -> {
                DamageSpace = new Vector2(room.screenToBoard(player.getPosition().x), room.screenToBoard(player.getPosition().y));
                if((musicPosition - switchTime) >= (5000/bps)){

                    //once this is turned on the enemy will keep following the player even when idle!
                    lastIdle = true;
                    switchTime += (long) (5000f/bps);
//                switchTime = musicPosition;
                    offset = 0;
                    legalOverlapStacatto = true;
                    legalOverlapLegato = true;
                    enemyState = EnemyState.ATTACK;
                    lastAttack = musicPosition;
                    aplitude = player.getPosition().dst(getPosition());
                    decay = aplitude/(15*bps);
                    setDamaging(true);
                }
                distanceNeeded = -1;
                if(getHP() == 0){
                    enemyState = EnemyState.DYING;
                    opacity = 1f;
                    setDamaging(false);
                    if(!dontReiterate) {
                        collectibleCollected = true;
                    }
                    canCounter = false;
                    canDash = false;
                }
                legalOverlapStacatto = checkOverlapTimingStaccato(musicPosition - switchTime, bps);
                legalOverlapLegato = checkOverlapTimingLegato(musicPosition - switchTime, bps);
            }
            case ATTACK, RETREATING -> {

                if((musicPosition - switchTime) >= (500/bps)){
                    combosDone++;
                    switchTime += (long) (500f/bps);
//                    switchTime = musicPosition;
                    //you'll need to label attack as complete once executed for state switches.

                    if (enemyState == EnemyState.ATTACK && combosDone < comboMax) {
                        enemyState = EnemyState.COMBOWAITING;
                        signMovement = 1;
                    } else {
                        enemyState = EnemyState.COOLDOWN;
                    }

                    lastCooldown = musicPosition;

                    setCooldown(true);
                }
                if(getHP() == 0){
                    setKillHarmony(false);
                    setDamaging(false);
                    if(!dontReiterate) {
                        collectibleCollected = true;
                    }
                    enemyState = EnemyState.DYING;
                    opacity = 1f;
                    canCounter = false;
                    canDash = false;
                }
            }
            case COMBOWAITING -> {
                if((musicPosition - switchTime) >= (500/bps)){switchTime += (long) (500/bps); enemyState = EnemyState.ATTACK;}
            }
            case COOLDOWN -> {
                if (isDamaging()) {
                    setKillHarmony(true);
                    setDamaging(false);
                } else {
                    setKillHarmony(false);
                }
                if((musicPosition - switchTime) >= (3500/bps)) {
                switchTime += (long) (3500 / bps);
                //Stub: we don't need cooldown for these enemies they just idle again.
                enemyState = EnemyState.IDLE;
            }
                //only for this demo as enemies don't have animations
                if(getHP() == 0){
                    setKillHarmony(false);
                    setDamaging(false);
                    enemyState = EnemyState.DYING;
                    opacity = 1f;

                }
            }
            case DAMAGED -> {
                if ((musicPosition - switchTime) >= (5000f/bps) && respawn) {
                    switchTime += (long) (5000f/bps);
                    enemyState = EnemyState.REVIVING;
                    opacity = .6f;
                    setHP(getMaxHP());
                }
            } case DYING, REVIVING -> {
                driftY -= ((enemyState == EnemyState.DYING) ? getMovementDistance()/60 : -getMovementDistance()/60);
                //driftY = Math.max(Math.min(0, driftY),-getMovementDistance()/2);
                if ((musicPosition - switchTime) >= (1000f/bps)) {
                    switchTime += (long) (1000f/bps);
                    if (enemyState == EnemyState.REVIVING) {
                        legalOverlapStacatto = true;
                        legalOverlapLegato = true;
                    }
                    driftY = (enemyState == EnemyState.DYING) ? driftY : 0;
                    enemyState = (enemyState == EnemyState.DYING) ? EnemyState.DAMAGED : EnemyState.IDLE;
                }
            }
            default -> {}
        }
    }

    private boolean canAttackHarmony(Harmony player){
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
            case CHARGE -> switchTime + (long)(5000f / bps);
            case ATTACK, RETREATING -> switchTime;
            default -> -1L;
        };
    }

    @Override
    public boolean getCounter(Room room, Harmony harmony) {
        return canCounter;
    }

    @Override
    public boolean getDash(Room room, Harmony harmony) {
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

    @Override
    public void setEnemyCollectible(boolean b) {
        collectibleCollected = b;
        dontReiterate = true;
    }
    public Vector2 getDamageSpace() {
        return DamageSpace;
    }

    @Override
    public void draw(SpriteBatch spriteBatch) {
        /**
         * to be honest, you can problem get rid of all this because it is mostly about the opacity and the book
         * phase in and out. It is mostly just the states and changing the opacity in vertain ways. If we dont want that,
         * you can delete this all and do it more normally.
         */
        if (getEnemyState() == EnemyState.IDLE) {
            spriteBatch.setColor(1f, 1f, 1f, 1f);
            spriteBatch.draw(getFrame(),
                getX() - getMovementDistance()/2, getY() - getMovementDistance()/2, getMovementDistance(),
                getMovementDistance() * 2);
            drawMusicSheet(spriteBatch);
        } else if (getEnemyState() == EnemyState.REVIVING || getEnemyState() == EnemyState.DYING ) {
            //System.out.println(opacity + "here");
            opacity += (getEnemyState() == EnemyState.REVIVING) ? .02f : -.02f;
            opacity = Math.max(Math.min(opacity, 1f), .6f);
            spriteBatch.setColor(1f, 1f, 1f, opacity);
            spriteBatch.draw(getFrame(),
                getX() - getMovementDistance()/2, getY() - getMovementDistance()/2 + driftY, getMovementDistance(),
                getMovementDistance() * 2);
            drawMusicSheet(spriteBatch);
        }
        else if (getEnemyState() == EnemyState.RETREATING || getEnemyState() == EnemyState.COOLDOWN ||
            getEnemyState() == EnemyState.DAMAGED) {
            spriteBatch.setColor(1f, 1f, 1f, 0.6f);
            spriteBatch.draw(getFrame(),
                getX() - getMovementDistance()/2, getY() - getMovementDistance()/2 + driftY, getMovementDistance(),
                getMovementDistance() * 2);
            drawMusicSheet(spriteBatch);
        } else {
            opacity = Math.abs(1f - 2*(bps/500)*(musicPositionTemp % 500/bps));
            spriteBatch.setColor(1f, 1f, 1f, opacity);
            spriteBatch.draw(getFrame(),
                getX() - getMovementDistance()/2, getY() - getMovementDistance()/2, getMovementDistance(),
                getMovementDistance() * 2);
            drawMusicSheet(spriteBatch);
        }
        spriteBatch.setColor(1f, 1f, 1f, 1f);

    }

    private void drawMusicSheet(SpriteBatch spriteBatch){
        if (!dontReiterate) {
            musicSheet.setFrame(currentFrame/4 - 7);
            spriteBatch.draw(musicSheet,
                //TODO Add driftY like in stacatto for death animation.
                getX() - getMovementDistance()/2, getY() - getMovementDistance()/2 + 0, getMovementDistance(),
                getMovementDistance() * 2);
        }
    }
    private SpriteSheet getFrame() {
        switch (enemyState) {
            case DYING,DAMAGED -> {
                if (currentFrame > 28){
                    sheet.setFrame(currentFrame / 4);
                    currentFrame--;
                } else {
                    sheet.setFrame(7);
                }
            }
            case CHARGE,RETREATING,COOLDOWN,ATTACK,IDLE,REVIVING -> {
                sheet.setFrame(currentFrame / 4);
                if (forwardPass) {
                    currentFrame++;
                } else {
                    currentFrame--;
                }
                if (currentFrame / 4 < 7) {
                    forwardPass = true;
                    currentFrame = 7*4;
                } else if (currentFrame / 4 > 13) {
                    forwardPass = false;
                    currentFrame = 13*4;
                }
            }
        }
        return sheet;
    }

    public void invertDirection(){
        sign = -sign;
        count = 15;
    }
    public int getCounts(){return count;}

}
