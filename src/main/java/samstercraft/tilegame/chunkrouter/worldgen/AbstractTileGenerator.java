package samstercraft.tilegame.chunkrouter.worldgen;

public abstract class AbstractTileGenerator {

    protected static final int DEFAULT_MAP_LENGTH = 32;
    protected static final int DEFAULT_TILE_LENGTH = 3;
    protected static final int DEFAULT_SCALE = 5;

    protected final int tileLength;
    protected final int mapWidth;
    protected final int mapLength;
    protected final int scale;
    protected final int defaultTileID;

    protected long seed;

    // when making a subclass of this, use IDE to copy all constructors

    public AbstractTileGenerator(int tileLength, int mapWidth, int mapLength, int scale, int defaultTileID) {
        this.tileLength = tileLength;
        this.mapWidth = mapWidth;
        this.mapLength = mapLength;
        this.scale = scale;
        this.defaultTileID = defaultTileID;
    }

    public AbstractTileGenerator(int tileLength, int mapWidth, int mapLength, int scale) {
        this(tileLength, mapWidth, mapLength, scale, TiledMapController.DEFAULT_BIOME_ID);
    }

    public AbstractTileGenerator(int tileLength, int mapLength, int scale) {
        this(tileLength, mapLength, mapLength, scale);
    }

    public AbstractTileGenerator(int tileLength, int mapLength) {
        this(tileLength, mapLength, DEFAULT_SCALE);
    }

    public AbstractTileGenerator() {
        this(DEFAULT_TILE_LENGTH, DEFAULT_MAP_LENGTH);
    }

    public void setSeed(long seed) {
        this.seed = seed;
    }

    public abstract int[][] generateTiles(int maxTileID);
}
