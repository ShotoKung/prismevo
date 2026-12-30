package com.example.prismevo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** เก็บค่าการปรับตัวไว้ใน NBT ของไอเทม */
public final class Adapt {
    public static final int HITS_PER_LEVEL = 3;

    public static int level(ItemStack stack, String group, String key, int max) {
        CompoundTag tag = stack.getTagElement(group);
        return tag == null ? 0 : Math.min(max, tag.getInt(key) / HITS_PER_LEVEL);
    }

    public static void addHit(ItemStack stack, String group, String key, int max) {
        CompoundTag tag = stack.getOrCreateTagElement(group);
        tag.putInt(key, Math.min(max * HITS_PER_LEVEL, tag.getInt(key) + 1));
    }

    /** ระดับสูงสุดของทุกชนิด ใช้กำหนดจำนวนเลเยอร์และหน้าตาดาบ */
    public static int best(ItemStack stack, String group, int max) {
        CompoundTag tag = stack.getTagElement(group);
        int best = 0;
        if (tag != null) {
            for (String k : tag.getAllKeys()) best = Math.max(best, level(stack, group, k, max));
        }
        return best;
    }
}
