package edu.cornell.cis3152.phantom_beat_breakers.Controllers;


import com.badlogic.gdx.math.Vector2;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Collectible;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Collectible.CollectibleType;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.Enemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony.actionState;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Obstacle;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Room;


public class CollisionController {
    /**
     * This class handles interactions between entities on the board.
     * Both initiating and processing. This includes, but is not limited to,
     * Harmony on damage tile, Harmony on goal tile, Enemy gets Counter, etc.
     */

    /** the room Harmony is currently in */
    Room room;
    /** the player */
    Harmony harmony;
    /** remaining immunity duration for Harmony */
    int immunityLeft = 0;
    /** whether Harmony has reached the goal or not  */
    boolean reachGoal = false;

    int bps;

    float beatClock = 0;

    float lastTimeChecked = 0;

    boolean willDamageHarmony = false;


    /**
     * Initializes a new collision controller
     * @param harmony reference to the player
     * @param room the room the player is in
     */
    public CollisionController(Harmony harmony, Room room, int bpm){
        this.room = room;
        this.harmony = harmony;
        bps = bpm/60;
    }


    /**
     * Cpdate loop: updates and resolves all current and potential collisions.
     */
    public void update(long musicPosition){
        //current harmony position
        boolean HarmonyFreeze = true;
        boolean feedDash = false;
        //checksHarmonyCollision(harmony.getX(), harmony.getY(), HarmonyDie);
        //checkHarmonyAdjacencies(harmony.getX(), harmony.getY());
        doPlayerCounterAttack(harmony.getX(), harmony.getY());
        boolean successfulCounter = false;

        boolean resetIndicator = true;
        boolean dashReset = true;
        for(Enemy e: room.getEnemies()) {
            if(e.getDash(room, harmony)){
                harmony.setDashable(true);
                dashReset = false;
                if(harmony.getDashInput()) {
                    if (harmony.runDashingChecks(room)) {
                        harmony.setState((actionState.DASHING));
                        feedDash = true;
                    }
                }
            }
            if(e.isDamaging()){
                if((harmony.getState() == actionState.COUNTERING || (harmony.getState() == actionState.DASHING ))){
                    e.setDamaging(false);

                }
            }
            if(e.willKillHarmony() && immunityLeft == 0 && !harmony.getInvincible()){
                harmony.hit(1);
                immunityLeft = (int) harmony.getImmunityDuration();
            }
            if(harmony.getInvincible()){
                e.setTutorialLoop(true);
            }
            else{
                e.setTutorialLoop(false);
            }
            if(e.isFreezingHarmony()){
                harmony.freezeHarmony(true);
                HarmonyFreeze = false;
            }
            if (e.getCounter( room, harmony)) {
                harmony.setCounterable(true);
                resetIndicator = false;
            }
                if(harmony.getCounterInput()){
                    if(e.getCounter(room,harmony)){
                        long counterPrecision = e.getCounterPrecision(musicPosition);
                        e.hit(hpFunction(counterPrecision));
                        harmony.setState(Harmony.actionState.COUNTERING);
                        successfulCounter = true;
                    }
                }
            if(feedDash){
                e.setChase(true);
            }
            else{
                e.setChase(false);
            }

        }
        if(HarmonyFreeze){
            harmony.freezeHarmony(false);
        }

        if (successfulCounter) {
            harmony.addSuccessfulComboAction();
        }



        for(Obstacle o: room.getObstacles()){
            if(o.canDashFromThis()){
                harmony.setDashable(true);
                dashReset = false;
            }
        }

        if(resetIndicator){
            harmony.setCounterable(false);
        }
        if(dashReset){
            harmony.setDashable(false);
        }
        if(immunityLeft!=0){
            immunityLeft --;
        }
        checksHarmonyCollision(harmony.getX(), harmony.getY(), musicPosition);
    }

    /**
     * Checks to see if an enemy is adjacent to Harmony
     */
    private void checkHarmonyAdjacencies(float x, float y) {
            harmony.setDashable(false);
            for(Enemy e : room.getEnemies()) {
                if ((room.screenToBoard(x) - 1) >= 0
                    && room.screenToBoard(e.getPosition().x) == (room.screenToBoard(x) - 1)
                    && room.screenToBoard(e.getPosition().y) == (room.screenToBoard(y))
                    && e.getAngle() == 0.0f) {
                    if(harmony.getCounterInput()) {
                        //e.hit();
                        harmony.setState(Harmony.actionState.COUNTERING);
                    }
                    harmony.setDashable(true);
                } else if ((room.screenToBoard(x) + 1) <= room.getWidth()
                    && room.screenToBoard(e.getPosition().x) == (room.screenToBoard(x) + 1)
                    && room.screenToBoard(e.getPosition().y) == (room.screenToBoard(y))
                    && e.getAngle() == 180.0f) {
                    if(harmony.getCounterInput()) {
                        //e.hit();
                        harmony.setState(Harmony.actionState.COUNTERING);
                    }
                    harmony.setDashable(true);
                } else if ((room.screenToBoard(y) - 1) >= 0
                    && room.screenToBoard(e.getPosition().y) == (room.screenToBoard(y) - 1)
                    && room.screenToBoard(e.getPosition().x) == (room.screenToBoard(x))
                    && e.getAngle() == 90.0f) {
                    if(harmony.getCounterInput()) {
                        //e.hit();
                        harmony.setState(Harmony.actionState.COUNTERING);
                    }
                    harmony.setDashable(true);


                } else if ((room.screenToBoard(y) + 1) <= room.getHeight()
                    && room.screenToBoard(e.getPosition().y) == (room.screenToBoard(y) + 1)
                    && room.screenToBoard(e.getPosition().x) == (room.screenToBoard(x))
                    && e.getAngle() == 270.0f) {
                    if(harmony.getCounterInput()) {
                        //e.hit();
                        harmony.setState(Harmony.actionState.COUNTERING);
                    }
                    harmony.setDashable(true);
                }
        }
        int harmonyX = room.screenToBoard(x);
        int harmonyY = room.screenToBoard(y);
        if (isDamageTile(harmonyX - 1, harmonyY) || isDamageTile(harmonyX + 1, harmonyY)
            || isDamageTile(harmonyX, harmonyY - 1) || isDamageTile(harmonyX, harmonyY + 1)) {
            harmony.setDashable(true);
        }
    }

    /**
     * Returns whether the given tile is currently dealing damage.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @return whether the tile is a damage tile
     */
    private boolean isDamageTile(int x, int y) {
        Room.Tile tile = room.getTile(x, y);
        return tile != null && tile.isDamage();
    }


    /**
     * Checks collisions of Harmony with a tile
     */
    private void checksHarmonyCollision(float x, float y, float musicPosition) {
        Room.Tile tile = room.getTile(room.screenToBoard(x),
            room.screenToBoard(y));
        if (tile == null){

            int currentX = room.screenToBoard(harmony.getX());
            int currentY = room.screenToBoard(harmony.getY());
            currentX = Math.max(0, Math.min(currentX, room.getWidth() - 1));
            currentY = Math.max(0, Math.min(currentY, room.getHeight() - 1));
            harmony.setX(room.boardToScreen(currentX));
            harmony.setY(room.boardToScreen(currentY));

        } else {
            Vector2 start = harmony.getPast();
            if (((harmony.getState() == Harmony.actionState.WALKING && willWalkIntoSomething(1, start))) &&
            harmony.getState() == actionState.DASHING && willWalkIntoSomething(2, start)) {
                harmony.setState(Harmony.actionState.IDLE);
            }
            if (tile.isDamage()) {
                resolveHarmonyDamageObstacleTileCollision(musicPosition);
            } else {

            }
            if (tile.isExit()) {
                resolveExitTileCollision();
            }
            if (tile.isCollectible() && harmony.getState() == actionState.IDLE) {
                resolveCollectibleTileCollision();
                tile.setCollectible(false);
            }

        }
    }

    /**
     * Determins if you are going to hit a wall, pit, or obstacle.
     * @param distance how far ahead you are looking should be 1 or 2.
     * @return true or false
     */
    private boolean willWalkIntoSomething(int distance, Vector2 start){
        int changex = (harmony.getAngle() == 0) ? distance : 0;
        changex =  (harmony.getAngle()  == 180) ? -distance : changex;
        int changey = (harmony.getAngle()  == 90) ? distance : 0;
        changey =  (harmony.getAngle()  == 270) ? -distance : changey;
        Room.Tile tile = room.getTile( room.screenToBoard(start.x) + changex,
            room.screenToBoard(start.y) + changey );
        //This case is already handled in harmony, so we dont have to do anything
        //This is done so that we dont get a null pointer exception
        if (tile == null) {
            return true;
        }
        boolean baseCase = tile.isWall() || tile.isPit() || tile.isObstacle();
        if (distance == 2){
            changex = (harmony.getAngle() == 0) ? distance/2 : 0;
            changex =  (harmony.getAngle()  == 180) ? -distance/2 : changex;
            changey = (harmony.getAngle()  == 90) ? distance/2 : 0;
            changey =  (harmony.getAngle()  == 270) ? -distance/2 : changey;

            tile = room.getTile( room.screenToBoard(start.x) + changex,
                room.screenToBoard(start.y) + changey );
            baseCase = baseCase || tile.isWall() ||tile.isObstacle();
        }
        return baseCase ;
    }


    /**
     * Checks collisions of Enemies with a tile
     * @param x x-coordinate of enemy
     * @param y y-coordinate of enemy
     * @param enemy the enemy at (x,y)
     */
    private void checksEnemyCollision(float x, float y, Enemy enemy) {
        int currentX = room.screenToBoard(x);
        int currentY = room.screenToBoard(y);
        Room.Tile tile = room.getTile(currentX, currentY);
        if(tile != null && tile.isCounter()){
            //enemy.hit();
            //harmony.setState(Harmony.actionState.COUNTERING);
        }
    }
    /**
     * Performs a counterattack based on enemy position
     * @param x x-coordinate of enemy
     * @param y y-coordinate of enemy
     */
    private void doPlayerCounterAttack(float x, float y){
        if(harmony.CanCounter() && harmony.getCounterInput()) {
            if ((room.screenToBoard(x)-1) >= 0) {
                room.setCounter((room.screenToBoard(x)-1), room.screenToBoard(y), true);
            } if ((room.screenToBoard(x)+1) <= room.getWidth()) {
                room.setCounter((room.screenToBoard(x)+1), room.screenToBoard(y), true);
            } if ((room.screenToBoard(y)-1) >= 0) {
                room.setCounter(room.screenToBoard(x), (room.screenToBoard(y)-1), true);
            } if ((room.screenToBoard(y)+1) <= room.getHeight()) {
                room.setCounter(room.screenToBoard(x), (room.screenToBoard(y)+1), true);
            }
            harmony.setCounterable(false);
        }
        if(harmony.CanDash() && harmony.getDashInput()){
            harmony.setDashable(false);
        }
    }




    /**
     * Resolves the collision between harmony and damage/obstacle tiles
     */
    private void resolveHarmonyDamageObstacleTileCollision(float musicPosition) {
       // System.out.println("outside check" + willDamageHarmony);
        if (musicPosition - beatClock >= 1000f/bps) {
            beatClock = 1000f/bps + musicPosition;
            willDamageHarmony = true;
          //  System.out.println("beat clock is" + beatClock);
          //  System.out.println("music time is" + musicPosition);
            lastTimeChecked = musicPosition;
           // System.out.println("inside check" + willDamageHarmony);
        }
        if (willDamageHarmony)
            if (harmony.getDashInput()) {

                int changex = (harmony.getAngle() == 0) ? 2 : 0;
                changex =  (harmony.getAngle() == 180) ? -2 : changex;
                int changey = (harmony.getAngle() == 90) ? 2 : 0;
                changey =  (harmony.getAngle() == 270) ? -2 : changey;

                Room.Tile temp = room.getTile(room.screenToBoard(harmony.getX()) + changex,
                    room.screenToBoard(harmony.getY()) + changey);
                if (temp != null && !temp.isDamage())
                    willDamageHarmony = false;
            } else if (musicPosition - lastTimeChecked >= 200f) {
             //   System.out.println("dfawefaf");
                harmony.hit(1);
                immunityLeft = (int) harmony.getImmunityDuration();
                willDamageHarmony = false;
            }
    }


    /**
     * Resolves the collision between harmony and collision tiles
     */
    private void resolveCollectibleTileCollision() {
        harmony.setState(actionState.COLLECTING);
        //TODO: fix this. idk how collisions work right now, but the "setcollected" method in collectibles IS NEVER CALLED.
        for(Collectible c: room.getCollectibles()){
            if (room.screenToBoard(c.getX()) == room.screenToBoard(harmony.getX())
                && room.screenToBoard(c.getY()) == room.screenToBoard(harmony.getY())){
                if(c.getType() == CollectibleType.SHEET) {
                    harmony.addToCollectible();
                }
                else{
                    harmony.setHP(harmony.getHP()+1);
                    if(harmony.getHP() > 6){
                        harmony.setHP(6);
                    }
                }
                c.setCollected(true);
            }
        }
    }

    /**
     * Resolves the collision between harmony and exit tiles
     */
    private void resolveExitTileCollision() {
        if(harmony.getNumCollectible() >= room.getCollectibles().size() + room.getEnemyCollectibleCount()-room.getHealthCollectibleCount()) {
            reachGoal = true;
        }
    }

    public boolean isFinished(){
        return reachGoal;
    }

    public int getImmunityLeft(){
        return immunityLeft;
    }

    public float hpFunction(long position){
        if (position < 50) {
            return 3;
        } else if (position < 100) {
            return (float) -1 /25*position + 5;
        } else {
            return 1;
        }
    }
}
