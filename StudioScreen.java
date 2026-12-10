package dev.snapshift;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;

public final class StudioScreen extends Screen {
    private static final int ACCENT = 0xFFD7FF62, INK = 0xFFF2F5F8, MUTED = 0xFF9CAABB, LINE = 0xFF35443A;
    private static final net.minecraft.text.Text TITLE = net.minecraft.text.Text.literal("More Motion Studio  /  Beta 0.2");
    private static final net.minecraft.text.Text RESET = net.minecraft.text.Text.literal("Reset");
    private static final net.minecraft.text.Text DONE = net.minecraft.text.Text.literal("Done");
    private final Screen parent;
    private Tile draw, swing, power, active;
    private int left, top, w, h;
    private boolean compact;
    public StudioScreen(Screen parent) { super(TITLE); this.parent = parent; }

    @Override protected void init() {
        w = Math.min(390, width - 14);
        compact = height < 250;
        h = compact ? Math.min(178, height - 10) : 226;
        left = (width-w)/2; top = (height-h)/2;
        int gap = 8, row = compact ? 24 : 32, inset = 12, tileWidth = (w - inset*2 - gap)/2;
        int tx = left + inset, right = tx + tileWidth + gap, y = top + (compact ? 39 : 49);
        draw = addDrawableChild(new Tile(tx, y, tileWidth, row, "01  /  PULL-OUT", false, () -> { Settings.cycleDraw(); changed(); }));
        swing = addDrawableChild(new Tile(right, y, tileWidth, row, "02  /  SWING", false, () -> { Settings.cycleSwing(); changed(); }));
        y += row + 7;
        power = addDrawableChild(new Tile(tx, y, tileWidth, row, "03  /  INTENSITY", false, () -> { Settings.cyclePower(); changed(); }));
        active = addDrawableChild(new Tile(right, y, tileWidth, row, "04  /  ANIMATIONS", false, () -> { Settings.enabled = !Settings.enabled; changed(); }));
        y += row + 7;
        addDrawableChild(new Tile(tx, y, w - inset*2, compact ? 22 : 27, "05  /  HAND EDITOR", false,
            () -> MinecraftClient.getInstance().setScreen(new HandEditorScreen(this))));
        int footerY = top+h-25;
        var reset = addDrawableChild(new Tile(tx, footerY, tileWidth, 18, "", false, () -> { Settings.reset(); changed(); }));
        var done = addDrawableChild(new Tile(right, footerY, tileWidth, 18, "", true, this::close));
        reset.setMessage(RESET); done.setMessage(DONE);
        refresh();
    }
    private void changed() { refresh(); Settings.save(); }
    private void refresh() {
        draw.value(net.minecraft.text.Text.literal("Pull-out: " + Settings.draw.label), Settings.draw.label);
        swing.value(net.minecraft.text.Text.literal("Swing: " + Settings.swing.label), Settings.swing.label);
        power.value(net.minecraft.text.Text.literal("Intensity: " + Settings.power + "%"), Settings.power + "%");
        String a = Settings.enabled ? "Enabled" : "Disabled";
        active.value(net.minecraft.text.Text.literal(a), a);
    }
    @Override public void renderBackground(DrawContext ctx, int mx, int my, float dt) { ctx.fill(0,0,width,height,0xB0080D15); }
    @Override public void render(DrawContext ctx, int mx, int my, float dt) {
        renderBackground(ctx,mx,my,dt);
        ctx.fill(left+3,top+4,left+w+3,top+h+4,0x99000000);
        ctx.fill(left,top,left+w,top+h,LINE);
        ctx.fill(left+1,top+1,left+w-1,top+h-1,0xFF141B16);
        ctx.fill(left,top,left+39,top+2,ACCENT);
        label(ctx,"FIRST PERSON / MOTION LAB",left+12,top+8,ACCENT,w-24);
        label(ctx,"More Motion Studio · BETA 0.2",left+12,top+21,INK,w-24);
        String hint = !compact && draw.isSelected() ? Settings.draw.hint : !compact && swing.isSelected() ? Settings.swing.hint : !compact && active.isSelected() ? "Toggle all custom first-person motion." : "Changes apply instantly · press J to open";
        label(ctx,hint,left+12,top+(compact ? h-41 : 38),MUTED,w-24);
        super.render(ctx,mx,my,dt);
    }
    private void label(DrawContext ctx, String text, int x, int y, int color, int limit) {
        ctx.enableScissor(x,y,x+Math.max(0,limit),y+10);
        ctx.drawText(textRenderer,text,x,y,color,false);
        ctx.disableScissor();
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { MinecraftClient.getInstance().setScreen(parent); }

    private final class Tile extends ButtonWidget {
        private final String k;
        private final boolean primary;
        private String shortValue;
        Tile(int x, int y, int w, int h, String kicker, boolean primary, Runnable action) {
            super(x,y,w,h,net.minecraft.text.Text.empty(),(b) -> action.run(),DEFAULT_NARRATION_SUPPLIER);
            this.k=kicker; this.primary=primary;
        }
        void value(net.minecraft.text.Text accessible, String visible) { setMessage(accessible); shortValue = visible; }
        @Override protected void drawIcon(DrawContext ctx,int mx,int my,float dt) {
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            boolean focus = isSelected();
            ctx.fill(x,y,x+w,y+h,focus || primary ? ACCENT : LINE);
            ctx.fill(x+1,y+1,x+w-1,y+h-1,primary ? (focus ? 0xFFF0FFA9 : ACCENT) : focus ? 0xFF2C3A2E : 0xFF202A22);
            if (k.isEmpty()) {
                String text = getMessage().equals(DONE) ? "Done" : "Reset";
                label(ctx,text,x+Math.max(4,(w-textRenderer.getWidth(text))/2),y+5,primary ? 0xFF111A0A : INK,w-6);
            } else {
                label(ctx,k,x+7,y+(compact?2:5),MUTED,w-25);
                label(ctx,shortValue == null ? "Open editor" : shortValue,x+7,y+(compact?13:19),INK,w-25);
                label(ctx,">",x+w-13,y+(compact?8:13),ACCENT,9);
            }
        }
    }
}
