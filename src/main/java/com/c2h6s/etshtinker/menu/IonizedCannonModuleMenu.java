package com.c2h6s.etshtinker.menu;

import com.c2h6s.etshtinker.init.etshtinkerMenus;
import com.c2h6s.etshtinker.interfaces.IIonizedCannonModuleItem;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon.IonizedCannonModuleInventory;
import com.c2h6s.etshtinker.tools.item.tinker.IonizedCannon.IonizedCannonModuleSlot;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.concurrent.atomic.AtomicBoolean;

public class IonizedCannonModuleMenu extends AbstractContainerMenu {
    public static final int MODULE_SLOTS = 27;

    private final Player player;
    private final int hostSlotIndex;
    private final SimpleContainer mirror = new SimpleContainer(MODULE_SLOTS);
    /** module data of the stack currently held by the player (picked up from a module slot), server side only */
    @Nullable
    private IonizedCannonModuleSlot carriedModuleData;

    /** Client side factory, reads the host slot index from the buffer */
    public IonizedCannonModuleMenu(int id, Inventory playerInventory, FriendlyByteBuf buf) {
        this(id, playerInventory, buf.readVarInt());
    }

    /** Server side constructor, hostSlotIndex is the index (0-35) in the player inventory where the cannon sits */
    public IonizedCannonModuleMenu(int id, Inventory playerInventory, int hostSlotIndex) {
        super(etshtinkerMenus.IONIZED_CANNON_MODULES.get(), id);
        this.player = playerInventory.player;
        this.hostSlotIndex = hostSlotIndex;

        IonizedCannonModuleInventory moduleInventory = IonizedCannon.getModuleInventory(getHostStack()).orElse(null);
        for (int i = 0; i < MODULE_SLOTS; i++) {
            this.mirror.setItem(i, moduleInventory == null ? ItemStack.EMPTY : moduleInventory.getStackInSlot(i));
        }

        // module slots, 3 rows of 9, chest layout
        for (int i = 0; i < MODULE_SLOTS; i++) {
            this.addSlot(new ModuleSlot(i, 8 + (i % 9) * 18, 18 + (i / 9) * 18));
        }
        // player inventory
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(playerInventory, c + r * 9 + 9, 8 + c * 18, 85 + r * 18));
            }
        }
        // hotbar
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(playerInventory, c, 8 + c * 18, 143));
        }
    }

    public ItemStack getHostStack() {
        return this.player.getInventory().getItem(this.hostSlotIndex);
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return playerIn == this.player && getHostStack().getItem() instanceof IonizedCannon;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player playerIn) {
        // the carried stack is dropped, no slot can receive its module data afterwards
        if (clickType == ClickType.THROW || (clickType == ClickType.PICKUP && slotId == -999)) {
            this.carriedModuleData = null;
        }
        super.clicked(slotId, button, clickType, playerIn);
    }

    /** returns the module data tracked for the stack being placed, or null if the stack is a fresh module */
    @Nullable
    private IonizedCannonModuleSlot consumeCarriedModuleData(ItemStack stack) {
        IonizedCannonModuleSlot data = this.carriedModuleData;
        this.carriedModuleData = null;
        if (data == null || data.isEmpty() || data.moduleItem != stack.getItem()) {
            return null;
        }
        return data;
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack slotStack = slot.getItem();
        ItemStack result = slotStack.copy();
        if (index < MODULE_SLOTS) {
            if (!this.moveItemStackTo(slotStack, MODULE_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!(slotStack.getItem() instanceof IIonizedCannonModuleItem)) {
                return ItemStack.EMPTY;
            }
            if (!this.moveItemStackTo(slotStack, 0, MODULE_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (slotStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    /**
     * Slot bound to the mirror container. Every server side write is also
     * written through to the module NBT of the host cannon stack,
     * preserving the boost level stored at this slot position, while the
     * rotation is carried with the module stack itself instead of the slot index.
     */
    public class ModuleSlot extends Slot {
        public ModuleSlot(int index, int x, int y) {
            super(mirror, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (stack.isEmpty()||!(stack.getItem() instanceof IIonizedCannonModuleItem moduleItem)) return false;
            if (moduleItem.getModule().isUnique()&&mirror.hasAnyMatching(stack1 -> stack1.is(stack.getItem()))) return false;
            return !this.hasItem();
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void set(ItemStack stack) {
            ItemStack oldStack = this.getItem();
            IonizedCannonModuleSlot oldData = null;
            IonizedCannonModuleSlot incomingData = null;
            if (!player.getLevel().isClientSide) {
                if (!stack.isEmpty()) {
                    incomingData = consumeCarriedModuleData(stack);
                }
                oldData = getModuleSlotData();
            }
            super.set(stack);
            if (!player.getLevel().isClientSide) {
                if (!oldStack.isEmpty() && oldStack != stack) {
                    // the module previously in this slot leaves to the cursor/hotbar, its rotation follows it
                    carriedModuleData = oldData;
                }
                writeToModuleInventory(stack.isEmpty() ? Items.AIR : stack.getItem(), incomingData == null ? 0 : incomingData.rotation);
            }
        }

        @Override
        public ItemStack remove(int amount) {
            IonizedCannonModuleSlot oldData = null;
            if (!player.getLevel().isClientSide) {
                oldData = getModuleSlotData();
            }
            ItemStack taken = super.remove(amount);
            if (!player.getLevel().isClientSide && !taken.isEmpty()) {
                // the module is picked up, its rotation now follows the carried stack
                carriedModuleData = oldData;
                writeToModuleInventory(Items.AIR, 0);
            }
            return taken;
        }

        private IonizedCannonModuleSlot getModuleSlotData() {
            return IonizedCannon.getModuleInventory(getHostStack())
                    .map(inv -> inv.getSlot(this.getSlotIndex()))
                    .orElseGet(() -> IonizedCannonModuleSlot.empty(this.getSlotIndex()));
        }

        private void writeToModuleInventory(Item item, int rotation) {
            IonizedCannon.getModuleInventory(getHostStack()).ifPresent(inv -> {
                int index = this.getSlotIndex();
                int boost = inv.getSlot(index).boostLevel;
                inv.setSlot(index, new IonizedCannonModuleSlot(index, item, boost, rotation));
            });
        }
    }
}
