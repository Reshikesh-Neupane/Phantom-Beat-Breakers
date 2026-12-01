package edu.cornell.cis3152.phantom_beat_breakers.Views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.InputController;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.InputController.Action;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.util.ScreenListener;

import java.util.function.Consumer;

public class SettingsScene implements Screen {

    private static final int GO_BACK = 0;
    private static final int GO_TO_CALIBRATION = 1;
    private static final float DESIGN_WIDTH = 1920f;
    private static final float DESIGN_HEIGHT = 1080f;
    private static final float CONTENT_X_OFFSET = 80f;
    private static final Color SLIDER_COLOR = Color.valueOf("#e87897");
    private static final Color TEXT_COLOR = Color.BLACK;
    private static final float SLIDER_X = 620f;
    private static final float SLIDER_TOP = 455f;
    private static final float SLIDER_WIDTH = 520f;
    private static final float SLIDER_HEIGHT = 36f;
    private static final float VOLUME_LABEL_TOP_OFFSET = -12f;
    private static final float HOVER_SCALE = 1.08f;
    private static final float KEY_BIND_WIDTH = 130f;
    private static final float KEY_BIND_HEIGHT = 44f;
    private static final float EDIT_BUTTON_SIZE = 48f;
    private static final float EDIT_BUTTON_X_OFFSET = 145f;
    private static final float EDIT_BUTTON_TOP_OFFSET = -2f;
    private static final float HIDDEN_CALIBRATION_SHIFT = -170f;
    private static final float CALIBRATION_KEY_BIND_SHIFT = 115f;
    private static final float HIDDEN_KEY_BIND_SHIFT = 115f;

    private ScreenListener listener;
    private final Screen parent;
    private final Consumer<Float> onVolumeChanged;
    private final Consumer<Float> onSoundEffectVolumeChanged;
    private final boolean showCalibration;
    private int width;
    private int height;
    private float musicVolume;
    private float sfxVolume;
    private boolean draggingVolume;
    private boolean draggingSoundEffectVolume;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private final Texture background;
    private final Texture settingsTitle;
    private final Texture audioCalibratorTitle;
    private final Texture keyBindTexture;
    private final Texture editButtonTexture;
    private final Texture backButtonTexture;
    private final Texture glowingBackButtonTexture;
    private final Texture sfxVolumeTexture;
    private final Texture musicVolumeTexture;
    private final Texture pixel;
    private final BitmapFont font;
    private final GlyphLayout glyphLayout;
    private boolean hoveringBackButton;


    private InputController input = InputController.getInstance();
    /**what key we're currently trying to rebind, null if not rebinding anything */
    private Action rebinding;

    public SettingsScene(Screen parent, AssetDirectory assets, float initialVolume,
                         Consumer<Float> onVolumeChanged, float initialSoundEffectVolume,
                         Consumer<Float> onSoundEffectVolumeChanged, boolean showCalibration) {
        this.parent = parent;
        this.musicVolume = clamp(initialVolume);
        this.onVolumeChanged = onVolumeChanged;
        this.sfxVolume = clamp(initialSoundEffectVolume);
        this.onSoundEffectVolumeChanged = onSoundEffectVolumeChanged;
        this.showCalibration = showCalibration;
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, width, height);
        background = assets.getEntry("Paper Background", Texture.class);
        settingsTitle = assets.getEntry("Settings Screen Title", Texture.class);
        audioCalibratorTitle = assets.getEntry("Settings Screen Audio Calibrator", Texture.class);
        keyBindTexture = assets.getEntry("Settings Screen Rectangle Key Bind", Texture.class);
        editButtonTexture = assets.getEntry("Settings Screen Edit Button", Texture.class);
        backButtonTexture = assets.getEntry("Settings Back Button", Texture.class);
        glowingBackButtonTexture = assets.getEntry("Settings Back Glowing Button", Texture.class);
        sfxVolumeTexture = assets.getEntry("Settings Screen SFX Volume", Texture.class);
        musicVolumeTexture = assets.getEntry("Settings Screen Music Volume", Texture.class);
        font = assets.getEntry("zeyada", BitmapFont.class);
        glyphLayout = new GlyphLayout();
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();
    }

    public Screen getParent() {
        return parent;
    }

    public void setScreenListener(ScreenListener listener) {
        this.listener = listener;
    }

    @Override
    public void render(float delta) {
        if (input.didEscape() || input.didEnter()) {
            listener.exitScreen(this, GO_BACK);
        }
        handleBackButtonInput();
        handleCalibrationButtonInput();
        handleRebindInput();
        handleVolumeInput();

        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin(camera);
        batch.draw(background, 0, 0, width, height);
        drawBackButton();
        drawTexture(settingsTitle, 250, 70, 360);
        if (showCalibration) {
            drawTexture(audioCalibratorTitle, 280, 230, 430);
            drawButton("Recalibrate", 280, 315, 360, 72);
        }
        drawTextureCenteredOnRow(musicVolumeTexture, 280, sliderTop() + VOLUME_LABEL_TOP_OFFSET, SLIDER_HEIGHT, 320f);
        drawSlider(SLIDER_X, sliderTop(), SLIDER_WIDTH, SLIDER_HEIGHT, musicVolume);
        drawTextureCenteredOnRow(sfxVolumeTexture, 280, soundEffectSliderTop() + VOLUME_LABEL_TOP_OFFSET, SLIDER_HEIGHT, 320f);
        drawSlider(SLIDER_X, soundEffectSliderTop(), SLIDER_WIDTH, SLIDER_HEIGHT, sfxVolume);

        drawLabel("Key Binds", 280, keyBindTop(520), 2.0f);
        drawLabel("Player Movement", 290, keyBindTop(615), 1.35f);
        drawKeyBind("Up", (Action.UP), 290, keyBindTop(730));
        drawKeyBind("Down", (Action.DOWN), 535, keyBindTop(730));
        drawKeyBind("Left", (Action.LEFT), 780, keyBindTop(730));
        drawKeyBind("Right", (Action.RIGHT), 1025, keyBindTop(730));
        drawLabelCentered("Dash", 355, keyBindTop(815), 1.0f);
        drawKeyBind("", (Action.DASH), 290, keyBindTop(855));
        drawLabel("Counterattack", 535, keyBindTop(815), 1.0f);
        drawKeyBind("", (Action.COUNTER), 535, keyBindTop(855));
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        batch.setColor(Color.WHITE);
        batch.end();
    }

    private float scale() {
        return Math.min(width / DESIGN_WIDTH, height / DESIGN_HEIGHT);
    }

    private float sx(float x) {
        return (width - DESIGN_WIDTH * scale()) / 2.0f + (x + CONTENT_X_OFFSET) * scale();
    }

    private float sy(float top, float height) {
        return (this.height - DESIGN_HEIGHT * scale()) / 2.0f
                + (DESIGN_HEIGHT - top - height) * scale();
    }

    private float designX(float screenX) {
        return (screenX - (width - DESIGN_WIDTH * scale()) / 2.0f) / scale() - CONTENT_X_OFFSET;
    }

    private float designTop(float screenY) {
        return (screenY - (height - DESIGN_HEIGHT * scale()) / 2.0f) / scale();
    }

    private float shiftedTop(float top) {
        return showCalibration ? top : top + HIDDEN_CALIBRATION_SHIFT;
    }

    private float sliderTop() {
        return shiftedTop(SLIDER_TOP);
    }

    private float soundEffectSliderTop() {
        return shiftedTop(SLIDER_TOP + 95f);
    }

    private float keyBindTop(float top) {
        return shiftedTop(top) + (showCalibration ? CALIBRATION_KEY_BIND_SHIFT : HIDDEN_KEY_BIND_SHIFT);
    }

    private void handleVolumeInput() {
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float x = designX(Gdx.input.getX());
            float y = designTop(Gdx.input.getY());
            draggingVolume = x >= SLIDER_X && x <= SLIDER_X + SLIDER_WIDTH
                    && y >= sliderTop() && y <= sliderTop() + SLIDER_HEIGHT;
            draggingSoundEffectVolume = x >= SLIDER_X && x <= SLIDER_X + SLIDER_WIDTH
                    && y >= soundEffectSliderTop() && y <= soundEffectSliderTop() + SLIDER_HEIGHT;
        }
        if (!Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            draggingVolume = false;
            draggingSoundEffectVolume = false;
        } else if (draggingVolume) {
            musicVolume = Math.round(clamp((designX(Gdx.input.getX()) - SLIDER_X) / SLIDER_WIDTH) * 100f) / 100f;
            onVolumeChanged.accept(musicVolume);
        } else if (draggingSoundEffectVolume) {
            sfxVolume = Math.round(clamp((designX(Gdx.input.getX()) - SLIDER_X) / SLIDER_WIDTH) * 100f) / 100f;
            onSoundEffectVolumeChanged.accept(sfxVolume);
        }
    }

    /** checks if one of the editable keybind controls was clicked */
    private boolean clickedEdit(float x, float top) {
        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
                && (mouseOverDesignRect(x, top, KEY_BIND_WIDTH, KEY_BIND_HEIGHT)
                || mouseOverDesignRect(x + EDIT_BUTTON_X_OFFSET, top + EDIT_BUTTON_TOP_OFFSET,
                EDIT_BUTTON_SIZE, EDIT_BUTTON_SIZE));
    }

    private void handleRebindInput() {
        if (rebinding != null) {
            // waiting for any key press
            for (int k = 0; k < 256; k++) {
                if (Gdx.input.isKeyJustPressed(k)) {
                    //dont carry out any illegal keybinds
                    if (isReserved(k)) {
                        break;
                    }
                    input.rebind(rebinding, k);
                    rebinding = null;
                    break;
                }
            }
            return; // block other input while rebinding
        }

        if (clickedEdit(290,  keyBindTop(730))) rebinding = Action.UP;
        if (clickedEdit(535,  keyBindTop(730))) rebinding = Action.DOWN;
        if (clickedEdit(780,  keyBindTop(730))) rebinding = Action.LEFT;
        if (clickedEdit(1025, keyBindTop(730))) rebinding = Action.RIGHT;
        if (clickedEdit(290,  keyBindTop(855))) rebinding = Action.DASH;
        if (clickedEdit(535,  keyBindTop(855))) rebinding = Action.COUNTER;
    }

    private boolean isReserved(int key) {
        return
            key == Input.Keys.ESCAPE
                || key == Input.Keys.ENTER
                || key == Input.Keys.CONTROL_LEFT
                || key == Input.Keys.CONTROL_RIGHT
                || key == Input.Keys.ALT_LEFT
                || key == Input.Keys.ALT_RIGHT;
    }

    private float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private void handleBackButtonInput() {
        float backWidth = width / 8f;
        float backHeight = backWidth / 3f;
        int mouseX = Gdx.input.getX();
        int mouseY = height - Gdx.input.getY();
        hoveringBackButton = mouseX >= 10 && mouseX <= 10 + backWidth
                && mouseY >= height - backHeight - 10 && mouseY <= height - 10;
        if (hoveringBackButton && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            listener.exitScreen(this, GO_BACK);
        }
    }

    private void handleCalibrationButtonInput() {
        if (!showCalibration || !Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            return;
        }
        if (mouseOverDesignRect(280f, 315f, 360f, 72f)) {
            listener.exitScreen(this, GO_TO_CALIBRATION);
        }
    }

    private boolean mouseOverDesignRect(float x, float top, float drawWidth, float drawHeight) {
        float mouseX = designX(Gdx.input.getX());
        float mouseTop = designTop(Gdx.input.getY());
        return mouseX >= x && mouseX <= x + drawWidth
                && mouseTop >= top && mouseTop <= top + drawHeight;
    }

    private void drawBackButton() {
        float backWidth = width / 8f;
        float backHeight = backWidth / 3f;
        batch.draw(hoveringBackButton ? glowingBackButtonTexture : backButtonTexture,
                10f, height - backHeight - 10f, backWidth, backHeight);
    }

    private void drawTexture(Texture texture, float x, float top, float drawWidth) {
        float drawHeight = drawWidth * texture.getHeight() / texture.getWidth();
        batch.draw(texture, sx(x), sy(top, drawHeight), drawWidth * scale(), drawHeight * scale());
    }

    private void drawTextureScaled(Texture texture, float x, float top, float drawWidth, float drawHeight,
                                   float scaleFactor) {
        float scaledWidth = drawWidth * scaleFactor;
        float scaledHeight = drawHeight * scaleFactor;
        batch.draw(texture, sx(x - (scaledWidth - drawWidth) / 2f),
                sy(top - (scaledHeight - drawHeight) / 2f, scaledHeight),
                scaledWidth * scale(), scaledHeight * scale());
    }

    private void drawTextureCenteredOnRow(Texture texture, float x, float rowTop, float rowHeight, float drawWidth) {
        float drawHeight = drawWidth * texture.getHeight() / texture.getWidth();
        drawTexture(texture, x, rowTop + (rowHeight - drawHeight) / 2f, drawWidth);
    }

    private void drawLabel(String text, float x, float top, float fontScale) {
        font.setColor(TEXT_COLOR);
        font.getData().setScale(fontScale * scale());
        batch.setColor(TEXT_COLOR);
        batch.drawText(text, font, sx(x), sy(top, 0));
        batch.setColor(Color.WHITE);
    }

    private void drawLabelCentered(String text, float centerX, float top, float fontScale) {
        font.setColor(TEXT_COLOR);
        font.getData().setScale(fontScale * scale());
        glyphLayout.setText(font, text);
        batch.setColor(TEXT_COLOR);
        batch.drawText(text, font, sx(centerX) - glyphLayout.width / 2.0f, sy(top, 0));
        batch.setColor(Color.WHITE);
    }

    private void drawButton(String text, float x, float top, float drawWidth, float drawHeight) {
        float hoverScale = mouseOverDesignRect(x, top, drawWidth, drawHeight) ? HOVER_SCALE : 1f;
        batch.setColor(1f, 1f, 1f, 0.75f);
        drawTextureScaled(keyBindTexture, x, top, drawWidth, drawHeight, hoverScale);
        batch.setColor(Color.WHITE);
        drawLabelCentered(text, x + drawWidth / 2f, top + 34, 1.05f * hoverScale);
    }

    private void drawSlider(float x, float top, float drawWidth, float drawHeight, float value) {
        float trackHeight = 6f;
        float knobWidth = 14f;
        float trackTop = top + (drawHeight - trackHeight) / 2f;
        batch.setColor(SLIDER_COLOR.r, SLIDER_COLOR.g, SLIDER_COLOR.b, 0.28f);
        batch.draw(pixel, sx(x), sy(trackTop, trackHeight), drawWidth * scale(), trackHeight * scale());
        batch.setColor(SLIDER_COLOR);
        batch.draw(pixel, sx(x), sy(trackTop, trackHeight), drawWidth * value * scale(), trackHeight * scale());
        batch.draw(pixel, sx(x + drawWidth * value - knobWidth / 2f), sy(top + 3f, drawHeight - 6f),
                knobWidth * scale(), (drawHeight - 6f) * scale());
        batch.setColor(Color.WHITE);
    }

    private void drawKeyBind(String label, Action action, float x, float top) {
        if (!label.isEmpty()) {
            drawLabelCentered(label, x + 65, top - 34, 1.0f);
        }
        boolean hovered = mouseOverDesignRect(x, top, KEY_BIND_WIDTH, KEY_BIND_HEIGHT)
                || mouseOverDesignRect(x + EDIT_BUTTON_X_OFFSET, top + EDIT_BUTTON_TOP_OFFSET,
                EDIT_BUTTON_SIZE, EDIT_BUTTON_SIZE);
        float hoverScale = hovered ? HOVER_SCALE : 1f;
        drawTextureScaled(keyBindTexture, x, top, KEY_BIND_WIDTH, KEY_BIND_HEIGHT, hoverScale);
        //don't draw the letter if we're currently trying to rebind it
        if (rebinding == action) {
            return;
        }
        drawLabelCentered(keyName(action), x + KEY_BIND_WIDTH / 2f, top + 19, 0.82f * hoverScale);
        drawEditButton(x, top, hoverScale);
    }

    private void drawEditButton(float x, float top, float hoverScale) {
        float buttonX = x + EDIT_BUTTON_X_OFFSET;
        float buttonTop = top + EDIT_BUTTON_TOP_OFFSET;
        drawTextureScaled(editButtonTexture, buttonX, buttonTop, EDIT_BUTTON_SIZE, EDIT_BUTTON_SIZE, hoverScale);
    }

    /**
     * returns music volume
     */
    public float getMusicVolume() {return musicVolume;}

    /**
     * returns sound effect volume
     */
    public float getSfxVolume() {return sfxVolume;}

    /**
     * helper method to display the correct letter based on the key binding
     */
    private String keyName(Action action) {
        return Input.Keys.toString(input.getBinding(action));
    }

    @Override public void show() {
        input = InputController.getInstance();
        rebinding = null;
    }
    @Override public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        camera.setToOrtho(false, width, height);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        batch.dispose();
        pixel.dispose();
    }
}
