package net.darktree.stylishoccult.worldgen.structure;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.darktree.stylishoccult.worldgen.WorldGen;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.structure.pool.StructurePools;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.RegistryEntry;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Optional;

public class StonehengeStructure extends Structure {

	public static final MapCodec<StonehengeStructure> CODEC = RecordCodecBuilder.mapCodec(
			i -> i.group(
			    configCodecBuilder(i),
				StructurePool.REGISTRY_CODEC.fieldOf("start_pool").forGetter(s -> s.startPool)
			).apply(i, StonehengeStructure::new)
	);

	private static final Optional<Identifier> START_JIGSAW = Optional.empty();
	private static final Optional<Heightmap.Type> HEIGHT_PROJECTION = Optional.empty();

	private final RegistryEntry<StructurePool> startPool;

	public StonehengeStructure(Config config, RegistryEntry<StructurePool> pool) {
		super(config);
		this.startPool = pool;
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		final ChunkPos chunk = context.chunkPos();

		final int x = chunk.getCenterX();
		final int z = chunk.getCenterZ();
		final int y = context.chunkGenerator().getHeightInGround(x, z, Heightmap.Type.OCEAN_FLOOR_WG, context.world(), context.noiseConfig());
		final BlockPos pos = new BlockPos(x, y, z);

		if (!canGenerate(context, 4)) {
			return Optional.empty();
		}

		StructurePools.method_44111();
		return StructurePoolBasedGenerator.generate(context, startPool, START_JIGSAW, 7, pos, true, HEIGHT_PROJECTION, 200);
	}

	@Override
	public StructureType<StonehengeStructure> getType() {
		return WorldGen.STONEHENGE;
	}

	private static boolean canGenerate(Context context, int slope) {
		ChunkPos pos = context.chunkPos();
		HeightLimitView view = context.world();

		ImmutableList<BlockPos> list = ImmutableList.of(
				new BlockPos(pos.getStartX(), 0, pos.getStartZ()),
				new BlockPos(pos.getEndX(), 0, pos.getStartZ()),
				new BlockPos(pos.getStartX(), 0, pos.getEndZ()),
				new BlockPos(pos.getEndX(), 0, pos.getEndZ())
		);

		int max = Integer.MIN_VALUE;
		int min = Integer.MAX_VALUE;

		for (BlockPos samplePos : list) {
			VerticalBlockSample sample = context.chunkGenerator().getColumnSample(samplePos.getX(), samplePos.getZ(), view, context.noiseConfig());

			int y = Integer.MIN_VALUE;

			for (int i = 200; i > 0; i --) {
				BlockState state = sample.getState(i);

				if (state.isAir()) {
					continue;
				}

				if (state.getBlock() == Blocks.WATER) {
					return false;
				}

				y = i;
				break;
			}

			if (y > max) max = y;
			if (y < min) min = y;

		}

		return max - min <= slope;
	}

}
