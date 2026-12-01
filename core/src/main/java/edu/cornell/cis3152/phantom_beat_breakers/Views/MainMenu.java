package edu.cornell.cis3152.phantom_beat_breakers.Views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.TextureData;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.AudioController;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.InputController;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.audio.SoundEffect;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.util.ScreenListener;
import java.util.ArrayList;

public class MainMenu implements Screen {

    /** Screen listener that will update the screen when we are done */
    private ScreenListener listener;

    private int width;
    private int height;
    private SpriteBatch batch;
    private OrthographicCamera camera;

    private Texture background_one;
    private Texture background_two;
    private Texture background_three;
    private Texture background_four;
    private Texture background_five;
    private Texture background_six;
    private int backgroundCounter = 0;

    private Texture title;
    private Texture startButton;
    private Texture settingButton;
    private Texture quitButton;

    private Cursor cursor;
    private Texture cursorTexture;

    private AudioController audioController;
    private AssetDirectory assets;

    private int selected = 0;

    private float buttonX;
    private float buttonYStart;
    private float buttonYSettings;
    private float buttonYQuit;
    private float buttonWidth;
    private float buttonHeight;

    private Texture t1;
    private Texture t2;
    private Texture t3;
    private Texture t4;
    private Texture t5;
    private Texture t6;
    private Texture t7;
    private Texture t8;
    private Texture t9;
    private Texture t10;
    private Texture t11;
    private Texture t12;
    private Texture t13;
    private Texture t14;
    private Texture t15;
    private Texture t16;
    private Texture t17;

    private final BitmapFont font;



    private int cutSceneCounter = 0;
    private boolean startClicked = false;

    private static final int GO_TO_GAME = 1;
    private static final int GO_TO_SETTINGS = 2;
    private static final float DESIGN_WIDTH = 1920f;
    private static final float DESIGN_HEIGHT = 1080f;

    private int pastMouseX;
    private int pastMouseY;

    /**input controller */
    private InputController input = InputController.getInstance();


    public MainMenu(AssetDirectory asset) {
        this.assets = asset;
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();

        background_one = assets.getEntry("Main Menu Background 1", Texture.class);
        background_two = assets.getEntry("Main Menu Background 2", Texture.class);
        background_three = assets.getEntry("Main Menu Background 3", Texture.class);
        background_four = assets.getEntry("Main Menu Background 4", Texture.class);
        background_five = assets.getEntry("Main Menu Background 5", Texture.class);
        background_six = assets.getEntry("Main Menu Background 6", Texture.class);


        title = assets.getEntry("Game Title", Texture.class);
        startButton = assets.getEntry("Main Menu Start Button", Texture.class);
        settingButton = assets.getEntry("Main Menu Setting Button", Texture.class);
        quitButton = assets.getEntry("Main Menu Quit Button", Texture.class);
        audioController = new AudioController(assets, "music/Music_Mainmenu.wav");
        audioController.setLoopingBehavior(true);
        audioController.addSound("Button Click");

        cursorTexture = assets.getEntry("Cursor", Texture.class);

        if (!cursorTexture.getTextureData().isPrepared()) {
            cursorTexture.getTextureData().prepare();
        }
        Pixmap cursorMap = cursorTexture.getTextureData().consumePixmap();
        Pixmap sizedCursorMap = new Pixmap(32,32, cursorMap.getFormat());
        sizedCursorMap.drawPixmap(cursorMap, 0, 0, cursorMap.getWidth(), cursorMap.getHeight(), 0, 0, 32, 32);
        cursor = Gdx.graphics.newCursor(sizedCursorMap, 5, 5);
        cursorMap.dispose();
        Gdx.graphics.setCursor(cursor);

        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, width, height);

        t1 = assets.getEntry("Intro Cut Scene 1", Texture.class);
        t2 = assets.getEntry("Intro Cut Scene 2", Texture.class);
        t3 = assets.getEntry("Intro Cut Scene 3", Texture.class);
        t4 = assets.getEntry("Intro Cut Scene 4", Texture.class);
        t5 = assets.getEntry("Intro Cut Scene 5", Texture.class);
        t6 = assets.getEntry("Intro Cut Scene 6", Texture.class);
        t7 = assets.getEntry("Intro Cut Scene 7", Texture.class);
        t8 = assets.getEntry("Intro Cut Scene 8", Texture.class);
        t9 = assets.getEntry("Intro Cut Scene 9", Texture.class);
        t10 = assets.getEntry("Intro Cut Scene 10", Texture.class);
        t11 = assets.getEntry("Intro Cut Scene 11", Texture.class);
        t12 = assets.getEntry("Intro Cut Scene 12", Texture.class);
        t13 = assets.getEntry("Intro Cut Scene 13", Texture.class);
        t14 = assets.getEntry("Intro Cut Scene 14", Texture.class);
        t15 = assets.getEntry("Intro Cut Scene 15", Texture.class);
        t16 = assets.getEntry("Intro Cut Scene 16", Texture.class);
        t17 = assets.getEntry("Intro Cut Scene 17", Texture.class);

        font = (BitmapFont) assets.getEntry("dance", BitmapFont.class);

    }

    @Override
    public void show() {
        selected = 0;
        audioController.playMusic();
        Gdx.app.log("MainMenu", "show() called");
    }

    @Override
    public void render(float delta) {
        handleInput();

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin(camera);

        if(startClicked) {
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
            else if (cutSceneCounter < 240) {
                batch.draw(t12, 0, 0, width, height);

            }
            else if (cutSceneCounter < 260) {
                batch.draw(t13, 0, 0, width, height);

            }
            else if (cutSceneCounter < 280) {
                batch.draw(t14, 0, 0, width, height);

            }
            else if (cutSceneCounter < 300) {
                batch.draw(t15, 0, 0, width, height);

            }
            else if (cutSceneCounter < 320) {
                batch.draw(t16, 0, 0, width, height);

            }
            else if (cutSceneCounter < 340) {
                batch.draw(t17, 0, 0, width, height);

            }
            else if(cutSceneCounter < 440) {
                batch.setColor(1f,1f, 1f, 1f - Math.abs((cutSceneCounter - 340)/100f));
                batch.draw(t17, 0, 0, width, height);
                batch.setColor(1f,1f,1f,1f);
            }
            else {
                startClicked = false;
                cutSceneCounter = 0;
                listener.exitScreen(this, GO_TO_GAME);
            }
            font.getData().setScale(1.25f);
            batch.setColor(Color.WHITE);
            batch.drawText("Press Enter to Skip", font, width - 500, 70);
            cutSceneCounter++;
        } else {
            float scale = Math.min(width / DESIGN_WIDTH, height / DESIGN_HEIGHT);
            float titleScale = 0.65f * scale;
            buttonX = title.getWidth() * 0.12f * scale;
            float buttonBaseY = height - title.getHeight() * 0.55f * scale - 100f * scale;
            float buttonBottomPadding = 24f * scale;
            float buttonStackHeight = startButton.getHeight() + settingButton.getHeight() + quitButton.getHeight();
            float buttonScale = Math.min(0.3f * scale, (buttonBaseY - buttonBottomPadding) / buttonStackHeight);
            buttonWidth = startButton.getWidth() * buttonScale;
            buttonHeight = startButton.getHeight() * buttonScale;
            float buttonY = buttonBaseY;

            if (backgroundCounter < 6) {
                batch.draw(background_one, 0, 0, width, height);
            } else if (backgroundCounter < 12) {
                batch.draw(background_two, 0, 0, width, height);
            } else if (backgroundCounter < 18) {
                batch.draw(background_three, 0, 0, width, height);
            } else if (backgroundCounter < 24) {
                batch.draw(background_four, 0, 0, width, height);
            } else if (backgroundCounter < 30) {
                batch.draw(background_five, 0, 0, width, height);
            } else {
                batch.draw(background_six, 0, 0, width, height);
                backgroundCounter = 0;
            }

            batch.draw(title, 20f * scale, height - title.getHeight() * titleScale,
                title.getWidth() * titleScale, title.getHeight() * titleScale);

            //float centerX = width / 2f;
            //float startY = height / 2f;
            //float settingsY = startY - startButton.getHeight() - 30;

            batch.setColor(selected == 0 ? 1.1f : 0.7f, selected == 0 ? 1.1f : 0.7f, selected == 0 ? 1.1f : 0.7f, 1f);
            buttonY -= startButton.getHeight() * buttonScale;
            buttonYStart = buttonY;
            batch.draw(startButton, buttonX, buttonY,
                startButton.getWidth() * buttonScale, startButton.getHeight() * buttonScale);

            batch.setColor(selected == 1 ? 1.1f : 0.7f, selected == 1 ? 1.1f : 0.7f, selected == 1 ? 1.1f : 0.7f, 1f);
            buttonY -= settingButton.getHeight() * buttonScale;
            buttonYSettings = buttonY;
            batch.draw(settingButton, buttonX, buttonY,
                settingButton.getWidth() * buttonScale, settingButton.getHeight() * buttonScale);

            batch.setColor(selected == 2 ? 1.1f : 0.7f, selected == 2 ? 1.1f : 0.7f, selected == 2 ? 1.1f : 0.7f, 1f);
            buttonY -= quitButton.getHeight() * buttonScale;
            buttonYQuit = buttonY;
            batch.draw(quitButton, buttonX, buttonY,
                quitButton.getWidth() * buttonScale, quitButton.getHeight() * buttonScale);

            batch.setColor(1f, 1f, 1f, 1f);
            backgroundCounter++;
        }

        batch.end();

        if (startClicked && input.didEnter() && cutSceneCounter >= 30) {
            cutSceneCounter = 0;
            startClicked = false;
            listener.exitScreen(this, GO_TO_GAME);
        }
    }


    private void handleInput() {
        checkMouseHover();

        if (input.downSelect()) {
            if(selected == 2) {
                selected = 0;
            }
            else{
                selected++;
            }
            audioController.playSound("Button Click", 1.0f);
        }
        if (input.upSelect()) {
            if(selected <= 0) {
                selected = 2;
            }
            else{
                selected--;
            }
            audioController.playSound("Button Click", 1.0f);
        }

        if (input.didEnter() || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (listener == null) return;
            if(selected == 0) {
                audioController.pauseMusic();
                startClicked = true;
            }
            else if(selected == 1) {
                listener.exitScreen(this, GO_TO_SETTINGS);
            }
            else if (selected != -1){
                listener.exitScreen(this, 3);
            }
        }

    }

    private void checkMouseHover() {
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.input.getY();

        float worldMouseY = height - mouseY;

        if (pastMouseX != mouseX || pastMouseY != mouseY) {
            int prevSelected = selected;
            if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth &&
                worldMouseY >= buttonYStart && worldMouseY <= buttonYStart + buttonHeight) {
                selected = 0;
            } else if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth &&
                worldMouseY >= buttonYSettings && worldMouseY <= buttonYSettings + buttonHeight) {
                selected = 1;
            } else if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth &&
                worldMouseY >= buttonYQuit && worldMouseY <= buttonYQuit + buttonHeight) {
                selected = 2;
            } else {
                selected = -1;
            }
            if (selected != prevSelected && selected != -1) {
                audioController.playSound("Button Click", 1.0f);
            }
        }
        pastMouseX = mouseX;
        pastMouseY = mouseY;
    }

    public void setScreenListener(ScreenListener listener) {
        this.listener = listener;
    }

    public void setMusicVolume(float volume) {
        audioController.setMusicVolume(volume);
    }

    @Override
    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        camera.setToOrtho(false, width, height);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {
        audioController.stopMusic();
    }

    @Override
    public void dispose() {
        batch.dispose();
        background_one.dispose();
        background_two.dispose();
        background_three.dispose();
        background_four.dispose();
        background_five.dispose();
        background_six.dispose();
        title.dispose();
        startButton.dispose();
        settingButton.dispose();
        quitButton.dispose();
        audioController.dispose();
    }
}
