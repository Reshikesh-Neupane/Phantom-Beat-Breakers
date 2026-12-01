package edu.cornell.cis3152.phantom_beat_breakers.Views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.AudioController;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.InputController;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.util.ScreenListener;

public class LevelSelect implements Screen {

    private ScreenListener listener;

    private int width;
    private int height;
    private SpriteBatch batch;
    private OrthographicCamera camera;

    private int selected = 1;
    private int previousMouseX = -1;
    private int previousMouseY = -1;
    private boolean isHoveringArrow = false;
    private AudioController audioController;

    private Texture background;

    private Texture door;

    private Texture door1;
    private Texture door2;
    private Texture door3;
    private Texture door4;
    private Texture door5;
    private Texture door6;
    private Texture arrowLeft;
    private Texture arrowRight;
    private Texture glowingArrow;
    private Texture mainMenu;
    private Texture goBackTexture;
    private Texture glowingGoBackTexture;

    private Texture mainMenuGlow;
    private static final int GO_TO_MAIN_MENU = 0;
    private static final int GO_TO_LEVEL_1 = 1;
    private static final int GO_TO_LEVEL_2 = 2;
    private static final float DESIGN_WIDTH = 1920f;
    private static final float DESIGN_HEIGHT = 1080f;
    private int maxOptions = 6;

    private InputController input = InputController.getInstance();

    private AssetDirectory assets;

    private float opacity = 1f;

    public LevelSelect(AssetDirectory assets, boolean fromCutScene){
        if (fromCutScene)
            opacity = 0f;
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();
        //System.out.println(width);
        //System.out.println(height);
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, width, height);
        this.assets = assets;

        background = assets.getEntry("levelSelect", Texture.class);
        door = assets.getEntry("door", Texture.class);
        mainMenu = assets.getEntry("quit", Texture.class);
        mainMenuGlow = assets.getEntry("quitGlow", Texture.class);
        audioController = new AudioController(assets, "music/Music_LevelSelection.wav");
        audioController.setLoopingBehavior(true);


        door1 = assets.getEntry("Level Select Door 1", Texture.class);
        door2 = assets.getEntry("Level Select Door 2", Texture.class);
        door3 = assets.getEntry("Level Select Door 3", Texture.class);
        door4 = assets.getEntry("Level Select Door 4", Texture.class);
        door5 = assets.getEntry("Level Select Door 5", Texture.class);
        door6 = assets.getEntry("Level Select Door 6", Texture.class);


        goBackTexture = assets.getEntry("Level Select White Back", Texture.class);
        glowingGoBackTexture = assets.getEntry("Level Select Glowing Back", Texture.class);


        glowingArrow = assets.getEntry("Level Select Glowing Arrow", Texture.class);
        arrowLeft = assets.getEntry("Level Select Arrow Left", Texture.class);
        arrowRight = assets.getEntry("Level Select Arrow Right", Texture.class);




    }

    @Override
    public void show() {
        selected = 1;
        audioController.playMusic();
    }

    @Override
    public void render(float delta) {
        handleInput();

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin(camera);
        opacity += .01f;
        opacity = Math.min(1f, opacity);
        batch.setColor(1f,1f,1f,opacity);

//        batch.draw(background, 0, 0, width, height);

//        float scale = Math.min(width / DESIGN_WIDTH, height / DESIGN_HEIGHT);
//        float menuScale = 0.4f * scale;
//        int doorSizeX = height / 4;
//        int offSetBoarder = width / 5;
//        int offSetDoors = width / 10;

//        for (int i = 1; i < maxOptions; i++) {
//            if (i == selected ) {
//                batch.setColor(1f,1f,1f,1f);
//                batch.draw(door, offSetBoarder + ((i - 1) % 3)*(doorSizeX + offSetDoors), (i < 4) ? height/2 : 0, doorSizeX, doorSizeX*2);
//            } else {
//                batch.setColor(1f,1f,1f,0.6f);
//                batch.draw(door, offSetBoarder + ((i - 1) % 3)*(doorSizeX + offSetDoors), (i < 4) ? height/2 : 0, doorSizeX, doorSizeX*2);
//                batch.setColor(1f,1f,1f,1f);
//
//            }
//        }
//        batch.draw((selected == 0) ? mainMenuGlow : mainMenu ,
//            0 , height*3/4, mainMenu.getWidth() * menuScale, mainMenu.getHeight() * menuScale);

        if(selected <= 3) {
            drawDoor(door1, 0);
            drawDoor(door2, 1);
            batch.draw(door3, 2*width/3-1, 0, width/3, height);
            batch.draw(goBackTexture, 10f, height - width/8f/3f - 10f, width/8f, width/8f/3f);
            float scale = isHoveringArrow ? 1.2f : 1.0f;
            float arrowW = width / 50f * scale;
            float arrowH = width / 20f * scale;
            float arrowX = width - width / 50f - (arrowW - width / 50f) / 2;
            float arrowY = height / 2f - arrowH / 2f;
            batch.draw(arrowRight, arrowX, arrowY, arrowW, arrowH);
        }
        else {
            drawDoor(door4, 0);
            drawDoor(door5, 1);
            batch.draw(door6, 2*width/3-1, 0, width/3, height);
            float scale = isHoveringArrow ? 1.2f : 1.0f;
            float arrowW = width / 50f * scale;
            float arrowH = width / 20f * scale;
            float arrowX = 0 - (arrowW - width / 50f) / 2;
            float arrowY = height / 2f - arrowH / 2f;
            batch.draw(arrowLeft, arrowX, arrowY, arrowW, arrowH);

        }

        switch(selected) {
            case 0 -> {
                batch.draw(glowingGoBackTexture, 10f, height - width/8f/3f - 10f, width/8f, width/8f/3f);
            }
            case 1, 4 -> {
                drawArrows(0);
            }
            case 2, 5-> {
                drawArrows(1);
            }
            case 3, 6 -> {
                drawArrows(2);
            }

        }

        batch.end();
    }

    private void drawDoor(Texture t, int order) {
        batch.draw(t, order*width/3, 0, width/3, height);
    }

    private void drawArrows(int order) {
        batch.draw(glowingArrow, width/6.0f + order*width/3f - width/40f, height * 9.0f / 10.0f, width/20f, width/20f);
    }


    private void handleInput() {
        int mouseX = Gdx.input.getX();
        int mouseY = height - Gdx.input.getY();
        boolean mouseMoved = (mouseX != previousMouseX || mouseY != previousMouseY);



        if (mouseMoved) {
            previousMouseX = mouseX;
            previousMouseY = mouseY;
            if (mouseX >= 10 && mouseX <= 10 + width/8f &&
                mouseY >= height - width/8f/3f - 10 && mouseY <= height - 10) {
                selected = 0;
            } else {
                int doorIndex = mouseX / (width / 3);
                if (doorIndex >= 0 && doorIndex <= 2) {
                    if (selected <= 3) {
                        selected = doorIndex + 1;
                    } else {
                        selected = doorIndex + 4;
                    }
                }
            }
        } else {
            if (input.rightSelect() && selected != maxOptions) {
                selected++;
            } else if (input.leftSelect() && selected != 0) {
                selected--;
            }
        }

        isHoveringArrow = false;
        if (selected <= 3) {
            float arrowWidth = width / 50f;
            float arrowHeight = width / 20f;
            float arrowX = width - arrowWidth;
            float arrowY = height / 2f - arrowHeight / 2f;
            if (mouseX >= arrowX && mouseX <= arrowX + arrowWidth &&
                mouseY >= arrowY && mouseY <= arrowY + arrowHeight) {
                isHoveringArrow = true;
                if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                    selected = 4;
                }
            }
        } else {
            float arrowWidth = width / 50f;
            float arrowHeight = width / 20f;
            float arrowX = 0;
            float arrowY = height / 2f - arrowHeight / 2f;
            if (mouseX >= arrowX && mouseX <= arrowX + arrowWidth &&
                mouseY >= arrowY && mouseY <= arrowY + arrowHeight) {
                isHoveringArrow = true;
                if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                    selected = 3;
                }
            }
        }

        if (input.didEnter() || (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && !isHoveringArrow)) {
            listener.exitScreen(this, selected);
        }
        if(input.didEscape()) {
            listener.exitScreen(this, 0);
        }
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

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {
        audioController.stopMusic();
    }

    @Override
    public void dispose() {
        batch.dispose();
        background.dispose();
        door.dispose();
        audioController.dispose();
    }
}
