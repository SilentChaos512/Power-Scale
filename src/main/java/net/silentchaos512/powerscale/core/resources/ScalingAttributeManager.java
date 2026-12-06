package net.silentchaos512.powerscale.core.resources;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.core.scalingattribute.ScalingAttribute;
import net.silentchaos512.powerscale.setup.PsRegistries;

public class ScalingAttributeManager extends DataResourceManager<ScalingAttribute> {
    public static final Codec<DataHolder<ScalingAttribute>> HOLDER_CODEC =
            DataHolder.makeCodec(ScalingAttributeManager::getHolder);
    public static final StreamCodec<FriendlyByteBuf, DataHolder<ScalingAttribute>> HOLDER_STREAM_CODEC =
            DataHolder.makeStreamCodec(ScalingAttributeManager::getHolder);

    public ScalingAttributeManager() {
        super(
                ScalingAttribute.CODEC,
                ScalingAttributeManager.ResourceJsonException::new,
                "scaling attribute",
                "scaling_attribute",
                PowerScale.LOGGER,
                "Scaling Attribute Manager",
                PowerScale.MOD_NAME
        );
    }

    public static DataHolder<ScalingAttribute> getHolder(ResourceLocation id) {
        return new DataHolder<>(id, PsRegistries.SCALING_ATTRIBUTE::get);
    }

    static class ResourceJsonException extends RuntimeException {
        public ResourceJsonException(ResourceLocation name, String packName, Throwable cause) {
            super("Error loading \"" + name + "\" from pack \"" + packName + "\": " + cause.getMessage(), cause);
        }
    }
}
