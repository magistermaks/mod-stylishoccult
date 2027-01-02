package net.darktree.stylishoccult.block;

import net.darktree.interference.api.DropsItself;
import net.darktree.stylishoccult.utils.Voxels;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public class NetherFernBlock extends NetherGrassBlock implements DropsItself {

	protected static final VoxelShape SHAPE = Voxels.shape(2, 0, 2, 14, 13, 14);

	protected NetherFernBlock(Settings settings) {
		super(settings);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

}
