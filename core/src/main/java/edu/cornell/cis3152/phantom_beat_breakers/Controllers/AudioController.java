package edu.cornell.cis3152.phantom_beat_breakers.Controllers;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import edu.cornell.cis3152.phantom_beat_breakers.Conductor;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.audio.AudioSource;
import edu.cornell.gdiac.audio.SoundEffect;

import java.util.*;

public class AudioController implements Disposable {
    private final AssetDirectory assets;
    private final Conductor musicPlayer;
    private final Map<String, SoundEffect> soundEffects;
    private final Queue<String> sfxQueue;
    private float soundEffectVolume = 1.0f;
    private long currentBeatDuration;


    public AudioController(AssetDirectory assets, String musicPath) {
        this.assets = assets;
        musicPlayer = new Conductor(musicPath);
        soundEffects = new HashMap<>();
        sfxQueue = new LinkedList<>();


        addSound("book1");
        addSound("book2");
        addSound("book3");
        addSound("obstacle");
        addSound("library_book1");
        addSound("library_book2");
        addSound("library_book3");
        addSound("library_obstacle");
        addSound("ski-lodge_book2");
        addSound("ski-lodge_book3");
        addSound("ski-lodge_obstacle");
        addSound("chasing");
        addSound("counterattack");
        addSound("Bathroom_book2");
        addSound("Bathroom_book3");
        addSound("crash");
    }

    public void addSound(String name) {
        SoundEffect newSound = assets.getEntry(name, SoundEffect.class);
        soundEffects.put(name, newSound);
    }

    public void playSound(String path, float vol) {
        soundEffects.get(path).play(vol * soundEffectVolume);
    }

    public long getPosition() {
        return musicPlayer.getPosition();
    }

    public void setMusicVolume(float vol) {
        musicPlayer.setVolume(vol);
    }

    public float getMusicVolume() {
        return musicPlayer.getVolume();
    }

    public void setSoundEffectVolume(float vol) {
        soundEffectVolume = Math.max(0f, Math.min(1f, vol));
    }

    public float getSoundEffectVolume() {
        return soundEffectVolume;
    }

    public void addMusic(String path) {
        musicPlayer.add(path);
    }

    public void loadMusic(String path) {
        musicPlayer.load(path);
    }

    public void removeAllMusic() {
        musicPlayer.removeAll();
    }

    public void setLoopingBehavior(boolean b) {
        musicPlayer.setLoopingBehavior(b);
    }

    public void playMusic() {
        musicPlayer.play();
    }

    public void setPosition(float position) {musicPlayer.setPosition(position);}

    public void pauseMusic() {
        musicPlayer.pause();
    }

    public void stopMusic() {
        musicPlayer.stop();
    }

    public AudioSource getMusicSource() {
        return musicPlayer.getSource();
    }

    public void stopSoundEffects() {
        for (Sound s : soundEffects.values()) {
            if (s != null) {
                s.stop();
            }
        }
    }

    public void pauseSoundEffects() {
        for (Sound s : soundEffects.values()) {
            if (s != null) {
                s.pause();
            }
        }
    }

    public void resumeSoundEffects() {
        for (Sound s : soundEffects.values()) {
            if (s != null) {
                s.resume();
            }
        }
    }

    public long getSourceLength() {
        return (long) musicPlayer.getSource().getDuration() * 1000;
    }



    public Queue<String> getSfxQueue() {
        return sfxQueue;
    }

    public void update(String roomKey) {
        while (!sfxQueue.isEmpty()) {
            String polled = sfxQueue.poll();
            if(polled.equals( "chasing") || polled.equals("counterattack") || polled.equals("crash")){
               //use it
            }
            else if (roomKey != null) {
                switch(roomKey.substring(0, 7)) {
                    case "level 1", "level 2" -> {
                        polled = "ski-lodge_" + polled;
                    }
                    case "level 5" -> {
                        polled = "Bathroom_" + polled;
                    }
                    default -> {
                        polled = "library_" + polled;
                    }
                    }
                }
            //System.out.println(polled);
            playSound(polled, 1.0f);
        }
    }

    @Override
    public void dispose() {
        musicPlayer.dispose();
    }
}
