package net.solidhorizons.wartornextraction.world;

import static net.minecraft.world.level.block.Blocks.*;
import static net.solidhorizons.wartornextraction.world.Blueprint.*;
import static net.solidhorizons.wartornextraction.world.Facilities.*;
import static net.solidhorizons.wartornextraction.world.GuardRole.*;

final class Outposts {
    static void build(Blueprint b, Site site) {
        b.box(0,0,0,b.length-1,0,b.width-1,PACKED_MUD);
        switch (site) {
            case CHECKPOINT -> checkpoint(b);
            case FIELD_CLINIC -> clinic(b);
            case CRASH_SITE -> crash(b);
            case RELAY -> relay(b);
            case FUEL_DEPOT -> depot(b);
            case CONVOY -> convoy(b);
            case WATCH_POST -> lookout(b);
            case ARTILLERY -> battery(b);
            case SUPPLY_YARD -> freight(b);
            case BUNKER -> shelter(b);
            default -> throw new IllegalArgumentException("Expected outpost");
        }
    }

    private static void checkpoint(Blueprint b) {
        road(b,0,13,38);
        for (int x : new int[]{10,28}) {
            b.box(x,1,8,x,3,8,DARK);
            for (int i=0;i<6;i++) b.set(x,2,9+i,i%2==0?RED:WHITE);
            b.set(x,4,8,SEA_LANTERN);
            b.box(x,1,17,x,1,20,MUD_BRICKS);
        }
        b.frame(14,1,2,24,3,8,STEEL);
        b.frame(14,2,2,24,3,8,WINDOW);
        b.box(13,4,1,25,4,8,OLIVE);
        b.box(18,1,8,20,3,8,AIR);
        b.box(15,1,4,17,1,4,DARK_OAK_PLANKS);
        b.cache(16,1,3,"rations");
        b.truck(5,15);
        b.cache(2,1,18,"supplies");
        b.guard(22,1,11);
        b.exit(32,23);
    }

    private static void clinic(Blueprint b) {
        tent(b,10,12,true);
        tent(b,26,12,true);
        b.box(3,0,21,34,0,29,POLISHED_TUFF);
        b.truck(14,25);
        b.box(11,5,25,13,5,25,RED);
        b.box(12,5,24,12,5,26,RED);
        b.cache(28,1,25,"rations");
        b.guard(17,1,23);
        b.exit(38,9);
    }

    private static void crash(Blueprint b) {
        for (int i=0;i<34;i++) {
            int z=10+i/4;
            int width=1+i/6;
            b.box(i,0,z-width,i,0,z+width,i%4==0?GRAVEL:POLISHED_BLACKSTONE);
            if (i%6==0) b.set(i,1,z+width,STEEL);
        }
        b.jet(30,1,17,YELLOW);
        b.box(25,2,10,31,3,14,AIR);
        b.box(14,1,21,22,1,22,SLAB);
        b.box(17,1,23,19,1,25,STEEL);
        b.set(18,1,26,YELLOW);
        b.box(36,1,16,39,2,18,COBBLED_DEEPSLATE);
        b.cache(16,1,24,"engineering");
        b.cache(32,1,14,"supplies");
        b.guard(26,1,26,BREACHER);
        b.exit(42,30);
    }

    private static void relay(Blueprint b) {
        radar(b,13,10);
        LandSites.tower(b,32,10,8);
        b.container(8,1,27,NAVY,"engineering");
        b.container(8,1,33,OLIVE,"supplies");
        b.guard(21,1,16,MARKSMAN);
        b.patrol(6,1,23,26,23);
        b.guard(22,1,30,BREACHER);
        b.exit(35,32);
    }

    private static void depot(Blueprint b) {
        b.box(3,0,3,51,0,23,POLISHED_TUFF);
        for (int x : new int[]{11,26,41}) {
            tank(b,x,11);
            b.box(x,1,4,x,3,5,DARK);
        }
        b.box(8,3,4,46,3,4,DARK);
        b.container(27,1,29,RED,"engineering");
        b.cache(17,1,11,"supplies");
        b.cache(48,1,14,"engineering");
        b.truck(15,31);
        b.guard(20,1,18,BREACHER);
        b.patrol(7,1,21,27,21);
        b.guard(39,1,26);
        b.exit(47,35);
    }

    private static void convoy(Blueprint b) {
        road(b,0,13,72);
        for (int x : new int[]{10,28,43,59}) b.truck(x,x%2==0 ? 11 : 15);
        b.container(36,1,21,OLIVE,"ordnance");
        b.cache(7,3,10,"rations");
        b.cache(56,3,16,"engineering");
        b.set(7,1,8,SPRUCE_PLANKS);
        b.box(7,1,9,7,2,9,DARK);
        b.set(56,1,18,SPRUCE_PLANKS);
        b.box(56,1,17,56,2,17,DARK);
        b.cache(24,1,9,"supplies");
        b.guard(16,1,13,BREACHER);
        b.guard(31,1,19);
        b.patrol(36,1,9,55,9);
        b.exit(65,23);
    }

    private static void lookout(Blueprint b) {
        northRoad(b,20,0,42);
        for (int x : new int[]{8,32}) {
            LandSites.tower(b,x,11,9);
            b.box(x-5,1,21,x+5,2,21,STONE_BRICKS);
        }
        b.box(5,1,29,12,2,29,MUD_BRICKS);
        b.cache(6,1,28,"ordnance");
        b.guard(14,1,15,MARKSMAN);
        b.guard(26,1,17);
        b.patrol(20,1,6,20,25);
        b.exit(33,34);
    }

    private static void battery(Blueprint b) {
        for (int x : new int[]{11,31,51}) {
            gun(b,x,14);
            b.guard(x,1,18,x==31?BREACHER:CROSSBOW);
        }
        b.patrol(14,1,24,34,24);
        b.guard(35,1,33,MARKSMAN);
        b.container(21,1,33,OLIVE,"engineering");
        b.container(21,1,39,NAVY,"supplies");
        b.exit(54,39);
    }

    private static void freight(Blueprint b) {
        b.box(1,0,1,59,0,49,POLISHED_TUFF);
        for (int z : new int[]{17,21}) b.box(0,0,z,60,0,z,BLACK);
        for (int i=0;i<60;i+=3) b.box(i,0,18,i,0,20,SPRUCE_PLANKS);
        crane(b,28,19);
        b.container(7,1,6,RED,"rations");
        b.container(21,1,6,NAVY,"engineering");
        b.container(35,1,6,OLIVE,null);
        b.container(35,5,6,RED,null);
        LandSites.quarters(b,6,29,28,45,false);
        b.truck(41,32);
        b.guard(13,1,12);
        b.guard(44,1,12,MARKSMAN);
        b.patrol(20,1,25,40,25);
        b.guard(17,1,37,BREACHER);
        b.guard(34,1,36,BREACHER);
        b.exit(52,42);
    }

    private static void shelter(Blueprint b) {
        bunker(b,25,18,false);
        for (int x : new int[]{11,39}) b.box(x-3,1,30,x+3,2,31,MUD_BRICKS);
        b.guard(18,1,34,MARKSMAN);
        b.guard(25,1,33,BREACHER);
        b.guard(40,1,11);
        b.exit(44,40);
    }

    private Outposts() {}
}
