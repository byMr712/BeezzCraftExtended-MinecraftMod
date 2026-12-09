package land.beezz.craft.mixin;

import land.beezz.craft.BeezzCraft;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4 keeps mouseScrolled as a default method of ContainerEventHandler, so it cannot be injected
 * through AbstractContainerScreen. Catch it at the interface and only consume it while the wheel is open.
 */
@Mixin(ContainerEventHandler.class)
public interface ContainerScrollMixin {

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void beezzcraft$mouseScrolled(double mx, double my, double scrollX, double scrollY,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof AbstractContainerScreen<?> screen && BeezzCraft.wheelOpenOn(screen)) {
            BeezzCraft.scroll(scrollY);
            cir.setReturnValue(true);
        }
    }
}
