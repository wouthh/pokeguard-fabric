package io.github.wouthh.pokeguard.test;

import java.util.List;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.GameType;

/**
 * The test mod adds {@code minecraft:pig} to the protected entity tag and {@code minecraft:cleric} to the protected
 * profession tag (see src/gametest/resources), so these tests need no Pokémon mods. They also prove the shipped tags,
 * whose entries are all optional, load without those mods.
 */
public final class PokeGuardGameTest implements FabricGameTest {
	private static final BlockPos POS = new BlockPos(1, 2, 1);

	@GameTest(template = EMPTY_STRUCTURE)
	public void protectedEntityTakesNoDamage(GameTestHelper helper) {
		Mob pig = helper.spawnWithNoFreeWill(EntityType.PIG, POS);
		DamageSources sources = helper.getLevel().damageSources();
		List<DamageSource> damage = List.of(
				sources.playerAttack(helper.makeMockPlayer(GameType.SURVIVAL)),
				sources.playerAttack(helper.makeMockPlayer(GameType.CREATIVE)),
				sources.mobAttack(helper.spawnWithNoFreeWill(EntityType.ZOMBIE, POS)),
				sources.generic(),
				sources.inFire(),
				sources.onFire(),
				sources.lava(),
				sources.sweetBerryBush(),
				sources.cactus(),
				sources.fall(),
				sources.drown(),
				sources.inWall(),
				sources.explosion(null, null),
				sources.magic());
		for (DamageSource source : damage) {
			helper.assertFalse(pig.hurt(source, 4.0F), "protected entity took " + source.getMsgId() + " damage");
		}
		helper.assertTrue(pig.getHealth() == pig.getMaxHealth(), "protected entity lost health");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void killAndVoidStillApplyToProtectedEntity(GameTestHelper helper) {
		DamageSources sources = helper.getLevel().damageSources();
		for (DamageSource source : List.of(sources.genericKill(), sources.fellOutOfWorld())) {
			Mob pig = helper.spawnWithNoFreeWill(EntityType.PIG, POS);
			helper.assertTrue(pig.hurt(source, 4.0F), source.getMsgId() + " damage was blocked");
		}
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void otherEntitiesStillTakeDamage(GameTestHelper helper) {
		Mob cow = helper.spawnWithNoFreeWill(EntityType.COW, POS);
		helper.assertTrue(cow.hurt(helper.getLevel().damageSources().generic(), 4.0F), "unprotected entity took no damage");
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void villagersAreProtectedByProfession(GameTestHelper helper) {
		DamageSource hit = helper.getLevel().damageSources().playerAttack(helper.makeMockPlayer(GameType.SURVIVAL));
		helper.assertFalse(villager(helper, VillagerProfession.CLERIC).hurt(hit, 4.0F), "protected profession took damage");
		helper.assertTrue(villager(helper, VillagerProfession.FARMER).hurt(hit, 4.0F), "other profession took no damage");
		helper.succeed();
	}

	private static Villager villager(GameTestHelper helper, VillagerProfession profession) {
		Villager villager = helper.spawnWithNoFreeWill(EntityType.VILLAGER, POS);
		villager.setVillagerData(villager.getVillagerData().setProfession(profession));
		return villager;
	}
}
