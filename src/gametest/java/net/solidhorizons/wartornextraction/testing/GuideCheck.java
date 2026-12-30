package net.solidhorizons.wartornextraction.testing;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.solidhorizons.wartornextraction.world.GuardRole;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;
import net.solidhorizons.wartornextraction.client.FieldGuide;

/** Optional test client. With guideWorld it creates a fresh flat world in its own build directory. */
final class GuideCheck {
    private static final boolean WORLD = Boolean.getBoolean("wartorn.guideWorld");
    private static final String WORLD_ID = "guide-" + java.util.UUID.randomUUID();
    private static int ticks, waiting;
    private static final AtomicInteger screenshots = new AtomicInteger();
    private static final KeyEvent NEXT = new KeyEvent(InputConstants.KEY_RIGHT,0,0);

    static void tick() {
        var mc = Minecraft.getInstance();
        if (!mc.isGameLoadFinished() || mc.gui.overlay()!=null) return;
        if (WORLD && ticks==4 && (mc.player==null || mc.gui.screen()!=null)) {
            if (++waiting>2400) throw new IllegalStateException("Test world unavailable");
            return;
        }
        ticks++;
        if (ticks==1 && !mc.getLanguageManager().getSelected().equals("nl_nl")) {
            mc.getLanguageManager().setSelected("nl_nl");
            mc.reloadResourcePacks();
            return;
        }
        if (WORLD && ticks==4) {
            mc.options.tutorialStep = net.minecraft.client.tutorial.TutorialSteps.NONE;
            var settings = new LevelSettings(WORLD_ID, GameType.CREATIVE, LevelSettings.DifficultySettings.DEFAULT,
                    true, WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(WORLD_ID,settings,new WorldOptions(4207L,false,false),
                    WorldPresets::createTestWorldDimensions,mc.gui.screen());
            return;
        }
        if (ticks==10) {
            if (WORLD) KeyMapping.click(FieldGuide.OPEN.getDefaultKey());
            else mc.gui.setScreen(new FieldGuide());
        }
        if (ticks>500) throw new IllegalStateException("Field guide test timed out");
        if (WORLD && ticks>=170) {
            if (ticks==170) {
                mc.gui.setScreen(null);
                if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                if (!server.getWorldData().getLevelName().equals(WORLD_ID)) throw new IllegalStateException("Not a test world");
                server.execute(() -> {
                    var level = server.overworld();
                    var pos = server.getPlayerList().getPlayer(uuid).blockPosition();
                    for (int x=-10;x<=10;x++) for (int z=2;z<12;z++) {
                        level.setBlock(pos.offset(x,-1,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                        if (z==10) for(int y=0;y<5;y++)
                            level.setBlock(pos.offset(x,y,z),Blocks.POLISHED_TUFF.defaultBlockState(),2);
                    }
                    int i=0;
                    for (var role : GuardRole.values()) {
                        var guard = role.type().create(level,EntitySpawnReason.STRUCTURE);
                        guard.snapTo(pos.getX()+5.5-i++*2,pos.getY(),pos.getZ()+6.5,180,0);
                        guard.setYHeadRot(180);
                        guard.setYBodyRot(180);
                        guard.setNoAi(true);
                        if (!level.addFreshEntity(guard)) throw new IllegalStateException("Guard spawn failed");
                    }
                });
            }
            mc.player.setYRot(0);
            mc.player.setXRot(6);
            if (ticks==230) capture(mc,"lineup");
            if (ticks>240 && screenshots.get()==10) {
                System.out.println("Field guide rendered all sites and six guard models in test world");
                mc.stop();
            }
            return;
        }
        if (ticks<12 || !(mc.gui.screen() instanceof FieldGuide guide)) return;
        switch (ticks) {
            case 25 -> capture(mc,"map");
            case 27 -> { guide.keyPressed(NEXT); guide.keyPressed(NEXT); }
            case 29 -> { press(guide,4); press(guide,4); press(guide,5); press(guide,6); }
            case 43 -> capture(mc,"hangar");
            case 45 -> press(guide,0);
            case 58 -> capture(mc,"manual");
            case 60, 75, 90, 105, 120, 135 -> guide.keyPressed(NEXT);
            case 73, 88, 103, 118, 133, 148 -> capture(mc,"guard-"+(ticks-58)/15);
            case 151 -> press(guide,0);
            default -> {
                if (ticks>152 && ticks<166) guide.keyPressed(NEXT);
                if (!WORLD && ticks>170 && screenshots.get()==9) {
                    System.out.println("Field guide rendered all sites and six guard models");
                    mc.stop();
                } else if (ticks>500) throw new IllegalStateException("Missing guide screenshots");
            }
        }
    }

    private static void press(FieldGuide guide, int index) {
        ((Button)guide.children().get(index)).onPress(NEXT);
    }

    private static void capture(Minecraft mc,String name) {
        Screenshot.grab(mc.gameDirectory, "wartorn-check-"+name+".png", mc.gameRenderer.mainRenderTarget(), 1, msg -> {
            System.out.println("Guide capture: " + msg.getString());
            screenshots.incrementAndGet();
        });
    }
}
