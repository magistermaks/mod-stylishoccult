package net.darktree.stylishoccult.mixin;

import net.darktree.stylishoccult.block.occult.CleansingFireBlock;
import net.darktree.stylishoccult.item.ModItems;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlintAndSteelItem.class)
public class FlintAndSteelItemMixin {

	/**
	 * This is dumb as fuck, but we need to change
	 * which two methods are called here, so its
	 * easiest to copy the whole thing...
	 *
	 * The point is that our custom flint and steel
	 * places a custom fire block, but the logic is
	 * hardcoded in FlintAndSteel, idk how to do it
	 * better without WrapOperation.
	 */
	@Inject(
			method = "useOnBlock", 
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/block/AbstractFireBlock;canPlaceAt(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"
			),
			cancellable = true
	)
	void justBeforeNormalFire(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
		if ((Object) this == ModItems.BLAZING_FLINT_AND_STEEL) {
			BlockPos blockPos = context.getBlockPos();
			World world = context.getWorld();
			PlayerEntity playerEntity = context.getPlayer();
			BlockPos blockPos2 = blockPos.offset(context.getSide());

			if (CleansingFireBlock.canPlaceAt(world, blockPos2, context.getPlayerFacing())) {
				world.playSound(playerEntity, blockPos2, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0f, world.getRandom().nextFloat() * 0.4f + 0.8f);
				BlockState blockState2 = CleansingFireBlock.getState(world, blockPos2);
				world.setBlockState(blockPos2, blockState2, Block.NOTIFY_ALL | Block.REDRAW_ON_MAIN_THREAD);
				world.emitGameEvent(playerEntity, GameEvent.BLOCK_PLACE, blockPos);
				ItemStack itemStack = context.getStack();
				if (playerEntity instanceof ServerPlayerEntity) {
					Criteria.PLACED_BLOCK.trigger((ServerPlayerEntity)playerEntity, blockPos2, itemStack);
					itemStack.damage(1, playerEntity, p -> p.sendToolBreakStatus(context.getHand()));
				}

				cir.setReturnValue(ActionResult.success(world.isClient()));
			}
		}
	}
	
}
