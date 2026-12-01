package edu.cornell.cis3152.phantom_beat_breakers;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.AudioController;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.InputController;
import edu.cornell.cis3152.phantom_beat_breakers.Controllers.InputController.Action;
import edu.cornell.cis3152.phantom_beat_breakers.Views.*;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.util.SandboxFileHandleResolver;
import edu.cornell.gdiac.util.ScreenListener;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.List;

public class GDXRoot extends Game implements ScreenListener {


    /** Calibration Scene at the beginning of the game */
    private SpriteBatch batch;
    private Texture image;
    private Conductor music;

    public GDXRoot() {}
    private GameScene gameScene;
    private MainMenu mainMenu;
    private LevelSelect levelSelect;
    private CalibrationScene calibrationScene;
    private SettingsScene settingsScene;
    private LoadingScene loading;
    private long delay;
    private SaveHandler saveHandler;

    private String[] currentTheme = {"Ski Lodge", "Ski Lodge", "Library", "Green House", "Bathroom", "Theatre"};
    private Integer[] bestTimes = {90, 240, 150, 50, 100, 30};

    private int backgroundIndex = 0;

    /**music and audio player */
    private AudioController audioController;
    private float musicVolume;
    private float sfxVolume;

    /**input controller; single instance throughout the whole game */
    InputController input;

    private List<String> rooms = new ArrayList<>(5);
    private int currentIndex = 0;
    private static final String[] LEVEL_STARTS = {"level 1 room 1", "level 2 room 1", "level 3 room 5", "level 4 room 1", "level 5 room 1", "level 6"};

    private boolean playingOffBeat = false;

    private long timeTook = 0;

    AssetDirectory persistenceAssets;

    AssetDirectory levelAssets;

    @Override
    public void create() {
        batch = new SpriteBatch();
        Gdx.input.setInputProcessor(null);
//         image = new Texture("libgdx.png");
//         AssetDirectory assets = new AssetDirectory("jsons/level1.json");
//         assets.loadAssets();
//         playing = new GameScene(assets);
//        start with the calibration scene

        loading = new LoadingScene("jsons/assets/persistenceAssets.json", 1, "");
        loading.setSpriteBatch(batch);
        loading.setScreenListener(this);
        FileHandle file = new SandboxFileHandleResolver().resolve("SaveFile");
        saveHandler = new SaveHandler(file);
        saveHandler.read();
        input = InputController.getInstance();
        musicVolume = Float.parseFloat(saveHandler.get("MusicVolume").strip());
        sfxVolume = Float.parseFloat(saveHandler.get("SfxVolume").strip());
        input.setBindings(saveHandler.getMap());
        setScreen(loading);
    }

    @Override
    public void render() {
        //handle input syncing
        input.sync();
//         ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
//         batch.begin();

//         playing.draw(batch);

//        batch.draw(tile, 0, 0);

//         batch.end();
        if (getScreen() == gameScene && gameScene != null) {
            //TODO very temporary fixes most rest problem but there is most likely a better way to do this
            gameScene.update(Gdx.graphics.getDeltaTime());
            //audioController.update(rooms.get(0));
            //This check is done twice because we might have switched gamesScene which result in the this being null
            String temp = "";
            gameScene.draw(batch);
            if (gameScene != null) {
                temp = gameScene.nextAction();
            }
            if (!temp.isEmpty()) {
                playingOffBeat = gameScene.isPlayingOffBeat();
                switch (temp) {
                    case "next", "next normal" -> currentIndex += 1 ;
                    case "back" -> currentIndex = (currentIndex - 1 == -1) ? rooms.size() - 1 : currentIndex - 1;
                    case "massive fucking debug room" -> {
                        rooms.clear();
                        rooms.add(0, "massive fucking debug room");
                        currentIndex = 0;
                    }
                    case "massive fucking obstacle test room" -> {
                        rooms.clear();
                        rooms.add(0, "massive fucking obstacle test room");
                        currentIndex = 0;
                    }
                    case "tiny fucking debug room" -> {
                        rooms.clear();
                        rooms.add(0, "tiny fucking debug room");
                        currentIndex = 0;
                    }
                }
                if (!temp.equals("LevelSelect") && currentIndex < rooms.size()) {
                    if (!temp.equals("next normal")) {
                        timeTook += gameScene.getMusicTime();
                        //creates a new gameScene when you restart, go forward or go backward
                        float startingBeat = findStartingBeat(rooms.get(currentIndex));
                        gameScene = new GameScene(persistenceAssets, levelAssets, rooms.get(currentIndex), rooms.get(0), delay, this, currentTheme[backgroundIndex], startingBeat);
                        gameScene.setPlayingOffBeat(playingOffBeat);
                        gameScene.setMusicVolume(musicVolume);
                        gameScene.setSfxVolume(sfxVolume);
                        setScreen(gameScene);
                    }
                    gameScene.goToNewRoom(rooms.get(currentIndex));
                    updateGameSceneRoomProgress();
                }
                else {
                    audioController.stopMusic();
                    audioController.stopSoundEffects();
                        currentIndex = Math.max(0, rooms.size() - 1);
                        gameScene.stopMusic();
                        gameScene.setlevelCompleteToggle(true);
                        gameScene.setTotalTimeTook(timeTook);
                        gameScene.setBestTime(bestTimes[backgroundIndex]);
//                        gameScene = null;
//                        setScreen(levelSelect);
                    }

            }
        }
        else if (getScreen() == calibrationScene){
            calibrationScene.render(Gdx.graphics.getDeltaTime());
        }
        else if (getScreen() == mainMenu) {
            mainMenu.render(Gdx.graphics.getDeltaTime());
        }
        else if (getScreen() == levelSelect) {
            levelSelect.render(Gdx.graphics.getDeltaTime());
        }
        else if (getScreen() == settingsScene) {
            settingsScene.render(Gdx.graphics.getDeltaTime());
        }
        else if (getScreen() == loading) {
            loading.render(Gdx.graphics.getDeltaTime());
        }
//        batch.begin();


//
//        Texture tile = new Texture("assets/Tile.png");
//        batch.draw(tile, 0, 0);


//        batch.end();
    }

    private float findStartingBeat(String s) {
        try {
            JsonValue levelInfo = levelAssets.getEntry(s, JsonValue.class).get("properties");
            for (int i = 0; i < levelInfo.size; i++) {
                if (levelInfo.get(i).getString("name").equals("firstBeatInSong")) {
                    levelInfo = levelInfo.get(i);
                    break;
                }
            }
            return levelInfo.getInt("value");
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Allows for resizing of the game window.
     * @param width the new width in pixels
     * @param height the new height in pixels
     */
    @Override
    public void resize(int width, int height) {
        if (getScreen() != null) {
            getScreen().resize(width, height);
        }
    }

    @Override
    public void dispose() {
        //handle writing to SaveHandler's map before finishing off with saving the savefile
        saveHandler.writeToKey("FirstLaunch", "0");
        saveHandler.writeToKey("Latency",Long.toString(delay));
        saveHandler.writeToKey("MusicVolume", Float.toString(musicVolume));
        saveHandler.writeToKey("SfxVolume", Float.toString(sfxVolume));
        saveHandler.writeToKey("Up", Integer.toString(input.getBinding(Action.UP)));
        saveHandler.writeToKey("Down", Integer.toString(input.getBinding(Action.DOWN)));
        saveHandler.writeToKey("Left", Integer.toString(input.getBinding(Action.LEFT)));
        saveHandler.writeToKey("Right", Integer.toString(input.getBinding(Action.RIGHT)));
        saveHandler.writeToKey("Dash", Integer.toString(input.getBinding(Action.DASH)));
        saveHandler.writeToKey("Counter", Integer.toString(input.getBinding(Action.COUNTER)));

        saveHandler.finish();
        batch.dispose();
        if (getScreen() != null) {
            getScreen().dispose();
        }
        if(audioController != null) {
            audioController.dispose();
        }
    }


    @Override
    public void exitScreen(Screen screen, int exitCode) {
        if (screen == loading) {
            if (Integer.parseInt(saveHandler.get("FirstLaunch").strip()) == 1) {
                calibrationScene = new CalibrationScene(screen, persistenceAssets);
                calibrationScene.setScreenListener(this);
                setScreen(calibrationScene);
            } else {
                if (!loading.getLevel().isEmpty()) {
                    if (levelAssets != null) {
                        levelAssets.unloadAssets();
                    }
                    levelAssets = loading.getAssets();
                    findLevels(loading.getLevel(), currentTheme[backgroundIndex]);
                } else {
                    persistenceAssets = loading.getAssets();
                    mainMenu = new MainMenu(persistenceAssets);
                    mainMenu.setScreenListener(this);
                    mainMenu.setMusicVolume(musicVolume);
                    delay = Long.parseLong(saveHandler.get("Latency"));
                    setScreen(mainMenu);
                }
            }
            audioController = new AudioController(persistenceAssets, "music/Music_Ski-Lodge_Header.wav");
            audioController.addMusic("music/Music_Ski-Lodge_Body.wav");
            loading.dispose();
            loading = null;
        }
        if (screen == mainMenu) {
            if (exitCode == 1) {
                if (levelSelect == null) {
                    levelSelect = new LevelSelect(persistenceAssets, true);
                }
                levelSelect.setScreenListener(this);
                setScreen(levelSelect);
            }
            else if (exitCode == 2) {
                settingsScene = new SettingsScene(screen, persistenceAssets, musicVolume, volume -> {
                    musicVolume = volume;
                    mainMenu.setMusicVolume(volume);
                }, sfxVolume, volume -> {
                    sfxVolume = volume;
                }, true);
                settingsScene.setScreenListener(this);
                setScreen(settingsScene);
            }
            else {
                Gdx.app.exit();
            }

        }
        else if (screen == calibrationScene) {
            delay = calibrationScene.getLatencyMs();
            if (exitCode == 3) {
                if (mainMenu == null) {
                    mainMenu = new MainMenu(persistenceAssets);
                    mainMenu.setMusicVolume(musicVolume);
                }
                setScreen(mainMenu);
                mainMenu.setScreenListener(this);
                return;
            }
            else if (exitCode == 0){
                gameScene = new GameScene(persistenceAssets, levelAssets, rooms.get(currentIndex), rooms.get(0), delay, this, currentTheme[backgroundIndex], 0);
                gameScene.setPlayingOffBeat(playingOffBeat);
                gameScene.setMusicVolume(musicVolume);
                gameScene.setSfxVolume(sfxVolume);
                updateGameSceneRoomProgress();
                setScreen(gameScene);
            } else {
                setScreen(loading);
            }
        }

        else if (screen == gameScene) {
            if (exitCode != 1) {
                audioController.removeAllMusic(); //removes songs from the gameScene
                audioController.stopSoundEffects();
            }
            if (exitCode == 0) {
                mainMenu.setMusicVolume(musicVolume);
                setScreen(mainMenu); //need to add songs for main menu, here or when creating main menu ?
                playingOffBeat = gameScene.isPlayingOffBeat();
                gameScene = null;
            } else if(exitCode == 1) {
                playingOffBeat = gameScene.isPlayingOffBeat();
                settingsScene = new SettingsScene(screen, persistenceAssets, musicVolume, volume -> {
                    musicVolume = volume;
                    gameScene.setMusicVolume(volume);
                }, sfxVolume, volume -> {
                    sfxVolume = volume;
                    gameScene.setSfxVolume(volume);
                }, false);
                settingsScene.setScreenListener(this);
                setScreen(settingsScene);
            }
            else if(exitCode == 2) {
                if (levelSelect == null) {
                    if (levelSelect == null) {
                        levelSelect = new LevelSelect(persistenceAssets, false);
                    }
                    levelSelect.setScreenListener(this);
                }
                setScreen(levelSelect);
                playingOffBeat = gameScene.isPlayingOffBeat();
                timeTook = 0;
                gameScene = null;
            }
            else if(exitCode == 4) {
                String nextLevel = getNextLevelKey();
                timeTook = 0;
                if (nextLevel != null) {
                    backgroundIndex++;
                    loading = new LoadingScene(getString(nextLevel), nextLevel);
                    loading.setSpriteBatch(batch);
                    loading.setScreenListener(this);
                    setScreen(loading);
                }
            }
            else {
                Gdx.app.exit();
            }
        } else if (screen == levelSelect) {
            timeTook = 0;
            switch (exitCode){
                case 0 -> {
                    mainMenu.setMusicVolume(musicVolume);
                    setScreen(mainMenu);
                }
                case 1 -> {
                    backgroundIndex = 0;
                    loading = new LoadingScene("jsons/assets/level1Assets.json", "level 1 room 1");
                }
                case 2 -> {
                    backgroundIndex = 1;
                    loading = new LoadingScene("jsons/assets/level2Assets.json", "level 2 room 1");
                }
                case 3 -> {
                    backgroundIndex = 2;
                    loading = new LoadingScene("jsons/assets/level3Assets.json", "level 3 room 5");
                }
                case 4 -> {
                    backgroundIndex = 3;
                    loading = new LoadingScene("jsons/assets/level4assets.json", "level 4 room 1");
                }
                case 5 -> {
                    backgroundIndex = 4; //CHANGE TO 4 WHEN BATHROOM WALLS IN
                    loading = new LoadingScene("jsons/assets/level5assets.json", "level 5 room 1");
                }
                case 6 -> {
                    backgroundIndex = 5; //CHANGE TO 5 WHEN BATHROOM WALLS IN
                    loading = new LoadingScene("jsons/assets/level6assets.json", "level 6");
                }
            }
            if (exitCode != 0) {
                assert loading != null;
                loading.setSpriteBatch(batch);
                loading.setScreenListener(this);
                setScreen(loading);
            }
        } else if (screen == settingsScene) {
            musicVolume = settingsScene.getMusicVolume();
            sfxVolume = settingsScene.getSfxVolume();
            if (exitCode == 1 && settingsScene.getParent() instanceof MainMenu) {
                calibrationScene = new CalibrationScene(settingsScene.getParent(), persistenceAssets);
                calibrationScene.setScreenListener(this);
                settingsScene = null;
                setScreen(calibrationScene);
            } else if (settingsScene.getParent() instanceof GameScene) {
                gameScene = (GameScene) settingsScene.getParent();
                updateGameSceneRoomProgress();
                gameScene.setMusicVolume(musicVolume);
                gameScene.setSfxVolume(sfxVolume);
                setScreen(gameScene);
            } else if (settingsScene.getParent() instanceof MainMenu) {
                mainMenu.setMusicVolume(musicVolume);
                setScreen(mainMenu);
            }
            settingsScene = null;
        }
    }

    private static String getString(String nextLevel) {
        String temp = "";
        switch (nextLevel) {
            case "level 1 room 1" -> temp = "jsons/assets/level1Assets.json";
            case "level 2 room 1" -> temp = "jsons/assets/level2Assets.json";
            case "level 3 room 5" -> temp = "jsons/assets/level3assets.json";
            case "level 4 room 1" -> temp = "jsons/assets/level4assets.json";
            case "level 5 room 1" -> temp = "jsons/assets/level5assets.json";
            case "level 6" -> temp = "jsons/assets/level6assets.json";
        }
        return temp;
    }

    private void findLevels(String firstRoomKey, String theme) {
        rooms.clear();
        JsonValue temp = levelAssets.getEntry(firstRoomKey, JsonValue.class).get("properties");
        if(temp!= null) {
            for (int i = 0; i < temp.size; i++) {
                if (temp.get(i).getString("name").equals("rooms")) {
                    temp = temp.get(i).get("value");
                    break;
                }
            }
        }
       // System.out.println(temp.size);
        rooms.add(0, firstRoomKey);
        for (int i = 1; i < temp.size + 1; i++) {
            rooms.add(i, temp.get(i - 1).getString("value"));
        }
        currentIndex = 0;
        gameScene = new GameScene(persistenceAssets, levelAssets, firstRoomKey, rooms.get(0), delay, this, theme, 0);
        gameScene.setPlayingOffBeat(playingOffBeat);
        gameScene.setMusicVolume(musicVolume);
        gameScene.setSfxVolume(sfxVolume);
        updateGameSceneRoomProgress();
        setScreen(gameScene);
    }

    private void updateGameSceneRoomProgress() {
        if (gameScene != null) {
            gameScene.setRoomProgress(currentIndex, rooms.size());
            gameScene.setHasNextLevel(getNextLevelKey() != null);
        }
    }

    private String getNextLevelKey() {
        if (rooms.isEmpty()) {
            return null;
        }
        for (int i = 0; i < LEVEL_STARTS.length - 1; i++) {
            if (LEVEL_STARTS[i].equals(rooms.get(0))) {
                return LEVEL_STARTS[i + 1];
            }
        }
        return null;
    }
}
