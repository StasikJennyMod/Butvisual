package net.veron.butvisual;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ButVisual implements ModInitializer {
	public static final String MOD_ID = "butvisual";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Items
	public static final Item EXAMPLE_ITEM = new Item(new FabricItemSettings());

	// Blocks
	public static final Block EXAMPLE_BLOCK = new Block(FabricBlockSettings.copy(Blocks.STONE));

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing ButVisual Mod!");

		// Register Items
		Registry.register(Registries.ITEM, new Identifier(MOD_ID, "example_item"), EXAMPLE_ITEM);

		// Register Blocks
		Registry.register(Registries.BLOCK, new Identifier(MOD_ID, "example_block"), EXAMPLE_BLOCK);
		Registry.register(Registries.ITEM, new Identifier(MOD_ID, "example_block"), new BlockItem(EXAMPLE_BLOCK, new FabricItemSettings()));
	}
}
