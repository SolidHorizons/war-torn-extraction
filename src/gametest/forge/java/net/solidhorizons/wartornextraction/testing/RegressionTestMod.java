package net.solidhorizons.wartornextraction.testing;

import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

@Mod("wartornextraction_tests")
public final class RegressionTestMod {
    public RegressionTestMod(FMLJavaModLoadingContext context) {
        DeferredRegister<Consumer<GameTestHelper>> functions = DeferredRegister.create(Registries.TEST_FUNCTION, "wartornextraction_tests");
        if (Boolean.getBoolean("wartorn.guideCheck")) {
            net.minecraftforge.event.TickEvent.ClientTickEvent.Post.BUS.addListener(event -> { GuideCheck.tick(); });
        }
        RegressionTests.definitions().forEach((name, function) -> functions.register(name, () -> function));
        functions.register(context.getModBusGroup());
    }
}
