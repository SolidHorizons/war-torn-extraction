package net.solidhorizons.wartornextraction.platform;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.solidhorizons.wartornextraction.client.GuardRenderer;
import net.solidhorizons.wartornextraction.client.FieldGuide;
import net.solidhorizons.wartornextraction.world.GuardRole;

final class ForgeClient {
    static void init() {
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(event -> {
            for (var role : GuardRole.values())
                event.registerEntityRenderer(role.type(), context -> new GuardRenderer(context, role));
        });
        RegisterKeyMappingsEvent.BUS.addListener(event -> { event.register(FieldGuide.OPEN); });
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> { FieldGuide.tickClient(); });
    }
}
