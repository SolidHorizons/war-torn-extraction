package net.solidhorizons.wartornextraction.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.solidhorizons.wartornextraction.WarTornExtraction;
import net.solidhorizons.wartornextraction.world.GuardRole;
import net.solidhorizons.wartornextraction.world.Site;
import net.solidhorizons.wartornextraction.world.SiteMap;
import com.mojang.blaze3d.platform.InputConstants;

/** The map is a local plan. It never requests chunks or exposes live entity positions. */
public final class FieldGuide extends Screen {
    public static final KeyMapping OPEN = new KeyMapping("key.wartornextraction.guide", InputConstants.KEY_G, KeyMapping.Category.MISC);
    private static final Identifier MAP = WarTornExtraction.id("field_guide/map");
    private static final Site[] SITES = Site.values();
    private static final int PAPER=0xfff3f5e9, MUTED=0xffb3c9c1, GREEN=0xffb9f572, GOLD=0xffffc461, RED=0xffff8673;
    private static final GuardRole[] ROLES = GuardRole.values();
    private static int selected;
    private Site site;
    private SiteMap plan;
    private int x, y, w, h, layer, page;
    private boolean loot, guards, help;
    private int minX, minZ, maxX, maxZ;
    private int barrels, enemies, exits;

    public static void tickClient() {
        while (OPEN.consumeClick()) {
            var mc = Minecraft.getInstance();
            if (mc.player != null && mc.gui.screen() == null) mc.gui.setScreen(new FieldGuide());
        }
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("guide.wartornextraction." + key, args);
    }

    public FieldGuide() { super(tr("title")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean isInGameUi() { return true; }

    @Override public boolean keyPressed(KeyEvent event) {
        if (OPEN.matches(event)) { onClose(); return true; }
        if (event.key() == InputConstants.KEY_LEFT || event.key() == InputConstants.KEY_RIGHT) {
            turn(event.key() == InputConstants.KEY_LEFT ? -1 : 1);
            return true;
        }
        return super.keyPressed(event);
    }

    private void turn(int by) {
        if (help) page = Math.floorMod(page+by, ROLES.length+1);
        else selected = Math.floorMod(selected+by, SITES.length);
        rebuildWidgets();
    }

    private void button(int dx, int dy, int width, Component text, Runnable click) {
        addRenderableWidget(Button.builder(text, b -> click.run()).bounds(x+dx,y+dy,width,18).build());
    }

    @Override protected void init() {
        w = Math.min(544, width-12);
        h = Math.min(344, height-12);
        x = (width-w)/2;
        y = (height-h)/2;
        if (site != SITES[selected]) {
            site = SITES[selected];
            layer = 0;
            plan = SiteMap.create(site);
            barrels = enemies = exits = 0;
            for (var marker : plan.markers()) {
                if (marker.exit()) exits++;
                else if (marker.guard()) enemies++;
                else barrels++;
            }
            updateMap();
        }
        button(w-112,5,80,tr(help ? "map" : "manual"), () -> { help = !help; rebuildWidgets(); });
        button(w-27,5,20,Component.literal("X"),this::onClose);
        button(7,29,25,Component.literal("<"), () -> turn(-1));
        button(w-32,29,25,Component.literal(">"), () -> turn(1));
        if (help) return;
        int left = w-113;
        button(left,76,105,layerName(), () -> {
            layer = (layer + 1) % plan.layers().size();
            updateMap();
            rebuildWidgets();
        });
        button(left,119,105,tr("loot",barrels).copy().withColor(loot ? GOLD : MUTED), () -> { loot = !loot; rebuildWidgets(); });
        button(left,140,105,tr("guards",enemies).copy().withColor(guards ? RED : MUTED), () -> { guards = !guards; rebuildWidgets(); });
    }

    private Component layerName() {
        return tr(switch (layer) {
            case 0 -> "overview";
            case 1 -> "open";
            case 2 -> site == Site.CARRIER ? "hangar" : "bunker";
            default -> "engine";
        });
    }

    private void updateMap() {
        int[] pixels = plan.pixels(layer);
        int sx = site.length(), sz = site.width();
        var image = new NativeImage(sx,sz,false);
        minX = sx; minZ = sz; maxX = maxZ = 0;
        for (int z=0; z<sz; z++) for (int u=0; u<sx; u++) {
            int color = pixels[z*sx+u];
            image.setPixel(u,z,color);
            if (color == 0) continue;
            minX = Math.min(minX,u); minZ = Math.min(minZ,z);
            maxX = Math.max(maxX,u+1); maxZ = Math.max(maxZ,z+1);
        }
        minecraft.getTextureManager().register(MAP, new DynamicTexture(() -> "Extraction field guide",image));
    }

    @Override public void removed() {
        minecraft.getTextureManager().release(MAP);
        site = null;
        super.removed();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor draw, int mx, int my, float delta) {
        draw.fill(x,y,x+w,y+h,0xff101916);
        draw.outline(x,y,w,h,0xff587561);
        draw.fill(x+1,y+1,x+w-1,y+26,0xff233a30);
        draw.text(font,title,x+10,y+10,GREEN,false);
        draw.centeredText(font,!help ? site.label() : page == 0 ? tr("page0") :
                Component.translatable("guard.wartornextraction."+ROLES[page-1].id()),x+w/2,y+34,
                help || site.difficulty() <= 2 ? PAPER : site.difficulty() == 5 ? RED : GOLD);
        if (help) manual(draw,mx);
        else {
            int left = x+w-113;
            draw.text(font,site.length()+" x "+site.width(),left+2,y+59,MUTED,false);
            draw.text(font,tr("exit",exits),left+2,y+103,GREEN,false);
            draw.textWithWordWrap(font,tr("hint"),left+2,y+166,104,MUTED,false);
            map(draw,x+7,y+53,w-127,h-80,mx,my);
        }
        draw.centeredText(font,tr("page", (help ? page : selected)+1, help ? ROLES.length+1 : SITES.length),x+w/2,y+h-16,MUTED);
        super.extractRenderState(draw,mx,my,delta);
    }


    private void manual(GuiGraphicsExtractor draw, int mouseX) {
        if (page == 0) {
            for (int i=0; i<3; i++) {
                int top = y+57+i*((h-76)/3);
                String key = "step"+i;
                draw.text(font,tr(key+".title"),x+13,top,GREEN,false);
                draw.textWithWordWrap(font,tr(key),x+13,top+13,w-26,PAPER,false);
            }
            return;
        }

        // Forge shares the entity preview render target between slots. Show one full figure at a time.
        var role = ROLES[page-1];
        int top = y+53, display = (w-20)*2/5, height = h-80;
        var state = new HumanoidRenderState();
        state.entityType = role.type();
        state.bodyRot = 164 + Math.clamp((mouseX-x-display/2)*0.45F,-45F,45F);
        state.yRot = (180-state.bodyRot)*0.45F;
        state.boundingBoxHeight = 1.95F;
        state.boundingBoxWidth = 0.7F;
        // Item components are only bound after entering a world.
        if (minecraft.level != null) {
            state.rightHandItemStack = new ItemStack(role.weapon());
            state.rightArmPose = role.weapon()==Items.CROSSBOW ? ArmPose.CROSSBOW_HOLD : ArmPose.ITEM;
            minecraft.getItemModelResolver().updateForTopItem(state.rightHandItemState,state.rightHandItemStack,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,minecraft.level,null,0);
        }
        draw.fill(x+8,top,x+8+display,top+height,0xff25352f);
        draw.outline(x+8,top,display,height,0xff405d50);
        draw.entity(state,Math.min((height-14)*0.46F,(display-14)*0.46F),new Vector3f(0,1,0),
                new Quaternionf().rotateZ((float)Math.PI),new Quaternionf(),x+9,top+1,x+7+display,top+height-1);
        int start = x+display+20, wrap = w-display-31;
        draw.text(font,tr("ability"),start,top+6,GREEN,false);
        draw.textWithWordWrap(font,tr(role.id()),start,top+20,wrap,PAPER,false);
        draw.text(font,tr("tip"),start,top+height/2+6,GOLD,false);
        draw.textWithWordWrap(font,tr("tip."+role.id()),start,top+height/2+20,wrap,PAPER,false);
    }

    private void map(GuiGraphicsExtractor draw, int left, int top, int width, int height, int mx, int my) {
        draw.fill(left,top,left+width,top+height,site == Site.CARRIER ? 0xff20465b : 0xff202f28);
        int sx = maxX-minX, sz = maxZ-minZ;
        double scale = Math.min((width-12.0)/sx,(height-12.0)/sz);
        int dx = (int)Math.round(sx*scale), dz = (int)Math.round(sz*scale);
        int u = left+(width-dx)/2, v = top+(height-dz)/2;
        draw.blit(MAP,u,v,u+dx,v+dz,(float)minX/site.length(),(float)maxX/site.length(),
                (float)minZ/site.width(),(float)maxZ/site.width());
        for (var marker : plan.markers()) {
            if (!marker.visible(site,layer) || (!marker.exit() && !(marker.guard() ? guards : loot))) continue;
            int px = u+(int)((marker.x()-minX+0.5)*dx/sx);
            int pz = v+(int)((marker.z()-minZ+0.5)*dz/sz);
            int color = marker.exit() ? GREEN : marker.guard() ? RED : GOLD;
            draw.fill(px-2,pz-2,px+3,pz+3,0xff101916);
            if (marker.exit()) {
                draw.fill(px-3,pz-1,px+4,pz+2,color);
                draw.fill(px-1,pz-3,px+2,pz+4,color);
            } else draw.fill(px-1,pz-1,px+2,pz+2,color);
            if (Math.abs(mx-px)<=3 && Math.abs(my-pz)<=3) {
                Component tip = marker.guard() ? Component.translatable("guard.wartornextraction."+marker.kind().substring(6))
                        : marker.exit() ? Component.translatable("block.wartornextraction.extraction_radio") : tr(marker.kind());
                draw.setTooltipForNextFrame(tip,mx,my);
            }
        }
    }
}
