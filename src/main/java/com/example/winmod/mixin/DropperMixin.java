package com.example.winmod.mixin;

import com.example.winmod.WinMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.DropperBlock;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DropperBlock.class)
public class DropperMixin {
    // indeks = rang karte 1..10 (1 = as). Dvojka ne postoji u špilu.
    private static final int[] MAP_IDS = {
        0,        // nekorišćeno
        7821975,  // 1 / 11 (as)
        0,        // 2 - ne postoji
        7821730,  // 3
        7821749,  // 4
        6479334,  // 5
        7821792,  // 6
        7821815,  // 7
        7821694,  // 8
        8299547,  // 9
        8378405   // 10 (i J, Q, K)
    };

    @Inject(method = "dispense", at = @At("HEAD"))
    private void winmod$card(ServerWorld world, BlockState state, BlockPos pos, CallbackInfo ci) {
        if (!(world.getBlockEntity(pos) instanceof DispenserBlockEntity dropper)) return;

        if (WinMod.queue.isEmpty()) WinMod.newRound();
        int c = WinMod.queue.poll();

        int rank = Math.min(c % 13 + 1, 10);
        ItemStack card = new ItemStack(Items.FILLED_MAP);
        card.set(DataComponentTypes.MAP_ID, new MapIdComponent(MAP_IDS[rank]));

        dropper.clear();
        dropper.setStack(0, card);
    }
}
