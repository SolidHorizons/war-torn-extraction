package net.solidhorizons.wartornextraction.platform;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.solidhorizons.wartornextraction.client.GuardRenderer;
import net.solidhorizons.wartornextraction.client.FieldGuide;
import net.solidhorizons.wartornextraction.world.GuardRole;

final class NeoForgeClient {
    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            for (var role : GuardRole.values())
                event.registerEntityRenderer(role.type(), context -> new GuardRenderer(context, role));
        });
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(FieldGuide.OPEN));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> FieldGuide.tickClient());
    }
}
