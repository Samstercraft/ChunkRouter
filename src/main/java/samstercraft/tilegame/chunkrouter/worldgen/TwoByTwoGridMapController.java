package samstercraft.tilegame.chunkrouter.worldgen;

import net.minecraft.world.biome.Biome;

public class TwoByTwoGridMapController extends AbstractMapController {

    public TwoByTwoGridMapController(Biome[] biomes) {
        super(biomes);
    }

    @Override
    public int getTileID(int chunkX, int chunkZ) {
        return (Math.abs(chunkX >> 1) + Math.abs(chunkZ >> 1)) % 2;
    }
}
