package net.solidhorizons.wartornextraction.testing;

import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("wartornextraction_tests")
public final class RegressionTestMod {
    public RegressionTestMod(IEventBus modBus) {
        DeferredRegister<Consumer<GameTestHelper>> functions = DeferredRegister.create(Registries.TEST_FUNCTION, "wartornextraction_tests");
        if (Boolean.getBoolean("wartorn.guideCheck")) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> GuideCheck.tick());
        }
        RegressionTests.definitions().forEach((name, function) -> functions.register(name, () -> function));
        functions.register(modBus);
    }
}
