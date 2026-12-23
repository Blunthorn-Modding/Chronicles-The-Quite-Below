package io.github.chronicle.quietbelow.mixin;

import io.github.chronicle.quietbelow.ecology.EcologyCostEffects;
import io.github.chronicle.quietbelow.content.TemporaryAltarOfferings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class ContactCostLivingMixin {
    @Inject(method="addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z",at=@At("HEAD"))
    private void quietBelow$preserveIncoming(StatusEffectInstance incoming,Entity source,CallbackInfoReturnable<Boolean> ci) {
        if((Object)this instanceof ServerPlayerEntity player){EcologyCostEffects.beforeForeignAddition(player,incoming);TemporaryAltarOfferings.beforeForeignAddition(player,incoming);}
    }
    // 1.21.1 serializes individual effects from Map.values(), before writing NBT.
    // Filter a detached snapshot so live effect ownership and hidden chains stay intact.
    @org.spongepowered.asm.mixin.injection.Redirect(method="writeCustomDataToNbt",
            at=@At(value="INVOKE",target="Ljava/util/Map;values()Ljava/util/Collection;"),require=1,allow=1)
    private java.util.Collection<StatusEffectInstance> quietBelow$omitTransientCosts(
            java.util.Map<?,StatusEffectInstance> effects) {
        var snapshot = new java.util.ArrayList<>(effects.values());
        if (!((Object)this instanceof ServerPlayerEntity)) return snapshot;
        return snapshot.stream().filter(effect -> !EcologyCostEffects.owned(effect) && !TemporaryAltarOfferings.owned(effect)).toList();
    }
}
