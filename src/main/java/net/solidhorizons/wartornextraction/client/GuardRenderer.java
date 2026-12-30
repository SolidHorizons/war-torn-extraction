package net.solidhorizons.wartornextraction.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
import net.solidhorizons.wartornextraction.WarTornExtraction;
import net.solidhorizons.wartornextraction.world.Guard;
import net.solidhorizons.wartornextraction.world.GuardRole;
import static net.solidhorizons.wartornextraction.world.GuardRole.*;

public final class GuardRenderer extends HumanoidMobRenderer<Guard, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
    private final Identifier texture;

    public GuardRenderer(EntityRendererProvider.Context context, GuardRole role) {
        super(context, new HumanoidModel<>(layer(role).bakeRoot()), role == HEAVY ? 0.53F : 0.39F);
        texture = WarTornExtraction.id("textures/entity/" + role.entityName() + ".png");
    }

    @Override public HumanoidRenderState createRenderState() { return new HumanoidRenderState(); }
    @Override public Identifier getTextureLocation(HumanoidRenderState state) { return texture; }

    @Override protected ArmPose getArmPose(Guard guard, HumanoidArm arm) {
        var held = guard.getItemHeldByArm(arm);
        if (!held.is(Items.CROSSBOW)) return held.isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
        if (guard.isUsingItem()) return ArmPose.CROSSBOW_CHARGE;
        return guard.isAggressive() ? ArmPose.CROSSBOW_HOLD : ArmPose.ITEM;
    }

    // Local geometry is parented to the animated bones. UVs match tools/GuardSkins.java.
    public static LayerDefinition layer(GuardRole role) {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var root = mesh.getRoot();
        var head = root.getChild("head");
        head.clearChild("hat");
        var gear = CubeListBuilder.create();
        var vest = CubeListBuilder.create().texOffs(0,32)
                .addBox(-4,1,-2,8,9,4,new CubeDeformation(role == HEAVY ? 0.95F : 0.47F))
                .texOffs(0,48).addBox(-4,10,-2,8,2,4,new CubeDeformation(0.35F));
        for (int x : new int[]{-3,0,3})
            vest.texOffs(26,32).addBox(x-1,6,role == HEAVY ? -3.85F : -3.4F,2,3,1);

        switch (role) {
            case CROSSBOW -> gear.texOffs(64,0).addBox(-4.5F,-9,-4.5F,9,4,9)
                    .texOffs(64,18).addBox(-4,-5.5F,-5,8,2,1)
                    .texOffs(104,32).addBox(4,-5,-1,1,3,3);
            case PATROL -> {
                gear.texOffs(64,0).addBox(-4.5F,-8.5F,-4.5F,9,3,9)
                        .texOffs(64,54).addBox(-4.5F,-6,-7,9,1,4)
                        .texOffs(104,32).addBox(-5,-5,-1,1,3,3);
                vest.texOffs(40,32).addBox(-3.5F,0,2.4F,7,10,4)
                        .texOffs(100,32).addBox(-3,-4,4,1,6,1);
            }
            case MARKSMAN -> {
                gear.texOffs(64,0).addBox(-5,-9,-5,10,4,10)
                        .texOffs(94,18).addBox(-3.5F,-5.2F,-6.8F,3,3,3)
                        .texOffs(104,32).addBox(-5,-5,-3,1,5,7)
                        .texOffs(104,32).addBox(4,-5,-3,1,5,7);
                for (int i = -4; i < 5; i+=2) gear.texOffs(26,32).addBox(i-0.5F,-6,4.6F,1,7+i%3,1);
                vest.texOffs(90,44).addBox(-4.5F,-0.5F,-3,9,3,6);
            }
            case BREACHER -> gear.texOffs(64,0).addBox(-4.5F,-9,-4.5F,9,4,9)
                    .texOffs(64,18).addBox(-4.5F,-5.4F,-5.25F,9,3,1)
                    .texOffs(108,20).addBox(-2,-2.8F,-5.8F,4,3,2);
            case HEAVY -> {
                gear.texOffs(64,0).addBox(-5,-9,-5,10,5,10)
                        .texOffs(64,18).addBox(-5,-5.3F,-5.6F,10,3,1)
                        .texOffs(108,20).addBox(-2,-3,-6,4,3,2);
                for (int x : new int[]{-4,2}) gear.texOffs(94,18).addBox(x,-2.5F,-5.3F,2,2,2);
                vest.texOffs(40,32).addBox(-4,0,2.9F,8,9,4);
            }
            case COMMANDER -> {
                head.addOrReplaceChild("beret", CubeListBuilder.create().texOffs(64,0)
                                .addBox(-5,-9,-4.5F,10,3,9).texOffs(108,20).addBox(1,-8.5F,-5,2,2,1),
                        PartPose.rotation(0,0,0.10F));
                gear.texOffs(64,18).addBox(-4,-5,-4.4F,8,2,1);
                vest.texOffs(104,32).addBox(1,2,-3.3F,3,3,1)
                        .texOffs(100,32).addBox(3,-2,2.6F,1,6,1);
            }
        }
        head.addOrReplaceChild("headgear", gear, PartPose.ZERO);
        root.getChild("body").addOrReplaceChild("rig", vest, PartPose.ZERO);
        for (String side : new String[]{"right","left"}) {
            int x = side.equals("right") ? -3 : -1;
            var arm = CubeListBuilder.create().texOffs(64,44).addBox(x,2,-2,4,2,4,new CubeDeformation(0.15F));
            if (role == HEAVY || role == BREACHER || role == COMMANDER) {
                arm.texOffs(64,32).addBox(x,-2,-2,4,role == COMMANDER ? 2 : 4,4,
                        new CubeDeformation(role == HEAVY ? 0.85F : 0.4F));
            }
            root.getChild(side+"_arm").addOrReplaceChild("insignia",arm,PartPose.ZERO);
            root.getChild(side+"_leg").addOrReplaceChild("pad", CubeListBuilder.create()
                    .texOffs(84,32).addBox(-2,4,-2.6F,4,role == HEAVY ? 5 : 3,1), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh,128,64);
    }
}
