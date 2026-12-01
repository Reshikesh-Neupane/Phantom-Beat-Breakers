package edu.cornell.cis3152.phantom_beat_breakers.Models;

import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.Enemy;
import java.util.Comparator;

public class DrawPriority implements Comparator<Character> {

    /**
     * Ashley here.
     * So, uninuitively, models with higher draw priority (needs to be drawn on top of
     * everything else (swarms > other enemies > collectibles = walls = obstacles = harmony (these
     * can never overlap)) will be sorted as greater than. ik higher priority feels like it should
     * come FIRST in a list, but here it comes last. el oh el
     *
     * @param a the first object to be compared.
     * @param b the second object to be compared.
     * @return -1 1 or 0.
     */
    public int compare(Character a, Character b) {
        if (a instanceof Room.Exit) {
            return -1;
        } else if (b instanceof Room.Exit) {
            return 1;
        }
        if (a instanceof Enemy) {
            //for simplicity, all enemies have equal priority... if we think that looks whack, we can like. pivot
            //TODO: when we have swarm enemies, those will have the highest priority!
            if (b instanceof Enemy) {
                return 0;
            } else {
                return 1;
            }
        }
        else{
            //first item is NOT an enemy.
            if (b instanceof Enemy){
                return -1;
            }
            else{
                return 0;
            }
        }
    }
}
