package io.github.wouthh.pokeguard;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

/**
 * Cancels all damage to entities in the {@code pokeguard:protected} entity type tag, and to villagers whose
 * profession is in the {@code pokeguard:protected} villager profession tag.
 *
 * <p>Damage types in {@code #minecraft:bypasses_invulnerability} ({@code /kill}, falling out of the world) still
 * apply, so a stuck entity can be removed.
 */
public final class PokeGuard implements ModInitializer {
	static final TagKey<EntityType<?>> PROTECTED_ENTITIES =
			TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("pokeguard", "protected"));
	static final TagKey<VillagerProfession> PROTECTED_PROFESSIONS =
			TagKey.create(Registries.VILLAGER_PROFESSION, ResourceLocation.fromNamespaceAndPath("pokeguard", "protected"));

	@Override
	public void onInitialize() {
		// Fires on the server (dedicated or singleplayer) for every damage source, before any damage is applied.
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !isProtected(entity));
	}

	static boolean isProtected(LivingEntity entity) {
		if (entity.getType().is(PROTECTED_ENTITIES)) {
			return true;
		}
		// Only real villagers: a zombie villager keeps its old profession but must stay killable.
		return entity instanceof Villager villager
				&& BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(villager.getVillagerData().getProfession())
						.is(PROTECTED_PROFESSIONS);
	}
}
