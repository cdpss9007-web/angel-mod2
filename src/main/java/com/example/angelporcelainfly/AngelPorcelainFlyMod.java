package com.example.angelporcelainfly;

import com.example.angelporcelainfly.entity.PorcelainAngelFlyEntity;
import com.example.angelporcelainfly.item.PorcelainAngelFlyStatueItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(AngelPorcelainFlyMod.MOD_ID)
public class AngelPorcelainFlyMod {
    public static final String MOD_ID = "angelporcelainfly";

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<PorcelainAngelFlyEntity>> PORCELAIN_ANGEL_FLY =
            ENTITY_TYPES.register("porcelain_angel_fly",
                    () -> EntityType.Builder.of(PorcelainAngelFlyEntity::new, MobCategory.CREATURE)
                            .sized(0.75F, 1.95F)
                            .clientTrackingRange(10)
                            .updateInterval(2)
                            .build("porcelain_angel_fly"));

    public static final DeferredItem<Item> PORCELAIN_ANGEL_FLY_STATUE =
            ITEMS.register("porcelain_angel_fly_statue",
                    () -> new PorcelainAngelFlyStatueItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<Item> PORCELAIN_ANGEL_FLY_SPAWN_EGG =
            ITEMS.register("porcelain_angel_fly_spawn_egg",
                    () -> new DeferredSpawnEggItem(PORCELAIN_ANGEL_FLY, 0xF8F5EE, 0xE6C87A, new Item.Properties()));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ANGEL_FLY_TAB =
            CREATIVE_MODE_TABS.register("angelporcelainfly_tab",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.angelporcelainfly"))
                            .icon(() -> PORCELAIN_ANGEL_FLY_STATUE.get().getDefaultInstance())
                            .displayItems((parameters, output) -> {
                                output.accept(PORCELAIN_ANGEL_FLY_STATUE.get());
                                output.accept(PORCELAIN_ANGEL_FLY_SPAWN_EGG.get());
                            })
                            .build());

    public AngelPorcelainFlyMod(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(PORCELAIN_ANGEL_FLY.get(), PorcelainAngelFlyEntity.createAttributes().build());
    }
}
