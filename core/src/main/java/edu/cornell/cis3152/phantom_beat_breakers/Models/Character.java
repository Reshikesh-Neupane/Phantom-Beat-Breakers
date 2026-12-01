package edu.cornell.cis3152.phantom_beat_breakers.Models;

import com.badlogic.gdx.math.Vector2;

import java.util.Queue;
import javax.swing.plaf.synth.SynthOptionPaneUI;

public abstract class Character {
    // Constants
    /** horizontal diameter of the character */
    private float SIZE;
    /** determines size of character hitbox */
    private float HITBOX;
    /** max HP of the player */
    private float MAX_HP;

    /** the Queue of tutorial to process in game scena.
     * Note I am imagaing a worst case sanrio. I doute we will encounter this in the game but
     * this should let queue up multiple tutorial if there ever is a case. */
    protected Queue<Integer> tutorialQueue;
    // Instance attributes
    /** player position on screen */
    private final Vector2 position;
    /** player rotation on screen */
    private float angle;
    /** health points of the ship */
    private float hp;

    /**
     * Assigns constant values.
     */
    // TODO: Pass in start through 'constants'
    public Character(Vector2 start, int MAX_HP) {
        position = new Vector2();
        position.x = start.x;
        position.y = start.y;
        this.MAX_HP = MAX_HP;
        hp = MAX_HP;
        angle = 90.0f;
    }

    /**
     * Returns the maximum HP of the character.
     */
    public float getMaxHP() {
        return MAX_HP;
    }

    /**
     * Returns the size of the character
     */
    public float getSize() {
        return SIZE;
    }

    /**
     * Returns the hitbox of the character
     */
    public float getHitbox() {
        return HITBOX;
    }

    /**
     * Returns character position
     */
    public Vector2 getPosition() {
        return position;
    }

    // TODO: Add specification
    public Vector2 getTilePosition() {
        return new Vector2();
    }

    /**
     * Returns character angle.
     */
    public float getAngle() {
        return angle;
    }

    /**
     * Sets the angle of the character.
     */
    public void setAngle(float ang) {
        angle = ang;
    }

    /**
     * Returns the character's X position
     */
    public float getX() {
        return position.x;
    }

    /**
     * Changes the character's X position
     */
    public void setX(float value) {
        position.x = value;
    }

    /**
     * Returns the character's Y position
     */
    public float getY() {
        return position.y;
    }

    /**
     * Set character position
     */
    public void setY(float value) {
        position.y = value;
    }

    /**
     * Returns the HP of the character
     */
    public float getHP() {
        return hp;
    }

    /**
     * Sets the HP of the character
     */
    public void setHP(float hp) {
        this.hp = Math.max(0, hp);
    }

    /**
     * Applies damage to the enemy
     */
    public void hit(float value) {
        setHP(getHP() - value);
        processHit();
    }

    /**
     * Do things to the entity that signify that it got hit. This is make an enemy go back,
     * harmony flash or death animation.
     */
    public void processHit(){
    }

    public void setTutorialQueue(Queue<Integer> tutorialQueue){
        this.tutorialQueue = tutorialQueue;
    }

    protected void setMaxHP(int anInt) {
        MAX_HP = anInt;
    }
}
