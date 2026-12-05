package farn.water_biome_color.config;

import farn.water_biome_color.WaterBiomeColor;
import net.minecraft.block.Block;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.TranslationStorage;
import org.lwjgl.opengl.GL11;


public class ConfigScreen extends Screen {
    private final Screen parent;
    private final ItemRenderer itemRenderer = new ItemRenderer();

    public ConfigScreen(Screen parent) {
        this.parent = parent;
        this.itemRenderer.useCustomDisplayColor = false;
    }

    public void render(int mouseX, int mouseY, float delta) {
        this.renderBackgroundTexture(0);
        super.render(mouseX, mouseY, delta);
        this.drawCenteredTextWithShadow(minecraft.textRenderer, "Water Biome's Color Configuration", this.width / 2, 12, 16777215);
        this.drawIcon();
    }

    @SuppressWarnings("unchecked")
    public void init() {
        super.init();
        TranslationStorage i18n = TranslationStorage.getInstance();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 6 + 144, getWaterStyleDisplayText()));
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height / 6 + 168, i18n.get("gui.done")));
    }

    protected void buttonClicked(ButtonWidget button) {
        if (button.active) {
            if(button.id == 0) {
                int newOrdinal = (WaterBiomeColor.STYLE.ordinal() + 1) % WaterStyle.values().length;
                WaterBiomeColor.STYLE = WaterStyle.values()[newOrdinal];
                button.text = getWaterStyleDisplayText();
                if(minecraft.world != null) minecraft.worldRenderer.reload();
            } else if (button.id == 1) {
                this.minecraft.setScreen(this.parent);
            }
        }
    }

    public void removed() {
        WaterStyle.writeOptions();
        super.removed();
    }

    private String getWaterStyleDisplayText() {
        return "Water Style: " + WaterBiomeColor.STYLE.displayName;
    }

    public void tick() {
        super.tick();
        this.minecraft.textureManager.tick();
    }

    public void drawIcon() {
        float scale = 5F;
        float x = (this.width / (2F * scale)) - 8F;
        float y = 10F;
        float r = 1.0F;
        float g = 1.0F;
        float b = 1.0F;
        if(WaterBiomeColor.STYLE != WaterStyle.OFF) {
            int color = WaterBiomeColor.getWaterColor(0.5F, 1F);
            r = (float)(color >> 16 & 255) / 255.0F;
            g = (float)(color >> 8 & 255) / 255.0F;
            b = (float)(color & 255) / 255.0F;
        }
        int bgX = (this.width / 2);
        int bgY = (int)(y * scale);
        int bgMinX = bgX - 50;
        int bgMaxX = bgX + 50;
        int bgMinY = bgY - 10;
        int bgMaxY = bgY + 90;

        this.fill(bgMinX - 1, bgMinY - 1, bgMaxX + 1, bgMaxY + 1, -6250336);
        this.fill(bgMinX, bgMinY, bgMaxX, bgMaxY, -16777216);
        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, 0F);
        GL11.glTranslatef(x, y, 0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor3f(r,g,b);
        this.itemRenderer.renderGuiItem(this.minecraft.textRenderer, this.minecraft.textureManager, Block.WATER.id, 0, Block.WATER.textureId, 0, 0);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

}
