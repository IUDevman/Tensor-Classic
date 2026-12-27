package vegas.tensor.backend.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityOtherPlayerMP;
import net.minecraft.src.Vec3D;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.backend.TensorRedirect;
import vegas.tensor.backend.events.EventCache;
import vegas.tensor.backend.events.constant.WeatherEvent;
import vegas.tensor.backend.events.variable.PlayerJoinLeaveWorldEvent;
import vegas.tensor.backend.events.variable.VelocityEvent;
import vegas.tensor.backend.events.variable.WorldTimeEvent;
import vegas.tensor.feature.hacks.CustomSky;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 03-20-2026
 */

@Mixin(value = World.class, priority = MixinPriority.VALUE)
public abstract class WorldMixin implements Globals {

    @Inject(method = "func_27163_E", at = @At("HEAD"), cancellable = true)
    public void tensor_onSetWeatherStrength(CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(WeatherEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(WeatherEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                ci.cancel();
            }
        });
    }

    @Inject(method = "func_27166_f", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetThunderStrength(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(WeatherEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(WeatherEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                cir.setReturnValue(0.0F);
            }
        });
    }

    @Inject(method = "func_27162_g", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetRainStrength(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (!this.shouldCallEvent(WeatherEvent.class)) {
            return;
        }

        EventCache.getCachedEvent(WeatherEvent.class).call(true, event -> {

            if (event.isCancelled()) {
                cir.setReturnValue(0.0F);
            }
        });
    }

    @TensorRedirect
    @WrapOperation(method = "handleMaterialAcceleration", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Vec3D;lengthVector()D"))
    public double tensor_onHandleMaterialAccelerationInvokeVector(Vec3D vec3D, Operation<Double> original) {
        if (this.failsNullCheck()) {
            return vec3D.lengthVector();
        }

        if (!this.shouldCallEvent(VelocityEvent.class)) {
            return vec3D.lengthVector();
        }

        VelocityEvent event = EventCache.getCachedEvent(VelocityEvent.class).withVariables(VelocityEvent.Type.FLUID).call(true);

        if (event.isCancelled()) {
            return 0;
        }

        return vec3D.lengthVector();
    }

    @Inject(method = "playSoundAtEntity", at = @At("HEAD"), cancellable = true)
    public void tensor_onPlaySoundAtEntity(Entity entity, String name, float volume, float random, CallbackInfo ci) {
        if (this.failsNullCheck() || name == null) {
            return;
        }

        if (name.equalsIgnoreCase("mob.wolf.shake") && this.shouldCallEvent(WeatherEvent.class)) {
            EventCache.getCachedEvent(WeatherEvent.class).call(true, event -> {

                if (event.isCancelled()) {
                    ci.cancel();
                }
            });
        }
    }

    @Inject(method = "entityJoinedWorld", at = @At("HEAD"))
    public void tensor_onEntityJoinedWorld(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (entity instanceof EntityOtherPlayerMP && this.shouldCallEvent(PlayerJoinLeaveWorldEvent.class)) {
            EntityOtherPlayerMP otherPlayerMP = (EntityOtherPlayerMP) entity;

            EventCache.getCachedEvent(PlayerJoinLeaveWorldEvent.class).withVariables(PlayerJoinLeaveWorldEvent.Type.JOIN, otherPlayerMP).call(true);
        }
    }

    @Inject(method = "setEntityDead", at = @At("HEAD"))
    public void tensor_onSetEntityDead(Entity entity, CallbackInfo ci) {
        if (this.failsNullCheck()) {
            return;
        }

        if (entity instanceof EntityOtherPlayerMP && this.shouldCallEvent(PlayerJoinLeaveWorldEvent.class)) {
            EntityOtherPlayerMP otherPlayerMP = (EntityOtherPlayerMP) entity;

            EventCache.getCachedEvent(PlayerJoinLeaveWorldEvent.class).withVariables(PlayerJoinLeaveWorldEvent.Type.KILL_OR_LEAVE, otherPlayerMP).call(true);
        }
    }

    @Inject(method = "getCelestialAngle", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetCelestialAngle(float randomTicks, CallbackInfoReturnable<Float> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.shouldCallEvent(WorldTimeEvent.class)) {
            WorldTimeEvent event = EventCache.getCachedEvent(WorldTimeEvent.class).withVariables(-1L).call(true);

            if (event.isCancelled() && event.hasNewTime()) {
                cir.setReturnValue(this.getWorld().worldProvider.calculateCelestialAngle(event.newTime, randomTicks));
            }
        }
    }

    @Inject(method = "func_4079_a", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetSkyColor1(Entity entity, float randomTicks, CallbackInfoReturnable<Vec3D> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        CustomSky customSky = this.getHackManager().getHack(CustomSky.class);

        if (customSky == null || !customSky.isEnabled()) {
            return;
        }

        cir.setReturnValue(customSky.getCustomColor());
    }

    @Inject(method = "func_628_d", at = @At("HEAD"), cancellable = true)
    public void tensor_onGetSkyColor2(float randomTicks, CallbackInfoReturnable<Vec3D> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        CustomSky customSky = this.getHackManager().getHack(CustomSky.class);

        if (customSky == null || !customSky.isEnabled()) {
            return;
        }

        cir.setReturnValue(customSky.getCustomColor());
    }
}
