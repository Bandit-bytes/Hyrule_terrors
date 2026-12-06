package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Upgradeable Korok Satchel — portable woodland pouch whose inventory expands from 9 slots up to 54 slots when upgraded
 * with Korok Seeds by Hestu!
 */
public class KorokSatchelItem extends Item {

    public static final int MIN_TIER = 1;

    public static final int MAX_TIER = 5;

    private static final String TAG_TIER = "KorokSatchelTier";

    private static final int[] ROWS_BY_TIER = { 0, 1, 2, 3, 4, 6 };

    private static final int[] UPGRADE_COSTS = { 0, 2, 4, 6, 10, 0 };

    private static final String[] ROMAN_TIERS = { "", "I", "II", "III", "IV", "V" };

    public KorokSatchelItem(Properties properties) {
        super(properties);
    }

    public static int getTier(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return MIN_TIER;
        }
        int tier = data.copyTag().getInt(TAG_TIER);
        return tier >= MIN_TIER && tier <= MAX_TIER ? tier : MIN_TIER;
    }

    public static void setTier(ItemStack stack, int tier) {
        int clamped = Math.max(MIN_TIER, Math.min(MAX_TIER, tier));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_TIER, clamped));
    }

    public static int getRows(int tier) {
        int clamped = Math.max(MIN_TIER, Math.min(MAX_TIER, tier));
        return ROWS_BY_TIER[clamped];
    }

    public static int getSlotCount(int tier) {
        return getRows(tier) * 9;
    }

    public static int getUpgradeSeedCost(int currentTier) {
        if (currentTier < MIN_TIER || currentTier >= MAX_TIER) {
            return 0;
        }
        return UPGRADE_COSTS[currentTier];
    }

    public static boolean canInsertIntoSatchel(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        if (stack.getItem() instanceof KorokSatchelItem) {
            return false;
        }
        return stack.getItem().canFitInsideContainerItems();
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int tier = getTier(stack);
            int rows = getRows(tier);
            int slots = rows * 9;
            int lockedHotbarSlot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : -1;

            SatchelContainer container = new SatchelContainer(stack, slots);
            Component title = Component.translatable(
                "container." + HyruleTerrorsMod.MOD_ID + ".korok_satchel",
                ROMAN_TIERS[tier]
            );

            player.openMenu(
                new SimpleMenuProvider(
                    (syncId, inv, p) -> new SatchelMenu(
                        menuTypeForRows(rows),
                        syncId,
                        inv,
                        container,
                        rows,
                        lockedHotbarSlot
                    ),
                    title
                )
            );
            level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER.value(),
                SoundSource.PLAYERS,
                0.75F,
                1.15F
            );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static MenuType<ChestMenu> menuTypeForRows(int rows) {
        return switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        int tier = getTier(stack);
        int capacity = getSlotCount(tier);
        int occupied = 0;
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            for (ItemStack s : contents.nonEmptyItems()) {
                if (!s.isEmpty()) {
                    occupied++;
                }
            }
        }

        tooltipComponents.add(
            Component.translatable(
                "item." + HyruleTerrorsMod.MOD_ID + ".korok_satchel.capacity",
                ROMAN_TIERS[tier],
                occupied,
                capacity
            ).withStyle(tier >= MAX_TIER ? ChatFormatting.GOLD : ChatFormatting.GREEN)
        );

        if (TooltipHelper.hasShiftDown()) {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".korok_satchel.tooltip")
                    .withStyle(ChatFormatting.YELLOW)
            );
            if (tier < MAX_TIER) {
                tooltipComponents.add(
                    Component.translatable(
                        "item." + HyruleTerrorsMod.MOD_ID + ".korok_satchel.next_upgrade",
                        getUpgradeSeedCost(tier),
                        getSlotCount(tier + 1)
                    ).withStyle(ChatFormatting.AQUA)
                );
            } else {
                tooltipComponents.add(
                    Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".korok_satchel.maxed")
                        .withStyle(ChatFormatting.GOLD)
                );
            }
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
        }
    }

    /** Backed directly by the held Korok Satchel ItemStack's CONTAINER component. */
    private static class SatchelContainer extends SimpleContainer {

        private final ItemStack satchelStack;

        SatchelContainer(ItemStack satchelStack, int size) {
            super(size);
            this.satchelStack = satchelStack;
            ItemContainerContents contents = satchelStack.get(DataComponents.CONTAINER);
            if (contents != null) {
                NonNullList<ItemStack> loaded = NonNullList.withSize(size, ItemStack.EMPTY);
                contents.copyInto(loaded);
                for (int i = 0; i < size; i++) {
                    super.setItem(i, loaded.get(i));
                }
            }
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return canInsertIntoSatchel(stack);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            saveToStack();
        }

        @Override
        public void stopOpen(Player player) {
            super.stopOpen(player);
            saveToStack();
        }

        private void saveToStack() {
            List<ItemStack> items = new ArrayList<>(this.getContainerSize());
            for (int i = 0; i < this.getContainerSize(); i++) {
                items.add(this.getItem(i).copy());
            }
            this.satchelStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        }
    }

    /** Prevents moving or nesting the open Korok Satchel while viewing its contents. */
    private static class SatchelMenu extends ChestMenu {

        private final int lockedHotbarSlot;

        private final int containerSlotCount;

        SatchelMenu(
            MenuType<?> type,
            int containerId,
            Inventory playerInventory,
            Container container,
            int rows,
            int lockedHotbarSlot
        ) {
            super(type, containerId, playerInventory, container, rows);
            this.lockedHotbarSlot = lockedHotbarSlot;
            this.containerSlotCount = rows * 9;
        }

        @Override
        public void clicked(int slotId, int button, ClickType clickType, Player player) {
            if (isLockedSlot(slotId)) {
                return;
            }
            if (clickType == ClickType.SWAP && lockedHotbarSlot >= 0 && button == lockedHotbarSlot) {
                return;
            }
            // Reject putting nested satchels/shulkers into the satchel slots
            if (slotId >= 0 && slotId < containerSlotCount) {
                ItemStack carried = this.getCarried();
                if (!carried.isEmpty() && !canInsertIntoSatchel(carried)) {
                    return;
                }
                if (clickType == ClickType.SWAP && button >= 0 && button < 9) {
                    ItemStack hotbar = player.getInventory().getItem(button);
                    if (!canInsertIntoSatchel(hotbar)) {
                        return;
                    }
                }
            }
            super.clicked(slotId, button, clickType, player);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            if (isLockedSlot(index)) {
                return ItemStack.EMPTY;
            }
            if (index >= containerSlotCount && index < this.slots.size()) {
                ItemStack stack = this.slots.get(index).getItem();
                if (!canInsertIntoSatchel(stack)) {
                    return ItemStack.EMPTY;
                }
            }
            return super.quickMoveStack(player, index);
        }

        private boolean isLockedSlot(int slotId) {
            if (lockedHotbarSlot < 0 || slotId < 0 || slotId >= this.slots.size()) {
                return false;
            }
            var slot = this.slots.get(slotId);
            return slot.container instanceof Inventory && slot.getContainerSlot() == lockedHotbarSlot;
        }
    }
}
