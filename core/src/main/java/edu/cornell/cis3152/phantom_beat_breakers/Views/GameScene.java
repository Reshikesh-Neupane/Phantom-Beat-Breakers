package edu.cornell.cis3152.phantom_beat_breakers.Views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;


import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.math.Vector2;


import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ScreenUtils;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.*;
import edu.cornell.cis3152.phantom_beat_breakers.GDXRoot;
import edu.cornell.cis3152.phantom_beat_breakers.Metronome;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Character;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Collectible;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.Enemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.LegatoEnemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.StacattoEnemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.SwarmDroneEnemy;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Harmony.actionState;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Obstacle;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Room;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Wall;
import edu.cornell.cis3152.phantom_beat_breakers.Models.DrawPriority;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.graphics.SpriteSheet;
import edu.cornell.gdiac.graphics.TextLayout;
import edu.cornell.gdiac.util.ScreenListener;


import java.util.*;


public class GameScene implements Screen {
    private static final int CAMERA_TILE_WIDTH = 21;
    private static final int CAMERA_TILE_HEIGHT = 5;
    private static final int STEAM_CENTER = 25;
    private static final int STEAM_FRAME_COUNT = 26;
    private static final int STEAM_EMPTY_FRAME = STEAM_FRAME_COUNT - 1;
    private static final int STEAM_HOLD_FRAME = STEAM_EMPTY_FRAME;
    private static final int STEAM_CENTER_SKIP_FRAME = 19;
    private static final int STEAM_TIER_1_SKIP_FRAME = 19;
    private static final float STEAM_TIER_1_SPEED = 1.0f;
    private static final int STEAM_TIER_2_LEAD_FRAME = 8;
    private static final float STEAM_TIER_2_SPEED = 1.0f;
    private static final int STEAM_TIER_3_LEAD_FRAME = 16;
    private static final int[] STEAM_TIER_1 = {18, 24, 26, 32};
    private static final int[] STEAM_TIER_2 = {11, 17, 19, 23, 27, 31, 33, 39};
    private static final int[] STEAM_TIER_3 = {4, 10, 12, 16, 20, 22, 28, 30, 34, 38, 40, 46};
    private static final int[] STEAM_TIER_3_OVERFLOW = {3, 5, 9, 13, 15, 21, 29, 35, 37, 41, 45, 47};
    private static final int[] STEAM_LINE_UP = {18, 11, 4};
    private static final int[] STEAM_LINE_RIGHT = {26, 27, 28};
    private static final int[] STEAM_LINE_DOWN = {32, 39, 46};
    private static final int[] STEAM_LINE_LEFT = {24, 23, 22};
    private static final float TUTORIAL_FONT_SCALE = 1.15f;
    private static final float TUTORIAL_STRIP_HEIGHT = 60f;
    private static final float TUTORIAL_TEXT_Y_OFFSET = -6f;


    //obstacle steam patching.
    private static final int STEAM_TIER_1_HOLD = 10;
    private static final int STEAM_TIER_2_HOLD = 20;
    private static final int STEAM_TIER_3_HOLD = 30;

    private final OrthographicCamera camera;
    private final OrthographicCamera uiCamera;
    private int width;
    private int height;
    private final float cameraWorldWidth;
    private final float cameraWorldHeight;
    private SpriteBatch batch;

    private final BitmapFont displayFont;
    private final BitmapFont tutorialFont;
    private final GlyphLayout tutorialGlyphLayout;

    private final TextLayout musicSheetCounter;
    private final TextLayout comboCounter;

    private Harmony player;
    private final Texture playerTexture;
    private Room room;


    /** index significant array that holds all game objects */
    private ArrayList<Character>[][] activeModels;


    /** A Map containing all the textures need for the room to draw everything.
     * Each Texture can be aquired by passing in firstgid + id of the image as found
     * in the level JSON*/
    private final HashMap<Integer, Texture> textures = new HashMap<>();

    private final HashMap<Integer, String> sprites = new HashMap<>();


    /** texture asset for the background */
    private final Texture[] backgroundTexture;
    private final float backgroundDisplayHeight;
    /** texture asset for the metronome display */
    private final Texture metronomeTexture;
    /** affine for metronome transformation */
    private Affine2 metronomeTransformation;
    /** texture asset for the beat indicators */
    private final Texture beatTexture;
    /** texture asset for staccato attack indicators */
    private final Texture staccatoIndicatorTexture;
    /** texture asset for legato attack indicators */
    private final Texture legatoIndicatorTexture;
    /** texture asset for bee attack indicators */
    private final Texture beeIndicatorTexture;
    /** affine for beat transformation */
    private Affine2 beatTransformation;
    private int beesCleared;
    /** affine for beat transformation 2 */
    private Affine2 beatTransformation2;
    /** affine for beat transformation 3 */
    private Affine2 beatTransformation3;
    /** affine for beat transformation 4 */
    private Affine2 beatTransformation4;
    /** affine for beat transformation 5 */
    private Affine2 beatTransformation5;
    /** affine for beat transformation 6 */
    private Affine2 beatTransformation6;
    /** affine for beat transformation 7 */
    private Affine2 beatTransformation7;
    /** affine for beat transformation 8 */
    private Affine2 beatTransformation8;
    /** texture asset for one health point */
    private final Texture hpTexture;
    /** texture asset for half health point */
    private final Texture halfhpTexture;
    /** blue striped shield version of one health point */
    private final Texture shieldHpTexture;
    /** blue striped shield version of half health point */
    private final Texture shieldHalfHpTexture;
    /** texture asset for the counter/dash indicator. */
    private final Texture indicatorTexture;
    /** animation used by obstacles during each attack phase */
    private final SpriteSheet obstacleAttackAnimation;
    /** tile-by-tile steam animations keyed by the screenshot numbering */
    private final HashMap<Integer, SpriteSheet> obstacleSteamAnimations = new HashMap<>();
//     private final Texture indicatorTexture;
    /** texture asset for counter indicator */
    private Texture counterIndicatorTexture;
    /** texture asset for counter indicator (glowing version)*/
    private Texture glowingCounterIndicatorTexture;
    /** texture asset for dash indicator */
    private Texture dashIndicatorTexture;
    /** texture asset for dash indicator (glowing version)*/
    private Texture glowingDashIndicatorTexture;
    /** texture asset for one collectible */
    private final Texture collectTexture;
    /** texture asset for menu */
    private final Texture menuTexture;
    /** texture asset for game over screen */
    private final Texture gameOverTexture;
    /** texture asset for game over background */
    private final Texture gameOverBackgroundTexture;
    /** texture asset for main menu button in game over screen */
    private final Texture gameOverMainMenuButtonTexture;
    /** texture asset for restart button in game over screen */
    private final Texture gameOverRestartButtonTexture;
    /** texture asset for metronome strip background */
    private final Texture metronomeBackgroundTexture;
    /** texture asset for metronome strip border */
    private final Texture metronomeBorderTexture;
    /** texture asset for menu resume icon */
    private final Texture resumeTexture;
    /** texture asset for menu restart icon */
    private final Texture restartTexture;
    /** texture asset for menu settings icon */
    private final Texture settingsTexture;
    /** texture asset for menu quit icon */
    private final Texture quitTexture;
    /** texture asset for menu lit resume icon */
    private final Texture litResumeTexture;
    /** texture asset for menu lit restart icon */
    private final Texture litRestartTexture;
    /** texture asset for menu lit settings icon */
    private final Texture litSettingsTexture;
    /** texture asset for menu lit quit icon */
    private final Texture litQuitTexture;
    /** texture asset for lit main menu */
    private final Texture litMainTexture;
    /** texture asset for main menu */
    private final Texture mainTexture;
    /** texture for the grey overlay on paused menu */
    private final Texture pauseMenuOverlay;
    /** plain white circle used by the room timeline */
    private final Texture timelineDotTexture;
    /** texture for the empty (red) enemy hp */
    private final Texture enemyHP;
    /** texture for the left (green) enemy hp */
    private final Texture remainingEnemyHP;
    /** texture for level complete */
    private final Texture levelComplete;
    /** texture for each possible level-complete rank */
    private final Map<String, Texture> rankTextures = new HashMap<>();
    /** texture for level select button */
    private final Texture levelSelectTexture;
    /** texture for glowing level select button */
    private final Texture litLevelSelectTexture;
    /** texture for next level button */
    private final Texture nextLevelTexture;
    /** texture for glowign next level button */
    private final Texture litNextLevelTexture;
    /** texture for background of level complete */
    private final Texture levelCompleteBackgroundTexture;
    private final Texture tutorialBackground;

    //a whole hundred lines of code for textures is insane ToT. gonna add some more

    /** texture showing a player's input was too early */
    private final Texture earlyFeedback;
    /** texture showing a player's input was too late */
    private final Texture lateFeedback;
    /** texture showing a player's input was too late */
    private final Texture perfectFeedback;
    /** feedback continuously received from player */
    private String feedback;
    /** the most recent early/late/perfect feedback */
    private String recentFeedback;
    private float feedbackTimer;
    private static final float feedbackDuration = 0.5f;

    private final Texture t1;
    private final Texture t2;
    private final Texture t3;
    private final Texture t4;
    private final Texture t5;
    private final Texture t6;
    private final Texture t7;
    private final Texture t8;
    private final Texture t9;
    private final Texture t10;
    private final Texture t11;
    private final Texture t12;



    /** whether menu is toggled on */
    private boolean pauseMenuToggle = false;
    /** whetehr game over menu toggle */
    private boolean gameOverMenuToggle = false;
    /** whether level complete */
    private boolean levelCompleteToggle = false;
    /** whether there is another level after this one */
    private boolean hasNextLevel = false;
    private boolean drawTutorial1 = false;
    private boolean drawTutorial2 = false;
    private boolean drawTutorial3 = false;
    private boolean drawTutorial4 = false;
    /** the pause menu item selected*/
    private int pauseMenuItemSelected = 0;
    /** Visual order of pause menu items: resume, settings, menu, restart. */
    private static final int[] PAUSE_MENU_ORDER = {0, 3, 2, 1};
    /** Small y adjustments to compensate for transparent padding in pause menu art. */
    private static final float[] PAUSE_MENU_Y_OFFSETS = {0f, -20f, -6f, 0f};
    /** the game over menu item selected */
    private int gameOverMenuItemSelected = 0;
    /** the level complete menu item selected */
    private int levelCompleteMenuItemSelected = 0;
    private int previousMouseX = -1;
    private int previousMouseY = -1;
    /** text font */
    private BitmapFont text;
    /** the player controller */
    private HarmonyController controller;
    /** list of controllers for enemies in the room */
    private EnemyController enemyControllers;
    /** currently playing metronome */
    private final Metronome metronome;
    /** distance from the screen edge where beat indicators re-enter */
    private static final float BEAT_INDICATOR_EDGE_PADDING = 10f;
    /** scale used when drawing beat indicators */
    private static final float BEAT_INDICATOR_SCALE = 0.1f;
    /** opacity used when beat indicators are farthest from the center */
    private static final float BEAT_INDICATOR_MIN_OPACITY = 0.25f;
    /** active scale used for the metronome center */
    private static final float METRONOME_ACTIVE_SCALE = 0.20f;
    /** inactive scale used for the metronome center */
    private static final float METRONOME_INACTIVE_SCALE = 0.23f;
    /** pulse multiplier applied to heart UI when the beat is active */
    private static final float HEART_ACTIVE_PULSE_RATIO = 0.85f;
    /** screen width that the in-game UI was originally laid out for */
    private static final float DESIGN_WIDTH = 1920f;
    /** screen height that the in-game UI was originally laid out for */
    private static final float DESIGN_HEIGHT = 1080f;
    /** vertical offset for the level-complete title */
    private static final float LEVEL_COMPLETE_TITLE_Y_OFFSET = 135f;
    /** vertical offset for the next-level button */
    private static final float LEVEL_COMPLETE_NEXT_Y_OFFSET = -220f;
    /** vertical offset for the level-select button */
    private static final float LEVEL_COMPLETE_LEVEL_SELECT_Y_OFFSET = -150f;
    /** scale applied to the full-screen rank texture */
    private static final float LEVEL_COMPLETE_RANK_SCALE = 0.70f;
    /** vertical offset for the level-complete rank texture */
    private static final float LEVEL_COMPLETE_RANK_Y_OFFSET = 25f;
    /** base size for top UI icons at the design resolution */
    private static final int BASE_UI_ITEM_SIZE = 100;
    /** pulse multiplier applied to the combo counter when combo increases */
    private static final float COMBO_ACTIVE_PULSE_RATIO = METRONOME_INACTIVE_SCALE / METRONOME_ACTIVE_SCALE;
    /** number of frames the combo pulse should last */
    private static final int COMBO_PULSE_DURATION_FRAMES = 10;
    /** base scale applied to the combo counter text */
    private static final float COMBO_BASE_SCALE = 1.2f;
    /** color used for the combo counter text */
    private static final Color COMBO_TEXT_COLOR = Color.valueOf("#a81b58");
    /** number of pips used for the combo idle countdown */
    private static final int COMBO_IDLE_PIP_COUNT = 5;
    /** size of one combo idle countdown pip */
    private static final float COMBO_IDLE_PIP_SIZE = 10f;
    /** spacing between combo idle countdown pips */
    private static final float COMBO_IDLE_PIP_SPACING = 6f;
    /** tint used for shield overlays on the health UI */
    private static final Color SHIELD_TINT = new Color(0.18f, 0.55f, 0.95f, 0.9f);
    /** color used for shield stripes */
    private static final Color SHIELD_STRIPE_COLOR = new Color(0.12f, 0.55f, 1f, 0.96f);
    /** spacing between shield stripes in pixels */
    private static final int SHIELD_STRIPE_SPACING = 24;
    /** thickness of shield stripes in source-texture pixels */
    private static final int SHIELD_STRIPE_THICKNESS = 7;
    /** horizontal percentage of the menu texture to trim from each side for the metronome strip */
    private static final float METRONOME_BACKGROUND_SIDE_TRIM_RATIO = 0.35f;
    /** transparent side padding to trim from the metronome border art */
    private static final int METRONOME_BORDER_HORIZONTAL_TRIM = 8;
    /** transparent vertical padding to trim from the metronome border art */
    private static final int METRONOME_BORDER_VERTICAL_TRIM = 7;
    /** vertical padding inside the top UI strip */
    private static final float TOP_UI_PADDING = 10f;
    /** horizontal span reserved for the room timeline */
    private static final float TIMELINE_WIDTH_RATIO = 0.32f;
    /** thickness of the room timeline line */
    private static final float TIMELINE_LINE_THICKNESS = 3f;
    /** radius of a normal room timeline dot */
    private static final float TIMELINE_DOT_RADIUS = 8f;
    /** radius of the current room timeline dot */
    private static final float TIMELINE_CURRENT_DOT_RADIUS = 10f;
    /** color for completed room timeline pieces */
    private static final Color TIMELINE_COMPLETED_COLOR = Color.valueOf("#b84a4a");
    /** outline color for completed room timeline dots */
    private static final Color TIMELINE_COMPLETED_OUTLINE_COLOR = Color.valueOf("#3f3420");
    /** outline width for completed room timeline dots */
    private static final float TIMELINE_COMPLETED_OUTLINE_WIDTH = 2f;
    /** color for future room timeline pieces */
    private static final Color TIMELINE_FUTURE_COLOR = Color.WHITE;
    /** color for the current room timeline dot */
    private static final Color TIMELINE_CURRENT_COLOR = Color.valueOf("#e0c64d");
    /** inner radius of the current room timeline ring */
    private static final float TIMELINE_CURRENT_RING_INNER_RADIUS = 6f;
    /** height of the soft shadow cast upward from the metronome strip */
    private static final float METRONOME_SHADOW_HEIGHT = 72f;
    /** maximum opacity at the top edge of the metronome strip shadow */
    private static final float METRONOME_SHADOW_ALPHA = 0.32f;
    /** number of bands used to fake the upward shadow gradient */
    private static final int METRONOME_SHADOW_STEPS = 8;
    /** enemy hp wait counter */
    private int hpWaitCounter = 0;
    /** enemy hp damage wait counter */
    private int enemyDamageCounter = 100;
    /** enemy hp heart texture */
    private Texture enemyHeart;
    /** combo value seen on the previous frame */
    private int lastComboValue = 0;
    /** remaining frames for the combo pulse animation */
    private int comboPulseFrames = 0;
    /** X-pos of beat indicator 1 */
    private float beatIndicatorPos = (Gdx.graphics.getWidth() / 8f);
    /** X-pos of beat indicator 2 */
    private float beatIndicatorPos2 = (Gdx.graphics.getWidth() / 8f) * 2f;
    /** X-pos of beat indicator 3 */
    private float beatIndicatorPos3 = (Gdx.graphics.getWidth() / 8f) * 3f;
    /** X-pos of beat indicator 4 */
    private float beatIndicatorPos4 = (Gdx.graphics.getWidth() / 8f) * 4f;
    /** X-pos of beat indicator 5 */
    private float beatIndicatorPos5 = ((Gdx.graphics.getWidth()) - (Gdx.graphics.getWidth() / 8f));
    /** X-pos of beat indicator 6 */
    private float beatIndicatorPos6 = ((Gdx.graphics.getWidth()) - ((Gdx.graphics.getWidth() / 8f) * 2f));
    /** X-pos of beat indicator 7 */
    private float beatIndicatorPos7 = ((Gdx.graphics.getWidth()) - ((Gdx.graphics.getWidth() / 8f) * 3f));
    /** X-pos of beat indicator 8 */
    private float beatIndicatorPos8 = ((Gdx.graphics.getWidth()) - ((Gdx.graphics.getWidth() / 8f) * 4f));
    /** music position used to keep beat indicator opacity stable */
    private long beatIndicatorMusicPosition = 0L;

    /** bpm of the currently playing song */
    private static int BPM = 100;
    /** deadzone before the first down beat */
    private long firstBeat;
    /** delay from calibration */
    private long delay;
    /** ui item size */
    private int uiItemSize = BASE_UI_ITEM_SIZE;
    /** controller for detecting and resolving collisions */
    private CollisionController collisionController;
    /** the audio controller */
    private AudioController audioController;
    /** the input controller */
    private InputController input = InputController.getInstance();
    /** directory containing all the assets */
    private AssetDirectory levelAssets;
    private AssetDirectory universalAssets;
    /** Stores the path to the current levels json*/
    private String currentLevel;
    /** Stores the path to the first room of the level*/
    private String firstLevel;
    /** zero-based room index within the current level */
    private int currentRoomIndex = 0;
    /** number of rooms in the current level */
    private int totalRoomsInLevel = 1;
    /** Stores the path to the first room of the level*/
    private ScreenListener screenListener;
    /** Room String*/
    private String temp;

    private boolean finalLevelExitClicked = false;
    private int cutSceneCounter = 0;

    private Texture blackBar;

    //private float pastCamX;

    //private float pastCamY;

    private long timeTook;

    private long bestTime = 0;

    /**
     * This is what gets the request to pause the game. If this is empty, that means that
     * the level doesn't have any tutorials in it. If it is non-empty, that means there is a
     * tutorial somewhere in the room.
     */
    private Queue<Integer> tutorialQueue;

    /**Which tutorial are we in? 0 means normal gameplay and any other value means there is one*/
    private Integer inTutorial = 0;

    public GameScene(AssetDirectory universalAssets, AssetDirectory levelAssets, String currentLevel, String firstLevel, long delay, ScreenListener screenListener, String theme, float startingBeat) {
        this.universalAssets = universalAssets;
        this.levelAssets = levelAssets;
        this.screenListener = screenListener;
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();
        updateUiItemSize();

        // Not sure exactly how this part will be handle.....
        this.currentLevel = currentLevel;
        this.firstLevel = firstLevel;
        JsonValue constants = levelAssets.getEntry(currentLevel, JsonValue.class);


        //from json
        addTextures(constants.get("tilesets"));

        //adding all of the textures!
        backgroundTexture = new Texture[8];

        if(theme.equals("Library")) {
            backgroundTexture[0] = levelAssets.getEntry("Library Background Texture 0", Texture.class);
            backgroundTexture[1] = levelAssets.getEntry("Library Background Texture 1", Texture.class);
            backgroundTexture[2] = levelAssets.getEntry("Library Background Texture 2", Texture.class);
            backgroundTexture[3] = levelAssets.getEntry("Library Background Texture 3", Texture.class);
            backgroundTexture[4] = levelAssets.getEntry("Library Background Texture 4", Texture.class);
            backgroundTexture[5] = levelAssets.getEntry("Library Background Texture 5", Texture.class);
            backgroundTexture[6] = levelAssets.getEntry("Library Background Texture 6", Texture.class);
            backgroundTexture[7] = levelAssets.getEntry("Library Background Texture 7", Texture.class);
        }
        else if(theme.equals("Ski Lodge")) {
            backgroundTexture[0] = levelAssets.getEntry("Ski Lodge Background Texture 0", Texture.class);
            backgroundTexture[1] = levelAssets.getEntry("Ski Lodge Background Texture 1", Texture.class);
            backgroundTexture[2] = levelAssets.getEntry("Ski Lodge Background Texture 2", Texture.class);
            backgroundTexture[3] = levelAssets.getEntry("Ski Lodge Background Texture 3", Texture.class);
            backgroundTexture[4] = levelAssets.getEntry("Ski Lodge Background Texture 4", Texture.class);
            backgroundTexture[5] = levelAssets.getEntry("Ski Lodge Background Texture 5", Texture.class);
            backgroundTexture[6] = levelAssets.getEntry("Ski Lodge Background Texture 6", Texture.class);
            backgroundTexture[7] = levelAssets.getEntry("Ski Lodge Background Texture 7", Texture.class);
        }
        else if(theme.equals("Green House")) {
            backgroundTexture[0] = levelAssets.getEntry("Greenhouse Background Texture 0", Texture.class);
            backgroundTexture[1] = levelAssets.getEntry("Greenhouse Background Texture 1", Texture.class);
            backgroundTexture[2] = levelAssets.getEntry("Greenhouse Background Texture 2", Texture.class);
            backgroundTexture[3] = levelAssets.getEntry("Greenhouse Background Texture 3", Texture.class);
            backgroundTexture[4] = levelAssets.getEntry("Greenhouse Background Texture 4", Texture.class);
            backgroundTexture[5] = levelAssets.getEntry("Greenhouse Background Texture 5", Texture.class);
            backgroundTexture[6] = levelAssets.getEntry("Greenhouse Background Texture 6", Texture.class);
            backgroundTexture[7] = levelAssets.getEntry("Greenhouse Background Texture 7", Texture.class);
        }
        else if(theme.equals("Bathroom")) {
            backgroundTexture[0] = levelAssets.getEntry("Bathhouse Background Texture 0", Texture.class);
            backgroundTexture[1] = levelAssets.getEntry("Bathhouse Background Texture 1", Texture.class);
            backgroundTexture[2] = levelAssets.getEntry("Bathhouse Background Texture 2", Texture.class);
            backgroundTexture[3] = levelAssets.getEntry("Bathhouse Background Texture 3", Texture.class);
            backgroundTexture[4] = levelAssets.getEntry("Bathhouse Background Texture 4", Texture.class);
            backgroundTexture[5] = levelAssets.getEntry("Bathhouse Background Texture 5", Texture.class);
            backgroundTexture[6] = levelAssets.getEntry("Bathhouse Background Texture 6", Texture.class);
            backgroundTexture[7] = levelAssets.getEntry("Bathhouse Background Texture 7", Texture.class);
        }
        else if(theme.equals("Theatre")) {
            backgroundTexture[0] = levelAssets.getEntry("Theatre Background Texture 0", Texture.class);
            backgroundTexture[1] = levelAssets.getEntry("Theatre Background Texture 1", Texture.class);
            backgroundTexture[2] = levelAssets.getEntry("Theatre Background Texture 2", Texture.class);
            backgroundTexture[3] = levelAssets.getEntry("Theatre Background Texture 3", Texture.class);
            backgroundTexture[4] = levelAssets.getEntry("Theatre Background Texture 4", Texture.class);
            backgroundTexture[5] = levelAssets.getEntry("Theatre Background Texture 5", Texture.class);
            backgroundTexture[6] = levelAssets.getEntry("Theatre Background Texture 6", Texture.class);
            backgroundTexture[7] = levelAssets.getEntry("Theatre Background Texture 7", Texture.class);
        }
        else if(theme.equals("Observatory")) {
            backgroundTexture[0] = levelAssets.getEntry("Library Background Texture 0", Texture.class);
            backgroundTexture[1] = levelAssets.getEntry("Library Background Texture 1", Texture.class);
            backgroundTexture[2] = levelAssets.getEntry("Library Background Texture 2", Texture.class);
            backgroundTexture[3] = levelAssets.getEntry("Library Background Texture 3", Texture.class);
            backgroundTexture[4] = levelAssets.getEntry("Library Background Texture 4", Texture.class);
            backgroundTexture[5] = levelAssets.getEntry("Library Background Texture 5", Texture.class);
            backgroundTexture[6] = levelAssets.getEntry("Library Background Texture 6", Texture.class);
            backgroundTexture[7] = levelAssets.getEntry("Library Background Texture 7", Texture.class);
        }

        //what does this do again?
        backgroundDisplayHeight = backgroundTexture[0].getHeight() * 0.75f;
        cameraWorldWidth = CAMERA_TILE_WIDTH * constants.getInt("tilewidth");
        cameraWorldHeight = CAMERA_TILE_HEIGHT * constants.getInt("tilewidth")
            + backgroundDisplayHeight;

        t1 = levelAssets.getEntry("End Cut Scene 1", Texture.class);
        t2 = levelAssets.getEntry("End Cut Scene 2", Texture.class);
        t3 = levelAssets.getEntry("End Cut Scene 3", Texture.class);
        t4 = levelAssets.getEntry("End Cut Scene 4", Texture.class);
        t5 = levelAssets.getEntry("End Cut Scene 5", Texture.class);
        t6 = levelAssets.getEntry("End Cut Scene 6", Texture.class);
        t7 = levelAssets.getEntry("End Cut Scene 7", Texture.class);
        t8 = levelAssets.getEntry("End Cut Scene 8", Texture.class);
        t9 = levelAssets.getEntry("End Cut Scene 9", Texture.class);
        t10 = levelAssets.getEntry("End Cut Scene 10", Texture.class);
        t11 = levelAssets.getEntry("End Cut Scene 11", Texture.class);
        t12 = levelAssets.getEntry("End Cut Scene 12", Texture.class);


        camera = new OrthographicCamera();
        camera.setToOrtho(false, cameraWorldWidth, cameraWorldHeight);
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        uiCamera.update();


        //Harmony uses a local path because she doesn't change between levels.
        playerTexture = universalAssets.getEntry("Harmony", Texture.class);
        metronomeTexture = universalAssets.getEntry("Metronome Center", Texture.class);
        beatTexture = universalAssets.getEntry("Metronome Beat", Texture.class);
        staccatoIndicatorTexture = universalAssets.getEntry("Staccato Metronome Indicator", Texture.class);
        legatoIndicatorTexture = universalAssets.getEntry("Legato Metronome Indicator", Texture.class);
        beeIndicatorTexture = universalAssets.getEntry("Bee Metronome Indicator", Texture.class);
        computeMetronomeBeatTransformations();
        indicatorTexture = universalAssets.getEntry("Indicator", Texture.class);
        obstacleAttackAnimation = levelAssets.getEntry("Obstacle.animation", SpriteSheet.class);
        loadObstacleSteamAnimations();
        beesCleared = 0;
        tutorialBackground = levelAssets.getEntry("TutorialBar", Texture.class);

        //this is for fonts
        displayFont = (BitmapFont) universalAssets.getEntry("dance", BitmapFont.class);
        tutorialFont = (BitmapFont) universalAssets.getEntry("times", BitmapFont.class);
        tutorialGlyphLayout = new GlyphLayout();
        this.musicSheetCounter = new TextLayout();
        this.musicSheetCounter.setFont(this.displayFont);

        this.comboCounter = new TextLayout();
        this.comboCounter.setFont(this.displayFont);
        this.comboCounter.setText("0x");
        this.comboCounter.layout();

        if (player != null) {
            this.musicSheetCounter.setText("0/" + String.valueOf(player.getNumCollectible()));
        }
        this.musicSheetCounter.layout();


        hpTexture = universalAssets.getEntry("Player HP", Texture.class);
        halfhpTexture = universalAssets.getEntry("Player Half HP", Texture.class);
        shieldHpTexture = createShieldTexture(hpTexture);
        shieldHalfHpTexture = createShieldTexture(halfhpTexture);
        collectTexture = universalAssets.getEntry("Glowing Collectible", Texture.class);
        //  dashIndicatorTexture = new Texture("ui/dash_indicator.png");
        //  counterIndicatorTexture = new Texture("ui/counter_indicator.png");
        //  glowingCounterIndicatorTexture = new Texture("ui/glowing_counter.png");
        //  glowingDashIndicatorTexture = new Texture("ui/glowing_dash.png");
        menuTexture = universalAssets.getEntry("Menu Background", Texture.class);
        gameOverTexture = universalAssets.getEntry("Game Over", Texture.class);
        gameOverBackgroundTexture = universalAssets.getEntry("Game Over Background", Texture.class);
        gameOverMainMenuButtonTexture = universalAssets.getEntry("Game Over Main Menu Button", Texture.class);
        gameOverRestartButtonTexture = universalAssets.getEntry("Game Over Restart Button", Texture.class);
        metronomeBackgroundTexture = universalAssets.getEntry("Metronome Background", Texture.class);
        metronomeBorderTexture = universalAssets.getEntry("Metronome Border", Texture.class);
        resumeTexture = universalAssets.getEntry("Resume Button", Texture.class);
        restartTexture = universalAssets.getEntry("Restart Button", Texture.class);
        settingsTexture = universalAssets.getEntry("Settings Button", Texture.class);
        quitTexture = universalAssets.getEntry("Quit Button", Texture.class);
        litResumeTexture = universalAssets.getEntry("Glowing Resume Button", Texture.class);
        litRestartTexture = universalAssets.getEntry("Glowing Restart Button", Texture.class);
        litSettingsTexture = universalAssets.getEntry("Glowing Settings Button", Texture.class);
        litQuitTexture = universalAssets.getEntry("Glowing Quit Button", Texture.class);
        litMainTexture = universalAssets.getEntry("Glowing Main Menu Button", Texture.class);
        mainTexture = universalAssets.getEntry("Main Menu Button", Texture.class);
        levelCompleteBackgroundTexture = universalAssets.getEntry("Paper Background", Texture.class);
        blackBar = universalAssets.getEntry("temp", Texture.class);

        levelComplete = universalAssets.getEntry("Level Complete", Texture.class);
        rankTextures.put("S+", universalAssets.getEntry("Rank S+", Texture.class));
        rankTextures.put("S", universalAssets.getEntry("Rank S", Texture.class));
        rankTextures.put("A", universalAssets.getEntry("Rank A", Texture.class));
        rankTextures.put("B", universalAssets.getEntry("Rank B", Texture.class));
        rankTextures.put("C", universalAssets.getEntry("Rank C", Texture.class));
        rankTextures.put("D", universalAssets.getEntry("Rank D", Texture.class));
        rankTextures.put("F", universalAssets.getEntry("Rank F", Texture.class));
        levelSelectTexture = universalAssets.getEntry("Level Select Button", Texture.class);
        litLevelSelectTexture = universalAssets.getEntry("Glowing Level Select Button", Texture.class);
        nextLevelTexture = universalAssets.getEntry("Next Level Button", Texture.class);
        litNextLevelTexture = universalAssets.getEntry("Glowing Next Level Button", Texture.class);

        earlyFeedback = universalAssets.getEntry("early feedback", Texture.class);
        lateFeedback = universalAssets.getEntry("late feedback", Texture.class);
        perfectFeedback = universalAssets.getEntry("perfect feedback", Texture.class);

       // gameOverTexture = assets.getEntry("Game Over", Texture.class);

        enemyHeart = universalAssets.getEntry("Enemy HP", Texture.class);

        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();
        pauseMenuOverlay = new Texture(pix);
        pix.dispose();
        timelineDotTexture = createCircleTexture(32);

        Pixmap red = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        red.setColor(Color.RED);
        red.fill();
        enemyHP = new Texture(red);
        red.dispose();

        Pixmap green = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        green.setColor(Color.GREEN);
        green.fill();
        remainingEnemyHP = new Texture(green);
        green.dispose();

        //music and audio initialization
        this.delay = delay;
        audioController = new AudioController(levelAssets, "music/Music_Ski-Lodge_Header.wav");
        setLevelMusic();
        audioController.setMusicVolume(1.0f);
        audioController.setLoopingBehavior(false);
        audioController.playMusic();
        if (startingBeat != 0) {
            audioController.setPosition((startingBeat * 1000) / ((float) BPM / 60));
        }

        /**
         * This is what determines if the current room is a tutorial. could probably make this into a json
         * thing, but for now it is hard coded. You can just add more equals to get more rooms.
         */
        initializeTutorial();
        if (currentLevel.equals("level 1 room 1")) {
            tutorialQueue.add(4);
        }
        room = new Room(constants, textures, obstacleAttackAnimation, 0, universalAssets, levelAssets, tutorialQueue, sprites);
        //all null.., using the right width and height.
        activeModels = new ArrayList[room.getWidth()][room.getHeight()];
        for(int i = 0; i < room.getWidth(); i++){
            for(int j = 0; j < room.getHeight(); j++){
                activeModels[i][j] = new ArrayList<>();
            }
        }

        room.placeModels(activeModels);

        //create harmony
        JsonValue harmonyJson = findHarmonyJson(constants.get("layers"));
        player = new Harmony(universalAssets, harmonyJson, 60,
            new Vector2(harmonyJson.getInt("x"),
                room.getHeight()*room.getTileSize() - (harmonyJson.getInt("y"))), 6, room.getTileSize());
        placeHarmony();

        metronome = new Metronome(BPM, firstBeat, delay);
        metronome.resync(audioController.getPosition(), firstBeat);
        controller = new HarmonyController(BPM);
        collisionController = new CollisionController(player, room, BPM);
        enemyControllers = new EnemyController(metronome, room.getEnemies(), BPM, audioController.getSfxQueue());
        computeMetronomeTransformation();
        initializeCamera();
    }


    private JsonValue findHarmonyJson(JsonValue constants ){
        JsonValue enemyJsons = null;
        for (int i = 0; i < constants.size; i++) {
            if (constants.get(i).getString("name").equals("Enemies"))
                enemyJsons = constants.get(i).get("objects");
        }


        for (int i = 0; i < enemyJsons.size; i++) {
            if ((enemyJsons.get(i).getString("name")).equals("Harmony"))
                return enemyJsons.get(i);
        }
        return null;
    }

    /**
     * Updates this scene's room progress within the current level.
     */
    public void setRoomProgress(int currentRoomIndex, int totalRoomsInLevel) {
        this.totalRoomsInLevel = Math.max(1, totalRoomsInLevel);
        this.currentRoomIndex = Math.max(0, Math.min(currentRoomIndex, this.totalRoomsInLevel - 1));
    }

    /**
     * Creates a filled white circle texture for simple UI markers.
     */
    private Texture createCircleTexture(int size) {
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.CLEAR);
        pixmap.fill();
        pixmap.setColor(Color.WHITE);
        pixmap.fillCircle(size / 2, size / 2, size / 2);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }


    private JsonValue findExitJson(JsonValue constants) {
        JsonValue layers = constants.get("layers");
        for (int i = 0; i < layers.size; i++) {
            if (layers.get(i).getString("name").equals("Exit")) {
                return layers.get(i);
            }
        }
        return null;
    }


    /** Main game update loop
     * This method gets the position in the song first. Then it updates all entities in the room, resolves collisions, plays sound effects, and updates references
     * @param delta The time in seconds since the last render
     */
    public void update(float delta) {
        if (!player.getAlive())
            return;
        if (!pauseMenuToggle && !levelCompleteToggle) {
            if (inTutorial == 0) {
                //update audio controller
                long musicPosition = (long) audioController.getPosition();


                room.update(musicPosition, metronome.getBeatDuration(), player, audioController.getSfxQueue());
                metronome.update(musicPosition);
                //feedback is for giving the player feedback when they get stunned
                feedback = player.update(controller, metronome, musicPosition, room);
                if (!feedback.isEmpty()) {
                    recentFeedback = feedback;
                    feedbackTimer = feedbackDuration;
                }
                computeMetronomeTransformation();

                updateMetronomeBeatPositions(musicPosition);
                enemyControllers.update(musicPosition, room, player);
                collisionController.update(musicPosition);
                player.updateComboIdleTimeout(metronome);

                //reset and update references.
                room.resetModels(activeModels);
                placeHarmony();
                room.placeModels(activeModels);
                audioController.update(temp);

                updateCamera();
            } else {
                if(inTutorial == 1){
                    drawTutorial1 = true;
                }
                if(inTutorial == 2){
                    drawTutorial2 = true;
                }
                if(inTutorial == 3){
                    drawTutorial3 = true;
                }
                if(inTutorial == 4){
                    drawTutorial4 = true;
                }
                long musicPosition = (long) audioController.getPosition();
                room.update(musicPosition, metronome.getBeatDuration(), player, audioController.getSfxQueue());
                metronome.update(musicPosition);
                //feedback is for giving the player feedback when they get stunned
                feedback = player.update(controller, metronome, musicPosition, room);
                if (!feedback.isEmpty()) {
                    recentFeedback = feedback;
                    feedbackTimer = feedbackDuration;
                }
                computeMetronomeTransformation();

                updateMetronomeBeatPositions(musicPosition);
                enemyControllers.update(musicPosition, room, player);
                collisionController.update(musicPosition);
                player.updateComboIdleTimeout(metronome);

                //reset and update references.
                room.resetModels(activeModels);
                placeHarmony();
                room.placeModels(activeModels);
                audioController.update(temp);
                if (inTutorial != 4) {
                    player.freezeHarmony(true);
                    player.setInvincible(true);
                }
            }
            //handling input feedback
            if (feedbackTimer > 0) {
                feedbackTimer -= delta;
                if (feedbackTimer < 0) {
                    feedbackTimer = 0;
                    recentFeedback = "";
                }
            }
        }
        processTutorialUpdate();
//            //TODO: currently here to continuously loop the music body
            String currentMusicSource = audioController.getMusicSource().getFile().toString();
            String currentMusicSubstring = currentMusicSource.substring(currentMusicSource.length() - 8);
            if (currentMusicSubstring.equals("Body.wav")) {
                audioController.setLoopingBehavior(true);
            }
    }

    /**
     * Looks at the cue, if it exisit, and stop the game if there is an incoming tutorial.
     * You can press Q at the moment to stop continue gameplay.
     */

    private void processTutorialUpdate() {
        if (tutorialQueue != null && tutorialQueue.peek() != null && inTutorial == 0) {
            inTutorial = tutorialQueue.poll();
        }
        if (inTutorial != 0) {
            if (input.didCounter() && player.CanCounter() && inTutorial == 1) {
                inTutorial = 0;
                drawTutorial1 = false;
                player.freezeHarmony(false);
                player.setInvincible(false);
            }
            if(player.getState() == actionState.DASHING && inTutorial == 2){
                inTutorial = 0;
                drawTutorial2 = false;
                player.freezeHarmony(false);
                player.setInvincible(false);
            }
            if(inTutorial == 3){
                if(((input.didDash() || Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT) && player.CanDash()) || input.didCounter() || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) && player.CanCounter()) {
                    beesCleared+= 1;
                }
                if(room.weCanFixThisLaterTrust()){
                     beesCleared = 0;
                     room.poorCodeTool(false);
                }
                if(beesCleared == 4){
                    drawTutorial3 = false;
                    room.clearTutorial();
                    inTutorial = 0;
                    player.freezeHarmony(false);
                    player.setInvincible(false);
                }
            }
            if (inTutorial == 4 && player.getState() == actionState.WALKING) {
                inTutorial = 0;
                drawTutorial4 = false;
            }
        }
    }

    /**
     * Advances the beat indicators while preserving their spacing after focus/resize events.
     */
    private void updateMetronomeBeatPositions(long musicPosition) {
        if (width <= 0 || height <= 0) {
            return;
        }

        beatIndicatorMusicPosition = musicPosition;
        float centerX = width / 2f;
        long beatDuration = Math.max(1L, Math.round(metronome.getBeatDuration()));
        float beatPhase = Math.floorMod(musicPosition - firstBeat, beatDuration) / (float) beatDuration;
        beatIndicatorPos = getLeftBeatIndicatorPosition(beatPhase, 0, centerX);
        beatIndicatorPos2 = getLeftBeatIndicatorPosition(beatPhase, 1, centerX);
        beatIndicatorPos3 = getLeftBeatIndicatorPosition(beatPhase, 2, centerX);
        beatIndicatorPos4 = getLeftBeatIndicatorPosition(beatPhase, 3, centerX);

        beatIndicatorPos5 = getRightBeatIndicatorPosition(beatPhase, 0, centerX);
        beatIndicatorPos6 = getRightBeatIndicatorPosition(beatPhase, 1, centerX);
        beatIndicatorPos7 = getRightBeatIndicatorPosition(beatPhase, 2, centerX);
        beatIndicatorPos8 = getRightBeatIndicatorPosition(beatPhase, 3, centerX);

        computeMetronomeBeatTransformations();
    }

    /**
     * Returns a left-side beat indicator position from the current song beat phase.
     */
    private float getLeftBeatIndicatorPosition(float beatPhase, int slot, float centerX) {
        float travelDistance = centerX - BEAT_INDICATOR_EDGE_PADDING;
        if (travelDistance <= 0f) {
            return BEAT_INDICATOR_EDGE_PADDING;
        }

        return BEAT_INDICATOR_EDGE_PADDING + travelDistance * getBeatIndicatorProgress(beatPhase, slot);
    }

    /**
     * Returns a right-side beat indicator position from the current song beat phase.
     */
    private float getRightBeatIndicatorPosition(float beatPhase, int slot, float centerX) {
        float startX = width - BEAT_INDICATOR_EDGE_PADDING;
        float travelDistance = startX - centerX;
        if (travelDistance <= 0f) {
            return startX;
        }

        return startX - travelDistance * getBeatIndicatorProgress(beatPhase, slot);
    }

    /**
     * Returns progress from edge to center for one of the four visible beats.
     */
    private float getBeatIndicatorProgress(float beatPhase, int slot) {
        float progress = (slot + 1 + beatPhase) / 4f;
        if (progress > 1f) {
            progress -= 1f;
        }
        return progress;
    }


    /**
     * Places Harmony
     */
    private void placeHarmony() {
        activeModels[room.screenToBoard(player.getX())][room.screenToBoard(player.getY())].add(player);
    }


    /**
     * Advances to the next room.
     * Occurs once Harmony reaches a goal tile.
     */
    public void goToNewRoom(String currentLevel){
        textures.clear();
        JsonValue newLevel = levelAssets.getEntry(currentLevel, JsonValue.class);
        this.currentLevel = currentLevel;
        initializeTutorial();
        if (currentLevel.equals("level 1 room 1")) {
            tutorialQueue.add(4);
        }
        addTextures(newLevel.get("tilesets"));
        loadNewRoom(newLevel);
        JsonValue harmonyValues = findHarmonyJson(newLevel.get("layers"));
        //TODO redo this later and in a better way
        player.setX(room.boardToScreen(room.screenToBoard(harmonyValues.getInt("x")))- room.getTileSize()/2);
        player.setY(room.boardToScreen(room.screenToBoard( room.boardToScreen(room.getHeight()) - harmonyValues.getInt("y"))) - room.getTileSize()/2);
        player.setNumCollectible(0);
        player.resetOrientation(harmonyValues);
        player.setState(Harmony.actionState.IDLE);
        player.setPast(new Vector2(player.getX(), player.getY()));
        collisionController = new CollisionController(player, room, BPM);
        initializeCamera();
    }




//    /**
//     * Resets the level.
//     * This restarts the song, schedules the metronome again, and place Harmony in with full health.
//     */
//    public void restart() {
//        //currentLevel = firstLevel;
//        JsonValue constants = assets.getEntry(currentLevel, JsonValue.class);
//        textures.clear();
//        addTextures(constants.get("tilesets"));
//        audioController.stopMusic();
//        audioController.stopSoundEffects();
//        //conductor.play();
//        metronome = new Metronome(BPM, firstBeat, delay);
//        loadNewRoom(constants);
//        JsonValue harmonyJson = findHarmonyJson(constants.get("layers"));
//        player = new Harmony(assets, harmonyJson, 60,
//            new Vector2(harmonyJson.getInt("x"),
//                room.getHeight()*room.getTileSize() - (harmonyJson.getInt("y"))), 5, room.getTileSize());
//        player.resetOrientation(harmonyJson);
//
//
//        collisionController = new CollisionController(player, room);
//    }

    private String getCurrentLevel(){ return currentLevel;}


    /**
     * Sets up the new room.
     * @param newRoom json file of the new room
     */
    private void loadNewRoom (JsonValue newRoom) {
        audioController.stopSoundEffects();

        room = new Room(newRoom, textures, obstacleAttackAnimation,
            metronome.getClosestBeat((long) audioController.getPosition()), universalAssets, levelAssets, tutorialQueue, sprites);

        //TODO: maybe abstract this, this entire thing gets called twice.
        activeModels = new ArrayList[room.getWidth()][room.getHeight()];
        for(int i = 0; i < room.getWidth(); i++){
            for(int j = 0; j < room.getHeight(); j++){
                activeModels[i][j] = new ArrayList<>();
            }
        }

        room.placeModels(activeModels);

        enemyControllers = new EnemyController(metronome, room.getEnemies(), BPM, audioController.getSfxQueue());
    }

    private void initializeTutorial(){
        try {
            JsonValue temp = levelAssets.getEntry(currentLevel, JsonValue.class).get("properties");
            for (int i = 0; i < temp.size; i++) {
                if (temp.get(i).getString("name").equals("isTutorial")) {
                    if (temp.get(i).getBoolean("value")) {
                        tutorialQueue = new LinkedList<>();
                    } else {
                        tutorialQueue = null;
                    }
                }
            }
        } catch (Exception e) {
            tutorialQueue = null;
        }
    }

    private void initializeCamera(){
        float halfWidth = camera.viewportWidth / 2f;
        float halfHeight = camera.viewportHeight / 2f;
        float roomWidth = room.getWidth() * room.getTileSize();
        float roomHeight = room.getHeight() * room.getTileSize() + backgroundDisplayHeight;

        float camX = Math.max(halfWidth, Math.min(player.getX(), roomWidth - halfWidth));
        float camY = Math.max(halfHeight, Math.min(player.getY(), roomHeight - halfHeight));

        camera.position.set(camX, camY, 0);
        camera.update();
    }



    private void addTextures(JsonValue tileSet){
        JsonValue currentSet;
        JsonValue currentTile;
        int firstIdOffset;
        for (int i = 0; i < tileSet.size; i++) {
            currentSet = tileSet.get(i);
            firstIdOffset = currentSet.getInt("firstgid");
            for (int j = 0; j < currentSet.getInt("tilecount"); j++){
                currentTile = currentSet.get("tiles").get(j);
                try {
                    String path = findEntryKey(currentTile.getString("image"));
                    textures.put(firstIdOffset + currentTile.getInt("id")
                        , levelAssets.getEntry(path, Texture.class));
                    sprites.put(firstIdOffset + currentTile.getInt("id"), path);
                } catch (Exception ignored) {
                }
            }
        }

    }

    private String findEntryKey(String path) {
        int temp = path.length() - 4;
        for (int i = temp; i > 0; i--) {
            if (path.charAt(i) == '/') {
                return path.substring(i + 1, temp);
            }
        }
        return null;
    }

    private void loadObstacleSteamAnimations() {
        int[] steamIds = {STEAM_CENTER, 18, 24, 26, 32, 11, 17, 19, 23, 27, 31, 33, 39,
            4, 10, 12, 16, 20, 22, 28, 30, 34, 38, 40, 46,
            3, 5, 9, 13, 15, 21, 29, 35, 37, 41, 45, 47};
        for (int id : steamIds) {
            obstacleSteamAnimations.put(id,
                levelAssets.getEntry(String.format("steam%02d.animation", id), SpriteSheet.class));
        }
    }

    private void drawObstacleSteam(SpriteBatch batch) {
        for (Obstacle obstacle : room.getObstacles()) {
            int phase = obstacle.getActiveSteamPhase();
            if (phase == 0) {
                continue;
            }
            if (obstacle.isLine()) {
                drawLineSteamPatching(batch, obstacle);
                continue;
            }
            if (!obstacle.isCloud()) {
                continue;
            }
            drawCloudSteam(batch, obstacle, phase);
        }
    }

    private void drawCloudSteam(SpriteBatch batch, Obstacle obstacle, int phase) {
        float progress = obstacle.getSteamPhaseProgress();
        int frame = Math.min(STEAM_HOLD_FRAME, Math.round(progress * STEAM_EMPTY_FRAME));
        int tier1Frame = getTier1SteamFrame(progress);
        if (phase <= 2) {
            drawSteamTile(batch, obstacle, STEAM_CENTER,
                phase == 1 ? skipSteamFrame(tier1Frame, STEAM_CENTER_SKIP_FRAME)
                    : STEAM_HOLD_FRAME);
        }
        if (phase == 1) {
            drawSteamTiles(batch, obstacle, STEAM_TIER_1,
                skipSteamFrame(tier1Frame, STEAM_TIER_1_SKIP_FRAME));
            int tier2LeadFrame = getSteamLeadFrame(progress, STEAM_TIER_2_LEAD_FRAME);
            if (tier2LeadFrame >= 0) {
                drawSteamTiles(batch, obstacle, STEAM_TIER_2, tier2LeadFrame);
            }
        } else if (phase == 2) {
            drawSteamTiles(batch, obstacle, STEAM_TIER_1, STEAM_HOLD_FRAME - 1);
            drawSteamTiles(batch, obstacle, STEAM_TIER_2, getTier2SteamFrame(progress));
            int tier3LeadFrame = getSteamLeadFrame(progress, STEAM_TIER_3_LEAD_FRAME);
            if (tier3LeadFrame >= 0) {
                drawSteamTiles(batch, obstacle, STEAM_TIER_3, tier3LeadFrame);
                drawSteamTiles(batch, obstacle, STEAM_TIER_3_OVERFLOW, tier3LeadFrame);
            }
        } else if (phase == 3) {
            float tier2Alpha = 1f - progress;
            drawSteamTiles(batch, obstacle, STEAM_TIER_2, STEAM_HOLD_FRAME, tier2Alpha);
            int tier3Frame = Math.min(STEAM_HOLD_FRAME, STEAM_TIER_3_LEAD_FRAME + frame);
            float alpha = getSteamFadeAlpha(phase, progress);
            drawSteamTiles(batch, obstacle, STEAM_TIER_3, tier3Frame, alpha);
            drawSteamTiles(batch, obstacle, STEAM_TIER_3_OVERFLOW, tier3Frame, alpha);
        } else {
            float alpha = getSteamFadeAlpha(phase, progress);
            drawSteamTiles(batch, obstacle, STEAM_TIER_3, STEAM_HOLD_FRAME, alpha);
            drawSteamTiles(batch, obstacle, STEAM_TIER_3_OVERFLOW, STEAM_HOLD_FRAME, alpha);
        }
    }

    private void drawLineSteamPatching(SpriteBatch batch, Obstacle obstacle){
        int[] steamIds = getLineSteamIds(obstacle);
        //sanity check
        if (steamIds == null) {
            return;
        }
        int steam = obstacle.getSteamFrame();
        drawSteamTile(batch, obstacle, STEAM_CENTER, Math.min(steam, 4));
        if(steam >= 4 && steam <= 6){
            steam = 7;
        }
        drawSteamTile(batch, obstacle, steamIds[0], Math.min(steam, 11));
        if(steam >= 11 && steam <= 14){
            steam = 15;
        }
        drawSteamTile(batch, obstacle, steamIds[1], Math.min(steam, 19));
        if(steam >= 20 && steam <= 24){
            steam = 25;
        }
        drawSteamTile(batch, obstacle, steamIds[2], Math.min(steam, 25));
    }

    private void drawLineSteam(SpriteBatch batch, Obstacle obstacle, int phase) {
        int[] steamIds = getLineSteamIds(obstacle);
        if (steamIds == null) {
            return;
        }
        float progress = obstacle.getSteamPhaseProgress();
        int frame = Math.min(STEAM_HOLD_FRAME, Math.round(progress * STEAM_EMPTY_FRAME));
        int tier1Frame = getTier1SteamFrame(progress);
        if (phase <= 2) {
            drawSteamTile(batch, obstacle, STEAM_CENTER,
                phase == 1 ? skipSteamFrame(tier1Frame, STEAM_CENTER_SKIP_FRAME)
                    : STEAM_HOLD_FRAME);
        }
        if (phase == 1) {
            drawSteamTile(batch, obstacle, steamIds[0],
                skipSteamFrame(tier1Frame, STEAM_TIER_1_SKIP_FRAME));
            int tier2LeadFrame = getSteamLeadFrame(progress, STEAM_TIER_2_LEAD_FRAME);
            if (tier2LeadFrame >= 0) {
                drawSteamTile(batch, obstacle, steamIds[1], tier2LeadFrame);
            }
        } else if (phase == 2) {
            drawSteamTile(batch, obstacle, steamIds[0], STEAM_HOLD_FRAME - 1);
            drawSteamTile(batch, obstacle, steamIds[1], getTier2SteamFrame(progress));
            int tier3LeadFrame = getSteamLeadFrame(progress, STEAM_TIER_3_LEAD_FRAME);
            if (tier3LeadFrame >= 0) {
                drawSteamTile(batch, obstacle, steamIds[2], tier3LeadFrame);
            }
        } else if (phase == 3) {
            drawSteamTile(batch, obstacle, steamIds[1], STEAM_HOLD_FRAME);
            int tier3Frame = Math.min(STEAM_HOLD_FRAME, STEAM_TIER_3_LEAD_FRAME + frame);
            drawSteamTile(batch, obstacle, steamIds[2], tier3Frame);
        } else {
            drawSteamTile(batch, obstacle, steamIds[2], STEAM_HOLD_FRAME,
                1f - progress);
        }
    }

    private int getTier1SteamFrame(float progress) {
        return Math.min(STEAM_HOLD_FRAME,
            Math.round(progress * STEAM_EMPTY_FRAME * STEAM_TIER_1_SPEED));
    }

    private int getTier2SteamFrame(float progress) {
        return Math.min(STEAM_HOLD_FRAME, STEAM_TIER_2_LEAD_FRAME
            + Math.round(progress * STEAM_EMPTY_FRAME * STEAM_TIER_2_SPEED));
    }


    //get the list of tile ids for a line obstacle's steam tiles are.
    private int[] getLineSteamIds(Obstacle obstacle) {
        if (obstacle.getAngle() == 0f) {
            return STEAM_LINE_RIGHT;
        } else if (obstacle.getAngle() == 90f) {
            return STEAM_LINE_UP;
        } else if (obstacle.getAngle() == 180f) {
            return STEAM_LINE_LEFT;
        } else if (obstacle.getAngle() == 270f) {
            return STEAM_LINE_DOWN;
        }
        return null;
    }

    private int skipSteamFrame(int frame, int skipFrame) {
        return frame == skipFrame ? frame + 1 : frame;
    }

    private int getSteamLeadFrame(float phaseProgress, int leadFrame) {
        float leadStart = 1f - leadFrame / (float) STEAM_EMPTY_FRAME;
        if (phaseProgress < leadStart) {
            return -1;
        }
        return Math.min(leadFrame,
            Math.round((phaseProgress - leadStart) * STEAM_EMPTY_FRAME));
    }

    private float getSteamFadeAlpha(int phase, float phaseProgress) {
        float fadeProgress = ((phase - 3) + phaseProgress) / 2f;
        return Math.max(0f, 1f - fadeProgress);
    }

    private void drawSteamTiles(SpriteBatch batch, Obstacle obstacle, int[] steamIds, int frame) {
        drawSteamTiles(batch, obstacle, steamIds, frame, 1f);
    }

    private void drawSteamTiles(SpriteBatch batch, Obstacle obstacle, int[] steamIds, int frame,
        float alpha) {
        for (int id : steamIds) {
            drawSteamTile(batch, obstacle, id, frame, alpha);
        }
    }

    private void drawSteamTile(SpriteBatch batch, Obstacle obstacle, int steamId, int frame) {
        drawSteamTile(batch, obstacle, steamId, frame, 1f);
    }

    private void drawSteamTile(SpriteBatch batch, Obstacle obstacle, int steamId, int frame,
        float alpha) {
        SpriteSheet sheet = obstacleSteamAnimations.get(steamId);
        int centerX = room.screenToBoard(obstacle.getX());
        int centerY = room.screenToBoard(obstacle.getY());
        int x = centerX + (steamId - 1) % 7 - 3;
        int y = centerY + 3 - (steamId - 1) / 7;
        if (sheet == null || !room.inBounds(x, y)) {
            return;
        }
        Room.Tile tile = room.getTile(x, y);
        if (tile != null && tile.isWall()) {
            return;
        }
        batch.setColor(1f, 1f, 1f, alpha);
        sheet.setFrame(frame);
        batch.draw(sheet, room.getDrawingPos(x), room.getDrawingPos(y),
            room.getTileSize(), room.getTileSize());
        batch.setColor(Color.WHITE);
    }


    /**
     * Drawing pass
     * @param batch sprite batch reference
     */
    public void draw(SpriteBatch batch) {
        ScreenUtils.clear(Color.BLACK);
        float metronomeUiHeight = getMetronomeUiHeight();
        float hpUiHeight = getHPUiHeight();
        Gdx.gl.glViewport(0, (int)metronomeUiHeight, width, Math.max(1, (int)(height - metronomeUiHeight - hpUiHeight)));
        batch.begin(camera);
        //background and tiles
        room.draw(batch, backgroundTexture, camera.viewportWidth, backgroundDisplayHeight - getHPUiHeight(), camera.position.x);
        drawObstacleSteam(batch);

        if (player.getAlive() && !finalLevelExitClicked) {
            drawActiveObjects(batch);
            for (int j = room.getHeight() - 1; j >= 0; j--) {
                for (int i = room.getWidth() - 1; i >= 0; i--) {
                    ArrayList<Character> objectsOnTile = activeModels[i][j];
                    Collections.sort(objectsOnTile, new DrawPriority());
                    for (Character c : objectsOnTile) {
                        if (c != null) {
                            if (c instanceof Enemy) {
                                Enemy e = (Enemy) c;
                                if((e.getCounter(room, player) && player.getCounterInput() && !e.dontDrain())) {
                                    hpWaitCounter = 100;
                                    enemyDamageCounter = 0;
                                    e.setShowHpBar(true);
                                }
                                if (hpWaitCounter > 0 && e.getShowHpBar()) {
                                    batch.draw(enemyHP,
                                        e.getX() - (float) room.getTileSize() / 2,
                                        e.getY() - 0.5f * room.getTileSize(),
                                        room.getTileSize(),
                                        10);
                                    batch.draw(remainingEnemyHP,
                                        e.getX() - (float) room.getTileSize() / 2,
                                        e.getY() - 0.5f * room.getTileSize(),
                                        room.getTileSize() * e.getHP() / e.getMaxHP(),
                                        10);
                                    displayFont.getData().setScale(0.55f);
                                    for (int r = 1; r < e.getMaxHP(); r++) {
                                        batch.draw(blackBar,
                                            e.getX() - (float) room.getTileSize() / 2 + ( (float) (r / e.getMaxHP()) * room.getTileSize()),
                                            e.getY() - 0.5f * room.getTileSize(), 5,
                                            10);
                                        float remainingWidth = room.getTileSize() * e.getHP() / e.getMaxHP();
                                        if (remainingWidth > 0f) {
                                            batch.draw(remainingEnemyHP,
                                                e.getX() - room.getTileSize() / 2,
                                                e.getY() - 0.5f * room.getTileSize(),
                                                remainingWidth,
                                                10);
                                        }
                                        displayFont.getData().setScale(0.55f);
//                                        for (int r = 1; r < e.getMaxHP(); r++) {
//                                            batch.draw(blackBar,
//                                                e.getX() - room.getTileSize() / 2 + ( (float) (r / e.getMaxHP()) * room.getTileSize()),
//                                                e.getY() - 0.5f * room.getTileSize(), 5,
//                                                10);
//                                        }

                                        displayFont.getData().setScale(1f);

                                        if(enemyDamageCounter < 100) {
                                           // batch.setColor(1f,0f,0f,(float)enemyDamageCounter/100f);
                                            batch.setColor(Color.RED);
                                            batch.drawText("-" + (int)collisionController.hpFunction(
                                                e.getCounterPrecision(audioController.getPosition()))*10, displayFont,
                                                e.getX() * 1.1f, e.getY() + enemyDamageCounter);
                                            batch.setColor(Color.WHITE);
                                            enemyDamageCounter++;
                                        }
                                    }
                                    hpWaitCounter--;
                                    if(hpWaitCounter == 0){
                                        e.setShowHpBar(false);
                                    }
                                }
                            }
                            else if(c instanceof Harmony) {
                                if (player.CanDash() || player.CanCounter()){
                                    batch.draw(indicatorTexture, room.getDrawingPos(i) + room.getTileSize() * 0.8f,
                                        room.getDrawingPos(j) + room.getTileSize() * 1.8f, room.getTileSize() * 0.4f,
                                        room.getTileSize() * 0.4f);
                                }
                            }
                        }
                    }
                }
            }
        }
        batch.end();

        Gdx.gl.glViewport(0, 0, width, height);
        batch.begin(uiCamera);
        if (!finalLevelExitClicked) {
            drawTopUiBackground(batch);
            drawMetronomeBackground(batch);
            drawMetronomeBorder(batch);
            drawMetronomeShadow(batch);
            drawInputFeedback(batch);
            //health bar

            drawPlayerHealth(batch);


            //collectible ui
            drawPlayerCollectibles(batch);

            // drawCounterAttack(batch);
            // drawDash(batch);
            drawTimeline(batch);

            drawPlayerCombo(batch);
        }
        //TODO: remove if not necesarry
        drawDebugBeats(batch);


        if (!player.getAlive()) {
            gameOverMenuToggle = true;
        }
        if(input.didEscape()) {
            pauseMenuToggle = !pauseMenuToggle;
        }
        if (!finalLevelExitClicked) {
            drawMetronome(batch);
        }
        if(drawTutorial1){
            drawTutorial1(batch);
        }
        if(drawTutorial2){
            drawTutorial2(batch);
        }
        if(drawTutorial3){
            drawTutorial3(batch);
        }
        if (drawTutorial4){
            drawTutorial4(batch);
        }
        if (pauseMenuToggle){
            audioController.pauseMusic();
            audioController.pauseSoundEffects();
            batch.setColor(0f,0f,0f, 0.6f);
            batch.draw(pauseMenuOverlay, 0f, 0f, width, height);
            batch.setColor(1f,1f,1f,1f);
            drawPauseMenu(batch);
        } else if (gameOverMenuToggle) {
            audioController.pauseMusic();
            audioController.pauseSoundEffects();
            batch.setColor(0f,0f,0f, 0.9f);
            batch.draw(pauseMenuOverlay, 0f, 0f, width, height);
            batch.setColor(1f,1f,1f,1f);
            drawGameOver(batch);
        }
        else if(levelCompleteToggle) {
            audioController.pauseMusic();
            audioController.pauseSoundEffects();
            batch.setColor(0f,0f,0f, 0.6f);
            batch.draw(pauseMenuOverlay, 0f, 0f, width, height);
            batch.setColor(1f,1f,1f,1f);
            drawLevelCompleteMenu(batch);
        } else {
            audioController.playMusic();
            audioController.resumeSoundEffects();
        }

        if(finalLevelExitClicked) {
            ScreenUtils.clear(Color.BLACK);
            audioController.pauseMusic();
            audioController.pauseSoundEffects();
            if(cutSceneCounter < 20) {
                batch.draw(t1, 0, 0, width, height);
            }
            else if (cutSceneCounter < 40) {
                batch.draw(t2, 0, 0, width, height);
            }
            else if (cutSceneCounter < 60) {
                batch.draw(t3, 0, 0, width, height);

            }
            else if (cutSceneCounter < 80) {
                batch.draw(t4, 0, 0, width, height);

            }
            else if (cutSceneCounter < 100) {
                batch.draw(t5, 0, 0, width, height);

            }
            else if (cutSceneCounter < 120) {
                batch.draw(t6, 0, 0, width, height);

            }
            else if (cutSceneCounter < 140) {
                batch.draw(t7, 0, 0, width, height);

            }
            else if (cutSceneCounter < 160) {
                batch.draw(t8, 0, 0, width, height);

            }
            else if (cutSceneCounter < 180) {
                batch.draw(t9, 0, 0, width, height);

            }
            else if (cutSceneCounter < 200) {
                batch.draw(t10, 0, 0, width, height);

            }
            else if (cutSceneCounter < 220) {
                batch.draw(t11, 0, 0, width, height);
            }
            else if(cutSceneCounter < 240) {
                batch.setColor(1f,1f, 1f, 1f - Math.abs((cutSceneCounter - 240)/100f));
                batch.draw(t12, 0, 0, width, height);
                batch.setColor(1f,1f,1f,1f);
            }
            else {
                screenListener.exitScreen(this, 2);
            }
            cutSceneCounter++;
        }

        batch.end();
    }

    //debug method --> maybe someone turn this into a toggleable thing that draws the beat number
    private void drawDebugBeats(SpriteBatch batch){
        String currentBeatStr = "Beat #: "+metronome.getLastBeat()/metronome.getBeatDuration();
        displayFont.setColor(Color.WHITE);
        batch.drawText(currentBeatStr, displayFont, Gdx.graphics.getWidth()/2, getMetronomeUiHeight());
    }

    private void drawTutorial4(SpriteBatch batch) {
        float scale = getUiScale();
        drawTutorialText(
            batch,
            "Move to the beat, collect all the music sheets, then go to the exit tile.",
            700*scale,
            .5f );
    }

    private void drawTutorialText(SpriteBatch batch, String text, float stripY, float alpha) {
        float scale = getUiScale();
        float stripX = 0f;
        float stripWidth = width;
        float stripHeight = TUTORIAL_STRIP_HEIGHT * scale*2;

        batch.setColor(1, 1, 1, 0.9f);
        batch.draw(tutorialBackground, stripX, stripY, stripWidth, stripHeight);

        tutorialFont.getData().setScale(TUTORIAL_FONT_SCALE * scale*1.5f);
        tutorialFont.setColor(Color.BLACK);
        tutorialGlyphLayout.setText(tutorialFont, text);

        float textX = stripX + (stripWidth - tutorialGlyphLayout.width) / 2f;
        float textY = stripY + (stripHeight + tutorialGlyphLayout.height) / 2f
            + tutorialFont.getDescent() / 2f + TUTORIAL_TEXT_Y_OFFSET * scale;
        batch.setColor(Color.BLACK);

        batch.drawText(text, tutorialFont, textX, textY);

        tutorialFont.setColor(Color.WHITE);
        tutorialFont.getData().setScale(1f);
        batch.setColor(Color.WHITE);
    }

    private void drawTutorial3(SpriteBatch batch) {
        float scale = getUiScale();
        drawTutorialText(batch,
            "Swarms surround the player and play a rhythm; copy it as the wood blocks play.",
            700 * scale,
            1f);
    }

    private void drawTutorial2(SpriteBatch batch) {
        float scale = getUiScale();
        drawTutorialText(batch,
            "Heaters can't be parried; press Z at the bell to dash pass the pits.",
            player.getY() * scale,
            .5f);
    }


    private void drawTutorial1(SpriteBatch batch) {
        float scale = getUiScale();
        drawTutorialText(batch,
            "Books attack via audio cues; parry them by pressing X at the crash of the cymbal.",
            (player.getY() + 275) * scale,
            .5f);
    }

    /**
     * helper function; recomputes metronome beats over time.
     */
    private void computeMetronomeBeatTransformations() {
        beatTransformation = computeMetronomeBeatTransformation(beatIndicatorPos);
        beatTransformation2 = computeMetronomeBeatTransformation(beatIndicatorPos2);
        beatTransformation3 = computeMetronomeBeatTransformation(beatIndicatorPos3);
        beatTransformation4 = computeMetronomeBeatTransformation(beatIndicatorPos4);
        beatTransformation5 = computeMetronomeBeatTransformation(beatIndicatorPos5);
        beatTransformation6 = computeMetronomeBeatTransformation(beatIndicatorPos6);
        beatTransformation7 = computeMetronomeBeatTransformation(beatIndicatorPos7);
        beatTransformation8 = computeMetronomeBeatTransformation(beatIndicatorPos8);
    }

    /**
     * Computes a beat indicator transform centered on the given screen x-coordinate.
     */
    private Affine2 computeMetronomeBeatTransformation(float x) {
        float scale = getUiScale();
        return SpriteBatch.computeTransform(beatTexture.getWidth() / 2f, beatTexture.getHeight() / 2f,
            x, getMetronomeUiHeight() / 2f, 0,
            BEAT_INDICATOR_SCALE * scale, BEAT_INDICATOR_SCALE * scale);
    }

    /**
     * helper function; recomputes transformation to center the metronome.
     */
    private void computeMetronomeTransformation() {
        float screenWidth = Gdx.graphics.getWidth();
        float metronomeY = getMetronomeUiHeight() / 2f;

        if (player == null) {
            return;
        }

        if (player.getCanMove()) {
            float scale = getUiScale();
            metronomeTransformation = SpriteBatch.computeTransform(
                metronomeTexture.getWidth() / 2f,
                metronomeTexture.getHeight() / 2f,
                screenWidth / 2f,
                metronomeY,
                0,
                METRONOME_ACTIVE_SCALE * scale,
                METRONOME_ACTIVE_SCALE * scale);
        } else {
            float scale = getUiScale();
            metronomeTransformation = SpriteBatch.computeTransform(
                metronomeTexture.getWidth() / 2f,
                metronomeTexture.getHeight() / 2f,
                screenWidth / 2f,
                metronomeY,
                0,
                METRONOME_INACTIVE_SCALE * scale,
                METRONOME_INACTIVE_SCALE * scale);
        }
    }

    /**
     * Returns the scale used to keep the UI proportional to the design resolution.
     */
    private float getUiScale() {
        return Math.min(width / DESIGN_WIDTH, height / DESIGN_HEIGHT);
    }

    /**
     * Updates the top UI icon size for the current window.
     */
    private void updateUiItemSize() {
        uiItemSize = Math.round(BASE_UI_ITEM_SIZE * getUiScale());
    }

    /**
     * Returns the reserved strip height needed to contain the HP bars.
     */
    private float getHPUiHeight() {
        return uiItemSize + TOP_UI_PADDING * 2f * getUiScale();
    }

    /**
     * Returns the reserved strip height needed to contain the metronome center.
     */
    private float getMetronomeUiHeight() {
        float maxMetronomeScale = Math.max(METRONOME_ACTIVE_SCALE, METRONOME_INACTIVE_SCALE);
        return metronomeTexture.getHeight() * maxMetronomeScale * getUiScale();
    }


    private void updateCamera() {
        if (room == null || player == null) {
            return;
        }

        float halfWidth = camera.viewportWidth / 2f;
        float halfHeight = camera.viewportHeight / 2f;
        float roomWidth = room.getWidth() * room.getTileSize();
        float roomHeight = room.getHeight() * room.getTileSize() + backgroundDisplayHeight;


        float camX = Math.max(halfWidth, Math.min(player.getX(), roomWidth - halfWidth));
        float camY = Math.max(halfHeight, Math.min(player.getY(), roomHeight - halfHeight));

        /**
        if (Math.abs(pastCamX - camX) > 5) {
            camX = (pastCamX + Integer.signum((int) (-pastCamX + camX))*5 );
        }
        if (Math.abs(pastCamY - camY) > 5) {
            camY = (pastCamY + Integer.signum((int) (-pastCamY + camY))*5 );
        }
         */


        camera.position.set(camX, camY, 0);
        camera.update();
    }


    //-----------------------HELPER DRAWING FUNCTIONS-----------------------------------------------


    /**
     * helper function; draws game over text
     * TODO: make custom assets for game over!
     *
     * @param batch batch to draw to.
     */
    private void drawGameOver(SpriteBatch batch) {
        float scale = getUiScale();
        float gameOverScale = 0.86f;
        float gameOverWidth = width * gameOverScale;
        float gameOverHeight = height * gameOverScale;
        float buttonScale = 0.9f * scale;
        float restartX = width - gameOverRestartButtonTexture.getWidth() * scale;
        float mainMenuX = width - gameOverMainMenuButtonTexture.getWidth() * scale;
        float restartY = gameOverMainMenuButtonTexture.getHeight() * scale;

        batch.draw(gameOverBackgroundTexture, 0, 0, width, height);
        batch.draw(gameOverTexture,
                (width - gameOverWidth) / 2f,
                (height - gameOverHeight) / 2f,
                gameOverWidth,
                gameOverHeight);

        if(gameOverMenuItemSelected == 0) {
            batch.draw(gameOverRestartButtonTexture,
                    restartX,
                    restartY,
                    gameOverRestartButtonTexture.getWidth() * buttonScale,
                    gameOverRestartButtonTexture.getHeight() * buttonScale);
        }
        else {
            batch.setColor(1f,1f,1f,0.5f);
            batch.draw(gameOverRestartButtonTexture,
                    restartX,
                    restartY,
                    gameOverRestartButtonTexture.getWidth() * buttonScale,
                    gameOverRestartButtonTexture.getHeight() * buttonScale);
            batch.setColor(1f,1f,1f,1f);
        }

        if(gameOverMenuItemSelected == 1) {
            batch.draw(gameOverMainMenuButtonTexture,
                    mainMenuX,
                    0,
                    gameOverMainMenuButtonTexture.getWidth() * buttonScale,
                    gameOverMainMenuButtonTexture.getHeight() * buttonScale);
        }
        else {
            batch.setColor(1f,1f,1f,0.5f);
            batch.draw(gameOverMainMenuButtonTexture,
                    mainMenuX,
                    0,
                    gameOverMainMenuButtonTexture.getWidth() * buttonScale,
                    gameOverMainMenuButtonTexture.getHeight() * buttonScale);
            batch.setColor(1f,1f,1f,1f);

        }
    }


    /**
     * helper function; draws player health bar
     *
     * @param batch batch to draw to
     */
    private void drawPlayerHealth(SpriteBatch batch) {
        float scale = getUiScale();
        float itemY = getTopUiBottom() + (getHPUiHeight() - uiItemSize) / 2f;
        int numFullHearts = (int)player.getHP()/2;
        for (int i = 0; i < numFullHearts; i++) {
            drawPulsingUiIcon(batch, hpTexture, 20f * scale + uiItemSize * i, itemY);
        }
        if(player.getHP()%2 == 1) {
            drawPulsingUiIcon(batch, halfhpTexture, 20f * scale + uiItemSize * numFullHearts, itemY);
        }

        drawPlayerShield(batch, itemY);
    }

    /**
     * Draws shield points as a blue overlay on top of the health UI.
     */
    private void drawPlayerShield(SpriteBatch batch, float itemY) {
        float scale = getUiScale();
        int numFullShields = player.getShield() / 2;
        for (int i = 0; i < numFullShields; i++) {
            drawShieldUiIcon(batch, shieldHpTexture, 20f * scale + uiItemSize * i, itemY);
        }
        if (player.getShield() % 2 == 1) {
            drawShieldUiIcon(batch, shieldHalfHpTexture, 20f * scale + uiItemSize * numFullShields, itemY);
        }
        batch.setColor(Color.WHITE);
    }

    /**
     * Draws one shielded health icon with tint and diagonal stripes.
     */
    private void drawShieldUiIcon(SpriteBatch batch, Texture texture, float x, float y) {
        batch.setColor(Color.WHITE);
        drawPulsingUiIcon(batch, texture, x, y);
    }

    /**
     * Creates a blue striped shield texture using the health texture's alpha mask.
     */
    private Texture createShieldTexture(Texture source) {
        TextureData data = source.getTextureData();
        if (!data.isPrepared()) {
            data.prepare();
        }
        Pixmap sourcePixels = data.consumePixmap();
        Pixmap shieldPixels = new Pixmap(sourcePixels.getWidth(), sourcePixels.getHeight(), Pixmap.Format.RGBA8888);
        for (int x = 0; x < sourcePixels.getWidth(); x++) {
            for (int y = 0; y < sourcePixels.getHeight(); y++) {
                int pixel = sourcePixels.getPixel(x, y);
                int alpha = pixel & 0xff;
                if (alpha == 0) {
                    continue;
                }
                boolean stripe = Math.floorMod(x + y, SHIELD_STRIPE_SPACING) < SHIELD_STRIPE_THICKNESS;
                if (stripe) {
                    shieldPixels.setColor(SHIELD_STRIPE_COLOR.r, SHIELD_STRIPE_COLOR.g,
                        SHIELD_STRIPE_COLOR.b, SHIELD_STRIPE_COLOR.a * alpha / 255f);
                    shieldPixels.drawPixel(x, y);
                }
            }
        }
        if (data.disposePixmap()) {
            sourcePixels.dispose();
        }
        Texture shieldTexture = new Texture(shieldPixels);
        shieldPixels.dispose();
        return shieldTexture;
    }

    /**
     * Draws a top-UI icon that pulses in sync with the metronome center.
     */
    private void drawPulsingUiIcon(SpriteBatch batch, Texture texture, float x, float y) {
        float pulseScale = player.getCanMove() ? HEART_ACTIVE_PULSE_RATIO : 1f;
        float drawWidth = uiItemSize * pulseScale;
        float drawHeight = uiItemSize * pulseScale;
        float centerX = x + uiItemSize / 2f;
        float centerY = y + uiItemSize / 2f;
        Affine2 transformation = SpriteBatch.computeTransform(
            texture.getWidth() / 2f,
            texture.getHeight() / 2f,
            centerX,
            centerY,
            0,
            drawWidth / texture.getWidth(),
            drawHeight / texture.getHeight());
        batch.draw(texture, transformation);
    }


    /**
     * helper function; draws players number of collectibles
     *
     * @param batch batch to draw to
     */
    private void drawPlayerCollectibles(SpriteBatch batch) {
        float scale = getUiScale();
        float itemY = getTopUiBottom() + (getHPUiHeight() - uiItemSize) / 2f;
        batch.draw(collectTexture, 20f * scale + uiItemSize * 4, itemY, uiItemSize, uiItemSize);

        this.musicSheetCounter.setText(String.valueOf(player.getNumCollectible()) + "/" + String.valueOf(room.getCollectibles().size()+room.getEnemyCollectibleCount()-room.getHealthCollectibleCount()));
        this.musicSheetCounter.setAlignment(Align.topLeft);

        displayFont.getData().setScale(scale);
        displayFont.setColor(Color.BLACK);
        batch.drawText(this.musicSheetCounter, 20f * scale + uiItemSize * 5 + 10f * scale,
            height - TOP_UI_PADDING * 2f * scale);
        displayFont.setColor(Color.WHITE);
        displayFont.getData().setScale(1f);
    }

    /**
     * helper function; draws the player combo
     *
     * @param batch batch to draw to
     */
    private void drawPlayerCombo(SpriteBatch batch) {
        float scale = getUiScale();
        int currentCombo = player.getCombo();
        if (currentCombo > lastComboValue) {
            comboPulseFrames = COMBO_PULSE_DURATION_FRAMES;
        }
        lastComboValue = currentCombo;

        float comboScale = COMBO_BASE_SCALE;
        if (comboPulseFrames > 0) {
            float progress = comboPulseFrames / (float) COMBO_PULSE_DURATION_FRAMES;
            comboScale = COMBO_BASE_SCALE * (1f + (COMBO_ACTIVE_PULSE_RATIO - 1f) * progress);
            comboPulseFrames--;
        }

        displayFont.getData().setScale(comboScale * scale);
        displayFont.setColor(COMBO_TEXT_COLOR);
        this.comboCounter.setText(currentCombo + "x");
        this.comboCounter.setAlignment(Align.topRight);
        this.comboCounter.layout();

        float comboX = width - comboCounter.getWidth() - 20f * scale;
        float comboY = height - TOP_UI_PADDING * 2f * scale;
        batch.drawText(this.comboCounter, comboX, comboY);
        drawComboIdlePips(batch, comboX, comboY - displayFont.getLineHeight() - 8f * scale);
        displayFont.setColor(Color.WHITE);
        displayFont.getData().setScale(1f);
    }

    /**
     * Draws beat pips showing how long until idle combo break.
     */
    private void drawComboIdlePips(SpriteBatch batch, float comboX, float y) {
        float scale = getUiScale();
        float pipSize = COMBO_IDLE_PIP_SIZE * scale;
        float pipSpacing = COMBO_IDLE_PIP_SPACING * scale;
        float totalWidth = COMBO_IDLE_PIP_COUNT * pipSize
            + (COMBO_IDLE_PIP_COUNT - 1) * pipSpacing;
        float x = comboX + comboCounter.getWidth() - totalWidth;
        int beatsRemaining = player.getComboIdleBeatsRemaining();

        for (int i = 0; i < COMBO_IDLE_PIP_COUNT; i++) {
            float alpha = i < beatsRemaining ? 1f : 0.25f;
            batch.setColor(COMBO_TEXT_COLOR.r, COMBO_TEXT_COLOR.g, COMBO_TEXT_COLOR.b, alpha);
            batch.draw(pauseMenuOverlay, x + i * (pipSize + pipSpacing), y, pipSize, pipSize);
        }
        batch.setColor(Color.WHITE);
    }

    /**
     * helper function; draws the counterattack indicator
     */
    private void drawCounterAttack(SpriteBatch batch) {
        float scale = getUiScale();
        float itemY = getTopUiBottom() + (getHPUiHeight() - uiItemSize) / 2f;
        if(player.CanCounter()) {
            batch.draw(glowingCounterIndicatorTexture, width - (uiItemSize + 150f * scale), itemY, uiItemSize, uiItemSize);
        }
        else {
            batch.setColor(1f,1f,1f, 0.3f);
            batch.draw(glowingCounterIndicatorTexture, width - (uiItemSize + 150f * scale), itemY, uiItemSize, uiItemSize);
        }
        batch.setColor(1f,1f,1f, 1f);
    }

    /**
     * helper function; draws the dash indicator
     */
    private void drawDash(SpriteBatch batch) {
        float scale = getUiScale();
        float itemY = getTopUiBottom() + (getHPUiHeight() - uiItemSize) / 2f;
        if(player.CanDash()) {
            batch.draw(glowingDashIndicatorTexture, width - (uiItemSize + 20f * scale), itemY, uiItemSize, uiItemSize);
        }
        else {
            batch.setColor(1f,1f,1f, 0.5f);
            batch.draw(glowingDashIndicatorTexture, width - (uiItemSize + 20f * scale), itemY, uiItemSize, uiItemSize);
        }
        batch.setColor(1f,1f,1f, 1f);
    }

    /**
     * helper function; draws the background panel for the metronome strip
     *
     * @param batch
     */
    private void drawMetronomeBackground(SpriteBatch batch) {
        float metronomeUiHeight = getMetronomeUiHeight();
        batch.setColor(Color.valueOf("#d4d6d6"));
        int srcX = Math.round(metronomeBackgroundTexture.getWidth() * METRONOME_BACKGROUND_SIDE_TRIM_RATIO);
        int srcWidth = Math.max(1, metronomeBackgroundTexture.getWidth() - srcX * 2);
        batch.draw(metronomeBackgroundTexture,
            0f, 0f, width, metronomeUiHeight,
            srcX, 0, srcWidth, metronomeBackgroundTexture.getHeight(),
            false, false);
        batch.setColor(Color.WHITE);
    }

    /**
     * Draws the border around the metronome strip.
     */
    private void drawMetronomeBorder(SpriteBatch batch) {
        int srcX = METRONOME_BORDER_HORIZONTAL_TRIM;
        int srcY = METRONOME_BORDER_VERTICAL_TRIM;
        int srcWidth = Math.max(1, metronomeBorderTexture.getWidth() - srcX * 2);
        int srcHeight = Math.max(1, metronomeBorderTexture.getHeight() - srcY * 2);
        batch.setColor(Color.WHITE);
        batch.draw(metronomeBorderTexture,
            0f, 0f, width, getMetronomeUiHeight(),
            srcX, srcY, srcWidth, srcHeight,
            false, false);
        batch.setColor(Color.WHITE);
    }

    /**
     * Draws a soft shadow above the metronome strip to separate it from the game world.
     */
    private void drawMetronomeShadow(SpriteBatch batch) {
        float shadowHeight = METRONOME_SHADOW_HEIGHT * getUiScale();
        float stripTop = getMetronomeUiHeight();
        float bandHeight = shadowHeight / METRONOME_SHADOW_STEPS;

        for (int ii = 0; ii < METRONOME_SHADOW_STEPS; ii++) {
            float progress = 1f - ii / (float) METRONOME_SHADOW_STEPS;
            float alpha = METRONOME_SHADOW_ALPHA * progress * progress;
            float y = stripTop + ii * bandHeight;
            batch.setColor(0f, 0f, 0f, alpha);
            batch.draw(pauseMenuOverlay, 0f, y, width, bandHeight + 1f);
        }

        batch.setColor(Color.WHITE);
    }

    /**
     * helper function; draws the background panel for the top of the UI strip
     *
     * @param batch
     */
    private void drawTopUiBackground(SpriteBatch batch) {
        float hpUiHeight = getHPUiHeight();
        batch.setColor(Color.WHITE);
        batch.draw(metronomeBackgroundTexture, 0f, getTopUiBottom(), 2*width, hpUiHeight);
        batch.setColor(Color.WHITE);
    }

    /**
     * Returns the lower y-coordinate of the top UI strip.
     */
    private float getTopUiBottom() {
        return height - getHPUiHeight();
    }

    /**
     * helper function; draws the level progression
     */
    private void drawTimeline(SpriteBatch batch) {
        float scale = getUiScale();
        float timelineWidth = width * TIMELINE_WIDTH_RATIO;
        float lineThickness = TIMELINE_LINE_THICKNESS * scale;
        float dotRadius = TIMELINE_DOT_RADIUS * scale;
        float currentDotRadius = TIMELINE_CURRENT_DOT_RADIUS * scale;
        float completedOutlineWidth = TIMELINE_COMPLETED_OUTLINE_WIDTH * scale;
        float startX = width / 2f - timelineWidth / 2f;
        float endX = width / 2f + timelineWidth / 2f;
        float y = getTopUiBottom() + getHPUiHeight() / 2f;

        if (totalRoomsInLevel == 1) {
            drawTimelineRing(batch, width / 2f, y, scale);
            batch.setColor(Color.WHITE);
            return;
        }

        for (int ii = 0; ii < totalRoomsInLevel - 1; ii++) {
            float x1 = timelineNodeX(startX, endX, ii);
            float x2 = timelineNodeX(startX, endX, ii + 1);
            batch.setColor(ii < currentRoomIndex ? TIMELINE_COMPLETED_COLOR : TIMELINE_FUTURE_COLOR);
            batch.draw(pauseMenuOverlay, x1, y - lineThickness / 2f, x2 - x1, lineThickness);
        }

        for (int ii = 0; ii < totalRoomsInLevel; ii++) {
            Color color = ii < currentRoomIndex ? TIMELINE_COMPLETED_COLOR
                : (ii == currentRoomIndex ? TIMELINE_CURRENT_COLOR : TIMELINE_FUTURE_COLOR);
            float radius = ii == currentRoomIndex ? currentDotRadius : dotRadius;
            if (ii < currentRoomIndex) {
                drawTimelineDot(batch, timelineNodeX(startX, endX, ii), y,
                    radius + completedOutlineWidth, TIMELINE_COMPLETED_OUTLINE_COLOR);
            }
            if (ii == currentRoomIndex) {
                drawTimelineRing(batch, timelineNodeX(startX, endX, ii), y, scale);
            } else {
                drawTimelineDot(batch, timelineNodeX(startX, endX, ii), y, radius, color);
            }
        }
        batch.setColor(Color.WHITE);
    }

    /**
     * Returns the x-coordinate of a room node on the timeline.
     */
    private float timelineNodeX(float startX, float endX, int index) {
        return startX + (endX - startX) * index / (totalRoomsInLevel - 1f);
    }

    /**
     * Draws one room node on the timeline.
     */
    private void drawTimelineDot(SpriteBatch batch, float centerX, float centerY, float radius, Color color) {
        batch.setColor(color);
        batch.draw(timelineDotTexture, centerX - radius, centerY - radius, radius * 2f, radius * 2f);
    }

    /**
     * Draws the current room node as a ring.
     */
    private void drawTimelineRing(SpriteBatch batch, float centerX, float centerY, float scale) {
        drawTimelineDot(batch, centerX, centerY, TIMELINE_CURRENT_DOT_RADIUS * scale, TIMELINE_COMPLETED_COLOR);
        drawTimelineDot(batch, centerX, centerY, TIMELINE_CURRENT_RING_INNER_RADIUS * scale, TIMELINE_FUTURE_COLOR);
    }

    /**
     * helper function; draws the level complete menu
     */
    private void drawLevelCompleteMenu(SpriteBatch batch) {
        batch.draw(levelCompleteBackgroundTexture, 0, 0, width, height);
        drawLevelCompleteTitle(batch);
        drawLevelCompleteRank(batch);
        if(hasNextLevel) {
            if(levelCompleteMenuItemSelected == 0) {
                drawLevelCompleteButton(batch, litNextLevelTexture, true, 2);
            }
            else {
                drawLevelCompleteButton(batch, nextLevelTexture, true, 2);
            }
        }
        if(levelCompleteMenuItemSelected == 1) {
            drawLevelCompleteButton(batch, litLevelSelectTexture, false, hasNextLevel ? 3 : 2);
        }
        else {
            drawLevelCompleteButton(batch, levelSelectTexture, false, hasNextLevel ? 3 : 2);
        }
        batch.setColor(1, 1, 1, 1);
    }

    private void drawLevelCompleteTitle(SpriteBatch batch) {
        batch.draw(levelComplete,
            width/2.0f - (float)(levelComplete.getWidth()/4.0f),
            height/2.0f - (float)(levelComplete.getHeight()/4.0f)
                + LEVEL_COMPLETE_TITLE_Y_OFFSET * getUiScale(),
            (float)(levelComplete.getWidth()/2.0f),
            (float)(levelComplete.getHeight()/2.0f));
    }

    private void drawLevelCompleteRank(SpriteBatch batch) {
        Texture rankTexture = rankTextures.get(getScore());
        if (rankTexture != null) {
            float rankWidth = width * LEVEL_COMPLETE_RANK_SCALE;
            float rankHeight = height * LEVEL_COMPLETE_RANK_SCALE;
            batch.draw(rankTexture, (width - rankWidth) / 2f,
                (height - rankHeight) / 2f + LEVEL_COMPLETE_RANK_Y_OFFSET * getUiScale(),
                rankWidth, rankHeight);
        }
    }

    private void drawLevelCompleteButton(SpriteBatch batch, Texture texture, boolean nextButton, int order) {
        batch.draw(texture,
            width/2.0f - (float)(texture.getWidth()/4.0f),
            getLevelCompleteButtonY(texture, nextButton, order),
            (float)(texture.getWidth()/2.0f),
            (float)(texture.getHeight()/2.0f));
    }

    private float getLevelCompleteButtonY(Texture texture, boolean nextButton, int order) {
        float offset = nextButton ? LEVEL_COMPLETE_NEXT_Y_OFFSET : LEVEL_COMPLETE_LEVEL_SELECT_Y_OFFSET;
        return height/2.0f + (float)menuTexture.getHeight()/4f - (float)order*(texture.getHeight()/2)
            + offset * getUiScale();
    }

    private String getScore() {
        long difference = ((timeTook - bestTime*1000)/1000);
        if (difference < 0)  {
            return "S+";
        } else if (difference < 30) {
            return "S";
        } else if (difference < 60) {
            return "A";
        } else if (difference < 90) {
            return "B";
        } else if (difference < 120) {
            return "C";
        } else if (difference < 150) {
            return "D";
        }
        return "F";
    }

    /**
     * helper function; draws the pause menu
     */
    private void drawPauseMenu(SpriteBatch batch) {
        drawMenuItem(batch, menuTexture, 0);

        if(pauseMenuItemSelected == 0) {
            drawPauseMenuItem(batch, litResumeTexture, 1);
        }
        else {
            drawPauseMenuItem(batch, resumeTexture, 1);
        }
        if(pauseMenuItemSelected == 3) {
            drawPauseMenuItem(batch, litSettingsTexture, 2);
        }
        else {
            drawPauseMenuItem(batch, settingsTexture, 2);
        }
        if(pauseMenuItemSelected == 2) {
            drawPauseMenuItem(batch, litMainTexture, 3);
        }
        else {
            drawPauseMenuItem(batch, mainTexture, 3);
        }
        if(pauseMenuItemSelected == 1) {
            drawPauseMenuItem(batch, litRestartTexture, 4);
        }
        else {
            drawPauseMenuItem(batch, restartTexture, 4);
        }

    }

    private void drawPauseMenuItem(SpriteBatch batch, Texture texture, int order) {
        batch.draw(texture,
                width/2.0f - (float)(texture.getWidth()/4.0f),
                getPauseMenuItemY(order),
                (float)(texture.getWidth()/2.0f),
                getPauseMenuItemHeight());
    }

    private float getPauseMenuItemY(int order) {
        return getPauseMenuRowCenterY(order) - getPauseMenuItemHeight() / 2.0f
                + PAUSE_MENU_Y_OFFSETS[order - 1];
    }

    private float getPauseMenuRowCenterY(int order) {
        return height/2.0f + (float)menuTexture.getHeight()/4f
                - (order - 0.5f) * getPauseMenuItemHeight();
    }

    private float getPauseMenuItemHeight() {
        return resumeTexture.getHeight() / 2.0f;
    }

    /**
     * helper function, draws the menu items :D
     */
    private void drawMenuItem(SpriteBatch batch, Texture texture, int order) {
        if(order == 0) {
            batch.draw(texture,
                    width/2.0f - (float)(texture.getWidth()/4.0f),
                    height/2.0f -  (float)(texture.getHeight()/4.0f),
                    (float)(texture.getWidth()/2.0f),
                    (float)(texture.getHeight()/2.0f));
        }
        else {
            batch.draw(texture,
                    width/2.0f - (float)(texture.getWidth()/4.0f),
                    height/2.0f + (float)menuTexture.getHeight()/4f - (float)order*(texture.getHeight()/2),
                    (float)(texture.getWidth()/2.0f),
                    (float)(texture.getHeight()/2.0f));
        }
    }

    /**
     * Draws all enemies back to front with proper overlap.
     */
    private void drawActiveObjects(SpriteBatch batch) {
        for (int j = room.getHeight() - 1; j >= 0; j--) {
            for (int i = room.getWidth() - 1; i >= 0; i--) {
                ArrayList<Character> objectsOnTile = activeModels[i][j];
                Collections.sort(objectsOnTile, new DrawPriority());
                for (Character c:objectsOnTile){
                    if (c != null) {
                        if (c instanceof Enemy) {
                            Enemy e = (Enemy) c;
                            e.draw(batch);
                        } else if (c instanceof Wall) {
                            Wall wc = (Wall) c;
                            wc.draw(batch, room, i, j);
                        } else if (c instanceof Harmony) {
                            int immuneLeft = collisionController.getImmunityLeft();
                            if ((immuneLeft != 0)) {
                                if (immuneLeft % 10 <= 4) {
                                    batch.setColor(1f, 1f, 1f, 1f);
                                }if (immuneLeft % 10 > 4 ) {
                                    batch.setColor(1f, 1f, 1f, .3f);
                                }
                            }
                            if ((((Harmony) c).getState() == actionState.COLLECTING) || (((Harmony) c).getState() == actionState.COUNTERING)) {
                                batch.draw(((Harmony) c).getFrame(),
                                    c.getX() - room.getTileSize()/2f,
                                    c.getY(),
                                    room.getTileSize() * 2f, room.getTileSize() * 2f);
                            } else if ((((Harmony) c).getState() == actionState.DASHING)){
                                if (c.getAngle() % 180 == 90) {
                                    batch.draw(((Harmony) c).getFrame(),
                                        c.getX(),
                                        c.getY(),
                                        room.getTileSize(), room.getTileSize() * 2f);
                                } else {
                                    batch.draw(((Harmony) c).getFrame(),
                                        c.getX() - room.getTileSize()/2f,
                                        c.getY(),
                                        room.getTileSize() * 2f, room.getTileSize() * 2f);
                                }
                            } else if (((Harmony) c).getState() == actionState.WALKING) {
                                if (c.getAngle() == 0) { // right
                                    batch.draw(((Harmony) c).getFrame(),
                                        room.getDrawingPos(i) - (room.getTileSize() / 2f),
                                        room.getDrawingPos(j),
                                        room.getTileSize() * 2f, room.getTileSize() * 2f);
                                } else if (c.getAngle() == 180) { // left
                                    batch.draw(((Harmony) c).getFrame(),
                                        room.getDrawingPos(i) - (room.getTileSize() / 2f),
                                        room.getDrawingPos(j),
                                        room.getTileSize() * 2f, room.getTileSize() * 2f);
                                } else if (c.getAngle() == 90) { // up
                                    batch.draw(((Harmony) c).getFrame(),
                                        room.getDrawingPos(i),
                                        room.getDrawingPos(j),
                                        room.getTileSize(), room.getTileSize() * 2f);
                                } else if (c.getAngle() == 270) { // down
                                    batch.draw(((Harmony) c).getFrame(),
                                        room.getDrawingPos(i),
                                        room.getDrawingPos(j),
                                        room.getTileSize(), room.getTileSize() * 2f);
                                }
                            } else {
                                batch.draw(((Harmony) c).getFrame(),
                                    room.getDrawingPos(i),
                                    room.getDrawingPos(j),
                                    room.getTileSize(), room.getTileSize() * 2f);
                            }
                            //back to white for good measure
                            batch.setColor(1f, 1f, 1f, 1f);
                        }
                        else if (c instanceof Obstacle){
                            Obstacle oc = (Obstacle) c;
                            float obstacleAnimationSize = room.getTileSize() * 2f;
                            batch.draw(oc.getAnimationFrame(),
                                room.getDrawingPos(i) - room.getTileSize() / 2f,
                                room.getDrawingPos(j),
                                obstacleAnimationSize, obstacleAnimationSize);
                        }
                        else if (c instanceof Collectible){
                            Collectible cc = (Collectible) c;
                            batch.draw(cc.getFrame(), room.getDrawingPos(i), room.getDrawingPos(j),
                                room.getTileSize(), room.getTileSize());
                        } else if (c instanceof Room.Exit) {
                            Room.Exit exit = (Room.Exit) c;
                            exit.drawBasicTexture(batch);
                            batch.draw(exit.getFrame(), room.getDrawingPos(i), room.getDrawingPos(j),
                                room.getTileSize(), room.getTileSize()*exit.factor());
                        }
                    }
                }
            }
        }
    }

    /**
     * Helper function to draw the metronome beats.
     *
     * @param batch Spritebatch to draw to.
     */
    private void drawMetronomeBeats(SpriteBatch batch) {
        drawMetronomeBeat(batch, beatTransformation, beatIndicatorPos, getBeatOpacityMultiplier(0));
        drawMetronomeBeat(batch, beatTransformation2, beatIndicatorPos2, getBeatOpacityMultiplier(1));
        drawMetronomeBeat(batch, beatTransformation3, beatIndicatorPos3, getBeatOpacityMultiplier(2));
        drawMetronomeBeat(batch, beatTransformation4, beatIndicatorPos4, getBeatOpacityMultiplier(3));

        drawMetronomeBeat(batch, beatTransformation5, beatIndicatorPos5, getBeatOpacityMultiplier(0));
        drawMetronomeBeat(batch, beatTransformation6, beatIndicatorPos6, getBeatOpacityMultiplier(1));
        drawMetronomeBeat(batch, beatTransformation7, beatIndicatorPos7, getBeatOpacityMultiplier(2));
        drawMetronomeBeat(batch, beatTransformation8, beatIndicatorPos8, getBeatOpacityMultiplier(3));

        batch.setColor(1f, 1f, 1f, 1f);
    }

    /**
     * Draws one metronome beat indicator with opacity based on distance from center.
     */
    private void drawMetronomeBeat(SpriteBatch batch, Affine2 transform, float position) {
        drawMetronomeBeat(batch, transform, position, 1f);
    }

    private void drawMetronomeBeat(SpriteBatch batch, Affine2 transform, float position, float opacityMultiplier) {
        float opacity = getBeatIndicatorOpacity(position) * opacityMultiplier;
        batch.setColor(1f, 1f, 1f, opacity);
        batch.draw(beatTexture, transform);
    }

    private void drawEnemyMetronomeIndicators(SpriteBatch batch) {
        float beatDuration = Math.max(1f, metronome.getBeatDuration());
        float bps = 1000f / beatDuration;
        for (Enemy enemy : room.getEnemies()) {
            if (enemy.getHP() <= 0f
                || enemy.getEnemyState() == Enemy.EnemyState.DYING
                || enemy.getEnemyState() == Enemy.EnemyState.DAMAGED) {
                continue;
            }
            Texture texture = getEnemyMetronomeIndicatorTexture(enemy);
            long targetTime = enemy.getMetronomeIndicatorTime(bps);
            if (texture == null || targetTime < 0L) {
                continue;
            }
            float progress = 1f - (targetTime - beatIndicatorMusicPosition) / (4f * beatDuration);
            progress = Math.max(0f, Math.min(progress, 1f));
            drawEnemyMetronomeIndicator(batch, texture, getLeftBeatIndicatorPosition(progress));
            drawEnemyMetronomeIndicator(batch, texture, getRightBeatIndicatorPosition(progress));
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    private Texture getEnemyMetronomeIndicatorTexture(Enemy enemy) {
        if (enemy instanceof StacattoEnemy) {
            return staccatoIndicatorTexture;
        }
        if (enemy instanceof LegatoEnemy) {
            return legatoIndicatorTexture;
        }
        if (enemy instanceof SwarmDroneEnemy) {
            return beeIndicatorTexture;
        }
        return null;
    }

    private float getLeftBeatIndicatorPosition(float progress) {
        float centerX = width / 2f;
        return BEAT_INDICATOR_EDGE_PADDING + (centerX - BEAT_INDICATOR_EDGE_PADDING) * progress;
    }

    private float getRightBeatIndicatorPosition(float progress) {
        float centerX = width / 2f;
        float startX = width - BEAT_INDICATOR_EDGE_PADDING;
        return startX - (startX - centerX) * progress;
    }

    private void drawEnemyMetronomeIndicator(SpriteBatch batch, Texture texture, float x) {
        Affine2 transform = computeMetronomeIndicatorTransformation(texture, x);
        batch.setColor(1f, 1f, 1f, getBeatIndicatorOpacity(x));
        batch.draw(texture, transform);
    }

    private Affine2 computeMetronomeIndicatorTransformation(Texture texture, float x) {
        float scale = getUiScale();
        return SpriteBatch.computeTransform(texture.getWidth() / 2f, texture.getHeight() / 2f,
            x, getMetronomeUiHeight() / 2f, 0,
            BEAT_INDICATOR_SCALE * scale, BEAT_INDICATOR_SCALE * scale);
    }

    private float getBeatOpacityMultiplier(int slot) {
        long beatDuration = Math.max(1L, Math.round(metronome.getBeatDuration()));
        long currentBeatIndex = beatIndicatorMusicPosition / beatDuration;
        long beatIndex = currentBeatIndex + (3L - slot);
        return player.isBeatStunned(beatIndex) ? 0.25f : 1f;
    }

    /**
     * Returns a beat indicator opacity from faint at the edge to full at the center.
     */
    private float getBeatIndicatorOpacity(float position) {
        float centerX = width / 2f;
        float maxDistance = Math.max(centerX - BEAT_INDICATOR_EDGE_PADDING, 1f);
        float distanceFromCenter = Math.min(Math.abs(position - centerX), maxDistance);
        float closeness = 1f - distanceFromCenter / maxDistance;
        return BEAT_INDICATOR_MIN_OPACITY
            + (1f - BEAT_INDICATOR_MIN_OPACITY) * closeness;
    }


    /**
     * helper function to draw the metronome.
     *
     * @param batch Spritebatch to draw to.
     */
    private void drawMetronome(SpriteBatch batch) {
        //TODO change so that its a metronome with beats going towards the center
        drawMetronomeBeats(batch);
        drawEnemyMetronomeIndicators(batch);
        if (player.getCanMove()) {
            batch.draw(metronomeTexture, metronomeTransformation);
        } else {
            // batch.setColor(1f, 1f, 1f, .3f);
            batch.draw(metronomeTexture, metronomeTransformation);
            //set color back to white.
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }


    /** draws player feedback */
    private void drawInputFeedback(SpriteBatch batch) {
        if (recentFeedback == null || recentFeedback.isEmpty()) {
            return;
        }
        Texture feedbackTexture;
        if (recentFeedback.equals("EARLY")) {
            feedbackTexture = earlyFeedback;
        }
        else if (recentFeedback.equals("LATE")) {
            feedbackTexture = lateFeedback;
        }
        else if (recentFeedback.equals("PERFECT")) {
            feedbackTexture = perfectFeedback;
        }
        else return;

        float alpha  = Math.min(1.0f, (feedbackTimer * 2)/feedbackDuration);
        float scale = getUiScale();

        float texW = feedbackTexture.getWidth() * scale * 0.15f;
        float texH = feedbackTexture.getHeight() * scale * 0.15f;

        float shadowTop = getMetronomeUiHeight() + METRONOME_SHADOW_HEIGHT * scale;
        float x = width / 2f - texW / 2f;
        float y = shadowTop - 50f * scale;

        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(feedbackTexture, x, y, texW, texH);
        batch.setColor(Color.WHITE);
    }



    @Override
    public void show() {
        batch = new SpriteBatch();
    }


    @Override
    public void render(float delta) {
        update(delta);
        draw(batch);
    }


    //----------------------------------------------------------------------------------------------
    public void resize(int width, int height) {
//        this.width = width;
//        this.height = height;
//        camera.setToOrtho(false, width, height);
        this.width = width;
        this.height = height;
        updateUiItemSize();
        camera.setToOrtho(false, cameraWorldWidth, cameraWorldHeight);
        uiCamera.setToOrtho(false, width, height);
        uiCamera.update();


        //what do we need to recompute?
        computeMetronomeTransformation();
        computeMetronomeBeatTransformations();
        updateCamera();
    }


    @Override
    public void pause() {
        audioController.pauseMusic();
    }


    @Override
    public void resume() {
        audioController.playMusic();
    }


    @Override
    public void hide() {


    }


    public void dispose() {
        if (audioController != null) audioController.dispose();
        if (playerTexture != null) playerTexture.dispose();
        if (backgroundTexture != null) {
            for (Texture texture : backgroundTexture) {
                if (texture != null) texture.dispose();
            }
        }
        if (metronomeTexture != null) metronomeTexture.dispose();
        if (beatTexture != null) beatTexture.dispose();
        if (staccatoIndicatorTexture != null) staccatoIndicatorTexture.dispose();
        if (legatoIndicatorTexture != null) legatoIndicatorTexture.dispose();
        if (beeIndicatorTexture != null) beeIndicatorTexture.dispose();
        if (hpTexture != null) hpTexture.dispose();
        if (halfhpTexture != null) halfhpTexture.dispose();
        if (indicatorTexture != null) indicatorTexture.dispose();
        if (counterIndicatorTexture != null) counterIndicatorTexture.dispose();
        if (glowingCounterIndicatorTexture != null) glowingCounterIndicatorTexture.dispose();
        if (dashIndicatorTexture != null) dashIndicatorTexture.dispose();
        if (glowingDashIndicatorTexture != null) glowingDashIndicatorTexture.dispose();
        if (collectTexture != null) collectTexture.dispose();
        if (menuTexture != null) menuTexture.dispose();
        if (gameOverTexture != null) gameOverTexture.dispose();
        if (gameOverBackgroundTexture != null) gameOverBackgroundTexture.dispose();
        if (gameOverMainMenuButtonTexture != null) gameOverMainMenuButtonTexture.dispose();
        if (gameOverRestartButtonTexture != null) gameOverRestartButtonTexture.dispose();
        if (metronomeBackgroundTexture != null) metronomeBackgroundTexture.dispose();
        if (metronomeBorderTexture != null) metronomeBorderTexture.dispose();
        if (resumeTexture != null) resumeTexture.dispose();
        if (restartTexture != null) restartTexture.dispose();
        if (settingsTexture != null) settingsTexture.dispose();
        if (quitTexture != null) quitTexture.dispose();
        if (litResumeTexture != null) litResumeTexture.dispose();
        if (litRestartTexture != null) litRestartTexture.dispose();
        if (litSettingsTexture != null) litSettingsTexture.dispose();
        if (litQuitTexture != null) litQuitTexture.dispose();
        if (litMainTexture != null) litMainTexture.dispose();
        if (mainTexture != null) mainTexture.dispose();
        if (enemyHeart != null) enemyHeart.dispose();
        if (pauseMenuOverlay != null) pauseMenuOverlay.dispose();
        if (enemyHP != null) enemyHP.dispose();
        if (remainingEnemyHP != null) remainingEnemyHP.dispose();
        if (shieldHpTexture != null) shieldHpTexture.dispose();
        if (shieldHalfHpTexture != null) shieldHalfHpTexture.dispose();
        if (timelineDotTexture != null) timelineDotTexture.dispose();
        if (batch != null) batch.dispose();

        if (universalAssets != null) universalAssets.dispose();
        if (levelAssets != null) levelAssets.dispose();
    }

    public String nextAction() {
        int mouseX = Gdx.input.getX();
        int mouseY = height - Gdx.input.getY();
        boolean mouseMoved = (mouseX != previousMouseX || mouseY != previousMouseY);
        if (mouseMoved) {
            previousMouseX = mouseX;
            previousMouseY = mouseY;
            if (pauseMenuToggle) {
                pauseMenuItemSelected = -1;
                handlePauseMenuHover(mouseX, mouseY);
            } else if (gameOverMenuToggle) {
                gameOverMenuItemSelected = -1;
                handleGameOverMenuHover(mouseX, mouseY);
            } else if (levelCompleteToggle) {
                //levelCompleteMenuItemSelected = -1;
                handleLevelCompleteMenuHover(mouseX, mouseY);
            }
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (pauseMenuToggle) {
                return handlePauseMenuClick(mouseX, mouseY);
            } else if (gameOverMenuToggle) {
                return handleGameOverMenuClick(mouseX, mouseY);
            }
            else if (levelCompleteToggle) {
                return handleLevelCompleteMenuClick(mouseX, mouseY);
            }
        }

        if(levelCompleteToggle) {
            if (input.downSelect()) {
                levelCompleteMenuItemSelected++;
                if (levelCompleteMenuItemSelected == 2) {
                    levelCompleteMenuItemSelected = hasNextLevel ? 0 : 1;
                }

            }
            if (input.upSelect()) {
                levelCompleteMenuItemSelected--;
                if (levelCompleteMenuItemSelected == -1 || (!hasNextLevel && levelCompleteMenuItemSelected == 0)) {
                    levelCompleteMenuItemSelected = 1;
                }
            }
            else if (input.didEnter() && levelCompleteMenuItemSelected != -1) {
                switch (levelCompleteMenuItemSelected) {
                    case 0 -> {
                        levelCompleteToggle = false;
                        audioController.stopMusic();
                        screenListener.exitScreen(this, 4);
                    }
                    case 1 -> {
                        levelCompleteToggle = false;
                        audioController.stopMusic();
                        if(hasNextLevel) {
                            screenListener.exitScreen(this, 2);
                        }
                        else {
                            finalLevelExitClicked = true;
                        }

                    }

                }
            }
            return "";
        }
        if (collisionController.isFinished()) {
            return "next normal";
        }
        else if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            audioController.stopMusic();
            audioController.stopSoundEffects();
            return "restart";
        }
        else if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            audioController.stopMusic();
            audioController.stopSoundEffects();
            return "back";
        }
        else if(Gdx.input.isKeyJustPressed(Input.Keys.F2)) {
            audioController.stopMusic();
            audioController.stopSoundEffects();
            return "next";
        }
        //else if(Gdx.input.isKeyJustPressed(Input.Keys.F3)){
           // audioController.stopMusic();
           // audioController.stopSoundEffects();
            //return "massive fucking debug room";
        //}
        //else if(Gdx.input.isKeyJustPressed(Input.Keys.F4)){
      //      audioController.stopMusic();
       //     audioController.stopSoundEffects();
      //      return "massive fucking obstacle test room";
      //  }
      //  else if(Gdx.input.isKeyJustPressed(Input.Keys.F5)){
       //     audioController.stopMusic();
        //    audioController.stopSoundEffects();
        //    return "tiny fucking debug room";
        //}
        else if (Gdx.input.isKeyJustPressed(Input.Keys.F6)) {
            player.setPlayOffBeat(!player.getPlayOffBeat());
        }
        if (pauseMenuToggle) {
            if (input.downSelect()) {
                pauseMenuItemSelected = getNextPauseMenuItem(1);

            }
            if (input.upSelect()) {
                pauseMenuItemSelected = getNextPauseMenuItem(-1);

            }
            else if (input.didEnter() && pauseMenuItemSelected != -1) {
                switch (pauseMenuItemSelected) {
                    case 0 -> {
                        pauseMenuToggle = false;
                        audioController.playMusic();
                    }
                    case 1 -> {
                        audioController.stopMusic();
                        return "restart";
                    }
                    case 2 -> screenListener.exitScreen(this, 0);
                    case 3 -> screenListener.exitScreen(this, 1);
                }
            }
        }
        if (gameOverMenuToggle) {
            if (input.downSelect()) {
                gameOverMenuItemSelected++;
                if (gameOverMenuItemSelected == 2) {
                    gameOverMenuItemSelected = 0;
                }

            }
            if (input.upSelect()) {
                gameOverMenuItemSelected--;
                if (gameOverMenuItemSelected == -1) {
                    gameOverMenuItemSelected = 1;
                }
            }
            else if (input.didEnter() && gameOverMenuItemSelected != -1) {
                switch (gameOverMenuItemSelected) {
                    case 1 -> {
                        gameOverMenuToggle = false;
                        screenListener.exitScreen(this, 0);
                    }
                    case 0 -> {
                        gameOverMenuToggle = false;
                        audioController.stopMusic();
                        audioController.stopSoundEffects();
                        return "restart";
                    }

                }
            }
        }
        return "";
    }

    /**
     * Sets the music for a level based on the level and path provided.
     */
    public void setLevelMusic() {
        switch (firstLevel.substring(0,7)) {
            case "level 1", "level 2" ->{
                audioController.loadMusic("music/Music_Ski-Lodge_Header.wav");
                audioController.addMusic("music/Music_Ski-Lodge_Body.wav");
                BPM = 100;
                firstBeat = 0L;
                temp = "level 1";
            }
            case "level 4" ->{
                audioController.loadMusic("music/Greenhouse theme.wav");
                BPM = 120;
                firstBeat = 250L;
                temp = "level 4";
            }
            case "level 5" ->{
                audioController.loadMusic("music/Bathroom.wav");
                BPM = 120;
                firstBeat = 0L;
                temp = "level 5";
            }
            case "level 6" ->{
                audioController.loadMusic("music/Theater.wav");
                BPM = 130;
                firstBeat = 0L;
                temp = "level 6";
            }

            default -> {
                audioController.loadMusic("music/Music_Library_Header.wav");
                audioController.addMusic("music/Music_Library_Body.wav");
                BPM = 120;
                firstBeat = 0L;
                temp = "level 3";
            }
        }
    }

    public void stopMusic(){audioController.stopMusic();}

    public float getMusicVolume(){return audioController.getMusicVolume();}

    public void setMusicVolume(float volume){audioController.setMusicVolume(volume);}

    public float getSoundEffectVolume(){return audioController.getSoundEffectVolume();}

    public void setSfxVolume(float volume){audioController.setSoundEffectVolume(volume);}

    public void setlevelCompleteToggle(boolean toggle) {
        levelCompleteToggle = toggle;
        if (toggle && !hasNextLevel) {
            levelCompleteMenuItemSelected = 1;
        }
    }

    public void setHasNextLevel(boolean hasNextLevel) {
        this.hasNextLevel = hasNextLevel;
    }

    public boolean isPlayingOffBeat(){
        return player.getPlayOffBeat();
    }

    public void setPlayingOffBeat(boolean playingOffBeat){
        player.setPlayOffBeat(playingOffBeat);
    }

    private int getNextPauseMenuItem(int direction) {
        if (pauseMenuItemSelected == -1) {
            return direction > 0 ? PAUSE_MENU_ORDER[0] : PAUSE_MENU_ORDER[PAUSE_MENU_ORDER.length - 1];
        }
        for (int i = 0; i < PAUSE_MENU_ORDER.length; i++) {
            if (PAUSE_MENU_ORDER[i] == pauseMenuItemSelected) {
                return PAUSE_MENU_ORDER[(i + direction + PAUSE_MENU_ORDER.length) % PAUSE_MENU_ORDER.length];
            }
        }
        return PAUSE_MENU_ORDER[0];
    }

    private void handlePauseMenuHover(int mouseX, int mouseY) {
        float x = width / 2.0f - (float) (resumeTexture.getWidth() / 4.0f);
        float width = (float) (resumeTexture.getWidth() / 2.0f);
        float itemHeight = getPauseMenuItemHeight();
        for (int i = 0; i < 4; i++) {
            float y = getPauseMenuRowCenterY(i + 1) - itemHeight / 2.0f;
            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + itemHeight) {
                pauseMenuItemSelected = PAUSE_MENU_ORDER[i];
                return;
            }
        }
    }

    private void handleGameOverMenuHover(int mouseX, int mouseY) {
        float scale = getUiScale();
        float buttonScale = 0.9f * scale;
        float restartX = width - gameOverRestartButtonTexture.getWidth() * scale;
        float restartY = gameOverMainMenuButtonTexture.getHeight() * scale;
        float width = gameOverRestartButtonTexture.getWidth() * buttonScale;
        float height = gameOverRestartButtonTexture.getHeight() * buttonScale;
        if (mouseX >= restartX && mouseX <= restartX + width && mouseY >= restartY && mouseY <= restartY + height) {
            gameOverMenuItemSelected = 0;
        }
        else if (mouseX >= this.width - gameOverMainMenuButtonTexture.getWidth() * scale &&
            mouseX <= this.width - gameOverMainMenuButtonTexture.getWidth() * scale + width &&
            mouseY >= 0 && mouseY <= height) {
            gameOverMenuItemSelected = 1;
        }
    }

    private void handleLevelCompleteMenuHover(int mouseX, int mouseY) {
        int maxItems = hasNextLevel ? 2 : 1;
        for (int i = 0; i < maxItems; i++) {
            int order;
            if (hasNextLevel) {
                if (i == 0) {
                    order = 2;
                } else {
                    order = 3;
                }
            } else {
                order = 2;
            }

            float itemWidth = (float) (levelSelectTexture.getWidth() / 2.0f);
            float itemHeight = (float) (levelSelectTexture.getHeight() / 2.0f);
            float itemX = width / 2.0f - (float) (levelSelectTexture.getWidth() / 4.0f);
            boolean nextButton = hasNextLevel && i == 0;
            float itemY = getLevelCompleteButtonY(levelSelectTexture, nextButton, order);

            if (mouseX >= itemX && mouseX <= itemX + itemWidth && mouseY >= itemY && mouseY <= itemY + itemHeight) {
                levelCompleteMenuItemSelected = hasNextLevel ? i : 1;
                return;
            }
        }
    }

    private String handlePauseMenuClick(int mouseX, int mouseY) {
        handlePauseMenuHover(mouseX, mouseY);
        switch (pauseMenuItemSelected) {
            case 0 -> {
                pauseMenuToggle = false;
                audioController.playMusic();
                return "";
            }
            case 1 -> {
                pauseMenuToggle = false;

                audioController.stopMusic();
                return "restart";
            }
            case 2 -> {
                pauseMenuToggle = false;
            screenListener.exitScreen(this, 0);
            }
            case 3 ->  {
                screenListener.exitScreen(this, 1);
            }
        }
        return "";
    }

    private String handleGameOverMenuClick(int mouseX, int mouseY) {
        handleGameOverMenuHover(mouseX, mouseY);
        switch (gameOverMenuItemSelected) {
            case 0 -> {
                gameOverMenuToggle = false;
                audioController.stopMusic();
                audioController.stopSoundEffects();
                return "restart";
            }
            case 1 -> {
                gameOverMenuToggle = false;
                screenListener.exitScreen(this, 0);
                return "";
            }
        }
        return "";
    }

    private String handleLevelCompleteMenuClick(int mouseX, int mouseY) {
        handleLevelCompleteMenuHover(mouseX, mouseY);
        switch (levelCompleteMenuItemSelected) {
            case 0 -> {
                levelCompleteToggle = false;
                audioController.stopMusic();
                screenListener.exitScreen(this, 4);
                return "";
            }
            case 1 -> {
                levelCompleteToggle = false;
                audioController.stopMusic();
                if(hasNextLevel) {
                    screenListener.exitScreen(this, 2);
                }
                else {
                    finalLevelExitClicked = true;
                }
                return "";
            }
        }
        return "";
    }

    public long getMusicTime(){
        return audioController.getPosition();
    }

    public void setTotalTimeTook(long timeTook) {
        this.timeTook = timeTook;
    }

    public void setBestTime(Integer bestTime) {
        this.bestTime = bestTime;
    }
}
