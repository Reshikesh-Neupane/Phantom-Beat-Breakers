package edu.cornell.cis3152.phantom_beat_breakers.Controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Array;
import edu.cornell.gdiac.util.Controllers;
import edu.cornell.gdiac.util.XBoxController;

import java.util.HashMap;
import java.util.Map;

/** Class for reading player input.
 * supports keyboard and XBox controller.
 * TODO: CURRENTLY DOES NOT ABSTRACT MOUSE INPUT (mouse input is all over the fucking place in the code rn ._.)
 */
public class InputController {

    /** singleton instance of this input controller */
    private static InputController controller = null;


    /** xbox controller */
    private XBoxController xbox;

    //keys
    /** whether the up key was pressed */
    private boolean upPressed;
    private boolean upPrevious;
    /** whether the down key was pressed */
    private boolean downPressed;
    private boolean downPrevious;
    /** whether the left key was pressed */
    private boolean leftPressed;
    private boolean leftPrevious;
    /** whether the right key was pressed */
    private boolean rightPressed;
    private boolean rightPrevious;
    /** whether the dash key was pressed */
    private boolean dashPressed;
    private boolean dashPrevious;
    /** whether the counter key was pressed */
    private boolean counterPressed;
    private boolean counterPrevious;
    /** whether the back key was pressed */
    private boolean escapePressed;
    private boolean escapePrevious;
    /** whether enter was pressed */
    private boolean enterPressed;
    private boolean enterPrevious;

    /** all player actions */
    public enum Action { UP, DOWN, LEFT, RIGHT, DASH, COUNTER }
    /** support for rebinding keys */
    private Map<Action, Integer> keyBindings;

    /**
     * Returns the singleton instanc of the input controller
     * new input controller is not to be called anywhere else
     */
    public static InputController getInstance() {
        if (controller == null) {
            controller = new InputController();
        }
        return controller;
    }

    public InputController() {
        Array<XBoxController> controllers = Controllers.get().getXBoxControllers();
        if (controllers.size > 0) {
            xbox = controllers.get( 0 );
        } else {
            xbox = null;
        }
        keyBindings = new HashMap<>();
        setDefaultBindings();
    }

    //rebinding methods

    /**
     * Sets the default bindings to each action
     */
    private void setDefaultBindings() {
        keyBindings.put(Action.UP, Input.Keys.UP);
        keyBindings.put(Action.DOWN, Input.Keys.DOWN);
        keyBindings.put(Action.LEFT, Input.Keys.LEFT);
        keyBindings.put(Action.RIGHT, Input.Keys.RIGHT);
        keyBindings.put(Action.DASH, Input.Keys.Z);
        keyBindings.put(Action.COUNTER, Input.Keys.X);
    }

    /**
     * Sets the bindings given the save file
     */
    public void setBindings(Map<String, String> saveMap) {
        for (Map.Entry<String, String> key : saveMap.entrySet()) {
            switch (key.getKey()) {
                case "Up" -> keyBindings.put(Action.UP, Integer.parseInt(key.getValue()));
                case "Down" -> keyBindings.put(Action.DOWN, Integer.parseInt(key.getValue()));
                case "Left" -> keyBindings.put(Action.LEFT, Integer.parseInt(key.getValue()));
                case "Right" -> keyBindings.put(Action.RIGHT, Integer.parseInt(key.getValue()));
                case "Dash" -> keyBindings.put(Action.DASH, Integer.parseInt(key.getValue()));
                case "Counter" -> keyBindings.put(Action.COUNTER, Integer.parseInt(key.getValue()));
            }
        }
    }

    /**
     * remaps the key of `action`
     * prereq: the remap should not be called on reserved keys (such as esc, enter, ctrl, alt, windows, etc)
     * @param action the action we're trying to rebind
     * @param key the key we're trying to rebind action to
     */
    public void rebind(Action action, int key) {
        //removes previous key bindings if there is a conflict
        int oldKey = keyBindings.get(action);

        for (Map.Entry<Action, Integer> entry : keyBindings.entrySet()) {
            if (entry.getValue() == key && entry.getKey() != action) {
                // replace the old key with this one
                entry.setValue(oldKey);
                break;
            }
        }

        keyBindings.put(action, key);
    }

    /**
     * returns the current key bound to action (for displaying and writing to saveFile)
     */
    public int getBinding(Action action) {
        return keyBindings.get(action);
    }

    //input controller methods

    /**
     * These methods return true if the action was done.
     * It only accounts for single presses.
     */
    public boolean didUp() {return upPressed && !upPrevious;}
    public boolean didDown() {return downPressed && !downPrevious;}
    public boolean didLeft() {return leftPressed && !leftPrevious;}
    public boolean didRight() {return rightPressed && !rightPrevious;}
    public boolean didDash() {return dashPressed && !dashPrevious;}
    public boolean didCounter() {return counterPressed && !counterPrevious;}
    public boolean didEscape() {return escapePressed && !escapePrevious;}
    public boolean didEnter() {return enterPressed && !enterPrevious;}

    /**
     * These methods are for menu item selections (main menu, level selection, pause menu etc)
     * All this really does is just include arrow keys as well
     */
    public boolean upSelect() {return didUp() || Gdx.input.isKeyJustPressed(Input.Keys.UP);}
    public boolean downSelect() {return didDown() || Gdx.input.isKeyJustPressed(Input.Keys.DOWN);}
    public boolean leftSelect() {return didLeft() || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);}
    public boolean rightSelect() {return didRight() || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT);}


    public void sync() {
        upPrevious = upPressed;
        downPrevious = downPressed;
        leftPrevious = leftPressed;
        rightPrevious = rightPressed;
        dashPrevious = dashPressed;
        counterPrevious = counterPressed;
        escapePrevious = escapePressed;
        enterPrevious = enterPressed;

        if (xbox != null && xbox.isConnected()) {
            readController();
            readKeyboard(true);
            readMouse();
        }
        else {
            readKeyboard(false);
            readMouse();
        }
    }

    /**
     * Reads input from controller, if there is any.
     */
    private void readController() {
        upPressed = xbox.getDPadUp();
        downPressed = xbox.getDPadDown();
        leftPressed = xbox.getDPadLeft();
        rightPressed = xbox.getDPadRight();
        dashPressed = xbox.getB();
        counterPressed = xbox.getX();
        escapePressed = xbox.getBack();
        enterPressed = xbox.getA();
    }

    /**
     * Checks if the key corresponding to the action was pressed
     */
    private boolean pressedKey(Action action) {
        return Gdx.input.isKeyPressed(keyBindings.get(action));
    }

    /**
     * Reads keyboard input
     * overrides xbox input if any is connected
     */
    private void readKeyboard(boolean xbox) {
        upPressed = (xbox && upPressed) || pressedKey(Action.UP);
        downPressed = (xbox && downPressed) || pressedKey(Action.DOWN);
        leftPressed = (xbox && leftPressed) || pressedKey(Action.LEFT);
        rightPressed = (xbox && rightPressed) || pressedKey(Action.RIGHT);
        dashPressed = (xbox && dashPressed) || pressedKey(Action.DASH);
        counterPressed = (xbox && counterPressed) || pressedKey(Action.COUNTER);
        //escape is always the escape key
        escapePressed = (xbox && escapePressed) || Gdx.input.isKeyPressed(Input.Keys.ESCAPE);
        //enter is always the enter key
        enterPressed = (xbox && enterPressed) || Gdx.input.isKeyPressed(Input.Keys.ENTER);
    }

    /**
     * Reads mouse input
     * overrides xbox input if any is connected
     */
    private void readMouse() {
        dashPressed = dashPressed || Gdx.input.isButtonPressed(Input.Buttons.RIGHT);
        counterPressed = counterPressed || Gdx.input.isButtonPressed(Input.Buttons.LEFT);

    }
}
