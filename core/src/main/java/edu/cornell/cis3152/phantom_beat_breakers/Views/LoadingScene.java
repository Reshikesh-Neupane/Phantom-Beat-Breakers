/*
 * LoadingScene.java
 *
 * Asset loading is a really tricky problem. If you have a lot of sound or
 * images, it can take a long time to decompress them and load them into memory.
 * If you just have code at the start to load all your assets, your game will
 * look like it is hung at the start.
 *
 * The alternative is asynchronous asset loading. In asynchronous loading, you
 * load a little bit of the assets at a time, but still animate the game while
 * you are loading. This way the player knows the game is not hung, even though
 * he or she cannot do anything until loading is complete. You know those
 * loading screens with the inane tips that want to be helpful? That is
 * asynchronous loading.
 *
 * This player mode provides a basic loading screen.  While you could adapt it
 * for between level loading, it is currently designed for loading all assets
 * at the start of the game.
 *
 * @author: Walker M. White
 * @date: 11/21/2024
 */
package edu.cornell.cis3152.phantom_beat_breakers.Views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ScreenUtils;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.util.ScreenListener;

/**
 * Class that provides a loading screen for the state of the game.
 *
 * This is a fairly generic loading screen that shows the GDIAC logo and a
 * progress bar. Once all assets are loaded, the progress bar is replaced
 * by a play button. You are free to adopt this to your needs.
 */
public class LoadingScene implements Screen {
	/** Default budget for asset loader (do nothing but load 60 fps) */
	private static int DEFAULT_BUDGET = 15;

	// There are TWO asset managers.
	// One to load the loading screen.  The other to load the assets
	/** Internal assets for this loading screen */
	private AssetDirectory internal;
	/** The actual assets to be loaded */
	private AssetDirectory assets;

	/** The drawing camera for this scene */
	private OrthographicCamera camera;
	/** Reference to sprite batch created by the root */
	private SpriteBatch batch;
	/** Affine transform for displaying images */
	private Affine2 affine;
	/** Listener that will update the scene when we are done */
	private ScreenListener listener;

	/** The width of this scene */
	private int width;
	/** The height of this scene */
	private int height;

	/** The constants for arranging images on the screen */
	JsonValue constants;

	/** Scaling factor for when the student changes the resolution. */
	private float scale;
	/** Current progress (0 to 1) of the asset manager */
	private float progress;
	/** The amount of time to devote to loading assets (as opposed to on screen hints, etc.) */
	private int   budget;
    /** What level to go to after loading */
    private String level;

	/** Whether or not this scene is still active */
	private boolean active;


    /** alpha value for fading away */
    private float fadeAlpha;
    /** how long we've held at 100% */
    private float holdTimer;
    /** how long we've been fading away */
    private float fadeTimer;
    /** whether we're fading or not */
    private boolean holding;
    /** whether we're fading or not */
    private boolean fading;
    /** splash texture */
    private Texture splashTexture;


    /** progress bar textures */
    private TextureRegion backLeft, backRight, background;
    private TextureRegion foreLeft, foreRight, foreground;
    /** how long to hold for */
    private static final float HOLD_DURATION = 1.0f;
    /** how long to fade for */
    private static final float FADE_DURATION = 0.5f;


	/**
	 * Returns the budget for the asset loader.
	 *
	 * The budget is the number of milliseconds to spend loading assets each
	 * animation frame. This allows you to do something other than load assets.
	 * An animation frame is ~16 milliseconds. So if the budget is 10, you have
	 * 6 milliseconds to do something else. This is how game companies animate
	 * their loading screens.
	 *
	 * @return the budget in milliseconds
	 */
	public int getBudget() {
		return budget;
	}

	/**
	 * Sets the budget for the asset loader.
	 *
	 * The budget is the number of milliseconds to spend loading assets each
	 * animation frame. This allows you to do something other than load assets.
	 * An animation frame is ~16 milliseconds. So if the budget is 10, you have
	 * 6 milliseconds to do something else. This is how game companies animate
	 * their loading screens.
	 *
	 * @param millis the budget in milliseconds
	 */
	public void setBudget(int millis) {
		budget = millis;
	}


	/**
	 * Returns the asset directory produced by this loading screen
	 *
	 * This asset loader is NOT owned by this loading scene, so it persists even
	 * after the scene is disposed.  It is your responsbility to unload the
	 * assets in this directory.
	 *
	 * @return the asset directory produced by this loading screen
	 */
	public AssetDirectory getAssets() {
		return assets;
	}

    /**
     * Returns the level you are going to next
     */

    public String getLevel() {
        return level;
    }

    /**
	 * Creates a LoadingScene with the default budget, size and position.
	 *
	 * @param file  	The asset directory to load in the background
	 */
	public LoadingScene(String file, String level) {
		this(file, DEFAULT_BUDGET, level);
	}

	/**
	 * Creates a LoadingScene with the default size and position.
	 *
	 * The budget is the number of milliseconds to spend loading assets each
	 * animation frame. This allows you to do something other than load assets.
	 * An animation frame is ~16 milliseconds. So if the budget is 10, you have
	 * 6 milliseconds to do something else. This is how game companies animate
	 * their loading screens.
	 *
	 * @param file  	The asset directory to load in the background
	 * @param millis    The loading budget in milliseconds
	 */
	public LoadingScene(String file, int millis, String level) {
		budget = millis;
        this.level = level;

		// We need these files loaded immediately
		internal = new AssetDirectory( "loading/boot.json" );
		internal.loadAssets();
		internal.finishLoading();

		constants = internal.getEntry( "constants", JsonValue.class );
		resize(Gdx.graphics.getWidth(),Gdx.graphics.getHeight());

		// No progress so far.
		progress = 0;

		affine = new Affine2();

		// Start loading the REAL assets
		assets = new AssetDirectory( file );
		assets.loadAssets();
		active = true;

        fadeAlpha = 1.0f;
        fading = false;
        holding = false;
        fadeTimer = 0f;
        holdTimer = 0f;

        splashTexture = internal.getEntry("splash", Texture.class);
        backLeft   = internal.getEntry("progress.backleft", TextureRegion.class);
        backRight  = internal.getEntry("progress.backright", TextureRegion.class);
        background = internal.getEntry("progress.background", TextureRegion.class);
        foreLeft   = internal.getEntry("progress.foreleft", TextureRegion.class);
        foreRight  = internal.getEntry("progress.foreright", TextureRegion.class);
        foreground = internal.getEntry("progress.foreground", TextureRegion.class);

	}

	/**
	 * Called when this screen should release all resources.
	 */
	public void dispose() {
		internal.unloadAssets();
		internal.dispose();
	}

    /**
     * Sets the sprite batch for this loading scene.
     *
     * If there is no sprite batch, we cannot draw anything
     *
     * @param batch The scene sprite batch
     */
    public void setSpriteBatch(SpriteBatch batch) {
        this.batch = batch;
    }

    /**
     * Returns the sprite batch for this loading scene.
     *
     * If there is no sprite batch, we cannot draw anything
     *
     * @return the sprite batch for this loading scene.
     */
    public SpriteBatch getSpriteBatch() {
        return batch;
    }

    /**
	 * Update the status of this loading scene.
	 *
	 * We prefer to separate update and draw from one another as separate
	 * methods, instead of using the single render() method that LibGDX does.
	 * We will talk about why we prefer this in lecture.
	 *
	 * @param delta Number of seconds since last animation frame
	 */
	private void update(float delta) {
        if (progress < 1.0f) {
            assets.update(budget);
            this.progress = assets.getProgress();
            if (progress >= 1.0f) {
                this.progress = 1.0f;
                holding = true;
            }
        }
        else if (holding) {
            holdTimer += delta;
            if (holdTimer >= HOLD_DURATION) {
                holding = false;
                fading = true;
            }
        }
        else if (fading) {
            fadeTimer += delta;
            fadeAlpha = 1.0f - (fadeTimer / FADE_DURATION);
            if (fadeAlpha <= 0f) {
                fadeAlpha = 0;

                if (listener != null) {
                    listener.exitScreen(this, 0);
                }
            }
        }
	}

	/**
	 * Draw the status of this scene.
	 *
	 * We prefer to separate update and draw from one another as separate
	 * methods, instead of using the single render() method that LibGDX does.
	 * We will talk about why we prefer this in lecture.
	 */
    private void draw() {
        // Cornell colors
        ScreenUtils.clear( 85f/255, 75f/255, 79f/255,1.0f );

        batch.begin(camera);
        batch.setColor(1f, 1f, 1f, fadeAlpha);

        // Height lock the logo
        float textureWidth = splashTexture.getWidth();
        float textureHeight = splashTexture.getHeight();
        float scale = (width * (0.25f+heartBeat())) / textureWidth;
        float scaledW = textureWidth * scale;
        float scaledH = textureHeight * scale;
        float x = (width - scaledW) / 2f;
        float y = height * 0.7f - scaledH / 2f;
        if (splashTexture != null) {
            batch.draw(splashTexture, x, y, scaledW, scaledH);
            drawProgress();
        }

        batch.end();
    }

	/**
	 * Updates the progress bar according to loading progress
	 *
	 * The progress bar is composed of parts: two rounded caps on the end, and
	 * a rectangle in the middle. We adjust the size of the rectangle in the
	 * middle to represent the amount of progress.
	 */
	private void drawProgress() {
		float w = (int)(constants.getFloat( "bar.width" )*width);
		float cx = width/2;
		float cy = (int)(constants.getFloat( "bar.height" )*height);

		// "3-patch" the background
		batch.setColor( 1f, 1f, 1f, fadeAlpha );

		batch.draw(backLeft,cx-w/2, cy, scale*backLeft.getRegionWidth(), scale*backLeft.getRegionHeight());

		batch.draw(backRight,cx+w/2-scale*backRight.getRegionWidth(), cy,
				scale*backRight.getRegionWidth(), scale*backRight.getRegionHeight());

		batch.draw(background, cx-w/2+scale*backLeft.getRegionWidth(), cy,
				w-scale*(backRight.getRegionWidth()+backLeft.getRegionWidth()),
				scale*background.getRegionHeight());

		// "3-patch" the foreground
		batch.draw(foreLeft,cx-w/2, cy,scale*foreLeft.getRegionWidth(), scale*foreLeft.getRegionHeight());

		if (progress > 0) {
			float span = progress*(w-scale*(foreLeft.getRegionWidth()+foreRight.getRegionWidth()));

			batch.draw( foreRight,cx-w/2+scale*foreLeft.getRegionWidth()+span, cy,
					scale*foreRight.getRegionWidth(), scale*foreRight.getRegionHeight());

			batch.draw(foreground, cx-w/2+scale*foreLeft.getRegionWidth(), cy,
					    span, scale*foreground.getRegionHeight());
		} else {
			batch.draw(foreRight, cx-w/2+scale*foreLeft.getRegionWidth(), cy,
					scale*foreRight.getRegionWidth(), scale*foreRight.getRegionHeight());
		}

	}

    private float heartBeat() {
        if (holding && 0.4f <= holdTimer && holdTimer <= 0.8f) {
            float t = (holdTimer % 0.2f);
            return 0.02f * (float) Math.exp(-20f * t);
        }
        return 0;
    }

	// ADDITIONAL SCREEN METHODS
	/**
	 * Called when the Screen should render itself.
	 *
	 * We defer to the other methods update() and draw(). However, it is VERY
	 * important that we only quit AFTER a draw.
	 *
	 * @param delta Number of seconds since last animation frame
	 */
	public void render(float delta) {
		if (active) {
			update(delta);
			draw();
		}
	}

	/**
	 * Called when the Screen is resized.
	 *
	 * This can happen at any point during a non-paused state but will never
	 * happen before a call to show().
	 *
	 * @param width  The new width in pixels
	 * @param height The new height in pixels
	 */
	public void resize(int width, int height) {
		// Compute the drawing scale
		scale = ((float)height)/constants.getFloat( "height" );

		this.width  = width;
		this.height = height;
		if (camera == null) {
			camera = new OrthographicCamera(width,height);
 		} else {
			camera.setToOrtho( false, width, height  );
		}
	}

	/**
	 * Called when the Screen is paused.
	 *
	 * This is usually when it's not active or visible on screen. An Application
	 * is also paused before it is destroyed.
	 */
	public void pause() {
		// TODO Auto-generated method stub

	}

	/**
	 * Called when the Screen is resumed from a paused state.
	 *
	 * This is usually when it regains focus.
	 */
	public void resume() {
		// TODO Auto-generated method stub

	}

	/**
	 * Called when this screen becomes the current screen for a Game.
	 */
	public void show() {
		// Useless if called in outside animation loop
		active = true;
	}

	/**
	 * Called when this screen is no longer the current screen for a Game.
	 */
	public void hide() {
		// Useless if called in outside animation loop
		active = false;
	}

	/**
	 * Sets the ScreenListener for this scene
	 *
	 * The ScreenListener will respond to requests to quit.
	 */
	public void setScreenListener(ScreenListener listener) {
		this.listener = listener;
	}
}
