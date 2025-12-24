package samstercraft.tilegame.chunkrouter.worldgen;  //TODO:refactor to worldgen not wordgen lol

import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

public class WorldTypeRouting extends WorldType {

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
        return new BiomeProviderRouting(world);
    }

    @Override
    public IChunkGenerator getChunkGenerator(World world, String generatorOptions) {
        return new ChunkGeneratorRouting(world);
    }

    @Override
    public boolean isCustomizable() {
        return false; //TODO:change to true
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void onCustomizeButton(net.minecraft.client.Minecraft mc, @NotNull net.minecraft.client.gui.GuiCreateWorld guiCreateWorld) {
        mc.displayGuiScreen(new samstercraft.tilegame.chunkrouter.gui.GuiRoutingConfig (guiCreateWorld, guiCreateWorld.chunkProviderSettingsJson));
    }
}