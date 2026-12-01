package edu.cornell.cis3152.phantom_beat_breakers.Models;

import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.math.Vector2;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.graphics.SpriteSheet;

/**
 * This class defines a wall. A "wall" is an obstacle that can't be passed through.
 * Think of it as an obstacle (in our context obstacle already refers to another object.)
 */
public class Wall extends Character {

    /** x-coordinate of wall */
    private int xPos;
    /** y-coordinate of wall */
    private int yPos;
    /** The drawing asset corresponding to this wall */
    private Texture asset;

    /** The sprite sheet */
    private SpriteSheet sheet;

    private int counter;


    /**
     * Creates a new wall starting at position `start`.
     */
    public Wall(Vector2 start, Texture asset, SpriteSheet sheet){
        super(start, -1);
        this.asset = asset;
        this.sheet = sheet;
        //idk but i find this rather funny
        setHP(Integer.MAX_VALUE);
    }

    /**
     * Sets the position of the wall to `x`.
     * @param x x-coordinate of destination
     */
    public void setxPos(int x){
        xPos = x;
    }

    /**
     * Sets the position of the wall to `y`.
     * @param y y-coordinate of destination
     */
    public void setyPos(int y){
        yPos = y;
    }

    //get. WOOOO. since walls are tile-based, i'd rather store them indexed based, yk?
    public int getxPos(){
        return xPos;
    }

    public int getyPos(){
        return yPos;
    }

    public void draw(SpriteBatch batch, Room room, int i, int j) {
        batch.draw((sheet != null) ? getFrame() : asset, room.getDrawingPos(i), room.getDrawingPos(j),
            room.getTileSize(),
            room.getTileSize()
                + room.getTileSize() * 48f / 128f);
    }
    private Texture getFrame(){
        sheet.setFrame(counter/5);
        counter++;
        if (counter >= sheet.getSize()*5) {
            counter = 0;
        }
        return sheet.getTexture();
    }
}
