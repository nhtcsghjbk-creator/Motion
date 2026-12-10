package dev.snapshift;

import java.util.function.IntConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;

public final class HandEditorScreen extends Screen {
    private static final int ACCENT = 0xFFD7FF62, INK = 0xFFF2F5F8, MUTED = 0xFF9CAABB, LINE = 0xFF35443A;
    private final Screen parent;
    private int left, top, panelW, panelH;
    public HandEditorScreen(Screen parent) { super(net.minecraft.text.Text.literal("More Motion · Hand Editor")); this.parent = parent; }

    @Override protected void init() {
        panelW = Math.min(410, width - 16);
        panelH = Math.min(226, height - 12);
        left = (width-panelW)/2; top = (height-panelH)/2;
        int inset=14, gap=18, colW=(panelW-inset*2-gap)/2, y=top+55, rowGap=37;
        addDrawableChild(new ValueSlider(left+inset, y, colW, "X offset", Settings.handX, v -> { Settings.handX=v; Settings.save(); }));
        addDrawableChild(new ValueSlider(left+inset+colW+gap, y, colW, "Y offset", Settings.handY, v -> { Settings.handY=v; Settings.save(); }));
        y += rowGap;
        addDrawableChild(new ValueSlider(left+inset, y, colW, "Z offset", Settings.handZ, v -> { Settings.handZ=v; Settings.save(); }));
        addDrawableChild(new ValueSlider(left+inset+colW+gap, y, colW, "Pitch", Settings.handPitch, v -> { Settings.handPitch=v; Settings.save(); }));
        y += rowGap;
        addDrawableChild(new ValueSlider(left+inset, y, colW, "Yaw", Settings.handYaw, v -> { Settings.handYaw=v; Settings.save(); }));
        addDrawableChild(new ValueSlider(left+inset+colW+gap, y, colW, "Roll", Settings.handRoll, v -> { Settings.handRoll=v; Settings.save(); }));
        int bw=94, footerY=top+panelH-27;
        addDrawableChild(new Chip(left+inset, footerY, bw, 19, "Center", () -> {
            Settings.resetHand(); MinecraftClient.getInstance().setScreen(new HandEditorScreen(parent));
        }));
        addDrawableChild(new Chip(left+panelW-inset-bw, footerY, bw, 19, "Back", this::close));
    }

    @Override public void renderBackground(DrawContext ctx, int mx, int my, float dt) { ctx.fill(0,0,width,height,0xB0080D15); }
    @Override public void render(DrawContext ctx, int mx, int my, float dt) {
        renderBackground(ctx,mx,my,dt);
        ctx.fill(left+3,top+4,left+panelW+3,top+panelH+4,0x99000000);
        ctx.fill(left,top,left+panelW,top+panelH,LINE);
        ctx.fill(left+1,top+1,left+panelW-1,top+panelH-1,0xFF141B16);
        ctx.fill(left,top,left+40,top+2,ACCENT);
        ctx.drawText(textRenderer,"HAND EDITOR",left+14,top+10,ACCENT,false);
        ctx.drawText(textRenderer,"Adjust held-item pose · 50 is centered",left+14,top+25,MUTED,false);
        super.render(ctx,mx,my,dt);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { MinecraftClient.getInstance().setScreen(parent); }

    private final class ValueSlider extends SliderWidget {
        private final String label;
        private final IntConsumer update;
        ValueSlider(int x, int y, int w, String label, int initial, IntConsumer update) {
            super(x,y,w,22,net.minecraft.text.Text.literal(label),initial/100.0);
            this.label=label; this.update=update; updateMessage();
        }
        private int current() { return (int)Math.round(value*100); }
        @Override protected void updateMessage() { setMessage(net.minecraft.text.Text.literal(label + "  " + (current()-50))); }
        @Override protected void applyValue() { update.accept(current()); }
        @Override public void renderWidget(DrawContext ctx,int mouseX,int mouseY,float delta) {
            ctx.drawText(textRenderer,getMessage(),getX(),getY(),INK,false);
            int x=getX(), y=getY()+13, w=getWidth();
            ctx.fill(x,y,x+w,y+4,LINE);
            int fill=x+(int)Math.round((w-6)*value);
            if (fill>x) ctx.fill(x,y,fill,y+4,ACCENT);
            ctx.fill(fill-2,y-2,fill+4,y+6,isHovered()?0xFFF0FFA9:ACCENT);
        }
    }
    private final class Chip extends ButtonWidget {
        private final String label;
        private final Runnable action;
        Chip(int x,int y,int w,int h,String label,Runnable action) {
            super(x,y,w,h,net.minecraft.text.Text.literal(label),b -> action.run(),DEFAULT_NARRATION_SUPPLIER);
            this.label=label; this.action=action;
        }
        @Override protected void drawIcon(DrawContext ctx,int mx,int my,float dt) {
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            ctx.fill(x,y,x+w,y+h,isSelected()?ACCENT:LINE);
            ctx.fill(x+1,y+1,x+w-1,y+h-1,isSelected()?0xFF2C3A2E:0xFF202A22);
            ctx.drawText(textRenderer,label,x+(w-textRenderer.getWidth(label))/2,y+5,INK,false);
        }
    }
}
