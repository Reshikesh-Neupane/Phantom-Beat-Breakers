package edu.cornell.cis3152.phantom_beat_breakers.Models;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.HarmonyController;
import edu.cornell.cis3152.phantom_beat_breakers.Metronome;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteSheet;

public class Harmony extends Character {




    /** Enum state that determines what harmony is doing*/
    public enum actionState {
        /** the state if Harmony is doing nothing */
        IDLE,
        /** the state if Harmony is walking */
        WALKING,
        /** the state if Harmony is dashing*/
        DASHING,
        /** the state if Harmony is countering */
        COUNTERING,
        /* stun locked for */
        STUNNED,
        /** the state if Harmony is collecting music sheet*/
        COLLECTING
    }

    //Constants
    /** the current state of Harmony */
    private actionState state;
    /** The value that stores the walk left animation*/
    private static SpriteSheet walkLSprites;
    /** The value that stores the walk right animation*/
    private static SpriteSheet walkRSprites;
    /** The value that stores the walk left animation*/
    private static SpriteSheet walkUSprites;
    /** The value that stores the walk right animation*/
    private static SpriteSheet walkDSprites;
    /** The value that stores the dash right animation*/
    private static SpriteSheet dashRightSprites;
    /** The value that stores the dash left animation*/
    private static SpriteSheet dashLeftSprites;
    /** The value that stores the dash up animation*/
    private static SpriteSheet dashUSprites;
    /** The value that stores the dash down animation*/
    private static SpriteSheet dashDSprites;
    /** The value that stores the idle left animation*/
    private static SpriteSheet idleLeftSprites;
    /** The value that stores the idle right animation*/
    private static SpriteSheet idleRightSprites;
    /** The value that stores the idle up animation*/
    private static SpriteSheet idleUpSprites;
    /** The value that stores the idle down animation*/
    private static SpriteSheet idleDownSprites;
    /** The value that stores the counter animation*/
    private static SpriteSheet counterSprites;
    /** The value that stores the collect animation */
    private static SpriteSheet collectSprites;
    /**  */
    private static SpriteSheet stunSprites;
    /** The value that stores the working animation*/
    private SpriteSheet workingSprite;
    /** The current frame of the sprite we are on*/
    private int currentFrame;
    /** The current frame of the sprite we are on*/
    private int totalFrame;
    /** The length of a tile. */
    private static float MOVEMENT_DISTANCE;
    //instance
    /** Boolean to track if we are dead yet */
    private boolean isAlive;
    /** Health points of the player */
    private int hp;
    /** number of items player has */
    private int numCollectible = 0;
    /** combo interval that awards one shield */
    private static final int COMBO_PER_SHIELD = 10;
    /** number of inactive beats allowed before combo breaks */
    private static final int COMBO_IDLE_BEATS_ALLOWED = 5;
    /** the player's combo */
    private int combo = 0;
    /** player's shield points */
    private int shield = 0;
    /** Boolean to track if the player can counter */
    private boolean canCounter;
    private boolean tutorialInvincible;
    /** Harmony can't move */
    private boolean frozenHarmony;
    /** Is counter inputed? */
    private boolean counter;
    /** Is dash inputed? */
    private boolean dashing;
    /** Boolean to track if the player can dash */
    private boolean canDash;
    /** The number of tiles to advance this frame */
    private boolean canMove;
    /** time we got stunned */
    private long stunTime;
    /** beat range dimmed on the metronome UI while stunned */
    private long stunnedBeatStartIndex = -1L;
    private long stunnedBeatEndIndex = -1L;
    /** The number of tiles to advance this frame */
    private int moveTiles;
    /** Duration of immunity */
    private float immunityDuration;
    /** The constants defining the room */
    private JsonValue constants;

    private Vector2 past;
    private boolean changed = false;
    /** The beat window currently being tracked for combo resolution */
    private long trackedComboBeat = Long.MIN_VALUE;
    /** Whether the current beat window has already resolved combo state */
    private boolean comboResolvedThisBeat = false;
    /** Beat associated with the most recent successful combo action */
    private long lastComboActionBeat = 0;
    /** Whether a successful combo action beat has been recorded */
    private boolean hasComboActionBeat = false;
    /** Beat to use for successful combo actions this frame */
    private long currentComboActionBeat = 0;
    /** Beats remaining before idle combo break */
    private int comboIdleBeatsRemaining = COMBO_IDLE_BEATS_ALLOWED;

    private boolean offBeat = false;
    private boolean playOffBeat = false;

    private boolean windowChanged = true;

    private boolean specialDashCase = false;


    public Harmony(AssetDirectory assets, JsonValue constants, float newDuration,
                   Vector2 start, int MAX_HP, int MOVEMENT_DISTANCE){
        super(start,MAX_HP);
        this.constants = constants;
        this.MOVEMENT_DISTANCE = MOVEMENT_DISTANCE;
        walkLSprites = assets.getEntry("walkL.animation", SpriteSheet.class);
        walkRSprites = assets.getEntry("walkR.animation", SpriteSheet.class);
        walkUSprites = assets.getEntry("walkU.animation", SpriteSheet.class);
        walkDSprites = assets.getEntry("walkD.animation", SpriteSheet.class);
        idleLeftSprites = assets.getEntry("idleLeft.animation", SpriteSheet.class);
        idleRightSprites = assets.getEntry("idleRight.animation", SpriteSheet.class);
        idleUpSprites = assets.getEntry("idleUp.animation", SpriteSheet.class);
        idleDownSprites = assets.getEntry("idleDown.animation", SpriteSheet.class);
        counterSprites = assets.getEntry("counter.animation", SpriteSheet.class);
        collectSprites = assets.getEntry("collect.animation", SpriteSheet.class);
        stunSprites = assets.getEntry("stun.animation", SpriteSheet.class);
        dashLeftSprites = assets.getEntry("dashLeft.animation", SpriteSheet.class);
        dashRightSprites = assets.getEntry("dashRight.animation", SpriteSheet.class);
        dashUSprites = assets.getEntry("dashUp.animation", SpriteSheet.class);
        dashDSprites = assets.getEntry("dashDown.animation", SpriteSheet.class);

        setAngle(constants.get("properties").get(2).getInt("value"));
//        if (getAngle() == 0f && !stillXSprites.isFlipX()) {
//            stillXSprites.flip(true, false);
//        }
//        else if (getAngle() == 180f && stillXSprites.isFlipX()) {
//            stillXSprites.flip(true, false);
//        }
        isAlive = true;
        canCounter = false;
        canDash = false;
        canMove = true;
        tutorialInvincible = false;
        counter = false;
        immunityDuration = newDuration;
        moveTiles = 0;
        state = actionState.IDLE;
    }

    public float getImmunityDuration() {
        return immunityDuration;
    }
    public void setInvincible(boolean b) {
        tutorialInvincible = b;
    }
    public boolean getInvincible() {
        return tutorialInvincible;
    }


    public void resetOrientation(JsonValue constants) {
        this.constants = constants;
        setAngle(constants.get("properties").get(2).getInt("value"));
//        if (getAngle() == 0f && !stillXSprites.isFlipX()) {
//            stillXSprites.flip(true, false);
//        }
//        else if (getAngle() == 180f && stillXSprites.isFlipX()) {
//            stillXSprites.flip(true, false);
//        }
    }

    public actionState getState(){return state;}

    public Vector2 getPast(){
        return past;
    }

    public void setPast(Vector2 past){
        this.past = past;
    }

    public void setState(actionState state) {this.state = state; currentFrame = 0;}
    /**
     * Sets the duration of the immunity frames
     */
    public void setImmunityDuration(float newDuration) {
        immunityDuration = newDuration;
    }

    /** is the player alive */
    public boolean getAlive(){
        return isAlive;
    }

    /** number of collectible player has */
    public int getNumCollectible() {
        return numCollectible;
    }

    /** sets the number of collectible player has */
    public void setNumCollectible(int numCollectible) {
        this.numCollectible = numCollectible;
    }

    /** number of combos player has */
    public int getCombo() {
        return combo;
    }

    /** sets the combo of the player */
    public void setCombo(int num) {
        updateCombo(num);
    }

    /** number of shield points player has */
    public int getShield() {
        return shield;
    }

    /** beats remaining before combo breaks from inactivity */
    public int getComboIdleBeatsRemaining() {
        return comboIdleBeatsRemaining;
    }

    /** Breaks the combo and marks the current beat as resolved. */
    private void breakCombo() {
        updateCombo(0);
        comboResolvedThisBeat = true;
    }

    /** Increases the combo and marks the current beat as resolved. */
    private void incrementCombo() {
        updateCombo(combo + 1);
        comboResolvedThisBeat = true;
    }

    /** Increases the combo for a successful non-movement action. */
    public void addSuccessfulComboAction() {
        updateCombo(combo + 1);
    }

    /** Updates combo and awards shields for each crossed combo milestone. */
    private void updateCombo(int newCombo) {
        int oldCombo = combo;
        combo = Math.max(0, newCombo);
        if (combo > oldCombo) {
            int shieldGain = combo / COMBO_PER_SHIELD - oldCombo / COMBO_PER_SHIELD;
            shield = (int) Math.min(getMaxHP(), shield + shieldGain);
            lastComboActionBeat = currentComboActionBeat;
            hasComboActionBeat = true;
            comboIdleBeatsRemaining = COMBO_IDLE_BEATS_ALLOWED;
        } else if (combo == 0) {
            shield = 0;
            hasComboActionBeat = false;
            comboIdleBeatsRemaining = COMBO_IDLE_BEATS_ALLOWED;
        }
    }

    /** Breaks combo if no successful combo action has happened for too many beats. */
    public void updateComboIdleTimeout(Metronome metronome) {
        if (combo <= 0 || !hasComboActionBeat) {
            comboIdleBeatsRemaining = COMBO_IDLE_BEATS_ALLOWED;
            return;
        }

        long currentBeat = metronome.getLastBeat();
        int inactiveBeats = (int)((currentBeat - lastComboActionBeat) / metronome.getBeatDuration());
        comboIdleBeatsRemaining = Math.min(COMBO_IDLE_BEATS_ALLOWED,
            Math.max(0, COMBO_IDLE_BEATS_ALLOWED - inactiveBeats));
        if (inactiveBeats >= COMBO_IDLE_BEATS_ALLOWED) {
            updateCombo(0);
        }
    }

    /** Determines if a directional input would result in a legal move. */
    private boolean isValidMoveInput(int controlCode, Room room) {
        //can only move when idle i guess..
        if (state != actionState.IDLE) {
            return false;
        }

        int targetX = room.screenToBoard(getX());
        int targetY = room.screenToBoard(getY());

        if (controlCode == HarmonyController.LEFT) {
            targetX--;
        } else if (controlCode == HarmonyController.RIGHT) {
            targetX++;
        } else if (controlCode == HarmonyController.UP) {
            targetY++;
        } else if (controlCode == HarmonyController.DOWN) {
            targetY--;
        } else {
            return false;
        }

        Room.Tile targetTile = room.getTile(targetX, targetY);
        return targetTile != null && !targetTile.isWall() && !targetTile.isPit() && !targetTile.isObstacle();
    }

    /** Determines if a dash input would result in a legal dash. */
    private boolean isValidDashInput(Room room) {
        //if (state != actionState.IDLE) {
           // return false;
       //}

        int dashX = 0;
        int dashY = 0;
        if (getAngle() == 0.0f) {
            dashX = 2;
        } else if (getAngle() == 180.0f) {
            dashX = -2;
        } else if (getAngle() == 90.0f) {
            dashY = 2;
        } else if (getAngle() == 270.0f) {
            dashY = -2;
        } else {
            return false;
        }

        int startX = room.screenToBoard(getX());
        int startY = room.screenToBoard(getY());
        Room.Tile middleTile = room.getTile(startX + dashX / 2, startY + dashY / 2);
        Room.Tile targetTile = room.getTile(startX + dashX, startY + dashY);

        if (targetTile == null && middleTile == null) {
            return false;

        }
        if (targetTile == null && !middleTile.isWall() && !middleTile.isObstacle() && !middleTile.isPit()) {
            specialDashCase = true;
            return true;
        }
        if  ((targetTile.isWall()
            || targetTile.isPit()
            || targetTile.isObstacle())
            && !middleTile.isWall()
            && !middleTile.isObstacle()
            && !middleTile.isPit()) {
            specialDashCase = true;
            return true;
        }

        return !middleTile.isWall()
            && !middleTile.isObstacle()
            && !targetTile.isWall()
            && !targetTile.isPit()
            && !targetTile.isObstacle();
    }

    /** kills the player */
    public void setAlive(){
        isAlive = false;
    }

    /** Can the player counter? */
    public boolean CanCounter() {
        return canCounter;
    }

    /** Can the player dash? */
    public boolean CanDash() {
        return canDash;
    }

    /** Sets counterability */
    public void setCounterable(boolean counter) {
        canCounter = counter;
    }

    public boolean getCounterInput(){
        return counter;
    }

    public boolean getDashInput(){
        return dashing;
    }

    public boolean getCanMove(){return canMove;}

    public boolean isBeatStunned(long beatIndex){
        return stunnedBeatStartIndex <= beatIndex && beatIndex <= stunnedBeatEndIndex;
    }

    /** Sets dashability */
    public void setDashable(boolean dash) {

        canDash = dash;
    }
    /** returns tiles to move*/
    public int getMoveTiles() {
        return moveTiles;
    }
    /** sets tiles to move*/
    public void setMoveTiles(int moveTiles) {
        this.moveTiles = moveTiles;
    }

    /** Updates player's position based on beat interval and inputs*/
    //TODO Remove room from this somehow and involve collision controller.
    public String update(HarmonyController controller, Metronome metronome, long musicPosition, Room room) {
        String inputFeedback = "";
        if(getHP() <= 0) {
            isAlive = false;
        }
        // If we are dead do nothing.
        if (!isAlive) {
            return "";
        }

        boolean inBeatWindow = metronome.isInWindow(musicPosition);
        currentComboActionBeat = inBeatWindow ? metronome.getClosestBeat(musicPosition) : metronome.getLastBeat();
        if (inBeatWindow) {
            //david combo things. thanks, krusty
            long currentBeat = currentComboActionBeat;
            //checking if we're at a new beat...assuming it's multipurpose.
            if (currentBeat != trackedComboBeat) {
                trackedComboBeat = currentBeat;
                comboResolvedThisBeat = false;
            }
        }
        if(!inBeatWindow){
            //she's moved offbeat,
            if(controller.getDirectionInput(musicPosition) != HarmonyController.NO_MOVEMENT
                && getState() != actionState.STUNNED){
                setState(actionState.STUNNED);
                //TODO: indicators here?
                inputFeedback = metronome.getFeedback(musicPosition);

                stunTime = metronome.getUnStunPos();
                long beatDuration = Math.max(1L, Math.round(metronome.getBeatDuration()));
                stunnedBeatStartIndex = metronome.getScheduledBeat() / beatDuration;
                stunnedBeatEndIndex = stunTime / beatDuration;
            }
            else if (getState() == actionState.STUNNED && musicPosition > stunTime){
                setState(actionState.IDLE);
                stunnedBeatStartIndex = -1L;
                stunnedBeatEndIndex = -1L;
            }
        }
        if (inBeatWindow && !windowChanged) {
            offBeat = !offBeat;
            windowChanged = true;
        }
        canMove = (getState() != actionState.STUNNED) && inBeatWindow;

        if (!inBeatWindow){
            windowChanged = false;
        }
        //combo things.
        int attemptedControlCode = controller.getDirectionInput(musicPosition);
        int controlCode = canMove ? attemptedControlCode : HarmonyController.NO_MOVEMENT;
        if (attemptedControlCode != HarmonyController.NO_MOVEMENT) {
            if (inBeatWindow && !comboResolvedThisBeat && canMove && isValidMoveInput(attemptedControlCode, room)) {
                incrementCombo();
            } else {
                breakCombo();
            }
        }


        // Determine how we are moving.
        boolean movingLeft  = controlCode == HarmonyController.LEFT;
        boolean movingRight = controlCode == HarmonyController.RIGHT;
        boolean movingUp    = controlCode == HarmonyController.UP;
        boolean movingDown  = controlCode == HarmonyController.DOWN;
        dashing     = controller.detectDash(musicPosition, frozenHarmony);
        counter = controller.detectCounter(musicPosition, frozenHarmony);

        int moveAmount      = dashing ? 2 : 1;
        moveTiles = 0;
        if (!changed) {
            past = new Vector2(getX(), getY());
        }
        changed = true;
        // Process movement command.
        if (dashing && canDash) {
            runDashingChecks(room);
        }  else if (state == actionState.IDLE && !frozenHarmony){
            if (movingLeft) {
                setAngle(180.0f);
                if (isValidMoveInput(HarmonyController.LEFT, room)) {
//                    if (stillXSprites.isFlipX()) {
//                        stillXSprites.flip(true, false);
//                    }
                    setState(actionState.WALKING);
                    //setX(past.x - MOVEMENT_DISTANCE);
                }
            }
            //This is equivlent to how it was before but there were some bug with it, so I fixed
            //then real quick
            else if (movingRight&& !frozenHarmony) {
                setAngle(0.0f);
                if (isValidMoveInput(HarmonyController.RIGHT, room)){
//                    if (!stillXSprites.isFlipX()) {
//                        stillXSprites.flip(true, false);
//                    }
                    setState(actionState.WALKING);
                    //setX(past.x + MOVEMENT_DISTANCE);
                }

            } else if (movingUp&& !frozenHarmony) {
                setAngle(90.0f);
                if (isValidMoveInput(HarmonyController.UP, room)){
                    setState(actionState.WALKING);
                    //setY(past.y + MOVEMENT_DISTANCE);
                }
            } else if (movingDown&& !frozenHarmony) {
                setAngle(270.0f);
                if (isValidMoveInput(HarmonyController.DOWN, room)){
                    setState(actionState.WALKING);
                    //setY(past.y - MOVEMENT_DISTANCE);
                }
            }
        }
        return inputFeedback;
        }
    public SpriteSheet getFrame(){
        workingSprite = idleUpSprites;
        switch (state) {
            case IDLE -> {
                float harmonyAngle = getAngle();

//                workingSprite = idleUpSprites;
                if (harmonyAngle == 0) {
                    workingSprite = idleRightSprites;
                } else if (harmonyAngle == 90) {
                    workingSprite = idleUpSprites;
                } else if (harmonyAngle == 180) {
                    workingSprite = idleLeftSprites;
                } else if (harmonyAngle == 270) {
                    workingSprite = idleDownSprites;
                }

                workingSprite.setFrame(Math.min((int) (currentFrame/5), 7));

                if (7 < currentFrame/5) {
                    currentFrame = 0;
                    state = actionState.IDLE;
                }
                currentFrame++;
//                workingSprite =  (getAngle() == 90) ? stillDSprites : workingSprite;
//                workingSprite =  (getAngle() == 270) ? stillUSprites : workingSprite;
            }
            case STUNNED -> {
                workingSprite = stunSprites;
                if (getAngle() == 0){currentFrame = 3;}
                else if (getAngle() == 90){currentFrame = 1;}
                else if (getAngle() == 180){currentFrame = 2;}
                else {currentFrame = 0;}
                workingSprite.setFrame(currentFrame);
            }
            case WALKING -> {
                workingSprite = (int) (getAngle() / 180.0) == 0 ? walkRSprites : walkLSprites;
                workingSprite =  (getAngle() == 90) ? walkUSprites : workingSprite;
                workingSprite =  (getAngle() == 270) ? walkDSprites : workingSprite;
                int changex = (getAngle() == 0) ? 1 : 0;
                changex =  (getAngle()  == 180) ? -1 : changex;
                int changey = (getAngle()  == 90) ? 1 : 0;
                changey =  (getAngle()  == 270) ? -1 : changey;
                //setX(past.x + (MOVEMENT_DISTANCE * changex) /60);
                //setY(past.y + (MOVEMENT_DISTANCE * changey) /60);


                workingSprite.setFrame(Math.min(currentFrame/5,11));

                if (2 <= currentFrame/5 && getX() == past.x && getY() == past.y) {
                    setX(past.x + (MOVEMENT_DISTANCE * changex));
                    setY(past.y + (MOVEMENT_DISTANCE * changey));
                }
                if (5 <= currentFrame/5) {
                    changed = false;
                    currentFrame = 0;
                    state = actionState.IDLE;
                }
                currentFrame++;
            }
            case COUNTERING -> {
                workingSprite = counterSprites;
                workingSprite.setFrame(Math.min((int) (currentFrame/4), 11));
                if (12 <= currentFrame/4) {
                    currentFrame = 0;
                    state = actionState.IDLE;
                }
                currentFrame++;
            }
            case COLLECTING -> {
                workingSprite = collectSprites;
                workingSprite.setFrame(Math.min((int) (currentFrame/4), 11));
                if (11 <= currentFrame/4) {
                    changed = false;
                    currentFrame = 0;
                    state = actionState.IDLE;
                }
                currentFrame++;
            }
            case DASHING -> {
                workingSprite = (int) (getAngle() / 180.0) == 0 ? dashRightSprites : dashLeftSprites;;
                workingSprite =  (getAngle() == 90) ? dashUSprites : workingSprite;
                workingSprite =  (getAngle() == 270) ? dashDSprites : workingSprite;
                int changex = (getAngle() == 0) ? 2 : 0;
                changex =  (getAngle()  == 180) ? -2 : changex;
                int changey = (getAngle()  == 90) ? 2 : 0;
                changey =  (getAngle()  == 270) ? -2 : changey;

                workingSprite.setFrame(Math.min((int) (currentFrame/2.5), 11));

                //setX(getX() + (MOVEMENT_DISTANCE * changex) /30);
                //setY(getY() + (MOVEMENT_DISTANCE * changey) /30);
                if (currentFrame % 5 != 3) {
                    if (specialDashCase) {
                        setX(past.x + MOVEMENT_DISTANCE * ((float) changex / 24f) * ((float) currentFrame / 1.25f));
                        setY(past.y + MOVEMENT_DISTANCE * ((float) changey / 24f) * ((float) currentFrame / 1.25f));
                    } else {
                        setX(past.x + MOVEMENT_DISTANCE * ((float) changex / 12f) * ((float) currentFrame / 1.25f));
                        setY(past.y + MOVEMENT_DISTANCE * ((float) changey / 12f) * ((float) currentFrame / 1.25f));
                    }
                }

                if (11 <= (currentFrame/1.25)) {
                    changed = false;
                    currentFrame = 0;
                    state = actionState.IDLE;
                    if (specialDashCase) {
                        setX(past.x + MOVEMENT_DISTANCE * changex/2);
                        setY(past.y + MOVEMENT_DISTANCE * changey/2);
                    } else {
                        setX(past.x + MOVEMENT_DISTANCE * changex);
                        setY(past.y + MOVEMENT_DISTANCE * changey);
                    }
                    specialDashCase = false;
                }
                currentFrame++;
            }
        }
        return workingSprite;

    }
    @Override
    /** Harmony takes damage */
    public void hit(float value) {
        if (state != actionState.DASHING) {
            if (shield > 0) {
                shield--;
            } else if (!tutorialInvincible){
                super.setHP(super.getHP() - 1);
                updateCombo(0);
            }
        }
    }
    /** Checks if Harmony can dash, returns true if so */
    public boolean runDashingChecks(Room room){
        if (getAngle() == 180.0f && (int) (getX() / MOVEMENT_DISTANCE) > 1 && isValidDashInput(room)) {
            addSuccessfulComboAction();
            setState(actionState.DASHING);
            //System.out.println("in");
            return true;
        } else if (getAngle() == 0.0f && room.screenToBoard(getX()) < room.getWidth() - 2 && isValidDashInput(room)) {
            addSuccessfulComboAction();
            setState(actionState.DASHING);
           // System.out.println("wh");
            return true;
        } else if (getAngle() == 90.0f && room.screenToBoard(getY()) < room.getHeight() - 2 && isValidDashInput(room)) {
            addSuccessfulComboAction();
            setState(actionState.DASHING);
           // System.out.println("changed");
            return true;
        } else if (getAngle() == 270.0f && room.screenToBoard(getY()) != 0 && isValidDashInput(room)){
            addSuccessfulComboAction();
            setState(actionState.DASHING);
           // System.out.println("p");
            return true;
        }
        else {

            return false;
        }
    }
    public void freezeHarmony(boolean b){
        frozenHarmony = b;
    }
    public boolean isHarmonyFrozen(){
        return frozenHarmony;
    }

    /**
     * Increases Harmony's number of collectible
     */
    public void addToCollectible() {
        numCollectible++;
    }

    public void setPlayOffBeat(boolean b) {
        playOffBeat = b;
    }
    public boolean getPlayOffBeat() {
        return playOffBeat;
    }

    /**
     * Swtiches from moving on the 1 and 3 to the 2 and 4 beats
     */
    public void lockStep(){
        offBeat = !offBeat;
    }
    public boolean getDashable() {
        return canDash;
    }
}
