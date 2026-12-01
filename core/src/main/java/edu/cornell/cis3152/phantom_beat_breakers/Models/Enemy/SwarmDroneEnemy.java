package edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;
import edu.cornell.cis3152.phantom_beat_breakers.Metronome;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Room;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.graphics.SpriteSheet;

import java.util.Queue;


public class SwarmDroneEnemy extends ChasingEnemy {
    // Constants

    private Vector2 home;
    private int beeCount;
    private int soundType;
    private float timeToAttack;
    private boolean freezeHarmony;
    private boolean tutorialThing;
    private boolean dontDrain;







    public SwarmDroneEnemy(Vector2 start, JsonValue enemyInfo, int MAX_HP, int moveDistince, int number, long musicPosition, Queue<String> sfxQueue, float toAttack, SpriteSheet flyingSheet, SpriteSheet dyingSheet, SpriteSheet winningSheet, int code) {
        super(start, enemyInfo, MAX_HP, moveDistince, musicPosition, flyingSheet, dyingSheet, winningSheet);
        home = new Vector2(start.x, start.y);
        sfxQueue.add("chasing");
        freezeHarmony = true;
        lastMovement = musicPosition;
        timeToAttack = toAttack;
        tutorialThing = false;
        dontDrain = false;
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
        if (getX() == home.x && getY() == home.y) {
            return home;
        }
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

    /**
     * Retrieves action of the enemy based on current state.
     */

    public Vector2 getAction(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue){
        switch (enemyState) {
            case IDLE -> {
                if(tutorialThing){
                    sfxQueue.add("chasing");
                    tutorialThing = false;
                }
                if(getChase()){
                    return nextMovement(room, player);
                }
            }
            case CHARGE -> {

            }
            case SURROUND -> {

            }
            case ATTACK -> {
            }
            case COOLDOWN -> {

            }
            case DAMAGED -> {}
            default -> {}
        }
        return getPosition();
    }



    private Vector2 nextMovement(Room room, Harmony player) {
        Vector2 enemyPosition = getPosition();
        if(player.getAngle() == 0f){
            enemyPosition.set(enemyPosition.x + getMovementDistance()*2, enemyPosition.y);
        }
        else if(player.getAngle() == 90f){
            enemyPosition.set(enemyPosition.x, enemyPosition.y+ getMovementDistance()*2);
            //if( enemyPosition.y >= room.boardToScreen(room.getHeight()))
        }
        else if(player.getAngle() == 180f){
            enemyPosition.set(enemyPosition.x- getMovementDistance()*2, enemyPosition.y);
        }
        else if(player.getAngle() == 270f){
            enemyPosition.set(enemyPosition.x, enemyPosition.y- getMovementDistance()*2);
        }

        return enemyPosition;
    }

    /**
     * Changes the state of enemy based on current conditions
     */

    public void changeStateIfApplicable(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue, boolean canCharge) {
        //TODO: Changed switchTime = musicPosition to switchTime += 1000f/bps (hardcoded for now)
        // The method updates "switchTime" everytime it crosses 1000ms, but sometimes that ends up being 1016ms
        // because sometimes the beat can land between frames
        switch(enemyState){
            case IDLE -> {
                canDash = false;
                canCounter = false;
                if((musicPosition - switchTime) >=timeToAttack){
                switchTime += (long) timeToAttack;
                    sfxQueue.add("counterattack");
                    canCounter = true;
                    canDash = true;
                    freezeHarmony = false;
                enemyState = EnemyState.CHARGE;
                lastMovement = musicPosition;
                setDamaging(true);

            }
            }
            case CHARGE -> {{

                if((musicPosition-switchTime) >= 300/bps){
                    if(isDamaging()){
                        setKillHarmony(true);
                    }
                    canDash = false;
                    canCounter = false;
                    if(getHP() == 0){
                        setDamaging(false);
                        enemyState = EnemyState.DAMAGED;
                    }
                }
                if((musicPosition-switchTime) >= 400/bps){
                    setKillHarmony(false);
                    setHP(0);
                    dontDrain = true;
                }




            }
                if(getHP() == 0){enemyState = EnemyState.DYING; canCounter = false; canDash = false; currentFrame = 0;
                    switchTime += (long) (1000f / bps);}}
            case SURROUND -> {
                if ((musicPosition - switchTime) >= (4000 / bps)) {
                    switchTime += (long) (4000f / bps);
                    enemyState = EnemyState.ATTACK;
                }
            }
            case ATTACK -> {
                if((musicPosition - switchTime) >= (4000/bps)){
                    switchTime += (long) (4000f/bps);
//                    switchTime = musicPosition;
                    enemyState = EnemyState.RETREATING;
                    lastCooldown = musicPosition;
                    setCooldown(true);
                }
            }
            case RETREATING -> {
            }
            case DAMAGED -> {
                setKillHarmony(false);
                canCounter = false;
            }
            case DYING -> {
                setKillHarmony(false);
                canCounter = false;
                if ((musicPosition - switchTime) >= (1000f / bps)) {
                    enemyState = EnemyState.DAMAGED;
                }
            }
            default -> {}
        }
    }

    private boolean pathClear(Room room, Harmony player, int angle) {
        Room.Tile tile;
        int changex = (angle == 0) ? 1 : 0;
        changex =  (angle == 180) ? -1 : changex;
        int changey = (angle == 90) ? 1 : 0;
        changey =  (angle == 270) ? -1 : changey;
        for (int i = 0; i < 5; i++) {
            tile = room.getTile(room.screenToBoard(getX()) + i*changex,
                    room.screenToBoard(getY()) + i*changey);
            if (tile == null){


                setAngle(angle);
                return true;
            }
            if (tile.isWall() || tile.isPit()) {
                return false;
            }
        }

        setAngle(angle);
        return true;
    }



    private boolean canAttackHarmony(Room room, Harmony player){
        Vector2 playerLocation = player.getPosition();
        double diffX = Math.pow((playerLocation.x - getX())/getMovementDistance(), 2);
        double diffY = Math.pow((playerLocation.y - getY())/getMovementDistance(), 2);
        double distance = Math.sqrt(diffX + diffY);
        return distance <= 5;
    }

    private boolean isAdjacentToHarmony(Room room, Harmony player){
        Vector2 playerLocation = player.getPosition();
        Vector2 enemyPosition = getPosition();
        if (room.screenToBoard(Math.abs(playerLocation.y-enemyPosition.y)) <= 1 && room.screenToBoard(Math.abs(playerLocation.x-enemyPosition.x)) <= 1){
            return true;
        }
        return false;
    }

    @Override
    public long getMetronomeIndicatorTime(float bps) {
        if (bps <= 0f) {
            return -1L;
        }
        return switch (enemyState) {
            case IDLE -> switchTime + (long)timeToAttack;
            case CHARGE -> switchTime;
            default -> -1L;
        };
    }

    /**
    public void draw(SpriteBatch batch){
        batch.draw(getTexture(), getX(), getY(), 128, 128);
    } */

    @Override
    public boolean hasCollectible() {
        return false;
    }

    public boolean isFreezingHarmony(){
        return freezeHarmony;
    }

    @Override
    public boolean hasCollectibleCollected() {
        return false;
    }
    public void setEnemyCollectible(boolean b) {
        //unnecessary
    }
    public boolean noDrain(){
        return dontDrain;
    }




}
