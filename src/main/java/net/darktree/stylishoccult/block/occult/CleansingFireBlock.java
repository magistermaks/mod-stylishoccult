package net.darktree.stylishoccult.block.occult;

import net.darktree.stylishoccult.block.ModBlocks;
import net.darktree.stylishoccult.block.occult.api.ImpureBlock;
import net.darktree.stylishoccult.utils.Directions;
import net.darktree.stylishoccult.utils.RandUtils;
import net.minecraft.block.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CleansingFireBlock extends FireBlock {

	public CleansingFireBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected boolean isFlammable(BlockState state) {
		return state.getBlock() instanceof ImpureBlock;
	}

	// Copied from FireBlock bc it was calling the wrong getStateWithAge...
	@Override
	public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
		if (this.canPlaceAt(state, world, pos)) {
			return this.getStateWithAge(world, pos, state.get(AGE));
		}
		return Blocks.AIR.getDefaultState();
	}

	// Copied from FireBlock bc it was calling the wrong getState()...
	public static boolean canPlaceAt(World world, BlockPos pos, Direction direction) {
		BlockState state = world.getBlockState(pos);

		if (!state.isAir()) {
			return false;
		}

		return getState(world, pos).canPlaceAt(world, pos) || AbstractFireBlock.canPlaceAt(world, pos, direction);
	}

	private boolean isReplaceable(BlockState state) {
		if (state.getBlock() instanceof FluidBlock) {
			return false;
		}

		if (state.isAir() || state.getMaterial().isReplaceable()) {
			return true;
		}

		if (state.getBlock() instanceof ImpureBlock) {
			return true;
		}

		return false;
	}

	private void scheduleNextTick(World world, BlockPos pos) {
		world.createAndScheduleBlockTick(pos, asBlock(), world.random.nextBetween(5, 40));
	}

	public static BlockState getState(BlockView world, BlockPos pos) {
		return ((CleansingFireBlock) ModBlocks.CLEANSING_FIRE).getStateForPosition(world, pos);
	}

	// Copied from FireBlock
	private BlockState getStateWithAge(WorldAccess world, BlockPos pos, int age) {
		BlockState state = CleansingFireBlock.getState(world, pos);

		if (state.isOf(Blocks.FIRE)) {
			return state.with(AGE, age);
		}

		return state;
	}

	// Copied from FireBlock bc it was private...
	private boolean areBlocksAroundFlammable(BlockView world, BlockPos pos) {
		BlockPos.Mutable mutable = new BlockPos.Mutable();

		for (Direction direction : Directions.ALL) {
			mutable.set(pos, direction);
			BlockState state = world.getBlockState(mutable);

			if (this.isFlammable(state)) {
				return true;
			}
		}

		return false;
	}

	private boolean trySpread(ServerWorld world, BlockPos pos) {
		BlockState old = world.getBlockState(pos);

		if (!isReplaceable(old)) {
			return false;
		}

		if (areBlocksAroundFlammable(world, pos) || isFlammable(old)) {
			world.setBlockState(pos, getState(world, pos), Block.NOTIFY_ALL);
			return true;
		}

		return false;
	}

	private BlockPos findSpreadingImpureInRange(World world, BlockPos pos, int radius) {
		List<BlockPos> targets = new ArrayList<>();
		BlockPos.Mutable mutable = new BlockPos.Mutable();

		for (int x = -radius; x <= radius; x ++) {
			for (int y = -radius; y <= radius; y ++) {
				for (int z = -radius; z <= radius; z ++) {
					mutable.set(pos, x, y, z);

					if (world.getBlockState(mutable).getBlock() instanceof ImpureBlock impure) {
						if (impure.canSpread()) {
							targets.add(mutable.toImmutable());
						}
					}
				}
			}
		}

		if (targets.isEmpty()) {
			return null;
		}

		return RandUtils.pickFromList(targets, world.getRandom());
	}

	@Override
	public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		BlockPos.Mutable mutable = new BlockPos.Mutable();

		if (!world.getGameRules().getBoolean(GameRules.DO_FIRE_TICK)) {
			scheduleNextTick(world, pos);
			return;
		}

		if (!state.canPlaceAt(world, pos)) {
			world.removeBlock(pos, false);
		}

		if (random.nextInt(3) == 0) {
			BlockPos struggler = findSpreadingImpureInRange(world, pos, 4);

			if (struggler != null) {
				BlockPos above = struggler.up();

				if (world.isAir(above)) {
					trySpread(world, above);
					scheduleNextTick(world, pos);
					return;
				} else if (random.nextInt(2) == 0) {
					trySpread(world, struggler);
					scheduleNextTick(world, pos);
					return;
				}
			}
		}

		// would be nice to just have a 0-copy array view...
		List<Direction> directions = Arrays.asList(Directions.ALL);
		Collections.shuffle(directions);

		for (Direction dir : directions) {
			mutable.set(pos, dir);

			if (trySpread(world, mutable)) {
				scheduleNextTick(world, pos);
				return;
			}
		}

		world.removeBlock(pos, false);
	}

}
