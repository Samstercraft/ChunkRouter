package samstercraft.tilegame.chunkrouter;

import net.minecraft.init.Blocks;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;
import samstercraft.tilegame.chunkrouter.wordgen.WorldTypeRouting;

@Mod(modid = ChunkRouter.MODID, name = ChunkRouter.NAME, version = ChunkRouter.VERSION, dependencies = "required-after:forge@[14.23.5.2859,)", useMetadata = true)
public class ChunkRouter {
    public static final String MODID = "chunkrouter";
    public static final String NAME = "Chunk Router";
    public static final String VERSION = "1.0.0";

    @Mod.Instance
    public static ChunkRouter chunkRouter;

    private static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        WorldTypeRouting ROUTING_WORLD_TYPE = new WorldTypeRouting();
    }
}
