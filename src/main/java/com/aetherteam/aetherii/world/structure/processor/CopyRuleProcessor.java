package com.aetherteam.aetherii.world.structure.processor;

import com.aetherteam.aetherii.block.dungeon.CopyBlock;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CopyRuleProcessor extends StructureProcessor {
    public static final Codec<CopyRuleProcessor> CODEC = ProcessorRule.CODEC.listOf().fieldOf("rules").xmap(CopyRuleProcessor::new, (processor) -> processor.rules).codec();
    private final ImmutableList<ProcessorRule> rules;

    public CopyRuleProcessor(List<? extends ProcessorRule> rules) {
        this.rules = ImmutableList.copyOf(rules);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @Nullable StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos offset, BlockPos pos, StructureTemplate.StructureBlockInfo blockInfo, StructureTemplate.StructureBlockInfo relativeBlockInfo, StructurePlaceSettings settings, @Nullable StructureTemplate template) {
        RandomSource random = RandomSource.create(Mth.getSeed(blockInfo.pos()));
        BlockState state = blockInfo.state();
        if (state.getBlock() instanceof CopyBlock) {
            CompoundTag tag = relativeBlockInfo.nbt();
            if (tag != null) {
                Optional<BlockState> copyState = java.util.Optional.ofNullable(tag.get("copy_state")).flatMap(data -> BlockState.CODEC.parse(net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE, level.registryAccess()), data).result());
                if (copyState.isPresent()) {
                    for (ProcessorRule rule : this.rules) {
                        if (rule.test(copyState.get(), state, blockInfo.pos(), relativeBlockInfo.pos(), pos, random)) {
                            tag.put("copy_state", BlockState.CODEC.encodeStart(net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE, level.registryAccess()), rule.getOutputState()).getOrThrow(false, error -> { throw new IllegalArgumentException(error); }));
                        }
                    }
                }
            }
        }
        return super.process(level, offset, pos, blockInfo, relativeBlockInfo, settings, template);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return AetherIIStructureProcessorTypes.COPY_RULE.get();
    }
}
