package net.darktree.stylishoccult.block.occult;

import net.darktree.stylishoccult.StylishOccult;
import net.darktree.stylishoccult.advancement.ModCriteria;
import net.darktree.stylishoccult.block.ModBlocks;
import net.darktree.stylishoccult.block.occult.api.FullFleshBlock;
import net.darktree.stylishoccult.block.occult.api.ImpureBlock;
import net.darktree.stylishoccult.item.ModItems;
import net.darktree.stylishoccult.loot.LootTable;
import net.darktree.stylishoccult.loot.LootTables;
import net.darktree.stylishoccult.tag.ModTags;
import net.darktree.stylishoccult.utils.BlockUtils;
import net.darktree.stylishoccult.utils.RandUtils;
import net.darktree.stylishoccult.utils.RegUtil;
import net.darktree.stylishoccult.utils.Voxels;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Material;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PassiveFleshBlock extends FullFleshBlock implements ImpureBlock {

	public static final VoxelShape SMALL_CUBE = Voxels.shape(1, 1, 1, 15, 15, 15);

	public PassiveFleshBlock() {
		super(RegUtil.settings( Material.ORGANIC_PRODUCT, BlockSoundGroup.HONEY, 0.8F, 0.8F, true ).ticksRandomly().slipperiness(0.8f));
	}

	@Override
	public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		if (canSpread() && RandUtils.nextBool(6f, random) && BlockUtils.touchesTagged(world, pos, ModTags.FLESH_EVOLUTION_FACTOR)) {
			evolve(world, pos);
		}
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SMALL_CUBE;
	}

	@Override
	public LootTable getDefaultLootTable() {
		return LootTables.GENERIC_FLESH;
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		ItemStack stack = player.getStackInHand(hand);

		if (stack.isOf(ModItems.OCCULT_STAFF)) {
			evolve(world, pos);
			return ActionResult.SUCCESS;
		}

		return super.onUse(state, world, pos, player, hand, hit);
	}

	private void evolve(World world, BlockPos pos) {
		world.setBlockState(pos, ModBlocks.DEFAULT_FLESH.getDefaultState());
	}

	@Override
	public VoxelShape getSidesShape(BlockState state, BlockView world, BlockPos pos) {
		return VoxelShapes.fullCube();
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return VoxelShapes.fullCube();
	}

	@Override
	public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
		return false;
	}

	@Override
	public void cleanse(World world, BlockPos pos, BlockState state) {
		world.playSound(null, pos, soundGroup.getBreakSound(), SoundCategory.BLOCKS, 1, 1);
		world.setBlockState(pos, Blocks.AIR.getDefaultState());
	}

	@Override
	public boolean canSpread() {
		return StylishOccult.SETTING.infinite_flesh_growth;
	}

	public void ascend(World world, BlockPos.Mutable pos) {
		world.setBlockState(pos, ModBlocks.DEFAULT_FLESH.getDefaultState());
		ModCriteria.ASCEND.trigger(world, pos);
	}

}
