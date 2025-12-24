package samstercraft.tilegame.chunkrouter.gui;

import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.GuiButton;
import java.io.IOException;

public class GuiRoutingConfig extends GuiScreen {
    private final GuiCreateWorld parent;
    private GuiTextField biomeInput;
    private String currentSettings;

    public GuiRoutingConfig(GuiCreateWorld parent, String currentSettings) {
        this.parent = parent;
        this.currentSettings = currentSettings;
    }

    @Override
    public void initGui() {
        // Create a simple text box for Biome IDs (e.g. "1, 2, 3, 12")
        this.biomeInput = new GuiTextField(0, this.fontRenderer, width / 2 - 100, height / 2 - 20, 200, 20);
        this.biomeInput.setText(currentSettings);

        // Add "Done" button
        this.buttonList.add(new GuiButton(1, width / 2 - 50, height / 2 + 20, 100, 20, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) { // Done
            // SAVE THE DATA
            // This field is what world.getWorldInfo().getGeneratorOptions() returns later!
            this.parent.chunkProviderSettingsJson = this.biomeInput.getText();

            // Go back
            this.mc.displayGuiScreen(this.parent);
        }
    }

    // ... Boilerplate drawScreen, mouseClicked, keyTyped methods ...

}