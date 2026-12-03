package com.dfined.minecraft.create;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.items.PanelCellItem;
import com.dfined.minecraft.create.components.TinyAccumulator;
import com.dfined.minecraft.create.components.TinyInductor;
import com.dfined.minecraft.create.components.TinyPulseExtender;
import com.dfined.minecraft.create.components.TinyPulseTimer;
import com.dfined.minecraft.create.network.TinyCreateNetworkHandler;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.LinkedHashMap;
import java.util.Map;

@Mod(modid = TinyCreate.MODID, name = TinyCreate.NAME, version = TinyCreate.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", dependencies = "required-after:tinyredstone;required-after:create")
@Mod.EventBusSubscriber(modid = TinyCreate.MODID)
public class TinyCreate {
    public static final String MODID = "tinycreate";
    public static final String NAME = "TinyCreate Legacy";
    public static final String VERSION = "0.1.0";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    public static Item TINY_REDSTONE_LINK, TINY_ANALOG_LEVER, TINY_EIGHT_SEGMENT, TINY_INDUCTOR,
            TINY_ACCUMULATOR, TINY_PULSE_EXTENDER, TINY_PULSE_TIMER;

    /** registry name -> item, in creative-tab order (also used by the client model registration) */
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(TINY_REDSTONE_LINK);
        }
    };

    private static Item item(String name) {
        Item item = new PanelCellItem().setCreativeTab(TAB).setUnlocalizedName(MODID + "." + name).setRegistryName(MODID, name);
        ITEMS.put(name, item);
        return item;
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        TINY_REDSTONE_LINK = item("tiny_redstone_link");
        TINY_ANALOG_LEVER = item("tiny_analog_lever");
        TINY_EIGHT_SEGMENT = item("tiny_eight_segment");
        TINY_INDUCTOR = item("tiny_inductor");
        TINY_ACCUMULATOR = item("tiny_accumulator");
        TINY_PULSE_EXTENDER = item("tiny_pulse_extender");
        TINY_PULSE_TIMER = item("tiny_pulse_timer");
        for (Item i : ITEMS.values()) event.getRegistry().register(i);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        TinyRedstone.registerPanelCell(TinyRedstoneLink.class, TINY_REDSTONE_LINK);
        TinyRedstone.registerPanelCell(TinyAnalogLever.class, TINY_ANALOG_LEVER);
        TinyRedstone.registerPanelCell(TinyEightSegment.class, TINY_EIGHT_SEGMENT);
        TinyRedstone.registerPanelCell(TinyInductor.class, TINY_INDUCTOR);
        TinyRedstone.registerPanelCell(TinyAccumulator.class, TINY_ACCUMULATOR);
        TinyRedstone.registerPanelCell(TinyPulseExtender.class, TINY_PULSE_EXTENDER);
        TinyRedstone.registerPanelCell(TinyPulseTimer.class, TINY_PULSE_TIMER);
        TinyCreateNetworkHandler.registerMessages();
        // Create Legacy+ schematics copy tile-entity NBT generically (vanilla structure format), so a schematic of a
        // Redstone Panel keeps all its tiny cells; no extra hook is needed (upstream registered SafeNbtWriter + item cost).
    }
}
