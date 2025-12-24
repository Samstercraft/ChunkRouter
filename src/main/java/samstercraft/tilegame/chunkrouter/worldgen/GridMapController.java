package samstercraft.tilegame.chunkrouter.worldgen;

import net.minecraft.world.biome.Biome;

public class GridMapController extends AbstractMapController {

    public GridMapController(Biome[] biomes) {
        super(biomes);
    }

    @Override
    public int getTileID(int chunkX, int chunkZ) {
        // Simple Checkerboard pattern
        // Returns 0 or 1
        return (Math.abs(chunkX) + Math.abs(chunkZ)) % 2;
    }
}
