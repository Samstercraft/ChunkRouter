package samstercraft.tilegame.chunkrouter.worldgen;

import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class BiomeProviderRouting extends BiomeProvider {
    private final AbstractMapController controller;
    private final Biome[] biomePalette;

    public BiomeProviderRouting(@NotNull World world) {
        this.controller = new TiledMapController(new Biome[]{
                Biomes.OCEAN,
                Biomes.PLAINS,
                Biomes.DESERT,
                Biomes.MESA,
                Biomes.EXTREME_HILLS,
                Biomes.FOREST,
                Biomes.SWAMPLAND
        }, new StandardTileGenerator(5, 64, 3), world.getSeed());
        this.biomePalette = controller.getBiomes();
    }

    public AbstractMapController getController() {
        return controller;
    }

    @Override
    public @NotNull Biome getBiome(@NotNull BlockPos pos, Biome ignored) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        int id = controller.getTileID(chunkX, chunkZ);
        return biomePalette[id % biomePalette.length];
    }

    public Biome getBiomeAtChunk(int chunkX, int chunkZ) {
        int id = controller.getTileID(chunkX, chunkZ);
        return biomePalette[id % biomePalette.length];
    }

    @Override
    public Biome @NotNull [] getBiomesForGeneration(Biome[] biomes, int x, int z, int width, int height) {
        return this.getBiomes(biomes, x, z, width, height, true);
    }

    @Override  // ai generated method
    public Biome @NotNull [] getBiomes(@Nullable Biome[] listToReuse, int x, int z, int width, int height, boolean cacheFlag) {
        if (listToReuse == null || listToReuse.length < width * height) {
            listToReuse = new Biome[width * height];
        }

        // Iterate over the requested area
        for (int i = 0; i < width * height; ++i) {
            int bx = x + (i % width);
            int bz = z + (i / width);
            int cx = bx >> 4; // block coord to chunk coord
            int cz = bz >> 4;

            int id = controller.getTileID(cx, cz);
            listToReuse[i] = biomePalette[id % biomePalette.length];
        }
        return listToReuse;
    }

    @Override
    @Nullable
    public BlockPos findBiomePosition(int x, int z, int range, List<Biome> biomes, Random random) {
        int chunkRange = range >> 4;
        int startChunkX = x >> 4;
        int startChunkZ = x >> 4;

        if (biomes.contains(getBiomeAtChunk(startChunkX, startChunkZ))) {
            return new BlockPos(x, 0, z);
        }

        int cx;
        int cz;
        Biome biome;

        for (int ring = 1; ring < chunkRange; ring++) {
            cx = startChunkX - ring;
            cz = startChunkZ - ring;

            for (int segment = 0; segment < 4; segment++) {
                for (int i = 0; i < 2 * ring; i++) {
                    biome = getBiomeAtChunk(cx, cz);

                    if (biomes.contains(biome)) {
                        return new BlockPos((cx << 4) + 1 + random.nextInt(14), 0, (cz << 4) + 1 + random.nextInt(14));
                    }

                    switch (segment) {
                        case 0:
                            cx ++;
                            break;
                        case 1:
                            cz ++;
                            break;
                        case 2:
                            cx --;
                            break;
                        case 3:
                            cz --;
                            break;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public boolean areBiomesViable(int x, int z, int radius, @NotNull List<Biome> allowed) {
        return false;
        // can't wait for this temporary method to cause many issues! :D
    }
}