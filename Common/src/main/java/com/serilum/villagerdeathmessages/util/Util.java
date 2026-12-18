package com.serilum.villagerdeathmessages.util;

import com.natamus.collective.services.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.Level;

public class Util {
	public static Component getProfessionName(Level level, VillagerProfession profession) {
		ResourceLocation professionId = level.registryAccess().registryOrThrow(Registries.VILLAGER_PROFESSION).getKey(profession);
		if (professionId == null) {
			return Component.literal(profession.toString());
		}

		return Component.translatable(EntityType.VILLAGER.getDescriptionId() + "." + getProfessionKeyName(professionId));
	}

	public static String getProfessionKeyName(ResourceLocation professionId) {
		if (professionId.getNamespace().equals("minecraft") || Services.MODLOADER.getModLoaderName().equals("Fabric")) {
			return professionId.getPath();
		}

		return professionId.getNamespace() + "." + professionId.getPath();
	}
}
