package samstercraft.tilegame.chunkrouter.worldgen;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// will always return the same biome no matter what
public class BiomeProviderConstant extends BiomeProvider {
    private final Biome biome;

    public BiomeProviderConstant(Biome biome) {
        this.biome = biome;
    }

    @Override
    public Biome getBiome(BlockPos ignored1, Biome ignored2) {
        return biome;
    }

    @Override
    public Biome[] getBiomesForGeneration(Biome[] biomes, int x, int z, int width, int height) {
        return this.getBiomes(biomes, x, z, width, height, true);
    }

    @Override
    public Biome[] getBiomes(@Nullable Biome[] listToReuse, int ignored1, int ignored2, int width, int height, boolean ignored3) {
        if (listToReuse == null || listToReuse.length < width * height) {
            listToReuse = new Biome[width * height];
        }

        Arrays.fill(listToReuse, biome);

        return listToReuse;
    }

    @Override
    public BlockPos findBiomePosition(int x, int z, int range, List<Biome> biomes, Random random) {
        return new BlockPos(x, 0, z);
    }

    @Override
    public boolean areBiomesViable(int x, int z, int radius, List<Biome> allowed) {
        return false;
        // can't wait for this temporary method to cause many issues! :D
    }
}