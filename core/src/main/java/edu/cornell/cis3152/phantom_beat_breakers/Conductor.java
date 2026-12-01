package edu.cornell.cis3152.phantom_beat_breakers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;
import edu.cornell.gdiac.audio.AudioEngine;
import edu.cornell.gdiac.audio.AudioSource;
import edu.cornell.gdiac.audio.MusicQueue;

/**
 * A music player. Stores a queue of songs that can be played one after another. Also allows continuous looping of one song.
 */
public class Conductor implements Disposable {


    private final MusicQueue track;
    private final AudioEngine engine;
    private float volume;
    private long lastPosition = 0L;
    private long totalOffset = 0L;
    /** duration of a single beat in ms */
    private float currentBeatDuration;

    public void load(String path) {
        if (track != null) {
            track.clearSources();
        }
        AudioSource source = engine.newSource(Gdx.files.internal(path));
        assert track != null;
        track.addSource(source);
    }

    public void add(String path) {
        AudioSource source = engine.newSource(Gdx.files.internal(path));
        track.addSource(source);
    }

    public void remove(int pos) {
        track.removeSource(pos);
    }

    public void removeAll() {
        if (track != null) {
            track.clearSources();
        }
    }

    public void advance() {
        track.advanceSource();
    }

    public void setLoopingBehavior(boolean b) {
        track.setLoopBehavior(b);
    }

    public void play() {
        track.play();
    }

    public void pause() {
        track.pause();
    }

    public void stop() {
        track.stop();
    }

    /**
     * Returns the position of the track in milliseconds
     * @return song position (ms)
     */
    public long getPosition() {
        long current = (long) (track.getPosition() * 1000);

        if (current < lastPosition) {
            totalOffset += lastPosition;
        }

        lastPosition = current;
        return totalOffset + current;
    }
    /**
     * Sets the position of the track in milliseconds
     * @return song position (ms)
     */
    public void setPosition(float position) {
        track.setPosition(position/1000);
    }

    public float getVolume() {
        return volume;
    }

    public void setVolume(float vol) {
        volume = vol;
        if (track != null) {
            track.setVolume(Math.max(0, Math.min(vol, 1)));
        }
    }
    @Override
    public void dispose() {
        if (track != null) {
            track.dispose();
        }
    }

    public AudioSource getSource() {
        return track.getCurrent();
    }

    public Conductor(String path) {
        engine = (AudioEngine) Gdx.audio;
        track = engine.newMusic(Gdx.files.internal(path));
        track.setLooping(true);
        track.setLoopBehavior(true);
        volume = 1.0f;
    }
}
