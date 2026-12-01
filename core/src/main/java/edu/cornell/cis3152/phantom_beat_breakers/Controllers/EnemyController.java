package edu.cornell.cis3152.phantom_beat_breakers.Controllers;

import com.badlogic.gdx.math.Vector2;
import edu.cornell.cis3152.phantom_beat_breakers.Metronome;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.Enemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.Enemy.EnemyState;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.LegatoEnemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.StacattoEnemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Room;

import java.util.ArrayList;
import java.util.Queue;

public class EnemyController {

    /**All the enemy this controller is in charge of*/
    ArrayList<Enemy> enemy;
    /**The tiles that each enemy want to move to */
    ArrayList<Vector2> intendedMove;
    /** Reference to the metronome */
    Metronome metronome;
    /** bpm of the currently playing song */
    float bps;

    /** queue of sound effects to be played */
    private Queue<String> sfxQueue;


    public EnemyController(Metronome met, ArrayList<Enemy> model, int bpm, Queue<String> sfxQueue){
        bps = ((float)bpm)/60.0f;
        enemy = model;
        intendedMove = new ArrayList<>(model.size());
        metronome = met;
        this.sfxQueue = sfxQueue;
    }

    //check if stacatto enemies can begin attacking.
    private boolean canStartAttackS(){
        for(Enemy e: enemy){
            if (!e.getLegalOverlapStacatto()){
                return false;
            }
        }
        return true;
    }

    //check if legato enemies can begin charging
    private boolean canStartAttackL(){
        for(Enemy e: enemy){
            if (!e.getLegalOverlapLegato()){
                return false;
            }
        }
        return true;
    }

    //check if ANY books are attacking.
    private boolean libraryClosed(){
        for(Enemy e: enemy){
            if (e instanceof  LegatoEnemy || e instanceof StacattoEnemy){
                if (e.getEnemyState() == EnemyState.CHARGE){
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Calls all the getActions for each of the enemies that are in the room and stages their
     * move that they want to do.
     *
     * @param musicPosition Where we are in the music
     * @param player
     */


    public void update(long musicPosition, Room room, Harmony player){
        for (int i = 0; i < enemy.size();i++) {
            boolean legalOverlapS = canStartAttackS();
            boolean legalOverlapL = canStartAttackL();
            boolean beesGoFirst = libraryClosed();
            if (enemy.get(i) instanceof StacattoEnemy){
                enemy.get(i).changeStateIfApplicable(musicPosition, bps, room, player, metronome, sfxQueue, legalOverlapS);
            }
            else if (enemy.get(i) instanceof LegatoEnemy){
                enemy.get(i).changeStateIfApplicable(musicPosition, bps, room, player, metronome, sfxQueue, legalOverlapL);
            }
            else{
                enemy.get(i).changeStateIfApplicable(musicPosition, bps, room, player, metronome, sfxQueue, beesGoFirst);
            }
            intendedMove.add(enemy.get(i).getAction(musicPosition, bps, room, player, metronome, sfxQueue));
        }
        processMoves(room, player);
    }

    /** Looks at all the moves that each of the enemies all want to do and actualizes it
     *  This is done this way so that we can check for collision and resolve then individually.
     *  This falls more in line with what we saw in class, so that is why I went with this way.
     *
     */

    private void processMoves(Room room, Harmony player){
        Enemy enemy1;
        //TODO check to make sure the intened move is valid. I.e not hit a wall or another enemy.
        for (int i = 0; i < intendedMove.size(); i++){
            enemy1 = enemy.get(i);
            if (enemy1.getEnemyState() != Enemy.EnemyState.DAMAGED) {
                if (!goodTiles(room, intendedMove.get(i))) {
                    if (enemy1 instanceof StacattoEnemy) {
                        int direction = (Math.random() > .5) ? 1 : -1;
                        enemy1.setAngle(Vector2.angleDeg(player.getX() - enemy1.getX() + (float) room.getTileSize() / 2,
                            player.getY() - enemy1.getY() +(float) room.getTileSize() / 2) + 45*direction);
                        ((StacattoEnemy) enemy1).setWallHitFrames(15);
                    } else if (enemy1 instanceof LegatoEnemy) {
                        if (((LegatoEnemy) enemy1).getCounts() == 0) {
                            ((LegatoEnemy) enemy1).invertDirection();
                        }
                    }
                } else {
                    enemy1.setX(intendedMove.get(i).x);
                    enemy1.setY(intendedMove.get(i).y);
                }
            }
        }
        intendedMove.clear();
    }
    private boolean goodTiles(Room room, Vector2 vector) {
        int x;
        int y;
        boolean good = true;

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                x = room.screenToBoard(vector.x + (float) (3*i * room.getTileSize())/4);
                y = room.screenToBoard(vector.y + (float) (3*j * room.getTileSize())/4);
                good = room.inBounds(x, y) && good;
            }
        }
        return good;
    }

}



