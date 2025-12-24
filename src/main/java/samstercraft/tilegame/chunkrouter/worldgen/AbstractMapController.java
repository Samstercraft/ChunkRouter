package samstercraft.tilegame.chunkrouter.worldgen;

import net.minecraft.world.biome.Biome;

public abstract class AbstractMapController {

        protected Biome[] biomes;
        protected long seed;

        public AbstractMapController(Biome[] biomes) {
                this.biomes = biomes;
        }

        // Returns an ID identifying which generator/biome to use
        public abstract int getTileID(int chunkX, int chunkZ);

        public Biome getBiome(int chunkX, int chunkZ) {
                return biomes[this.getTileID(chunkX, chunkZ)];
        }

        public Biome getBiomeFromID(int id) {
                if(id < 0 || id >= biomes.length) {
                        throw new IllegalArgumentException("No biome for id " + id);
                }
                return biomes[id];
        }

        public Biome[] getBiomes() {
                return biomes;
        }

        public void setSeed(long seed) {
                this.seed = seed;
        }
}