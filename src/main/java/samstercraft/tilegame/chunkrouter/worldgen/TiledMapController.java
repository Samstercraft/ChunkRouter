package samstercraft.tilegame.chunkrouter.worldgen;

import net.minecraft.world.biome.Biome;

public class TiledMapController extends AbstractMapController {

    static  final int DEFAULT_BIOME_ID = 0;
    private final int[][] IDs;
    private final int centerX;
    private final int centerZ;

    public TiledMapController(Biome[] biomes, AbstractTileGenerator generator, long seed) {
        super(biomes);
        if(biomes.length < 1) {
            throw new IllegalArgumentException("Biome array must not be empty");
        }
        generator.setSeed(seed);
        this.IDs = generator.generateTiles(biomes.length-1);
        this.centerX = IDs.length / 2;
        this.centerZ = IDs[0].length / 2;
    }

    public TiledMapController(Biome[] biomes, int[][] IDs) {
        super(biomes);
        this.IDs = IDs;
        if(biomes.length < 1) {
            throw new IllegalArgumentException("Biome array must not be empty");
        }
        for(int i = 0; i < IDs.length; i++) {
            if(IDs[i].length != IDs[0].length) {
                throw new IllegalArgumentException("ID array must be rectangular");
            }
            for(int j = 0; j < IDs[i].length; j++) {
                if(IDs[i][j] < 0 || IDs[i][j] >= biomes.length) {
                    throw new IllegalArgumentException("Invalid ID found in IDs[" + i + "][" + j + "]");
                }
            }
        }
        this.centerX = IDs.length / 2;
        this.centerZ = IDs[0].length / 2;
    }

    @Override
    public int getTileID(int chunkX, int chunkZ) {
        int xIndex = chunkX + centerX;
        int zIndex = -chunkZ + centerZ; // mirror
        if(!indexInRange(xIndex, zIndex)) {
            return TiledMapController.DEFAULT_BIOME_ID;
        }
        return IDs[xIndex][zIndex];
    }

    private boolean indexInRange(int xIndex, int zIndex) {
        return xIndex >= 0 && zIndex >= 0 && xIndex < IDs.length && zIndex < IDs[0].length;
    }
}
