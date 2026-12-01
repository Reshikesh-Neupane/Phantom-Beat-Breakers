package edu.cornell.cis3152.phantom_beat_breakers.Models;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonValue.JsonIterator;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteSheet;
import edu.cornell.gdiac.graphics.TextLayout;

public class Collectible extends Character{




    public enum CollectibleType {
        SHEET,
        HEALTH
    }

    /** Texture of the collecible */
    private SpriteSheet asset;

    /** The type of the collecible (either for health boost or for music sheets) */
    private  final CollectibleType type;

    /** Position of the collectible */
    private boolean isCollected;

    /** current Frame of the sheet */
    private int currentFrame;

    /** Constants for the collecible */
    private JsonValue constants;


    /**
     * Initializes Collectible.
     * @param pos position of the collectible
     * @param info json information of the collectible
     * @param asset texture of the collectible
     */
    public Collectible(Vector2 pos, JsonValue info, AssetDirectory asset) {
        super(pos, -1);
        constants = info;
        isCollected = false;
        String sheetType = "";

        sheetType = findProperty(info.get("properties"), "sheetType").getString("value");
        this.asset = asset.getEntry("musicSheet.animation", SpriteSheet.class);
        type = switch (sheetType) {
            case "0" -> CollectibleType.SHEET;
            case "1" -> CollectibleType.HEALTH;
            default -> CollectibleType.SHEET;
        };
        if (type.equals(CollectibleType.HEALTH)){
            this.asset = asset.getEntry("restNote.animation", SpriteSheet.class);
        }

        currentFrame = (int) (Math.random()* 60);

    }

    /**
     * Returns whether the collectible has been collected
     * @return
     */
    public boolean isCollected() {
        return isCollected;
    }


    /**
     * Sets whether the collectible has been collected
     * @param value whetehr collectible has been collected
     * @return
     */
    public boolean setCollected(boolean value) {
        isCollected = value;
        return isCollected;
    }
    public CollectibleType getType() {
        return type;
    }

    public SpriteSheet getFrame() {
        currentFrame++;
        if (currentFrame/5 >= 10) {
            currentFrame = 0;
        }
        asset.setFrame(currentFrame/5);
        return asset;
    }

    public JsonValue findProperty(JsonValue enemyInfo, String property) {
        for (int i = 0; i < enemyInfo.size; i++) {
            if (enemyInfo.get(i).getString("name").equals(property)){
                return enemyInfo.get(i);
            }
        }
        return null;
    }

}
