package com.spacefrontier;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A reusable rocket. Right click to launch (needs open sky and rocket fuel in the inventory).
 * From Earth it flies to its target planet; from the target planet it flies back to Earth.
 */
public class RocketItem extends Item {
    private final ResourceKey<Level> target;
    private final int fuelCost;

    public RocketItem(Properties properties, ResourceKey<Level> target, int fuelCost) {
        super(properties);
        this.target = target;
        this.fuelCost = fuelCost;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        ServerPlayer sp = (ServerPlayer) player;

        if (Launches.isLaunching(sp)) {
            return InteractionResultHolder.fail(stack);
        }

        ResourceKey<Level> current = level.dimension();
        boolean allowed = Level.OVERWORLD.equals(current) || ModDimensions.isSpace(current);
        if (!allowed) {
            sp.displayClientMessage(Component.translatable("message.spacefrontier.bad_dimension"), true);
            return InteractionResultHolder.fail(stack);
        }

        ResourceKey<Level> flightTarget = current.equals(target) ? Level.OVERWORLD : target;
        if (Config.SUIT_REQUIRED_FOR_LAUNCH.get() && ModDimensions.isSpace(flightTarget) && !SpaceSuit.hasFullSuit(sp)) {
            sp.displayClientMessage(Component.translatable("message.spacefrontier.no_suit"), true);
            return InteractionResultHolder.fail(stack);
        }

        if (!level.canSeeSky(sp.blockPosition().above())) {
            sp.displayClientMessage(Component.translatable("message.spacefrontier.no_sky"), true);
            return InteractionResultHolder.fail(stack);
        }

        if (Config.LAUNCH_PAD_REQUIRED.get() && !Launches.hasPlatform(level, sp)) {
            sp.displayClientMessage(Component.translatable("message.spacefrontier.no_pad"), true);
            return InteractionResultHolder.fail(stack);
        }

        boolean creative = sp.isCreative();
        if (!creative && Launches.countFuel(sp) < fuelCost) {
            sp.displayClientMessage(Component.translatable("message.spacefrontier.no_fuel", fuelCost), true);
            return InteractionResultHolder.fail(stack);
        }

        ResourceKey<Level> destination = current.equals(target) ? Level.OVERWORLD : target;
        if (!creative) {
            Launches.consumeFuel(sp, fuelCost);
        }
        Launches.start(sp, destination, creative ? 0 : fuelCost);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.spacefrontier.route." + target.location().getPath())
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.spacefrontier.rocket_fuel", fuelCost)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.spacefrontier.rocket_hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
