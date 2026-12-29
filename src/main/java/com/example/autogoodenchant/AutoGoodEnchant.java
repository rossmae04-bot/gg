package com.example.autogoodenchant;

import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@Mod("autogoodenchant")
public class AutoGoodEnchant {

    private static final int SCAN_INTERVAL = 10; // ticks (half a second)

    // Stacks already handled, with the enchantments they had afterwards.
    private final Map<ItemStack, ListTag> processed = new WeakHashMap<>();
    private List<Enchantment> ordered;

    public AutoGoodEnchant() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Player player = event.player;
        if (player.level().isClientSide) return;
        if (player.tickCount % SCAN_INTERVAL != 0) return;

        // Covers hotbar, main inventory, armor and offhand.
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            enchant(player.getInventory().getItem(slot));
        }
    }

    private void enchant(ItemStack stack) {
        // Only gear with durability: tools, weapons, armor.
        if (stack.isEmpty() || !stack.isDamageableItem()) return;

        ListTag seen = processed.get(stack);
        if (seen != null && seen.equals(stack.getEnchantmentTags())) return;

        Set<Enchantment> present = EnchantmentHelper.getEnchantments(stack).keySet();

        for (Enchantment enchantment : ordered()) {
            if (present.contains(enchantment)) continue;
            // Appends only, so existing enchantment data is left untouched.
            stack.enchant(enchantment, Math.min(enchantment.getMaxLevel(), 127));
        }

        processed.put(stack, stack.getEnchantmentTags().copy());
    }

    // Every registered enchantment except curses, Knockback, Punch and Silk Touch.
    private List<Enchantment> ordered() {
        if (ordered != null) return ordered;

        List<Enchantment> list = new ArrayList<>();
        for (Enchantment e : ForgeRegistries.ENCHANTMENTS.getValues()) {
            if (e.isCurse()) continue;
            String id = ForgeRegistries.ENCHANTMENTS.getKey(e).getPath();
            if (id.equals("knockback") || id.equals("punch")
                    || id.equals("silk_touch")) continue;
            list.add(e);
        }
        ordered = list;
        return ordered;
    }
}
