package com.rohzek.spiralpowermod.item;

import com.rohzek.spiralpowermod.entity.BulletEntity;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

// Fires on click like alpha/beta bow.. fires multiple ammo types based on a switchable mode
// Modes: 0 safe, 1 bullet (25 damage), 2 spiral droplet (15 damage), 3 arrow (10 damage).
// Sneak + right-click cycles the mode. The original only cycled while looking
// at a block (onItemUse); the port cycles anywhere, and tells the player which
// mode they picked instead of only printing it to the debug console.
public class YokoRifleItem extends Item
{
	public static final int MODE_SAFE = 0;
	public static final int MODE_BULLET = 1;
	public static final int MODE_SPIRAL = 2;
	public static final int MODE_ARROW = 3;

	public YokoRifleItem(Properties properties)
	{
		// Dont allow stacking
		super(properties.stacksTo(1));
	}

	public static int getMode(ItemStack stack)
	{
		return stack.getOrDefault(ModItems.RIFLE_MODE.get(), MODE_SAFE);
	}

	public static void setMode(ItemStack stack, int mode)
	{
		stack.set(ModItems.RIFLE_MODE.get(), mode);
	}

	private static float getOurDamage(int mode)
	{
		return switch (mode)
		{
			case MODE_BULLET -> 25.0F;
			case MODE_SPIRAL -> 15.0F;
			case MODE_ARROW -> 10.0F;
			default -> 0.0F;
		};
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		ItemStack stack = player.getItemInHand(hand);
		int currentMode = getMode(stack);

		// Shift clicking so you don't fire while changing
		if (player.isShiftKeyDown())
		{
			if (!level.isClientSide)
			{
				int changeMode = (currentMode + 1) % 4;
				setMode(stack, changeMode);
				player.displayClientMessage(
						Component.translatable("item.spiralpowermod.yoko_rifle.mode." + changeMode), true);
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
		}

		// Default fire mode is safety, gun can't fire
		if (currentMode == MODE_SAFE)
		{
			return InteractionResultHolder.pass(stack);
		}

		boolean creative = player.getAbilities().instabuild;
		Item ammo = switch (currentMode)
		{
			case MODE_BULLET -> ModItems.YOKO_BULLET.get();
			case MODE_SPIRAL -> ModItems.SPIRAL_DROPLET.get();
			default -> Items.ARROW;
		};

		if (!creative && !player.getInventory().contains(new ItemStack(ammo)))
		{
			return InteractionResultHolder.pass(stack);
		}

		if (!level.isClientSide)
		{
			fireGun(currentMode, level, player);

			if (!creative)
			{
				consumeAmmo(player, ammo);
				// Give an empty shell casing back for bullets
				if (currentMode == MODE_BULLET)
				{
					ItemStack casing = new ItemStack(ModItems.SPENT_CASING.get());
					if (!player.getInventory().add(casing))
					{
						player.drop(casing, false);
					}
				}
			}
		}

		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	private void fireGun(int mode, Level level, Player player)
	{
		// choose sound type. Original volume 0.5, pitch 1.0.
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				mode == MODE_ARROW ? ModSounds.RIFLE_FIRE_ARROW.get() : ModSounds.RIFLE_FIRE_NORMAL.get(),
				SoundSource.PLAYERS, 0.5F, 1.0F);

		if (mode == MODE_ARROW)
		{
			// Original spawned EntityArrow with velocity 50. Modern arrows cap
			// out sensibly long before that; 3.0 is a full-draw bow shot and
			// base damage is set so a clean hit lands near the intended 10.
			Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), null);
			arrow.setBaseDamage(getOurDamage(mode) / 3.0D);
			arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, 0.0F);
			level.addFreshEntity(arrow);
		}
		else
		{
			BulletEntity bullet = new BulletEntity(level, player, getOurDamage(mode));
			// Original velocity factor was 6.0 with no gravity.
			bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 6.0F, 0.0F);
			level.addFreshEntity(bullet);
		}
	}

	private static void consumeAmmo(Player player, Item ammo)
	{
		for (int i = 0; i < player.getInventory().getContainerSize(); i++)
		{
			ItemStack slot = player.getInventory().getItem(i);
			if (slot.is(ammo))
			{
				slot.shrink(1);
				return;
			}
		}
	}
}
