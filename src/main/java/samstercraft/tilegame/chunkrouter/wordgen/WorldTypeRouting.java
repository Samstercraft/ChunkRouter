package samstercraft.tilegame.chunkrouter.wordgen;

import net.minecraft.init.Biomes;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class WorldTypeRouting extends WorldType {

    private final AbstractMapController controller = new TwoByTwoGridMapController(new Biome[]{
            Biomes.PLAINS,
            Biomes.DESERT
    });

    public WorldTypeRouting() {
        super("routing");
    }

    public WorldTypeRouting(String name) {
        super(name);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public String getTranslationKey()
    {
        return "Tiles";
    }

    @Override
    public BiomeProvider getBiomeProvider(World world) {
        return new BiomeProviderRouting(controller);
    }

    @Override
    public IChunkGenerator getChunkGenerator(World world, String generatorOptions) {
        return new ChunkGeneratorRouting(world, controller);
    }
}