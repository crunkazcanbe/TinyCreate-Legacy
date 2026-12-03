package com.dfined.minecraft.create;

import com.dfined.minecraft.create.components.TinyAccumulator;
import com.dfined.minecraft.create.components.TinyInductor;
import com.dfined.minecraft.create.components.TinyPulseExtender;
import com.dfined.minecraft.create.components.TinyPulseTimer;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = TinyCreate.MODID, value = Side.CLIENT)
public class TinyCreateClient {

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        for (Item item : TinyCreate.ITEMS.values())
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    /** every sprite a cell draws must be on the block atlas, or it renders magenta */
    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        TextureMap map = event.getMap();
        for (ResourceLocation rl : TinyEightSegment.TEXTURES) map.registerSprite(rl);
        ResourceLocation[] all = {
                TinyEightSegment.TEXTURE_BG,
                TinyRedstoneLink.TEXTURE_BASE, TinyRedstoneLink.TEXTURE_AERIAL, TinyRedstoneLink.TEXTURE_LIGHT_ON,
                TinyRedstoneLink.TEXTURE_LIGHT_OFF, TinyRedstoneLink.TEXTURE_LINK_RX, TinyRedstoneLink.TEXTURE_LINK_TX,
                TinyAnalogLever.TEXTURE_LEVER, TinyAnalogLever.TEXTURE_BASE,
                TinyInductor.TEXTURE, TinyInductor.COPPER_TEXTURE,
                TinyAccumulator.REDSTONE_TEXTURE,
                TinyPulseExtender.CUBE_TEXTURE,
                TinyPulseTimer.CLOCK_TEXTURE,
        };
        for (ResourceLocation rl : all) map.registerSprite(rl);
    }
}
