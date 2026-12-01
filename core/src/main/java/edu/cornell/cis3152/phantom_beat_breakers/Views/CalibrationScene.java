package edu.cornell.cis3152.phantom_beat_breakers.Views;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.*;
import edu.cornell.cis3152.phantom_beat_breakers.Models.CalibrationSession;
import edu.cornell.cis3152.phantom_beat_breakers.Models.CueScheduler;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.util.ScreenListener;

import java.util.Random;

public class CalibrationScene implements Screen {

    /** App state */
    enum State { IDLE, COUNT_DOWN, WARMUP, WAITING_FOR_CUE, WAITING_FOR_TAP, RESULTS}

    /** lower bound limit for latency value in ms; values below this are ignored for pre-firing */
    private static final long LOWER_BOUND = -150;
    /** upper bound limit for latency value in ms; values above this are ignored for missed cues */
    private static final long UPPER_BOUND = 300L;
    /**time in milliseconds needed to render a tap useless */
    private static final long TIMEOUT = 450L;
    /** number of cues provided per session */
    private static final int ROUNDS = 10;
    /** interval between cues in ms */
    private static final long CUE_INTERVAL = 750;
    /** metronome size while waiting for the cue */
    private static final float METRONOME_SIZE = 1f / 5f;
    /** metronome size when the cue is active */
    private static final float BEAT_METRONOME_SIZE = 1f / 4f;
    /** Sprite batch for drawing */
    private SpriteBatch spriteBatch;
    /** Camera for drawing in screen coordinates */
    private OrthographicCamera camera;
    /** Current screen width */
    private int width;
    /** Current screen height */
    private int height;
    /** control code for switching to MainMenu */
    private static final int GO_TO_MAINMENU = 3;
    /** control code for switching to MainMenu */
    private static final int GO_TO_GAME = 0;
    /** control code for switching to LOADING, is ever only called when it is a fresh launch */
    private static final int GO_TO_LOADING = 1;

    /** current calibration session */
    private final CalibrationSession session = new CalibrationSession(LOWER_BOUND, UPPER_BOUND);
    /** sound that plays */
    private final Sound cue;
    /** cue scheduler */
    private CueScheduler cueScheduler;
    /** latency value */
    private long latencyMs;
    /** standard deviation value */
    private long sigmaMs;

    /** font for displaying titles */
    private final Texture titleTexture;
    /** font for displaying text */
    private BitmapFont font;
    /** Used to measure text before drawing it */
    private GlyphLayout layout;
    /** texture for background */
    private final Texture backgroundTexture;
    /** texture for space instruction */
    private final Texture spaceInstructionTexture;
    /** texture for space bar */
    private final Texture spaceButtonTexture;
    /** texture for get ready text */
    private final Texture getReady;
    /** texture for tap text */
    private final Texture tap;
    /** texture for metronome center */
    private final Texture center;
    /** texture for press r instruction */
    private final Texture rInstruction;
    /** texture for latency */
    private final Texture latencyTexture;
    /** texture for std dev */
    private final Texture stdDevTexture;
    /** texture for good to go */
    private final Texture goodToGo;
    /** texture for feedback alright */
    private final Texture feedbackAlright;
    /** texture for feedback bad */
    private final Texture feedbackBad;
    /** texture for feedback ew */
    private final Texture feedbackEw;
    /** texture for feedback good */
    private final Texture feedbackGood;
    /** texture for feedback i guess */
    private final Texture feedbackIGuess;
    /** texture for feedback meh */
    private final Texture feedbackMeh;
    /** texture for feedback ok */
    private final Texture feedbackOk;
    /** texture for feedback okay */
    private final Texture feedbackOkay;
    /** texture for feedback perfect */
    private final Texture feedbackPerfect;
    /** texture for feedback say wallabi */
    private final Texture feedbackSayWallabi;
    /** texture for feedback way off */
    private final Texture feedbackWayOff;
    /** texture for feedback what */
    private final Texture feedbackWhat;
    /** text message for displaying feedback */
    private Texture feedback;
    /** Randomized messages for okay performance */
    private final Texture[] okays;
    /** Randomized messages for bad performance */
    private final Texture[] bads;
    /** texture for back button */
    private final Texture backButtonTexture;
    /** texture for back button (hover glow) */
    private final Texture glowingBackButtonTexture;
    
    /** number of rounds completed so far */
    private int roundsCompleted = 0;

    /** feedback x pos */
    private int feedbackX;

    /** feedback y pos */
    private int feedbackY;

    /** random for pos */
    private Random random = new Random();

    /** countdown variable */
    private long countdown;
    /** time when countdown began */
    private long countdownBegin;
    /** app state */
    private State state;
    /** boolean for checking if the player has already tapped this round */
    private boolean isTappedThisRound;

    /** extra logic for showing the "Tap!" indicator */
    private long tapDisplayTimer = 0L;
    private boolean showTap;

    /** warmup before taking in user input */
    private static final int WARMUP_ROUNDS = 4;
    private static int remainingWarmupRounds = 0;
    /** play the warmup cues only the first time */
    private boolean firstWarmup = true;
    /**warmup text fading away */
    private float warmupTextAlpha = 1f;
    private long warmupFadeStartMs = -1L;
    private static final long WARMUP_FADE_MS = 600L;

    /** back button stuff */
    private boolean hoveringBackButton;


    /**

    /** Screen listener that will update the screen when we are done */
    private ScreenListener listener;

    /** Screen that led to the calibration scene */
    private Screen parent;
    /**
     * Starts a calibration session.
     */
    public void startSession() {
        roundsCompleted = 0;
        state = State.WAITING_FOR_CUE;
        feedback = null;
        cueScheduler.schedule(CUE_INTERVAL, session.getOffset());
    }

    /**
     * Begins warmup phase: plays WARMUP_ROUNDS beats at the normal interval
     * before accepting any user input. The beat timing continues seamlessly
     * into the real session so the player can lock onto the rhythm first.
     */
    public void startWarmup() {
        remainingWarmupRounds = WARMUP_ROUNDS;
        warmupTextAlpha = 1f;
        warmupFadeStartMs = -1L;
        state = State.WARMUP;
        cueScheduler.schedule(CUE_INTERVAL, 0);
    }

    /**
     * Exits calibration cleanly: clears any recorded deltas so a mid-session
     * quit doesn't corrupt the stored latency, then navigates to the parent screen.
     */
    private void goBack() {
        session.reset();
        firstWarmup = true;
        if (parent == null) {
            listener.exitScreen(this, GO_TO_LOADING);
        } else {
            listener.exitScreen(this, (parent.getClass() == MainMenu.class || parent.getClass() == LoadingScene.class)
                ? GO_TO_MAINMENU : GO_TO_GAME);
        }
    }

    /**
     * Tracks hover state and handles click on the back button.
     * Mirrors the same layout used in SettingsScene.
     */
    private void handleBackButtonInput() {
        float backWidth = width / 8f;
        float backHeight = backWidth / 3f;
        int mouseX = Gdx.input.getX();
        int mouseY = height - Gdx.input.getY();
        hoveringBackButton = mouseX >= 10 && mouseX <= 10 + backWidth
            && mouseY >= height - backHeight - 10 && mouseY <= height - 10;
        if (hoveringBackButton && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            goBack();
        }
    }

    /** Draws the back button in the top-left corner, glowing on hover. */
    private void drawBackButton() {
        float backWidth = width / 8f;
        float backHeight = backWidth / 3f;
        spriteBatch.draw(hoveringBackButton ? glowingBackButtonTexture : backButtonTexture,
            10f, height - backHeight - 10f, backWidth, backHeight);
    }


    /**
     * Advances the round based on user performance.
     * Lack of any user input is ignored.
     * If the player pressed the button before the sound is cued, don't cue the next sound just yet
     * @param delta time difference between sound cue and player input
     * @param isEarly whether the user ended up tapping early
     */
    public void advanceRound(Long delta, boolean isEarly) {
        Random random = new Random();
        if (delta != null) {
            showTap = true;
            tapDisplayTimer = System.currentTimeMillis();
            session.trackDelta(delta);
            isTappedThisRound = true;
            roundsCompleted++;
            placeFeedbackAroundMetronome();
            if (Math.abs(delta) <= 50) {
                feedback = feedbackPerfect;
            }
            else if (Math.abs(delta) <= 100) {
                feedback = feedbackGood;
            }
            else if (Math.abs(delta) <= 150) {
                feedback = okays[random.nextInt(okays.length)];
            }
            else {
                feedback = bads[random.nextInt(bads.length)];
            }
        }
        // else if (!isTappedThisRound) {
        //   feedback = "Missed!";
        //}

        if (roundsCompleted >= ROUNDS) {
            session.advance();
            state = State.RESULTS;
        }
        else {
            if (!isEarly) {
                isTappedThisRound = false;
                cueScheduler.schedule(CUE_INTERVAL, session.getOffset());
            }

            state = State.WAITING_FOR_CUE;
        }
    }

    /** Randomly places feedback near, but not on top of, the metronome center. */
    private void placeFeedbackAroundMetronome() {
        float metronomeSize = width * METRONOME_SIZE;
        float metronomeX = width / 2f - metronomeSize / 2f;
        float metronomeY = height / 2f - metronomeSize;
        float feedbackWidth = width / 5f;
        float feedbackHeight = height / 5f;
        float padding = 48f * Math.min(width / 1920f, height / 1080f);
        float x;
        float y;

        switch (random.nextInt(2)) {
            case 0:
                x = metronomeX - feedbackWidth - padding;
                y = randomBetween(metronomeY, metronomeY + metronomeSize - feedbackHeight);
                break;
            default:
                x = metronomeX + metronomeSize + padding;
                y = randomBetween(metronomeY, metronomeY + metronomeSize - feedbackHeight);
                break;
        }

        feedbackX = Math.round(Math.max(0, Math.min(x, width - feedbackWidth)));
        feedbackY = Math.round(Math.max(0, Math.min(y, height - feedbackHeight)));
    }

    private float randomBetween(float min, float max) {
        return max <= min ? min : random.nextFloat(min, max);
    }

    @Override
    public void show() {

    }

    /**
     * Returns if the player presses space or left click.
     * @return whether player pressed space or left click
     */
    public boolean getAction() {
        boolean mousePressed = Gdx.input.isButtonPressed(0);
        boolean keyboardPressed = Gdx.input.isKeyJustPressed(Keys.SPACE);
        return mousePressed || keyboardPressed;
    }

    /**
     * Drawing pass.
     * @param delta The time in seconds since the last render
     */
    @Override
    public void render(float delta) {
        spriteBatch.begin(camera);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        spriteBatch.draw(backgroundTexture, 0,0, width, height);

        boolean pressed = getAction();

        // ESC or back button always exits, clearing any in-progress deltas
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            goBack();
            return;
        }
        handleBackButtonInput();

        latencyMs = session.getLatency();
        sigmaMs = (int) session.getSigma();

        switch (state) {
            case IDLE:
                if (Gdx.input.isKeyJustPressed(Keys.ENTER)) {
                    if (parent == null) {
                        listener.exitScreen(this, GO_TO_LOADING);
                    } else {
                        listener.exitScreen(this, (parent.getClass() == MainMenu.class || parent.getClass() == LoadingScene.class)
                            ? GO_TO_MAINMENU : GO_TO_GAME);
                    }
                }
                if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                    countdownBegin = System.nanoTime();
                    state = State.COUNT_DOWN;
                }
                break;
            case COUNT_DOWN:
                countdown = System.nanoTime();
                if ((countdown - countdownBegin)/1_000_000L >= 1000) {
                    cueScheduler = new CueScheduler(cue);
                    if (firstWarmup) {
                        firstWarmup = false;
                        startWarmup();
                    }
                    else {
                        startSession();
                    }
                }
                break;
            case WARMUP:
                // Play beats without recording input; once all warmup beats have fired,
                // transition into the real session so the rhythm is already established.
                if (cueScheduler.update()) {
                    showTap = true;
                    tapDisplayTimer = System.currentTimeMillis();
                    remainingWarmupRounds--;
                    if (remainingWarmupRounds <= 0) {
                        warmupFadeStartMs = System.currentTimeMillis();
                    } else {
                        cueScheduler.schedule(CUE_INTERVAL, 0);
                    }
                }
                if (warmupFadeStartMs >= 0) {
                    long elapsed = System.currentTimeMillis() - warmupFadeStartMs;
                    warmupTextAlpha = Math.max(0f, 1f - elapsed / (float) WARMUP_FADE_MS);
                    if (elapsed >= WARMUP_FADE_MS) {
                        startSession(); // transition only after fade completes
                    }
                }
                break;


            case WAITING_FOR_CUE:
                long del = cueScheduler.measureDelta();
                //this is for when user taps in early, while the cue still hasn't played
                //need to make sure taps pressed way too early aren't accounted for
                if (pressed && !isTappedThisRound && del >= LOWER_BOUND) {
                    advanceRound(del, true);
                }
                if (cueScheduler.update()) {
                    state = State.WAITING_FOR_TAP;
                }
                break;
            case WAITING_FOR_TAP:
                if (System.nanoTime() - cueScheduler.getScheduledAt() > TIMEOUT * 1_000_000L) {
                    advanceRound(null, false);
                }
                if (pressed && !isTappedThisRound) {
                    advanceRound(cueScheduler.measureDelta(), false);
                }
                break;
            case RESULTS:
                if (Gdx.input.isKeyJustPressed(Keys.R)) {
                    session.reset();
                    state = State.IDLE;
                }
                if (Gdx.input.isKeyJustPressed(Keys.ENTER)) {
                    if (parent == null) {
                        listener.exitScreen(this, GO_TO_LOADING);
                    } else {
                        listener.exitScreen(this, (parent.getClass() == MainMenu.class || parent.getClass() == LoadingScene.class)
                            ? GO_TO_MAINMENU : GO_TO_GAME);
                    }
                }
                break;
        }
        //spriteBatch.draw(titleTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        if ((showTap && System.currentTimeMillis() - tapDisplayTimer >= TIMEOUT) || state == State.RESULTS) {
            showTap = false;
        }

        //draw the back button
        drawBackButton();
        switch (state) {

            case IDLE:
                spriteBatch.draw(titleTexture, 0,0, width, height);
                spriteBatch.draw(spaceInstructionTexture, 0,0, width, height);
                spriteBatch.draw(spaceButtonTexture, 0,0, width, height);
                break;
            case COUNT_DOWN:
                if ((countdown - countdownBegin)/1_000_000 >= 500) {
                    // spriteBatch.drawText("3", font, width*2/3f, 0); //TODO IDK WHY THIS NOT SHOWING UP
                }
                else {
                    // spriteBatch.drawText("2", font, width*2/3f, 0);  //TODO IDK WHY THIS NOT SHOWING UP

                }
                break;
            case WARMUP: {
                String warmupText = "Press space or click on the beat";
                //set font bigger
                font.getData().setScale(1.5f);
                layout.setText(font, warmupText);
                float textX = (width - layout.width) / 2f;
                float textY = height / 2f + layout.height + width * BEAT_METRONOME_SIZE / 2;
                font.setColor(0f, 0f, 0f, warmupTextAlpha);
                spriteBatch.setColor(0f, 0f, 0f, warmupTextAlpha);
                spriteBatch.drawText(warmupText, font, textX, textY);
                font.setColor(Color.BLACK); // reset alpha for other draw calls
                spriteBatch.setColor(Color.WHITE);
                //set font back
                font.getData().setScale(1f);
                if (showTap) {
                    float beatMetronomeSize = width * BEAT_METRONOME_SIZE;
                    float metronomeCenterY = height/2f - width * METRONOME_SIZE/2f;
                    spriteBatch.draw(center, width/2f - beatMetronomeSize/2f,
                        metronomeCenterY - beatMetronomeSize/2f,
                        beatMetronomeSize,
                        beatMetronomeSize);
                }
                else {
                    float metronomeSize = width * METRONOME_SIZE;
                    spriteBatch.draw(center, width / 2f - metronomeSize / 2f,
                        height / 2f - metronomeSize,
                        metronomeSize,
                        metronomeSize);
                }
                break; // without this, execution falls through into WAITING_FOR_CUE
            }
            case WAITING_FOR_CUE:
                spriteBatch.draw(getReady, 0,0, width*2/3f, height);
                // spriteBatch.drawText("1", font, width*2/3f, 0);  //TODO IDK WHY THIS NOT SHOWING UP
                if (showTap) {
                    spriteBatch.draw(tap, width*2/3f, 0, width*1/3f, height);
                    float beatMetronomeSize = width * BEAT_METRONOME_SIZE;
                    float metronomeCenterY = height/2f - width * METRONOME_SIZE/2f;
                    spriteBatch.draw(center, width/2f - beatMetronomeSize/2f,
                        metronomeCenterY - beatMetronomeSize/2f,
                        beatMetronomeSize,
                        beatMetronomeSize);
                }
                else {
                    float metronomeSize = width * METRONOME_SIZE;
                    spriteBatch.draw(center, width / 2f - metronomeSize / 2f,
                        height / 2f - metronomeSize,
                        metronomeSize,
                        metronomeSize);
                }
                if(feedback != null) {
                    spriteBatch.draw(feedback,
                        feedbackX,
                        feedbackY,
                        width / 5f, height / 5f);
                }
                break;
            case WAITING_FOR_TAP:
                spriteBatch.draw(getReady, 0,0, width*2/3f, height);
                spriteBatch.draw(tap, width*2/3f, 0, width*1/3f, height);
                float beatMetronomeSize = width * BEAT_METRONOME_SIZE;
                float metronomeCenterY = height/2f - width * METRONOME_SIZE/2f;
                spriteBatch.draw(center, width/2f - beatMetronomeSize/2f,
                    metronomeCenterY - beatMetronomeSize/2f,
                    beatMetronomeSize,
                    beatMetronomeSize);
                if(feedback != null) {
                    spriteBatch.draw(feedback,
                        feedbackX,
                        feedbackY,
                        width / 5f, height / 5f);
                }
                break;
            case RESULTS:
                if (sigmaMs < 50) {
                    spriteBatch.draw(goodToGo, 0,-50f, width, height);
                }
                else {
                    spriteBatch.draw(rInstruction, 0,0, width, height);

                }
                spriteBatch.draw(latencyTexture, 0,0, width, height);
                spriteBatch.draw(stdDevTexture, 0,0, width, height);
                font.setColor(Color.BLACK);
                spriteBatch.setColor(Color.BLACK);
                String latencyText = latencyMs + " ms";
                layout.setText(font, latencyText);
                spriteBatch.drawText(latencyText,
                    font,
                    width * 0.425f,
                    height * 0.63f);
                String sigmaText = sigmaMs + " ms";
                layout.setText(font, sigmaText);
                spriteBatch.drawText(sigmaText,
                    font,
                    width * 0.425f,
                    height * 0.29f);
                spriteBatch.setColor(Color.WHITE);
                break;
        }
        spriteBatch.end();
    }

    /**
     * Returns the calculated latency
     * @return latency value in ms
     */
    public long getLatencyMs() { return latencyMs; }

    @Override
    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        camera.setToOrtho(false, width, height);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }

    public void setScreenListener(ScreenListener listener) {
        this.listener = listener;
    }

    /**
     * Constructor.
     */
    public CalibrationScene(Screen parent, AssetDirectory assets) {
        this.parent = parent;
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();
        cue = Gdx.audio.newSound(Gdx.files.internal("cue.wav"));

        backgroundTexture = assets.getEntry("Paper Background", Texture.class);
        titleTexture = assets.getEntry("Calibrator Title", Texture.class);
        spaceInstructionTexture = assets.getEntry("Calibrator Space Instruction", Texture.class);
        spaceButtonTexture = assets.getEntry("Calibrator Space Button", Texture.class);
        getReady = assets.getEntry("Calibrator Get Ready", Texture.class);
        tap = assets.getEntry("Calibrator Tap", Texture.class);
        center = assets.getEntry("Metronome Center", Texture.class);
        rInstruction = assets.getEntry("Calibrator Results R Instruction", Texture.class);
        latencyTexture = assets.getEntry("Calibrator Results Latency", Texture.class);
        stdDevTexture = assets.getEntry("Calibrator Results Standard Deviation", Texture.class);
        feedbackAlright = assets.getEntry("Calibrator Feedback Alright", Texture.class);
        feedbackBad = assets.getEntry("Calibrator Feedback Bad", Texture.class);
        feedbackEw = assets.getEntry("Calibrator Feedback Ew", Texture.class);
        feedbackGood = assets.getEntry("Calibrator Feedback Good", Texture.class);
        feedbackIGuess = assets.getEntry("Calibrator Feedback I Guess", Texture.class);
        feedbackMeh = assets.getEntry("Calibrator Feedback Meh", Texture.class);
        feedbackOk = assets.getEntry("Calibrator Feedback Ok", Texture.class);
        feedbackOkay = assets.getEntry("Calibrator Feedback Okay", Texture.class);
        feedbackPerfect = assets.getEntry("Calibrator Feedback Perfect", Texture.class);
        feedbackSayWallabi = assets.getEntry("Calibrator Feedback Say Wallabi", Texture.class);
        feedbackWayOff = assets.getEntry("Calibrator Feedback Way Off", Texture.class);
        feedbackWhat = assets.getEntry("Calibrator Feedback What", Texture.class);
        goodToGo = assets.getEntry("Calibrator Results Good To Go", Texture.class);
        backButtonTexture = assets.getEntry("Settings Back Button", Texture.class);
        glowingBackButtonTexture = assets.getEntry("Settings Back Glowing Button", Texture.class);


        okays = new Texture[]{feedbackOkay, feedbackOk, feedbackIGuess, feedbackMeh,
            feedbackAlright};
        bads = new Texture[]{feedbackEw, feedbackWayOff, feedbackBad, feedbackWhat, feedbackSayWallabi};

        placeFeedbackAroundMetronome();



        font = (BitmapFont) assets.getEntry("zeyada", BitmapFont.class);
        if(font != null) {
            font.getData().setScale(2f);
            font.setColor(Color.BLACK);
        }
        layout = new GlyphLayout();
        feedback = null;

        isTappedThisRound = false;


        spriteBatch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, width, height);


        state = State.IDLE;
    }
}
