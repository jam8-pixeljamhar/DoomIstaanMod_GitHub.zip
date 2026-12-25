package com.lamanta.doomistan;

import com.lamanta.doomistan.entity.DoomEntity;
import com.lamanta.doomistan.scene.SceneController;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(DoomIstanMod.MODID)
public class DoomIstanMod {
    public static final String MODID = "doomistan";
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<EntityType<DoomEntity>> DOOM =
            ENTITY_TYPES.register("doom", () -> EntityType.Builder
                    .of(DoomEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 2.2F).clientTrackingRange(10).build("doom"));

    public DoomIstanMod() {
        ENTITY_TYPES.register(FMLJavaModLoadingContext.get().getModEventBus());
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::registerAttributes);
        SceneController.registerCommands();
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(DOOM.get(), DoomEntity.createAttributes().build());
    }
}
