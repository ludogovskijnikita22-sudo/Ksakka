package me.wraith;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.WorldSelectionScreen;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormat;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.opengl.GL11;

@Mod(WraithMod.MOD_ID)
public class WraithMod {

    public static final String MOD_ID = "wraith";
    public static final Minecraft mc = Minecraft.getInstance();

    public WraithMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onClientSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        System.out.println("WraithClient loaded");
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() != null && event.getGui().getClass() == MainMenuScreen.class) {
            event.setGui(new WraithMainMenu());
        }
    }

    // ==================== MAIN MENU ====================

    public static class WraithMainMenu extends Screen {
        private static final ResourceLocation BG = new ResourceLocation("wraith", "textures/gui/bg.png");

        private int baseX, baseY;
        private final int btnW = 200;
        private final int btnH = 20;
        private final int gap = 4;

        public WraithMainMenu() {
            super(new StringTextComponent("WraithClient"));
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void init(Minecraft mc, int width, int height) {
            super.init(mc, width, height);
            this.baseX = (width - btnW) / 2;
            this.baseY = height / 2 - 28;
        }

        @Override
        public void renderBackground(MatrixStack ms) {
            // отключаем ванильный градиент
        }

        @Override
        public void render(MatrixStack ms, int mouseX, int mouseY, float pt) {
            renderBackgroundImage();
            fillRect(0, 0, width, height, 0x443F2F6B);

            drawWatermark(ms, 28, 26);

            int y = baseY;
            drawMenuButton(ms, baseX, y, btnW, btnH, "Одиночная игра", mouseX, mouseY);
            y += btnH + gap;
            drawMenuButton(ms, baseX, y, btnW, btnH, "Сетевая игра", mouseX, mouseY);
            y += btnH + gap;
            drawMenuButton(ms, baseX, y, btnW, btnH, "Accounts", mouseX, mouseY);
            y += btnH + gap;

            int halfW = (btnW - gap) / 2;
            drawMenuButton(ms, baseX, y, halfW, btnH, "Настройки...", mouseX, mouseY);
            drawMenuButton(ms, baseX + halfW + gap, y, halfW, btnH, "Выйти из игры", mouseX, mouseY);
        }

        private void drawMenuButton(MatrixStack ms, int x, int y, int w, int h, String text, int mouseX, int mouseY) {
            boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
            int bg = hover ? 0xEE18181F : 0xE60D0D11;
            int border = hover ? 0x884B5A70 : 0x55252530;

            fillRounded(x, y, w, h, 3, bg);
            drawRoundedOutline(x, y, w, h, 3, border);
            fillRect(x + 4, y + h - 1, x + w - 4, y + h, hover ? 0x8838BDF8 : 0x332A2A35);

            int tw = mc.font.width(text);
            mc.font.drawShadow(ms, text, x + w / 2f - tw / 2f, y + (h - 8) / 2f + 1, 0xFFFFFFFF);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

            int y = baseY;
            if (isHover(mouseX, mouseY, baseX, y, btnW, btnH)) {
                mc.setScreen(new WorldSelectionScreen(this));
                return true;
            }
            y += btnH + gap;
            if (isHover(mouseX, mouseY, baseX, y, btnW, btnH)) {
                mc.setScreen(new MultiplayerScreen(this));
                return true;
            }
            y += btnH + gap;
            if (isHover(mouseX, mouseY, baseX, y, btnW, btnH)) {
                mc.setScreen(new WraithAccountsScreen(this));
                return true;
            }
            y += btnH + gap;
            int halfW = (btnW - gap) / 2;
            if (isHover(mouseX, mouseY, baseX, y, halfW, btnH)) {
                mc.setScreen(new OptionsScreen(this, mc.options));
                return true;
            }
            if (isHover(mouseX, mouseY, baseX + halfW + gap, y, halfW, btnH)) {
                mc.stop();
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (keyCode == 256) return true; // ESC не закрывает меню
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        private boolean isHover(double mx, double my, int x, int y, int w, int h) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }

        private void renderBackgroundImage() {
            RenderSystem.enableBlend();
            RenderSystem.color4f(1f, 1f, 1f, 1f);
            mc.getTextureManager().bindTexture(BG);

            Tessellator tess = Tessellator.getInstance();
            BufferBuilder bb = tess.getBuffer();
            bb.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            bb.vertex(0, height, 0).uv(0f, 1f).color(255, 255, 255, 255).endVertex();
            bb.vertex(width, height, 0).uv(1f, 1f).color(255, 255, 255, 255).endVertex();
            bb.vertex(width, 0, 0).uv(1f, 0f).color(255, 255, 255, 255).endVertex();
            bb.vertex(0, 0, 0).uv(0f, 0f).color(255, 255, 255, 255).endVertex();
            tess.draw();

            RenderSystem.disableBlend();
        }

        private void drawWatermark(MatrixStack ms, int x, int y) {
            ms.push();
            ms.scale(2.6f, 2.6f, 1f);

            float sx = x / 2.6f;
            float sy = y / 2.6f;
            String text = "WraithClient";

            mc.font.drawShadow(ms, text, sx - 1, sy, 0x443B2A6E);
            mc.font.drawShadow(ms, text, sx + 1, sy, 0x443B2A6E);
            mc.font.drawShadow(ms, text, sx, sy - 1, 0x443B2A6E);
            mc.font.drawShadow(ms, text, sx, sy + 1, 0x443B2A6E);
            mc.font.drawShadow(ms, text, sx, sy, 0x99D8CEFF);

            ms.pop();
        }
    }

    // ==================== ACCOUNTS SCREEN ====================

    public static class WraithAccountsScreen extends Screen {
        private final Screen parent;

        public WraithAccountsScreen(Screen parent) {
            super(new StringTextComponent("Accounts"));
            this.parent = parent;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void renderBackground(MatrixStack ms) {
        }

        @Override
        public void render(MatrixStack ms, int mouseX, int mouseY, float pt) {
            fillRect(0, 0, width, height, 0xAA070A12);

            String title = "Accounts";
            mc.font.drawShadow(ms, title, width / 2f - mc.font.width(title) / 2f, height / 2f - 60, 0xFFFFFFFF);

            String nick = "Текущий ник: " + mc.getUser().getName();
            mc.font.drawShadow(ms, nick, width / 2f - mc.font.width(nick) / 2f, height / 2f - 35, 0xFF38BDF8);

            int bw = 200, bh = 20;
            int bx = (width - bw) / 2;
            int by = height / 2 - 10;

            boolean hover = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
            fillRounded(bx, by, bw, bh, 3, hover ? 0xEE18181F : 0xE60D0D11);
            drawRoundedOutline(bx, by, bw, bh, 3, hover ? 0x884B5A70 : 0x55252530);

            String back = "Назад";
            mc.font.drawShadow(ms, back, bx + bw / 2f - mc.font.width(back) / 2f, by + 6, 0xFFFFFFFF);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int bw = 200, bh = 20;
            int bx = (width - bw) / 2;
            int by = height / 2 - 10;
            if (mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh) {
                mc.setScreen(parent);
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (keyCode == 256) {
                mc.setScreen(parent);
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    // ==================== RENDER HELPERS ====================

    public static void fillRect(int x, int y, int x2, int y2, int color) {
        if (x2 < x) { int i = x; x = x2; x2 = i; }
        if (y2 < y) { int i = y; y = y2; y2 = i; }

        float a = ((color >> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(r, g, b, a);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder bb = tess.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_COLOR);
        bb.vertex(x, y2, 0).color(r, g, b, a).endVertex();
        bb.vertex(x2, y2, 0).color(r, g, b, a).endVertex();
        bb.vertex(x2, y, 0).color(r, g, b, a).endVertex();
        bb.vertex(x, y, 0).color(r, g, b, a).endVertex();
        tess.draw();

        RenderSystem.enableTexture();
        RenderSystem.color4f(1f, 1f, 1f, 1f);
    }

    public static void fillRounded(int x, int y, int w, int h, int r, int color) {
        fillRect(x + r, y, x + w - r, y + h, color);
        fillRect(x, y + r, x + r, y + h - r, color);
        fillRect(x + w - r, y + r, x + w, y + h - r, color);
    }

    public static void drawRoundedOutline(int x, int y, int w, int h, int r, int color) {
        fillRect(x + r, y, x + w - r, y + 1, color);
        fillRect(x + r, y + h - 1, x + w - r, y + h, color);
        fillRect(x, y + r, x + 1, y + h - r, color);
        fillRect(x + w - 1, y + r, x + w, y + h - r, color);
    }
}
