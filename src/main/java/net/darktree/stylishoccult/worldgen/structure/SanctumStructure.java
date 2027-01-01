package net.darktree.stylishoccult.worldgen.structure;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.darktree.stylishoccult.worldgen.WorldGen;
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

public class SanctumStructure extends Structure {

	public static final MapCodec<SanctumStructure> CODEC = RecordCodecBuilder.mapCodec(
			i -> i.group(
					configCodecBuilder(i),
					StructurePool.REGISTRY_CODEC.fieldOf("start_pool").forGetter(s -> s.startPool)
			).apply(i, SanctumStructure::new)
	);

	private static final Optional<Identifier> START_JIGSAW = Optional.empty();
	private static final Optional<Heightmap.Type> HEIGHT_PROJECTION = Optional.empty();

	private final RegistryEntry<StructurePool> startPool;

	public SanctumStructure(Config config, RegistryEntry<StructurePool> pool) {
		super(config);
		this.startPool = pool;
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		final int y = getPlacementHeight(context, 8, 4);

		if (y == Integer.MIN_VALUE) {
			return Optional.empty();
		}

		final ChunkPos chunk = context.chunkPos();
		final int x = chunk.getCenterX();
		final int z = chunk.getCenterZ();
		final BlockPos pos = new BlockPos(x, y, z);

		StructurePools.method_44111();
		return StructurePoolBasedGenerator.generate(context, startPool, START_JIGSAW, 7, pos, true, HEIGHT_PROJECTION, 200);
	}

	@Override
	public StructureType<SanctumStructure> getType() {
		return WorldGen.SANCTUM;
	}

	private static int getPlacementHeight(Context context, int depth, int clearance) {
		final ChunkPos chunk = context.chunkPos();
		final HeightLimitView view = context.world();

		VerticalBlockSample sample = context.chunkGenerator().getColumnSample(chunk.getCenterX(), chunk.getCenterZ(), view, context.noiseConfig());

		boolean air = false;

		for (int i = view.getTopY(); i > view.getBottomY(); i --) {
			if (!sample.getState(i).isAir()) {
				if (air && verifyPlacementPosition(context, view, chunk, i, depth, clearance)) {
					return i;
				}

				air = false;
			}else{
				air = true;
			}
		}

		return Integer.MIN_VALUE;
	}

	private static boolean verifyPlacementPosition(Context context, HeightLimitView view, ChunkPos pos, int y, int depth, int clearance) {
		VerticalBlockSample sample = context.chunkGenerator().getColumnSample(pos.getCenterX(), pos.getCenterZ(), view, context.noiseConfig());

		for (int i = 0; i < clearance; i ++) {
			if (!sample.getState(y + i).isAir()) {
				return false;
			}
		}

		boolean hit = false;

		for (int i = 0; i < depth; i ++) {
			if (!sample.getState(y - i).isAir()) {
				hit = true;
			}else{
				if (hit) {
					return false;
				}
			}
		}

		return hit;
	}

}