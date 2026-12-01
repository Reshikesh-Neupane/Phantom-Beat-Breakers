package edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy;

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

public class ChasingEnemy extends Enemy {
    // Constants

    private Vector2 home;
    private int beeCount;
    private int soundType;
    private int i = 0;
    JsonValue info;
    protected int currentFrame;
    private SpriteSheet flyingSheet;
    private SpriteSheet dyingSheet;
    private SpriteSheet winningSheet;
    private float timeToAttack = 0;
    private boolean tutorialConcluded;
    private boolean beeCountResetPingPong = false;


    public ChasingEnemy(Vector2 start, JsonValue enemyInfo, int MAX_HP, int moveDistince, long musicPosition, SpriteSheet flyingSheet, SpriteSheet dyingSheet, SpriteSheet winningSheet) {
        super(enemyInfo, start, MAX_HP, moveDistince, musicPosition);
        this.flyingSheet = flyingSheet;
        this.dyingSheet = dyingSheet;
        this.winningSheet = winningSheet;
        info = enemyInfo;
        home = new Vector2(start.x, start.y);
        beeCount = findProperty(enemyInfo.get("properties"), "EnemyCount").getInt("value");
        soundType = findProperty(enemyInfo.get("properties"), "SoundPattern").getInt("value");
        if(code == -1){
            tutorialConcluded = true;
        }
        else{
            tutorialConcluded = false;
        }
        //TODO At the moment, the Json stores property as string. I cannot change this as Tiled doesn't let me.
        //TODO This why I have to convert to an Integer, someone else who can change the property in Tiled should change this.

        //The move distance is just one tile distince which is just how big the tile is. This is stored in the Json.
    }


    /**
     * Attack for dash-type enemy. Called throughout attack state
     */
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
    @Override
    public Vector2 getAction(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue) {
        switch (enemyState) {
            case IDLE -> {
            }
            case CHARGE -> {
                if (musicPosition - lastMovement >= ((1000) / (bps))) {
                    lastMovement += (long) (1000f / bps);
                    return nextMovement(room, player);
                }
            }
            case SURROUND -> {

            }
            case ATTACK -> {
                //determine time based off bpm; stub for now
                if (musicPosition - lastMovement >= ((1000) / (bps))) {
                    lastAttack += (long) (1000f / bps);
                    return attack();
                }
            }
            case COOLDOWN -> {
                //determine time based off bpm; stub for now
                if (musicPosition - lastCooldown >= ((.2f * 1000) / (bps))) {
                    lastCooldown += (long) (200f / bps);
                    return returnAttack();
                }
            }
            case DAMAGED -> {
            }
            default -> {
            }
        }
        return getPosition();
    }

    /**
     * Syncopation pattern, only occurs with 6+ bees
     */
    private void createBeesType4(Room room, Harmony player, int beeCount, long musicPosition,
                                 float bps, int nextI, Queue<String> sfxQueue) {
    }

    /**
     * pairs of bees
     */
    private void createBeesType3(Room room, Harmony player, int beeCount, long musicPosition,
                                 float bps, int nextI, Queue<String> sfxQueue) {
        float gap = 0;
        float timeToAttack = ((beeCount) * (750 / bps)) + 1000 / bps;
        if (i % 2 == 0) {
            gap = 1000 / bps;

        } else {
            gap = 500 / bps;
        }
        if (musicPosition - lastMovement >= gap) {
            i++;
            lastMovement = musicPosition;
            room.addEnemies(new SwarmDroneEnemy(harmonyPositionFor(i, player, room), info,
                1, (int) getMovementDistance(), i, musicPosition, sfxQueue, timeToAttack, flyingSheet, dyingSheet, winningSheet, code));
        }
    }

    /**
     * Separated ends with linear middle
     */
    private void createBeesType2(Room room, Harmony player, int beeCount, long musicPosition,
                                 float bps, int nextI, Queue<String> sfxQueue) {
        float gap = 0;
        float timeToAttack = 0;
        if (beeCount % 2 == 1) {
            timeToAttack = ((beeCount - 2) * (500 / bps)) + (2 * 1000 / bps) + (500 / bps);
        } else {
            timeToAttack = ((beeCount - 2) * (500 / bps)) + (2 * 1000 / bps) + (1000 / bps);
        }
        if (i == 1 || i == beeCount - 1) {
            gap = 1000 / bps;
        } else {
            gap = 500 / bps;
        }
        if (musicPosition - lastMovement >= gap) {
            i++;
            lastMovement = musicPosition;
            room.addEnemies(new SwarmDroneEnemy(harmonyPositionFor(i, player, room), info,
                1, (int) getMovementDistance(), i, musicPosition, sfxQueue, timeToAttack, flyingSheet, dyingSheet, winningSheet, code));
        }
    }

    /**
     * Linear Pattern
     */
    private void createBeesType1(Room room, Harmony player, int beeCount, long musicPosition,
                                 float bps, int nextI, Queue<String> sfxQueue) {
        float gap = 0;
        float timeToAttack = 0;
        if (beeCount <= 4) {
            gap = 1000 / bps;
            timeToAttack = ((beeCount) * (1000 / bps)) + 1000 / bps;
        } else {
            timeToAttack = ((beeCount) * ((500) / bps)) + 1000 / bps;
            gap = 500 / bps;
        }
        if (musicPosition - lastMovement >= gap) {
            i++;
            lastMovement = musicPosition;
            room.addEnemies(new SwarmDroneEnemy(harmonyPositionFor(i, player, room), info,
                1, (int) getMovementDistance(), i, musicPosition, sfxQueue, timeToAttack, flyingSheet, dyingSheet, winningSheet, code));
        }
    }

    /**
     * Gives position for next bee based on harmony's location
     */
    private Vector2 harmonyPositionFor(int i, Harmony player, Room room) {
        if (i == 1) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x - (room.boardToScreen(1) * .5f))), room.boardToScreen(room.screenToBoard(player.getPosition().y)));
            if (player.getPosition().x - (room.boardToScreen(1) * .5f) < 0f) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x + (room.boardToScreen(2)))), room.boardToScreen(room.screenToBoard(player.getPosition().y)));
            }
            return pos;
        }
        if (i == 2) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x + (room.boardToScreen(1)))), room.boardToScreen(room.screenToBoard(player.getPosition().y)));
            if (player.getPosition().x + (room.boardToScreen(1)) >= room.boardToScreen(room.getWidth())) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x - (room.boardToScreen(2) * .5f))), room.boardToScreen(room.screenToBoard(player.getPosition().y)));
            }
            return pos;
        }
        if (i == 3) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x)), room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(1) * .5f))));
            if ((player.getPosition().y - (room.boardToScreen(1) * .5f)) < 0f) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x)), room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(2)))));
            }
            return pos;
        }
        if (i == 4) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x)), room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(1)))));
            if ((player.getPosition().y + (room.boardToScreen(1))) >= room.boardToScreen(room.getHeight())) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x)), room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(2) * .5f))));
            }
            return pos;
        }
        if (i == 5) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x - (room.boardToScreen(1) * .5f))), room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(1) * .5f))));
            if (player.getPosition().x - (room.boardToScreen(1) * .5f) < 0f) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x + (room.boardToScreen(2)))), room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(1) * .5f))));
            }
            if (player.getPosition().y - (room.boardToScreen(1) * .5f) < 0f) {
                pos.y = room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(2))));
            }
            System.out.println(pos);
            return pos;
        }
        if (i == 6) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x + (room.boardToScreen(1)))), room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(1) * .5f))));
            if ((player.getPosition().x + (room.boardToScreen(1)) >= room.boardToScreen(room.getWidth()))) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x - (room.boardToScreen(2) * .5f))), room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(1) * .5f))));
            }
            if (player.getPosition().y - (room.boardToScreen(1) * .5f) < 0f) {
                pos.y = room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(2))));
            }
            return pos;
        }
        if (i == 7) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x + (room.boardToScreen(1)))), room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(1)))));
            if ((player.getPosition().x + (room.boardToScreen(1)) >= room.boardToScreen(room.getWidth()))) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x - (room.boardToScreen(2) * .5f))), room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(1)))));
            }
            if ((player.getPosition().y + (room.boardToScreen(1))) >= room.boardToScreen(room.getHeight())) {
                pos.y = room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(2) * .5f)));
            }
            return pos;
        }
        if (i == 8) {
            Vector2 pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x - (room.boardToScreen(1) * .5f))), room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(1)))));
            if ((player.getPosition().x - (room.boardToScreen(1)) < 0f)) {
                pos = new Vector2(room.boardToScreen(room.screenToBoard(player.getPosition().x + (room.boardToScreen(2)))), room.boardToScreen(room.screenToBoard(player.getPosition().y + (room.boardToScreen(1)))));

            }
            if ((player.getPosition().y + (room.boardToScreen(1))) >= room.boardToScreen(room.getHeight())) {
                pos.y = room.boardToScreen(room.screenToBoard(player.getPosition().y - (room.boardToScreen(2) * .5f)));
            }
            return pos;
        }
        return new Vector2(player.getPosition().x - room.boardToScreen(1), player.getPosition().y - room.boardToScreen(1));
    }

    private Vector2 nextMovement(Room room, Harmony player) {
        Vector2 playerLocation = player.getPosition();
        Vector2 enemyPosition = getPosition();
        if (room.screenToBoard(playerLocation.x - enemyPosition.x) < 0) {
            enemyPosition.set(enemyPosition.x - getMovementDistance(), enemyPosition.y);
        } else if (room.screenToBoard(playerLocation.x - enemyPosition.x) > 0) {
            enemyPosition.set(enemyPosition.x + getMovementDistance(), enemyPosition.y);
        } else if (room.screenToBoard(playerLocation.y - enemyPosition.y) < 0) {
            enemyPosition.set(enemyPosition.x, enemyPosition.y - getMovementDistance());
        } else if (room.screenToBoard(playerLocation.y - enemyPosition.y) > 0) {
            enemyPosition.set(enemyPosition.x, enemyPosition.y + getMovementDistance());
        }

        return enemyPosition;
    }

    @Override
    /**
     * Changes the state of enemy based on current conditions
     */
    public void changeStateIfApplicable(long musicPosition, float bps, Room room, Harmony player, Metronome metronome, Queue<String> sfxQueue, boolean canCharge) {
        //TODO: Changed switchTime = musicPosition to switchTime += 1000f/bps (hardcoded for now)
        // The method updates "switchTime" everytime it crosses 1000ms, but sometimes that ends up being 1016ms
        // because sometimes the beat can land between frames

        switch (enemyState) {
            case IDLE -> {
                if ((musicPosition - switchTime) >= (1000f / bps)) {
                    switchTime += (long) (1000f / bps);

                    if (canAttackHarmony(room, player)|| this.getHP() ==7) {
//
                        enemyState = EnemyState.CHARGE;
                        lastMovement = musicPosition;


                    }
                }
            }
            case CHARGE -> {
                if ((musicPosition - switchTime) >= (1000 / bps) && canCharge) {
                    switchTime += (long) (1000f / bps);
//                switchTime = musicPosition;
                    if (isAdjacentToHarmony(room, player)) {
                        setHP(0);
                        if (tutorialQueue != null && !sent && code != -1){
                            tutorialQueue.add(code);
                            sent = true;
                        }
                        enemyState = EnemyState.SURROUND;
                    }

                }
            }
            case SURROUND -> {
                beeCountResetPingPong = false;
                if(code!=-1) {
                    if (i <= beeCount - 1) {
                        if (soundType == 1) {
                            createBeesType1(room, player, beeCount, musicPosition, bps, i,
                                sfxQueue);
                            float gap = 0f;
                            if (beeCount <= 4) {
                                gap = 1000 / bps;
                                timeToAttack = ((beeCount) * (1000 / bps)) + 1000 / bps;
                            } else {
                                timeToAttack = ((beeCount) * ((500) / bps)) + 1000 / bps;
                                gap = 500 / bps;
                            }
                        }
                        if (soundType == 2) {
                            if (beeCount % 2 == 1) {
                                timeToAttack =
                                    ((beeCount - 2) * (500 / bps)) + (2 * 1000 / bps) + (500 / bps);
                            } else {
                                timeToAttack =
                                    ((beeCount - 2) * (500 / bps)) + (2 * 1000 / bps) + (1000
                                        / bps);
                            }
                            createBeesType2(room, player, beeCount, musicPosition, bps, i,
                                sfxQueue);
                        }
                        if (soundType == 3) {
                            switchTime += (long) timeToAttack;
                            createBeesType3(room, player, beeCount, musicPosition, bps, i,
                                sfxQueue);
                        }
                        if (soundType == 4) {
                            createBeesType4(room, player, beeCount, musicPosition, bps, i,
                                sfxQueue);
                        }
                    }
                    if(i == beeCount && ((musicPosition - switchTime) >= ((timeToAttack*2))) && !tutorialConcluded) {
                        switchTime += (long)(timeToAttack*2);
                        room.poorCodeTool(true);
                        i = 0;
                    }

                    if(tutorialConcluded){
                        enemyState = EnemyState.DAMAGED;
                    }
                }
                if(code == -1){
                    if (soundType == 1) {
                        createBeesType1(room, player, beeCount, musicPosition, bps, i,
                            sfxQueue);
                        float gap = 0f;
                        if (beeCount <= 4) {
                            gap = 1000 / bps;
                            timeToAttack = ((beeCount) * (1000 / bps)) + 1000 / bps;
                        } else {
                            timeToAttack = ((beeCount) * ((500) / bps)) + 1000 / bps;
                            gap = 500 / bps;
                        }
                    }
                    if (soundType == 2) {
                        if (beeCount % 2 == 1) {
                            timeToAttack =
                                ((beeCount - 2) * (500 / bps)) + (2 * 1000 / bps) + (500 / bps);
                        } else {
                            timeToAttack =
                                ((beeCount - 2) * (500 / bps)) + (2 * 1000 / bps) + (1000
                                    / bps);
                        }
                        createBeesType2(room, player, beeCount, musicPosition, bps, i,
                            sfxQueue);
                    }
                    if (soundType == 3) {
                        switchTime += (long) timeToAttack;
                        createBeesType3(room, player, beeCount, musicPosition, bps, i,
                            sfxQueue);
                    }
                    if (soundType == 4) {
                        createBeesType4(room, player, beeCount, musicPosition, bps, i,
                            sfxQueue);
                    }
                    if (i == beeCount) {

                            enemyState = EnemyState.DAMAGED;


                    }
                }



            }
            case ATTACK -> {
                if ((musicPosition - switchTime) >= (4000 / bps)) {
                    switchTime += (long) (4000f / bps);
//                    switchTime = musicPosition;
                    enemyState = EnemyState.RETREATING;
                    lastCooldown = musicPosition;
                    setCooldown(true);
                }
            }
            case RETREATING -> {}
            case DAMAGED -> {}
            default -> {
            }
        }
    }

    private boolean pathClear(Room room, Harmony player, int angle) {
        Room.Tile tile;
        int changex = (angle == 0) ? 1 : 0;
        changex = (angle == 180) ? -1 : changex;
        int changey = (angle == 90) ? 1 : 0;
        changey = (angle == 270) ? -1 : changey;
        for (int i = 0; i < 5; i++) {
            tile = room.getTile(room.screenToBoard(getX()) + i * changex,
                room.screenToBoard(getY()) + i * changey);
            if (tile == null) {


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

    public boolean getCounter(Room room, Harmony player) {

        return canCounter;
    }

    public boolean getDash(Room room, Harmony player) {

        return canDash;
    }

    private boolean canAttackHarmony(Room room, Harmony player) {
        Vector2 playerLocation = player.getPosition();
        double diffX = Math.pow((playerLocation.x - getX()) / getMovementDistance(), 2);
        double diffY = Math.pow((playerLocation.y - getY()) / getMovementDistance(), 2);
        double distance = Math.sqrt(diffX + diffY);
        return distance <= 5;
    }

    private boolean isAdjacentToHarmony(Room room, Harmony player) {
        Vector2 playerLocation = player.getPosition();
        Vector2 enemyPosition = getPosition();
        if (room.screenToBoard(Math.abs(playerLocation.y - enemyPosition.y)) <= 1 && room.screenToBoard(Math.abs(playerLocation.x - enemyPosition.x)) <= 1) {
            return true;
        }
        return false;
    }

    @Override
    public boolean hasCollectible() {
        return false;
    }

    @Override
    public boolean hasCollectibleCollected() {
        return false;
    }

    public void setEnemyCollectible(boolean b) {
        //unnecessary
    }

    @Override
    public void draw(SpriteBatch spriteBatch) {
        if (enemyState != EnemyState.DYING) {
            if (currentFrame/5 > 8) {
                currentFrame = 0;
            }
            flyingSheet.setFrame(currentFrame/5);
            //System.out.println(currentFrame);
            spriteBatch.draw(flyingSheet,
                getX() - getMovementDistance() / 2, getY() - getMovementDistance() / 2, 128,
                128);
        } else {
            if(!isDamaging()){
                dyingSheet.setFrame(Math.min(currentFrame/5, 9));
                spriteBatch.draw(dyingSheet,
                    getX() - getMovementDistance() / 2, getY() - getMovementDistance() / 2, 128,
                    128);
            }
            else{
                winningSheet.setFrame(Math.min(currentFrame/5, 9));
                spriteBatch.draw(winningSheet,
                    getX() - getMovementDistance() / 2, getY() - getMovementDistance() / 2, 128,
                    128);
            }
        }
        currentFrame++;
    }
    public void concludeTutorial(){
        if(code != -1) {
            tutorialConcluded = true;
        }
    }
    public boolean returnPingPong(){
        return beeCountResetPingPong;
    }
}

