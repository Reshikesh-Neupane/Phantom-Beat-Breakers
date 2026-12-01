package edu.cornell.cis3152.phantom_beat_breakers.Models;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.graphics.*;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Collectible.CollectibleType;
import edu.cornell.cis3152.phantom_beat_breakers.Models.Enemy.*;
import edu.cornell.gdiac.assets.AssetDirectory;
import edu.cornell.gdiac.graphics.SpriteBatch;
import edu.cornell.gdiac.graphics.SpriteSheet;
import edu.cornell.gdiac.graphics.SpriteMesh;
import edu.cornell.gdiac.graphics.SpriteSheet;
import edu.cornell.gdiac.math.Poly2;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Queue;


/**
 * Class represents a 2D grid of tiles.
 * <p>
 * Most of the work is done by the internal Tile class.
 *
 * TODO: change this this is the most untrue statement in our repo rn gang
 * The outer Room class is really just a
 * container.
 */
public class Room {


    /**
     * List of enemies in the room
     */
    private ArrayList<Enemy> enemies;
    /**
     * List of obstacles in the room
     */
    private ArrayList<Obstacle> obstacles;

    /**
     * List of walls in the room.
     */
    private ArrayList<Wall> walls;

    /**
     * List of collectibles in the room
     */
    private ArrayList<Collectible> collectibles;
    private ArrayList<Collectible> healthCollectibles;

    /**
     * The amount of collectibles held by enemies in a room.
     */
    private int enemyCollectibleCount;
    private boolean poorCode = false;



//    private static final Random random = new Random();


    public static class Tile {
        /** Texture drawn for this tile */
        private Texture texture;
        /** Whether this tile is an entrance tile */
        private boolean entrance;
        /** Whether this tile is an exit tile */
        private boolean exit;
        /** Whether this tile is currently dealing damage */
        private boolean damage;
        /** Whether this tile's damage should be represented by cloud steam */
        private boolean cloudDamage;
        /** Whether this tile is currently marked as a counter tile */
        private boolean counter;
        /** Whether this tile is blocked by a wall */
        private boolean wall;
        /** Whether this tile is an obstacle tile */
        private boolean obstacle;
        /** Whether this tile is a pit tile */
        private boolean pit;
        /** Whether this tile currently holds an collectible */
        private boolean collectible;

        /** Returns whether this tile is an entrance tile */
        public boolean isEntrance() { return entrance; }

        /** Sets whether this tile is an entrance tile */
        public void setEntrance(boolean entrance) { this.entrance = entrance; }

        /** Returns whether this tile is an exit tile */
        public boolean isExit() { return exit; }

        /** Sets whether this tile is an exit tile */
        public void setExit(boolean exit) { this.exit = exit; }

        /** Returns whether this tile is currently dealing damage */
        public boolean isDamage() { return damage; }

        /** Sets whether this tile is currently dealing damage */
        public void setDamage(boolean damage) { this.damage = damage; }

        /** Returns whether this tile's damage should be represented by steam */
        public boolean isSteamDamage() { return cloudDamage; }

        /** Sets whether this tile's damage should be represented by steam */
        public void setSteamDamage(boolean steamDamage) { this.cloudDamage = steamDamage; }

        /** Returns whether this tile's damage should be represented by cloud steam */
        public boolean isCloudDamage() { return cloudDamage; }

        /** Sets whether this tile's damage should be represented by cloud steam */
        public void setCloudDamage(boolean cloudDamage) { this.cloudDamage = cloudDamage; }

        /** Returns whether this tile is currently marked as a counter tile */
        public boolean isCounter() { return counter; }

        /** Sets whether this tile is currently marked as a counter tile */
        public void setCounter(boolean counter) { this.counter = counter; }

        /** Returns whether this tile is blocked by a wall */
        public boolean isWall() { return wall; }

        /** Sets whether this tile is blocked by a wall */
        public void setWall(boolean wall) { this.wall = wall; }

        /** Returns whether this tile is an obstacle tile */
        public boolean isObstacle() { return obstacle; }

        /** Sets whether this tile is an obstacle tile */
        public void setObstacle(boolean obstacle) { this.obstacle = obstacle; }

        /** Returns whether this tile is a pit tile */
        public boolean isPit() { return pit; }

        /** Sets whether this tile is a pit tile */
        public void setPit(boolean pit) { this.pit = pit; }

        /** Returns whether this tile currently holds an collectible */
        public boolean isCollectible() { return collectible; }

        /** Sets whether this tile currently holds an collectible */
        public void setCollectible(boolean collectible) { this.collectible = collectible; }

        /** Clears attack-related flags from this tile */
        public void resetAttackState() {
            damage = false;
            cloudDamage = false;
            counter = false;
        }
    }


    public class Exit extends Character{

        /**
         * Assigns constant values.
         *
         * @param start
         * @param MAX_HP
         */
        public Exit(Vector2 start, int MAX_HP) {
            super(start, MAX_HP);
        }
        public SpriteSheet getFrame() {
            currentFrame++;
            if (isKey) {
                if (currentFrame/5 >= 10) {
                    currentFrame = 0;
                }
                keySprite.setFrame(currentFrame/5);
                return keySprite;
            } else {
                if (currentFrame/5 >= 5) {
                    currentFrame = 0;
                }
                doorSprite.setFrame(currentFrame/5);
                return doorSprite;
            }
        }
        public int factor(){
            return (isKey) ? 1 : 2;
        }
        public void drawBasicTexture(SpriteBatch batch) {
            batch.draw(baseTexture, getX(), getY(), tileSize, tileSize);
        }
    }
    /**
     * The constants defining the room
     */
    private JsonValue constants;

    /**
     * Stores the basic texture
     * //TODO. MAKE THIS MORE GENERAL SINCE NOW THE TILES CAN BE ROTATED.
     */
    private Texture baseTexture;
    /**
    * Stores the music sheet
     */
    private Texture collectableTexture;

    /**
     * The room width (in number of tiles)
     */
    private int width;
    /**
     * The room height (in number of tiles)
     */
    private int height;
    /**
     * The tile size
     */
    private int tileSize;

    /**
     * The tile grid (with above dimensions)
     */
    private Tile[][] tiles;

    /**
     * The color for a basic tile
     */
    private Color tileColor;

    private int currentFrame;

    private SpriteSheet keySprite;

    private SpriteSheet doorSprite;


    private boolean isKey;

    private Exit exit;
    /**
     * Creates a new room from the given set of constants
     *
     * @param constants The room constants
     */

    public Room(JsonValue constants, HashMap<Integer, Texture> textures, SpriteSheet obstacleAnimation, long musicPosition,
                AssetDirectory universalAssets, AssetDirectory levelAssets, Queue<Integer> queue, HashMap<Integer, String> sprits) {

        this.constants = constants;

        SpriteSheet bookSheet = levelAssets.getEntry("BookEnemySpriteSheet.animation",  SpriteSheet.class);
        collectableTexture = universalAssets.getEntry("Glowing Collectible",  Texture.class);
        keySprite = universalAssets.getEntry("keySheet.animation", SpriteSheet.class);
        doorSprite = universalAssets.getEntry("doorSheet.animation", SpriteSheet.class);

        width = constants.getInt("width");
        height = constants.getInt("height");

        this.enemies = new ArrayList<>();
        this.obstacles = new ArrayList<>();
        this.walls = new ArrayList<>();
        this.collectibles = new ArrayList<>();
        this.healthCollectibles = new ArrayList<>();

        JsonValue tileInfo = findMatchingLayer(constants.get("layers"), "Tile Layer 1").get("data");
        JsonValue pitInfo = findMatchingLayer(constants.get("layers"), "Pits").get("data");;

        tileSize = constants.getInt("tilewidth");
        tiles = new Tile[width][height];
        int type;
        int position;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = new Tile();
                position = width * (height - y - 1) + x;
                type = tileInfo.getInt(position);
                if (pitInfo.getInt(position) != 0){
                    tiles[x][y].setPit(true);
                    tiles[x][y].texture = textures.get(pitInfo.getInt(position));
                } else {
                    baseTexture = textures.get(type);
                    tiles[x][y].texture = textures.get(type);
                }
            }
        }

        //add all enemies to the enemies array.
        JsonValue enemiesInfo = findMatchingLayer(constants.get("layers"), "Enemies").get("objects");

        for (int i = 0; i < enemiesInfo.size; i++) {
            JsonValue info = enemiesInfo.get(i);

            //Harmony is on the list but shouldn't be included in the enemy list
            if (!info.getString("name").equals("Harmony")) {
                Enemy e = null;
                if (info.getString("type").equals("stacatto")) {
                    e = new StacattoEnemy(
                        findPosition(info), info, 1,
                        tileSize, musicPosition, bookSheet, levelAssets.getEntry("enemyMusicSheets.animation", SpriteSheet.class));
                    if(e.hasCollectible()){
                        enemyCollectibleCount+= 1;
                    }
                } else if(info.getString("type").equals("legato")){
                    e = new LegatoEnemy(findPosition(info), info, 1, tileSize, musicPosition, bookSheet,
                        levelAssets.getEntry("enemyMusicSheets.animation", SpriteSheet.class));
                    if(e.hasCollectible()) {
                        enemyCollectibleCount += 1;
                    }
                }
                else if (info.getString("type").equals("Chasers")) {
                    e = new ChasingEnemy(findPosition(info), info, 1,
                        tileSize, musicPosition, levelAssets.getEntry("BeeFlight.animation", SpriteSheet.class),
                        levelAssets.getEntry("BeeDeath.animation", SpriteSheet.class), levelAssets.getEntry("BeeWin.animation", SpriteSheet.class));
                }
                assert e != null;
                e.setTutorialQueue(queue);

                enemies.add(e);
            }
        }

        JsonValue obstacleLayer = findMatchingLayer(constants.get("layers"), "Obstacles");
        if (obstacleLayer != null) {
            JsonValue obstacleInfo = obstacleLayer.get("objects");
            for (int i = 0; i < obstacleInfo.size; i++) {
                JsonValue info = obstacleInfo.get(i);
                Obstacle obstacle = new Obstacle(findPosition(info), info, textures.get(info.getInt("gid")),
                    obstacleAnimation);
                obstacles.add(obstacle);
                obstacle.setTutorialQueue(queue);
                setObstacle(screenToBoard(obstacle.getX()), screenToBoard(obstacle.getY()), true);
            }
        }

        JsonValue exitLayer = findMatchingLayer(constants.get("layers"), "Exit").get("objects").get(0);
        if (exitLayer != null) {
            int y = exitLayer.getInt("y");
            int x = exitLayer.getInt("x");
            tiles[x/tileSize][ height - y/tileSize].setExit(true);
            tiles[x/tileSize][ height - y/tileSize].texture =
                textures.get(exitLayer.getInt("gid"));
            try {
                exitLayer = exitLayer.get("properties");
                for (int i = 0; i < exitLayer.size; i++) {
                    if (exitLayer.get(i).getString("name").equals("isKey")) {
                        exitLayer = exitLayer.get(i);
                        break;
                    }
                }
                isKey = exitLayer.getBoolean("value");
            } catch (Exception e) {
                isKey = false;
            }
            exit = new Exit(new Vector2(x, height*tileSize - y ), -1);
        }


        //add all collectibles to the collectibles array.
        JsonValue collectibleInfo = findMatchingLayer(constants.get("layers"), "Items").get("objects");
        JsonValue collectibleLayer = findMatchingLayer(constants.get("layers"), "Items");
        if (collectibleLayer != null) {
            for (int i = 0; i < collectibleInfo.size; i++) {
                JsonValue c_info = collectibleInfo.get(i);
                Collectible collectible = new Collectible(findPosition(c_info), c_info, universalAssets);
                if(collectible.getType().equals(CollectibleType.SHEET)) {
                    collectibles.add(collectible);
                }
                else{
                    collectibles.add(collectible);
                    healthCollectibles.add(collectible);
                }
                setCollectibles(screenToBoard(collectible.getX()), screenToBoard(collectible.getY()), true);
            }
        }

        //set all the pit tiles to pit tile
       /**JsonValue pitInfo = findMatchingLayer(constants.get("layers"), "Pits").get("objects");;
        if(findMatchingLayer(constants.get("layers"), "Pits") != null) {

            for (int i = 0; i < pitInfo.size; i++) {
                JsonValue info = pitInfo.get(i);
                int x = screenToBoard(info.getInt("x"));
                int y = screenToBoard(info.getInt("y"));
                Texture pitTexture = textures.get(info.getInt("gid"));
                tiles[x][y].setPit(true);
                tiles[x][y].texture = pitTexture;
            }
        }
*/


        //set all the wall tiles to wall tiles.

        JsonValue GOWalls = findMatchingLayer(constants.get("layers"), "Walls").get("objects");;
        for (int i = 0; i < GOWalls.size; i++) {
            JsonValue info = GOWalls.get(i);
            //used to have -1, now I'm assuming everything is index-based?
            int xPos = info.getInt("x") / tileSize;
            int yPos = height- (info.getInt("y") / tileSize);
            Texture wallTex = textures.get(info.getInt("gid"));
            String path = sprits.get(info.getInt("gid")) + "_ss";
            //initialize all walls in range to walls.
            Wall w = new Wall(new Vector2(boardToScreen(xPos), boardToScreen(yPos)), wallTex, levelAssets.getEntry(path, SpriteSheet.class));
            setWall(xPos, yPos, true);
            w.setxPos(xPos);
            w.setyPos(yPos);
            walls.add(w);
        }

    }

    //TODO I made function in case the layer get out of order. I doubt that will happen, but I will keep it in for now.
    // It can esay be changed so that we use indexs instea of names, if we can guarantee that the formate of the Json is same
    // across all levels. Same applies to the enemy helper function: 'findPropertyValue'
    /** THis is a helper function that looks for a layer with a certain name as indicated by layerName
     *
     * @param constants layers you want to loop through
     * @param layerName The name of the layer you want
     * @return
     */
    private JsonValue findMatchingLayer( JsonValue constants, String layerName) {
        for (int i = 0; i < constants.size; i++) {
            if (constants.get(i).getString("name").equals(layerName))
                return constants.get(i);
        }
        return null;
    }

    //TODO This just calls the findProperty for enemy, since they are the same piece of code
    private JsonValue findProperty(JsonValue enemyInfo, String property) {
        for (int i = 0; i < enemyInfo.size; i++) {
            if (enemyInfo.get(i).getString("name").equals(property)){
                return enemyInfo.get(i);
            }
        }
        return null;
    }

    /**
     * Find the position, in pixle, of the given entity's json.
     * @param info
     * @return
     */
    private Vector2 findPosition(JsonValue info) {
        return new Vector2((float) (info.getInt("x") + .5*tileSize),
            (float) (height *tileSize- (info.getInt("y")) + .5*tileSize));
    }



    /**
     * Returns the tile at the given board position.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @return the tile at that position
     */
    public Tile getTile(int x, int y) {
        if (!inBounds(x, y)) {
            return null;
        }
        return tiles[x][y];
    }

    /**
     * Sets whether the given tile is marked as a counter tile.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @param value whether the counter flag should be set
     */
    public void setCounter(int x, int y, boolean value) {
        if (inBounds(x, y)) {
            tiles[x][y].setCounter(value);
        }
    }

    /**
     * Sets whether the given tile is dealing damage.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @param value whether the damage flag should be set
     */
    public void setDamage(int x, int y, boolean value) {
        if (inBounds(x, y)) {
            tiles[x][y].setDamage(value);
        }
    }

    /**
     * Sets whether the given tile is marked as cloud obstacle damage.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @param value whether the cloud damage flag should be set
     */
    public void setCloudDamage(int x, int y, boolean value) {
        setSteamDamage(x, y, value);
    }

    /**
     * Sets whether the given tile is marked as steam-rendered obstacle damage.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @param value whether the steam damage flag should be set
     */
    public void setSteamDamage(int x, int y, boolean value) {
        if (inBounds(x, y)) {
            tiles[x][y].setDamage(value);
            tiles[x][y].setSteamDamage(value);
        }
    }

    /**
     * Sets whether the given tile holds an collectible.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @param value whether the collectible flag should be set
     */
    public void setCollectibles(int x, int y, boolean value) {
        if (inBounds(x, y)) {
            tiles[x][y].setCollectible(value);
        }
    }

    /**
     * Sets whether the given tile is blocked by a wall.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @param value whether the wall flag should be set
     */
    public void setWall(int x, int y, boolean value) {
        if (inBounds(x, y)) {
            tiles[x][y].setWall(value);
        }
    }

    /**
     * Sets whether the given tile is occupied by an obstacle.
     * @param x x-coordinate of tile
     * @param y y-coordinate of tile
     * @param value whether the obstacle flag should be set
     */
    public void setObstacle(int x, int y, boolean value) {
        if (inBounds(x, y)) {
            tiles[x][y].setObstacle(value);
        }
    }

    /**
     * Returns the list of enemies in the room
     * @return list of enemies
     */
    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    public void addEnemies(Enemy e) {
        enemies.add(e);
    }

    /**
     * Returns the list of obstacles in the room
     * @return list of obstacles
     */
    public ArrayList<Obstacle> getObstacles() {
        return obstacles;
    }

    private void changeTileStateIfApplicable() {
        return;
    }

    /**
     * Returns the list of collectibles in the room
     * @return list of collectibles
     */
    public ArrayList<Collectible> getCollectibles() {
        return collectibles;
    }

    /**
     * Resets the values of all the tiles on screen.
     */
    public void resetTiles() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y].resetAttackState();
            }
        }
    }

    /**
     * Returns the number of tiles horizontally across the room.
     *
     * @return the number of tiles horizontally across the room.
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the number of tiles vertically across the room.
     *
     * @return the number of tiles vertically across the room.
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the size of the tile texture.
     *
     * @return the size of the tile texture.
     */
    public int getTileSize() {
        return tileSize;
    }

    public int getHealthCollectibleCount() {
        return healthCollectibles.size();
    }

    // GAME LOOP
    // This performs any updates local to the board (e.g. animation)

    /**
     * Updates the state of all of the tiles.
     * <p>
     * All we do is animate falling tiles.
     */
    public void update(long musicPosition, float beatDuration, Harmony player, Queue<String> sfxQueue) {
        resetTiles();
        //idk what this does but wtv
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (Enemy e : enemies) {
//                    if (random.nextInt(12) == 0) {
//                        e.setAngle((e.getAngle() + 90) % 360);
//                    }
                        if (e.hasCollectibleCollected()){
                            player.setNumCollectible(player.getNumCollectible()+1);
                            e.setEnemyCollectible(false);
                        }
                }

            }
        }



        for (Obstacle obstacle : obstacles) {
            if(obstacle.isCloud()){
                obstacle.update(musicPosition, beatDuration, player.getPosition(), sfxQueue);
            }
            else{
                obstacle.newUpdate(musicPosition, beatDuration, player.getPosition(), sfxQueue);
            }
            obstacle.processAttackAndReaction(this, player);
        }
    }

    //---------------------'CHARACTER' MODEL UPDATE HELPER METHODS----------------------------------

public void resetModels(ArrayList<Character>[][] activeModels) {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                activeModels[i][j].clear();
            }
        }
    }

    public void placeModels(ArrayList<Character>[][] activeModels) {
        //assign references for everything.
        for (Wall w : walls) {
            activeModels[w.getxPos()][w.getyPos()].add(w);
        }
        for (Enemy e : enemies) {
            if (e.getEnemyState() != Enemy.EnemyState.DAMAGED || e.willRespawn()){
                activeModels[Math.max(Math.min(screenToBoard(e.getX()), width - 1), 0)]
                    [Math.max(Math.min(screenToBoard(e.getX()), height - 1), 0)].add(e);
            }
        }
        for (Obstacle o: obstacles){
            activeModels[screenToBoard(o.getX())][screenToBoard(o.getY())].add(o);
        }
        for (Collectible c: collectibles){
            if (!c.isCollected()){
                activeModels[screenToBoard(c.getX())][screenToBoard(c.getY())].add(c);
            }
        }
        activeModels[screenToBoard(exit.getX())][screenToBoard(exit.getY())].add(exit);
    }

    //-------------------------DRAWING HELPER METHODS-----------------------------------------------

    /**
     * Draws the board to the given canvas.
     * <p>
     * This method draws all of the tiles in this board. It should be the first drawing pass in the
     * GameEngine.
     */
    public void draw(SpriteBatch batch, Texture[] backgroundTexture, float viewWidth,
        float backgroundHeight, float cameraXPos) {
        drawBackground(batch, backgroundTexture, viewWidth, backgroundHeight, cameraXPos);
        drawTiles(batch);
    }

    //TODO: make sure we're drawing the entire thing lol...
    private void drawBackground(SpriteBatch batch, Texture[] backgroundTexture, float viewWidth,
        float backgroundHeight, float cameraXPos) {
        //pass to draw background. (might have to repeat the design)
        //i fear height is non-negotiable i did not tesselate this
        float leftMostTile = Math.max(0, cameraXPos - viewWidth/2);
        int index = screenToBoard(leftMostTile) % 8;

        float bgHeight = backgroundTexture[index].getHeight();
        float bgWidth = backgroundTexture[index].getWidth();

        //height-based transformation.
        float topOfTiles = getDrawingPos(height);
        float scaleFactorX = viewWidth / bgWidth;
        float scaleFactorY = backgroundHeight / bgHeight;

        if (scaleFactorY <= 0f) {
            return;
        }

        Affine2 transformation = SpriteBatch.computeTransform(0, 0, leftMostTile, topOfTiles, 0, scaleFactorX, scaleFactorY);
        batch.draw(backgroundTexture[index], transformation);

    }

    private void drawTiles(SpriteBatch batch) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if(tiles[x][y].isPit()) {
                    batch.draw(baseTexture, getDrawingPos(x), getDrawingPos(y), tileSize, tileSize);
                    batch.draw(tiles[x][y].texture, getDrawingPos(x), getDrawingPos(y), tileSize, tileSize);
                }
                else if (tiles[x][y].isDamage()) {
                    batch.setColor(1f, 0.3f, 0.3f, 0.95f);
                } else if (tiles[x][y].isCounter()) {
                    batch.setColor(0.55f, 0.75f, 1f, 0.85f);
                } else {
                    batch.setColor(1f, 1f, 1f, 1f);
                }
                if (!tiles[x][y].isExit()) {
                    batch.draw(tiles[x][y].texture, getDrawingPos(x), getDrawingPos(y), tileSize, tileSize);
                }
                batch.setColor(1f, 1f, 1f, 1f);
            }
        }
    }



    // CONVERSION METHODS
    // Use these methods to convert between tile coordinates (int) and
    // world coordinates (float).

    /**
     * Returns the board cell index for a screen position.
     * <p>
     * While all positions are 2-dimensional, the dimensions to the board are symmetric. This allows
     * us to use the same method to convert an x coordinate or a y coordinate to a cell index.
     *
     * @param f Screen position coordinate
     * @return the board cell index for a screen position.
     */
    public int screenToBoard(float f) {
        return (int) (f / (tileSize));
    }

    /**
     * Returns the screen position coordinate for a board cell index.
     * <p>
     * While all positions are 2-dimensional, the dimensions to the board are symmetric. This allows
     * us to use the same method to convert an x coordinate or a y coordinate to a cell index.
     *
     * @param n Tile cell index
     * @return the screen position coordinate for a board cell index.
     */
    public float boardToScreen(int n) {
        return (float) (n + 0.5f) * (tileSize);
    }

    /**
     * Returns true if the given position is a valid tile
     * <p>
     * It does not check whether the tile is live or not.  Dead tiles are still valid.
     *
     * @param x The x index for the Tile cell
     * @param y The y index for the Tile cell
     * @return true if the given position is a valid tile
     */
    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    //i have NO IDEA what the significance of this is, but i see it repeated so often I'm going to modulate it....
    public float getDrawingPos(int index) {
        return boardToScreen(index) - tileSize / 2f;
    }

    /** Retrieves Collectible count for UI */
    public int getEnemyCollectibleCount(){
        return enemyCollectibleCount;
    }
    public void clearTutorial() {
        for(Enemy e : enemies){
            e.concludeTutorial();
        }
    }
    public void poorCodeTool(boolean b) {
        poorCode = b;
    }
    public boolean weCanFixThisLaterTrust(){
        return poorCode;
    }

}
