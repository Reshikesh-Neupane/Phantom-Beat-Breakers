package edu.cornell.cis3152.phantom_beat_breakers.Controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;

public class HarmonyController {
    /** do not do anything */
    public static final int NO_MOVEMENT  = 0;
    /** move Harmony Left */
    public static final int LEFT  = 1;
    /** move Harmony right */
    public static final int RIGHT = 2;
    /** move Harmony up */
    public static final int UP    = 3;
    /** move Harmony  down */
    public static final int DOWN  = 4;


    /** dash in the current or pressed direction */
    public static boolean willDash       = false;
    /** Counterattack input */
    public static boolean willCounter       = false;
    /** time of last input in milliseconds*/
    public long lastInput = 0;
    /** time of last counter/dash input in milliseconds*/
    public long lastResponseinput = 0;
    /** time of beats per second*/
    private float bps;

    /**input controller */
    private InputController input = InputController.getInstance();

    public HarmonyController(int bpm) {
        bps = ((float)bpm)/60.0f;
    }


    /**
     * Reads the directional input for this frame and records the input timestamp.
     * @return control movement control code, regardless of whether movement is allowed
     */
    public int getDirectionInput(long musicPosition){
        int code = NO_MOVEMENT;
        boolean inputDetected = false;

        //Can only move one direction, up is prioritized
        if (input.didUp()) {
            inputDetected = true;
            code |= UP;
        }
        else if (input.didLeft()) {
            inputDetected = true;
            code |= LEFT;
        }
        else if (input.didDown()) {
            inputDetected = true;
            code |= DOWN;
        }
        else if (input.didRight()) {
            inputDetected = true;
            code |= RIGHT;
        }

        if(inputDetected){
            lastInput = musicPosition;
        }
        return code;
    }

    /**
     * Determines the direction the player will move based on input
     * @param canMove whether Harmony can move or not
     * @return control movement control code
     */
    public int getDirection(boolean canMove, long musicPosition){
        int code = getDirectionInput(musicPosition);
        if (!canMove) {
            return NO_MOVEMENT;
        }
        return code;
    }
    /**
     * Detects dash input
     * @return whether the player dashed
     */
    public boolean detectDash(long musicPosition, boolean beeCounter){
        willDash = false;
        if(beeCounter){
            if(musicPosition-lastResponseinput >= 300f/bps) {
                willDash = input.didDash();
            }
        }

        if(musicPosition-lastResponseinput >= 600f/bps){
            willDash = input.didDash();
        }
        if(input.didDash()){
            lastResponseinput = musicPosition;
        }
        return willDash;
    }
    /**
     * Detects counter input
     * @return whether the player countered
     * also handles spam prevention
     */
    public boolean detectCounter(long musicPosition, boolean beeCounter){
        willCounter = false;
        if(beeCounter){
            if(musicPosition-lastResponseinput >= 300f/bps) {
                willCounter = input.didCounter();
            }
        }

        if(musicPosition-lastResponseinput >= 600f/bps){
            willCounter = input.didCounter();
        }
        if(input.didCounter()) {
            lastResponseinput = musicPosition;
        }
        return willCounter;
    }
    /**
     * Prevents spamming by storing time since last input.
     * Any inputs within a beat of the last input are invalid.
     * @return whether an input was taken recently
     */
    public boolean notSpammed(long musicPosition) {
        return musicPosition - lastInput >= 500f/bps;
    }
}
