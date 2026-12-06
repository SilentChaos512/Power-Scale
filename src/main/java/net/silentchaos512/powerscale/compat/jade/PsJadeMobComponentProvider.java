package net.silentchaos512.powerscale.compat.jade;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.silentchaos512.powerscale.Config;
import net.silentchaos512.powerscale.network.payload.RequestMobDataPayload;
import net.silentchaos512.powerscale.setup.PsAttachmentTypes;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.JadeUI;

public class PsJadeMobComponentProvider implements IEntityComponentProvider {
    public static final PsJadeMobComponentProvider INSTANCE = new PsJadeMobComponentProvider();

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor entityAccessor, IPluginConfig pluginConfig) {
        if (!Config.SERVER.quickToggleDifficulty.get()) return;

        var entity = entityAccessor.getEntity();
        if (hasRequiredData(entity)) {
            var level = entity.getData(PsAttachmentTypes.LEVEL);
            tooltip.add(Component.translatable("powerscale.level", level));

            if (entity.getData(PsAttachmentTypes.IS_BLIGHT)) {
                tooltip.append(JadeUI.spacer(5, 0));
                tooltip.add(Component.translatable("powerscale.blight"));
            }
        } else {
            ClientPacketDistributor.sendToServer(new RequestMobDataPayload(entity));
        }
    }

    private boolean hasRequiredData(Entity entity) {
        // A difficulty of zero is valid (common early in the game), so only check that the level has been synced
        return entity.hasData(PsAttachmentTypes.LEVEL);
    }

    @Override
    public Identifier getUid() {
        return PsJadePlugin.MOB;
    }
}
