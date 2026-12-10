package dev.cvx.cxx;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

/** Client state + config (saved to config/cxx.properties). */
public final class Cxx {
    public static final String[] COLORS = {"Amethyst", "Galaxy"};
    public static final String[] SKIES = {"Off", "Galaxy", "Supernova", "Saturn", "Earth"};
    public static final String PACK_ID = "cxx:cs_pickaxe";

    public static boolean chinaHat = false;
    public static boolean csPickaxe = false;
    public static int menuColor = 0;
    public static int sky = 0;

    private static ItemStack hat;

    public static ItemStack hatStack() {
        if (hat == null) {
            hat = new ItemStack(Items.PAPER);
            hat.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("cxx", "china_hat"));
        }
        return hat;
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("cxx.properties"); }

    public static void load() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(file().toFile())) { p.load(in); } catch (IOException ignored) { return; }
        chinaHat = Boolean.parseBoolean(p.getProperty("chinaHat", "false"));
        csPickaxe = Boolean.parseBoolean(p.getProperty("csPickaxe", "false"));
        menuColor = Math.floorMod(Integer.parseInt(p.getProperty("menuColor", "0")), COLORS.length);
        sky = Math.floorMod(Integer.parseInt(p.getProperty("sky", "0")), SKIES.length);
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("chinaHat", String.valueOf(chinaHat));
        p.setProperty("csPickaxe", String.valueOf(csPickaxe));
        p.setProperty("menuColor", String.valueOf(menuColor));
        p.setProperty("sky", String.valueOf(sky));
        try (OutputStream out = new FileOutputStream(file().toFile())) { p.store(out, "CXX Client by CvX"); } catch (IOException ignored) {}
    }

    /** Turns the built-in CS pickaxe resource pack on/off. */
    public static void applyPickaxePack() {
        Minecraft mc = Minecraft.getInstance();
        var repo = mc.getResourcePackRepository();
        List<String> sel = new ArrayList<>(repo.getSelectedIds());
        if (csPickaxe) { if (!sel.contains(PACK_ID)) sel.add(PACK_ID); } else sel.remove(PACK_ID);
        repo.setSelected(sel);
        mc.options.updateResourcePacks(repo);
    }
}
