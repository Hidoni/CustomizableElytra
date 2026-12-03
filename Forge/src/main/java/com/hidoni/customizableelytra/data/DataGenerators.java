package com.hidoni.customizableelytra.data;

import com.hidoni.customizableelytra.Constants;
import com.hidoni.customizableelytra.data.client.ModLanguageProvider;
import com.hidoni.customizableelytra.data.client.ModModelProvider;
import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.RegistryDataBuilder;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {
    private DataGenerators() {

    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        generator.addProvider(true, new ModModelProvider(generator.getPackOutput()));
        generator.addProvider(true, new ModLanguageProvider(generator.getPackOutput(), Constants.MOD_ID));
        RegistryDataBuilder dataLayers = RegistryDataBuilder.of()
                .name(Constants.MOD_ID)
                .reloadable(set -> set.add(ModRecipeProvider.create()));
        generator.addProvider(true, dataLayers.reloadableGenerator(generator.getPackOutput()));
        generator.addProvider(true, new ModItemTagsProvider(generator.getPackOutput(), event.getLookupProvider(), Constants.MOD_ID, event.getExistingFileHelper()));
    }
}

