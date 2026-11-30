package com.ninni.dye_depot.data.client;

import static net.minecraft.resources.ResourceLocation.withDefaultNamespace;

import com.ninni.dye_depot.DyeDepot;
import com.ninni.dye_depot.registry.DDBlocks;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class DDBlockModels extends BlockStateProvider {

    public DDBlockModels(PackOutput output, ExistingFileHelper fileHelper) {
        super(output, DyeDepot.MOD_ID, fileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        DDBlocks.WOOL.values().forEach(this::simpleBlock);
        DDBlocks.CARPETS.forEach(this::carpet);
        DDBlocks.TERRACOTTA.values().forEach(this::simpleBlock);
        DDBlocks.CONCRETE.values().forEach(this::simpleBlock);
        DDBlocks.CONCRETE_POWDER.values().forEach(this::simpleBlock);
        DDBlocks.GLAZED_TERRACOTTA.holders().forEach(this::glazedTerracotta);
        DDBlocks.STAINED_GLASS_PANES.forEachWith(DDBlocks.STAINED_GLASS, this::stainedGlassPane);
        DDBlocks.SHULKER_BOXES.holders().forEach(this::shulkerBox);
        DDBlocks.CANDLES.forEachWith(DDBlocks.CANDLE_CAKES, this::candleAndCake);
        DDBlocks.BANNERS.forEachWith(DDBlocks.WALL_BANNERS, this::banners);
        DDBlocks.BEDS.forEachWith(DDBlocks.WOOL, this::bed);
        DDBlocks.DYE_BASKETS.holders().forEach(this::basket);
    }

    @Override
    public void simpleBlock(Block block, ModelFile model) {
        super.simpleBlock(block, model);
        super.simpleBlockItem(block, model);
    }

    private void carpet(DyeColor color, Holder<? extends Block> block) {
        var wool = DDBlocks.WOOL.holderOrThrow(color);
        simpleBlock(block.value(), models().carpet(name(block), blockTexture(wool)));
    }

    private void glazedTerracotta(Holder<? extends Block> block) {
        var model = models().withExistingParent(name(block), withDefaultNamespace("template_glazed_terracotta"))
            .texture("pattern", blockTexture(block));
        horizontalBlock(block.value(), model, 0);
        simpleBlockItem(block.value(), model);
    }

    private void stainedGlassPane(Holder<? extends StainedGlassPaneBlock> pane, Holder<? extends Block> full) {
        simpleBlock(full.value());
        paneBlock(pane.value(), blockTexture(full.value()), blockTexture(pane).withSuffix("_top"));
        basicItem(pane, blockTexture(full));
    }

    private void shulkerBox(Holder<? extends ShulkerBoxBlock> block) {
        var texture = blockTexture(block);
        simpleBlock(block.value(), models().getBuilder(name(block)).texture("particle", texture));
        itemModels()
            .withExistingParent(name(block), withDefaultNamespace("template_shulker_box"))
            .texture("particle", blockTexture(block));
    }

    private void candleAndCake(Holder<CandleBlock> candle, Holder<CandleCakeBlock> cake) {
        candle(candle);
        candleCake(cake, candle);
    }

    private void candle(Holder<? extends Block> block) {
        getVariantBuilder(block.value()).forAllStatesExcept(state -> {
            var lit = state.getValue(CandleBlock.LIT);
            var count = state.getValue(CandleBlock.CANDLES);
            var litSuffix = lit ? "_lit" : "";
            var countSuffix = List.of("_candle", "_two_candles", "_three_candles", "_four_candles").get(count - 1);

            var model = models().withExistingParent(name(block) + "_" + count + litSuffix, withDefaultNamespace("template" + countSuffix))
                .texture("all", blockTexture(block) + litSuffix)
                .texture("particle", blockTexture(block) + litSuffix);

            return ConfiguredModel.builder()
                .modelFile(model)
                .build();
        }, BlockStateProperties.WATERLOGGED);

        itemModels().basicItem(block.value().asItem());
    }

    private void candleCake(Holder<? extends Block> block, Holder<? extends Block> candle) {
        getVariantBuilder(block.value()).forAllStates(state -> {
            var lit = state.getValue(CandleCakeBlock.LIT);
            var suffix = lit ? "_lit" : "";
            var model = models().withExistingParent(name(block) + suffix, withDefaultNamespace("template_cake_with_candle"))
                .texture("candle", blockTexture(candle.value()).withSuffix(suffix))
                .texture("bottom", withDefaultNamespace("block/cake_bottom"))
                .texture("top", withDefaultNamespace("block/cake_top"))
                .texture("side", withDefaultNamespace("block/cake_side"))
                .texture("particle", withDefaultNamespace("block/cake_side"));
            return ConfiguredModel.builder()
                .modelFile(model)
                .build();
        });
    }

    private void banners(Holder<BannerBlock> standing, Holder<WallBannerBlock> wall) {
        banner(standing);
        banner(wall);
        itemModels().withExistingParent(name(standing), withDefaultNamespace("template_banner"));
    }

    private void banner(Holder<? extends Block> block) {
        simpleBlock(block.value(), models().getExistingFile(withDefaultNamespace("banner")));
    }

    private void bed(Holder<? extends Block> block, Holder<? extends Block> wool) {
        simpleBlock(block.value(), models().getExistingFile(withDefaultNamespace("bed")));
        itemModels()
            .withExistingParent(name(block), withDefaultNamespace("template_bed"))
            .texture("particle", blockTexture(wool));
    }

    private void basket(Holder<? extends Block> block) {
        var texture = blockTexture(block);
        var model = models().orientableWithBottom(
            name(block),
            texture.withSuffix("_side"),
            texture.withSuffix("_front"),
            texture.withSuffix("_bottom"),
            texture.withSuffix("_top")
        );
        horizontalBlock(block.value(), model);
        simpleBlockItem(block.value(), model);
    }

    private ResourceLocation key(Holder<? extends Block> block) {
        return block.unwrapKey().orElseThrow().location();
    }

    private String name(Holder<? extends Block> block) {
        return key(block).getPath();
    }

    private ResourceLocation blockTexture(Holder<? extends Block> block) {
        return block.unwrapKey().orElseThrow().location().withPrefix("block/");
    }

    private void basicItem(Holder<? extends Block> block, ResourceLocation texture) {
        itemModels().withExistingParent(key(block).toString(), withDefaultNamespace("generated"))
            .texture("layer0", texture);
    }

}
