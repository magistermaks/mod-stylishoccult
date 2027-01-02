package net.darktree.stylishoccult.loot.entry;

import net.darktree.stylishoccult.loot.LootContext;
import net.darktree.stylishoccult.loot.LootManager;
import net.darktree.stylishoccult.loot.LootTable;
import net.darktree.stylishoccult.utils.RandUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.random.Random;

import java.util.List;

public class TableEntry extends AbstractEntry {

	private final LootTable table;
	private final float chance;

	public TableEntry(LootTable table, float chance) {
		this.table = table;
		this.chance = chance;
	}

	public LootTable getTable() {
		return table;
	}

	@Override
	public List<ItemStack> getLoot(Random random, LootContext context) {
		if (RandUtils.nextBool(this.chance, random)) {
			return table.getLoot(random, context);
		}

		return LootManager.getEmpty();
	}
}
