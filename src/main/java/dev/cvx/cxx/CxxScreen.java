package dev.cvx.cxx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class CxxScreen extends Screen {
    private static final String[] TABS = {"Settings", "Visual", "Changelog"};
    // {panelTop, panelBottom, accent, row, sidebar}
    private static final int[][] PAL = {
            {0xE0A36BDB, 0xE0562A8E, 0xFFD9A8FF, 0xC02B1245, 0x50000000},   // Amethyst
            {0xE03443B5, 0xE0100B3A, 0xFF7FA6FF, 0xC00B0F33, 0x50000000}    // Galaxy
    };

    private static final class Row {
        final String name, desc; final BooleanSupplier on; final Supplier<String> value; final Runnable click;
        int x, y, w, h;
        Row(String n, String d, BooleanSupplier on, Supplier<String> v, Runnable c) { name = n; desc = d; this.on = on; value = v; click = c; }
    }

    private int tab = 0, px, py, pw, ph;
    private final List<Row> rows = new ArrayList<>();
    private final int[][] tabRect = new int[3][4];

    public CxxScreen() { super(Component.literal("CXX Client")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float d) { g.fill(0, 0, width, height, 0x66000000); }

    private static int lerp(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s <= 24; s += 8) r |= ((int) (((a >> s) & 255) * (1 - t) + ((b >> s) & 255) * t) & 255) << s;
        return r;
    }

    private static void rr(GuiGraphics g, int x, int y, int w, int h, int r, int c1, int c2) {
        for (int i = 0; i < h; i++) {
            int d = Math.min(i, h - 1 - i), in = 0;
            if (d < r) { double k = r - d - 0.5; in = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - k * k))); }
            g.fill(x + in, y + i, x + w - in, y + i + 1, c1 == c2 ? c1 : lerp(c1, c2, i / (float) h));
        }
    }

    private void buildRows() {
        rows.clear();
        if (tab == 0) {
            rows.add(new Row("Menu Color", "Amethyst or Galaxy theme", null, () -> Cxx.COLORS[Cxx.menuColor],
                    () -> { Cxx.menuColor = (Cxx.menuColor + 1) % Cxx.COLORS.length; Cxx.save(); }));
        } else if (tab == 1) {
            rows.add(new Row("China Hat", "Hat above your head (third person)", () -> Cxx.chinaHat, null,
                    () -> { Cxx.chinaHat = !Cxx.chinaHat; Cxx.save(); }));
            rows.add(new Row("Custom Sky", "Galaxy, Supernova, Saturn or Earth", null, () -> Cxx.SKIES[Cxx.sky],
                    () -> { Cxx.sky = (Cxx.sky + 1) % Cxx.SKIES.length; Cxx.save(); }));
            rows.add(new Row("CS Pickaxe", "Pickaxes styled after the CS2 knife", () -> Cxx.csPickaxe, null,
                    () -> { Cxx.csPickaxe = !Cxx.csPickaxe; Cxx.save(); Cxx.applyPickaxePack(); }));
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int[] p = PAL[Cxx.menuColor];
        pw = Math.min(440, width - 16); ph = Math.min(270, height - 16);
        px = (width - pw) / 2; py = (height - ph) / 2;
        rr(g, px, py, pw, ph, 10, p[0], p[1]);

        int sw = 108;
        rr(g, px + 8, py + 8, sw, ph - 16, 8, p[4], p[4]);
        g.drawString(font, "CXX Client", px + 20, py + 20, 0xFFFFFFFF);
        g.drawString(font, "v1.0.0 by CvX", px + 20, py + 31, 0xFFD0C8E0);
        for (int i = 0; i < TABS.length; i++) {
            int tx = px + 14, ty = py + 52 + i * 24, tw = sw - 12;
            tabRect[i] = new int[]{tx, ty, tw, 20};
            if (i == tab) rr(g, tx, ty, tw, 20, 6, (p[2] & 0xFFFFFF) | 0x66000000, (p[2] & 0xFFFFFF) | 0x66000000);
            g.drawString(font, TABS[i], tx + 8, ty + 6, i == tab ? 0xFFFFFFFF : 0xFFC8BEDC);
        }

        int cx = px + sw + 22, cw = pw - sw - 34;
        g.drawString(font, TABS[tab], cx, py + 16, 0xFFFFFFFF);
        g.drawString(font, "Right Shift opens this menu (rebind in Controls)", cx, py + 27, 0xFFC8BEDC);

        if (tab == 2) {
            rows.clear();
            String[] lines = {"Version 1.0.0", "Author: CvX", "Updated non client version 1.0.0", "",
                    "+ Menu color: Amethyst / Galaxy", "+ China Hat", "+ Custom Sky selector", "+ CS Pickaxe"};
            for (int i = 0; i < lines.length; i++)
                g.drawString(font, lines[i], cx, py + 46 + i * 13, i < 2 ? p[2] : 0xFFFFFFFF);
            return;
        }

        buildRows();
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            r.x = cx; r.y = py + 44 + i * 36; r.w = cw; r.h = 30;
            rr(g, r.x, r.y, r.w, r.h, 6, p[3], p[3]);
            g.drawString(font, r.name, r.x + 10, r.y + 6, 0xFFFFFFFF);
            g.drawString(font, r.desc, r.x + 10, r.y + 18, 0xFF9C94B0);
            if (r.on != null) {
                boolean on = r.on.getAsBoolean();
                int tx = r.x + r.w - 40, ty = r.y + 8;
                rr(g, tx, ty, 30, 14, 7, on ? p[2] : 0xFF55506A, on ? p[2] : 0xFF55506A);
                rr(g, on ? tx + 18 : tx + 2, ty + 2, 10, 10, 5, 0xFFFFFFFF, 0xFFFFFFFF);
            } else {
                String v = r.value.get();
                int bw = font.width(v) + 16, bx = r.x + r.w - bw - 10;
                rr(g, bx, r.y + 7, bw, 16, 8, p[2], p[2]);
                g.drawString(font, v, bx + 8, r.y + 11, 0xFF1A0B2E);
            }
        }
    }

    private static boolean in(double x, double y, int rx, int ry, int rw, int rh) { return x >= rx && x < rx + rw && y >= ry && y < ry + rh; }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double x = event.x(), y = event.y();
            for (int i = 0; i < TABS.length; i++) {
                int[] t = tabRect[i];
                if (in(x, y, t[0], t[1], t[2], t[3])) { tab = i; return true; }
            }
            for (Row r : rows) if (in(x, y, r.x, r.y, r.w, r.h)) { r.click.run(); return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
