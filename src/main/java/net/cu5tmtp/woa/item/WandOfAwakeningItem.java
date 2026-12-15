package net.cu5tmtp.woa.item;

import net.cu5tmtp.woa.config.WoaConfig;
import net.cu5tmtp.woa.entity.AnimatedBlockEntity;
import net.cu5tmtp.woa.registry.WoaEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class WandOfAwakeningItem extends Item {

    private final Predicate<BlockState> awakenable;

    public WandOfAwakeningItem(Properties properties) {
        this(properties, WoaConfig::isAwakenable);
    }

    public WandOfAwakeningItem(Properties properties, Predicate<BlockState> awakenable) {
        super(properties);
        this.awakenable = awakenable;
    }

    public boolean canAwaken(BlockState state) {
        return !state.isAir() && !WoaConfig.isForbidden(state) && this.awakenable.test(state);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        if (!canAwaken(state)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {

            AnimatedBlockEntity animatedBlock = new AnimatedBlockEntity(WoaEntities.ANIMATED_BLOCK.get(), level);
            animatedBlock.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            animatedBlock.setBlockState(state);

            level.addFreshEntity(animatedBlock);

            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

            if (player != null && !player.isCreative()) {
                context.getItemInHand().hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(context.getHand()));
            }
        }

        return InteractionResult.SUCCESS;
    }
}
