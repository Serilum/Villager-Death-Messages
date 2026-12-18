package com.serilum.villagerdeathmessages.events;
import net.minecraft.network.chat.Component;
import com.natamus.collective.functions.MessageFunctions;

import com.natamus.collective.functions.EntityFunctions;
import com.serilum.villagerdeathmessages.config.ConfigHandler;
import com.serilum.villagerdeathmessages.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class VillagerEvent {
	public static void villagerDeath(Level level, Entity entity, DamageSource source) {
		if (level.isClientSide) {
			return;
		}
		
		boolean goname = false;
		if (!(entity instanceof Villager)) {
			if (ConfigHandler.mentionModdedVillagers) {
				if (EntityFunctions.isModdedVillager(entity)) {
					goname = true;
				}
			}
			
			if (!goname) {
				return;
			}
		}
		
		boolean modded = false;
		Component prefix = Component.empty();
		
		if (goname) {
			modded = true;
		}
		else {
			Villager villager = (Villager)entity;
			VillagerData d = villager.getVillagerData();
			VillagerProfession prof = d.getProfession();

			if (prof != null) {
				Component profession = Util.getProfessionName(level, prof);

				if (!prof.equals(VillagerProfession.NONE)) {
					prefix = Component.literal("A ").append(profession).append(" villager");
					if (villager.hasCustomName()) {
						prefix = villager.getName().copy().append(" the ").append(profession);
					}
				}
				else {
					prefix = Component.literal("A villager");
					if (villager.hasCustomName()) {
						prefix = villager.getName();
					}
				}
			}
			else {
				modded = true;
			}
		}

		if (modded) {
			prefix = Component.literal("A special villager");
			if (entity.hasCustomName()) {
				prefix = entity.getName();
			}
		}
		
		// Damage source
		String imsourcename = source.getMsgId();
		String sourcename = "";
		
		Entity truesource = source.getEntity();
		if (truesource != null) {
			sourcename = truesource.getName().getString();
		}
		if (!sourcename.equals("") && imsourcename.equals("player")) {
			imsourcename = sourcename;
		}
		else if (imsourcename.contains(".")) {
			imsourcename = imsourcename.split("\\.")[0];
		}
		
		// Position
		Component locationComponent = Component.empty();
		if (ConfigHandler.showLocation) {
			Vec3 loc = entity.position();
			locationComponent = Component.translatable("collective.villagerdeathmessages.message.location", (int)loc.x, (int)loc.y, (int)loc.z);
		}

		MessageFunctions.broadcastTranslatableMessage(level, "collective.villagerdeathmessages.message.diedby", ChatFormatting.DARK_GREEN, prefix, locationComponent, imsourcename);
	}
}
