package samstercraft.tilegame.chunkrouter.wordgen;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkGeneratorFlat;
import net.minecraft.world.gen.ChunkGeneratorOverworld;
import net.minecraft.world.gen.IChunkGenerator;

import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import javax.annotation.Nullable;
import java.util.List;

public class ChunkGeneratorRouting implements IChunkGenerator {

    private static final String landSettings = "{\"seaLevel\":1, \"useWaterLakes\":false}";

    private static final int waterLevel = 40;

    private final AbstractMapController controller;
    private final IChunkGenerator[] generators;
    //private final BiomeProvider[] singleBiomeProviders;
    private final World world;
    private final Biome[] biomes;

    public ChunkGeneratorRouting(World world) {
        this.world = world;
        if(!(world.provider.getBiomeProvider() instanceof BiomeProviderRouting)) {throw new IllegalStateException("Found world with invalid biome provider");}
        this.controller = ((BiomeProviderRouting) world.provider.getBiomeProvider()).getController();
        this.biomes = controller.getBiomes();

        int numBiomes = biomes.length;

        this.generators = new IChunkGenerator[numBiomes];
        //this.singleBiomeProviders = new BiomeProvider[numBiomes];

        for (int i = 0; i < numBiomes; i++) {
            generators[i] = new ChunkGeneratorOverworld(world, world.getSeed() + (long) i, true, landSettings);
            //singleBiomeProviders[i] = new BiomeProviderConstant(biomes[i]);
        }

        // hardcode any biome IDs to use a different IChunkGenerator here. Example:
        // generators[1] = new ChunkGeneratorFlat(world, world.getSeed(), true, "");
        // if making a new world type, just make a subclass of this with differently hardcoded generators if needed
        // hopefully this can be a config later

        generators[0] = new ChunkGeneratorFlat(world, world.getSeed(), false, "3;minecraft:bedrock,5*minecraft:stone,5*minecraft:dirt,5*minecraft:sand," + (waterLevel - 15) + "*minecraft:water");
    }

    @Override
    public Chunk generateChunk(int x, int z) {
        return getChunkGenerator(x, z).generateChunk(x, z);
    }

    @Override
    public void populate(int x, int z) {
        getChunkGenerator(x, z).populate(x, z);
    }

    @Override
    public boolean generateStructures(Chunk chunkIn, int x, int z) {
        return false;
    }

    @Override
    public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {
        return null;
    }

    @Nullable
    @Override
    public BlockPos getNearestStructurePos(World worldIn, String structureName, BlockPos position, boolean findUnexplored) {
        return null;
    }

    @Override
    public void recreateStructures(Chunk chunkIn, int x, int z) {

    }

    @Override
    public boolean isInsideStructure(World worldIn, String structureName, BlockPos pos) {
        return false;
    }

    private IChunkGenerator getChunkGenerator(int x, int z) {
        int id = controller.getTileID(x, z);
        return generators[id];
    }

    // to be removed, but I'll keep if for now in case I need an example of Reflection later
    private void setWorldBiomeProvider(BiomeProvider newProvider) {
        ObfuscationReflectionHelper.setPrivateValue(
                WorldProvider.class,        // The class containing the field
                this.world.provider,        // The object instance to modify
                newProvider, // The new value we want to inject
                "biomeProvider",            // The Dev environment name
                "field_76578_c"             // The Obfuscated (SRG) name for WorldProvider.biomeProvider
        );
    }
}
