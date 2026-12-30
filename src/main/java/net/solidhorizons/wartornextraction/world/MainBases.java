package net.solidhorizons.wartornextraction.world;

import static net.minecraft.world.level.block.Blocks.*;
import static net.solidhorizons.wartornextraction.world.Blueprint.*;
import static net.solidhorizons.wartornextraction.world.Facilities.*;
import static net.solidhorizons.wartornextraction.world.GuardRole.*;

import net.minecraft.core.Direction;

final class MainBases {
    static void airbase(Blueprint b) {
        b.box(0,0,0,252,0,208,PACKED_MUD);
        LandSites.perimeter(b,252,208,195);
        b.box(9,0,68,243,0,128,POLISHED_TUFF);
        northRoad(b,195,0,208);
        road(b,0,136,252);
        northRoad(b,60,141,204);
        northRoad(b,131,141,174);
        for (int x : new int[]{20,113,225}) b.box(x-5,0,20,x+5,0,84,DARK);
        for (int z : new int[]{20,55}) {
            b.box(8,0,z-11,244,0,z+11,ASPHALT);
            for (int sign : new int[]{-1,1}) {
                b.box(8,0,z+sign*9,244,0,z+sign*9,WHITE);
                for (int x=10;x<244;x+=8) b.set(x,0,z+sign*11,SEA_LANTERN);
            }
            for (int x=24;x<232;x+=10) b.box(x,0,z,x+5,0,z,WHITE);
            for (int k=-7;k<=7;k+=2) {
                b.box(11,0,z+k,20,0,z+k,WHITE);
                b.box(232,0,z+k,241,0,z+k,WHITE);
            }
        }
        // Apron with aircraft stands and four different maintenance bays.
        b.box(10,0,82,188,0,82,YELLOW);
        for (int x : new int[]{31,75,119,163}) {
            b.box(x,0,68,x,0,104,YELLOW);
            for (int s : new int[]{-12,12}) b.box(x+s,0,72,x+s,0,93,WHITE);
            LandSites.hangar(b,x,100);
            b.guard(x-8,1,104);
        }
        b.jet(31,1,82,RED);
        b.jet(119,1,82,NAVY);
        b.jet(31,1,113,YELLOW);
        b.jet(163,1,113,RED);
        b.truck(75,84);
        b.truck(163,80);
        b.truck(75,116);
        b.container(65,1,105,RED,"engineering");
        b.container(77,1,105,OLIVE,"ordnance");
        helicopter(b,119,113);
        helicopter(b,214,78);
        b.helipad(237,78);
        terminal(b,207,96);
        // Ground control, field hospital, quarters, classified underground vault.
        LandSites.quarters(b,12,148,49,166,true);
        LandSites.quarters(b,12,178,49,194,false);
        LandSites.tower(b,82,154,17);
        radar(b,109,153);
        b.container(99,1,168,OLIVE,"intel");
        tent(b,78,185,false);
        tent(b,97,185,true);
        crane(b,128,185);
        b.container(124,1,178,RED,"supplies");
        b.container(124,1,191,NAVY,"engineering");
        bunker(b,166,171,true);
        for (int x : new int[]{213,234}) {
            tank(b,x,154);
            tank(b,x,174);
            b.box(x+2,2,159,x+2,2,169,DARK);
        }
        b.container(213,1,189,OLIVE,"engineering");
        b.truck(182,136);
        b.truck(42,136);
        b.exit(12,75);
        b.exit(236,193);
        b.exit(146,195);
        b.patrol(36,1,36,58,36);
        b.patrol(202,1,37,225,37);
        b.guard(130,1,49,MARKSMAN);
        b.guard(81,1,60);
        b.patrol(49,1,73,71,73);
        b.guard(140,1,88,MARKSMAN);
        b.guard(70,1,120,BREACHER);
        b.guard(167,1,103,BREACHER);
        b.guard(195,1,93);
        b.patrol(195,1,118,195,140);
        b.guard(104,1,134,HEAVY);
        b.guard(31,1,158,BREACHER);
        b.guard(44,1,174);
        b.guard(85,1,165,MARKSMAN);
        b.guard(124,1,171);
        b.guard(152,1,163);
        b.guard(167,1,187,BREACHER);
        b.patrol(201,1,144,201,165);
        b.guard(226,1,166,BREACHER);
        b.guard(232,1,148);
        b.guard(193,1,193,MARKSMAN);
    }

    /** Two storeys, a luggage hall and two flights of stairs to the glass operations floor. */
    private static void terminal(Blueprint b, int x, int z) {
        b.box(x,0,z,x+34,0,z+28,SMOOTH_STONE);
        b.frame(x,1,z,x+34,12,z+28,STEEL);
        for (int h : new int[]{0,6}) {
            b.frame(x,h+2,z,x+34,h+4,z+28,WINDOW);
            b.box(x-1,h+6,z-1,x+35,h+6,z+29,DARK);
            for (int i=3;i<=31;i+=7) {
                b.box(x+i,h+1,z,x+i,h+5,z,WHITE);
                b.box(x+i,h+1,z+28,x+i,h+5,z+28,WHITE);
                b.set(x+i,h+6,z+13,SEA_LANTERN);
            }
        }
        for (int k : new int[]{0,28}) b.box(x+15,1,z+k,x+19,4,z+k,AIR);
        for (int i : new int[]{0,34}) b.box(x+i,1,z+12,x+i,3,z+16,AIR);
        for (int k : new int[]{4,21}) {
            b.box(x+24,6,z+k,x+29,6,z+k+3,AIR);
            for (int i=0;i<6;i++) b.box(x+24+i,1,z+k,x+24+i,i+1,z+k+3,POLISHED_ANDESITE);
            b.box(x+6,1,z+k,x+12,1,z+k+2,DARK_OAK_PLANKS);
            b.cache(x+7,2,z+k,"rations");
            b.box(x+5,7,z+k,x+16,7,z+k+1,STEEL);
            for (int i=6;i<17;i+=3) b.set(x+i,8,z+k,BLACK);
        }
        b.box(x+22,7,z+8,x+22,11,z+19,WINDOW);
        b.box(x+22,7,z+12,x+22,9,z+14,AIR);
        b.cache(x+30,7,z+15,"intel");
        b.cache(x+2,7,z+8,"ordnance");
        b.guard(x+17,1,z+16,BREACHER);
        b.guard(x+30,7,z+10,MARKSMAN);
        b.guard(x+14,7,z+12);
    }

    static void garrison(Blueprint b) {
        b.box(0,0,0,220,0,210,PACKED_MUD);
        LandSites.perimeter(b,220,210,110);
        northRoad(b,110,0,210);
        for (int x : new int[]{52,168}) northRoad(b,x,10,200);
        for (int z : new int[]{49,105,162}) road(b,0,z,220);
        for (int x : new int[]{11,209}) for (int z : new int[]{11,199}) {
            LandSites.tower(b,x,z,11);
            b.guard(x,1,z<100?z+8:z-8,MARKSMAN);
        }
        // Barracks and vehicle workshops on the outer circuit.
        for (int x : new int[]{30,75,146,190}) {
            gun(b,x,19);
            b.guard(x,1,24,x<100?CROSSBOW:BREACHER);
        }
        b.truck(68,37);
        b.truck(132,37);
        b.container(22,1,33,NAVY,"rations");
        b.container(181,1,33,RED,"engineering");
        LandSites.hangar(b,27,64);
        LandSites.hangar(b,193,64);
        armor(b,24,80);
        armor(b,190,80);
        b.container(18,1,68,OLIVE,"ordnance");
        b.container(184,1,68,RED,"engineering");
        LandSites.quarters(b,11,120,42,146,true);
        LandSites.quarters(b,179,120,210,146,false);
        tent(b,30,183,true);
        tent(b,70,185,false);
        tent(b,89,185,false);
        b.helipad(134,185);
        helicopter(b,157,185);
        tank(b,183,183);
        tank(b,198,183);

        // Raised inner wall with four entrances, watchtowers and a protected below-ground headquarters.
        b.box(60,0,58,160,0,152,POLISHED_TUFF);
        b.frame(60,1,58,160,5,152,STONE_BRICKS);
        b.frame(60,5,58,160,5,152,DARK);
        for (int x : new int[]{60,160}) {
            b.box(x,1,101,x,4,109,AIR);
            for (int z : new int[]{91,119}) b.box(x,2,z,x,3,z+4,WINDOW);
        }
        for (int z : new int[]{58,152}) b.box(105,1,z,115,4,z,AIR);
        for (int x : new int[]{68,152}) for (int z : new int[]{66,144}) {
            LandSites.tower(b,x,z,9);
            b.guard(x<100?x+7:x-7,1,z,MARKSMAN);
        }
        bunker(b,110,101,true);
        radar(b,110,71);
        b.container(81,1,71,NAVY,"intel");
        b.container(128,1,71,OLIVE,"rations");
        // Cell block to the west, firing range to the east.
        b.frame(66,1,81,87,5,98,STEEL);
        b.box(66,6,81,87,6,98,DARK);
        b.box(74,1,98,77,3,98,AIR);
        for (int i=67;i<=82;i+=5) {
            b.box(i,1,82,i,5,90,POLISHED_ANDESITE);
            b.box(i+1,1,90,i+2,4,90,WINDOW);
            b.box(i+1,1,83,i+2,1,85,SMOOTH_STONE_SLAB);
            b.set(i+2,6,87,SEA_LANTERN);
        }
        b.cache(85,1,83,"command");
        b.cache(69,1,96,"rations");
        for (int x=136;x<157;x+=5) {
            b.box(x,1,82,x,2,82,SPRUCE_LOG);
            b.set(x,3,82,TARGET);
            b.box(x-1,1,96,x+1,1,96,MUD_BRICKS);
            b.box(x,0,83,x,0,95,WHITE);
        }
        b.cache(151,1,94,"ordnance");
        b.container(74,1,118,RED,"infirmary");
        b.container(74,1,128,OLIVE,"supplies");
        b.container(136,1,118,NAVY,"engineering");
        b.container(136,1,128,RED,"ordnance");
        armor(b,108,136);
        b.exit(11,55);
        b.exit(209,112);
        b.exit(110,193);
        b.guard(110,1,34,HEAVY);
        b.guard(53,1,109,HEAVY);
        b.guard(161,1,105,HEAVY);
        b.guard(110,1,159,HEAVY);
        b.guard(32,1,74,BREACHER);
        b.guard(201,1,77,BREACHER);
        b.guard(29,1,131);
        b.guard(194,1,136,BREACHER);
        b.patrol(52,1,62,52,84);
        b.patrol(168,1,119,168,142);
        b.patrol(64,1,48,87,48);
        b.patrol(132,1,162,154,162);
        b.guard(79,1,93,BREACHER);
        b.guard(147,1,88);
        b.guard(111,1,84,COMMANDER);
        b.guard(108,1,118,BREACHER);
        b.guard(81,1,137);
        b.guard(132,1,123);
        b.guard(51,1,184);
        b.guard(96,1,181,BREACHER);
        b.guard(144,1,180,MARKSMAN);
        b.guard(175,1,179,BREACHER);
    }

    private MainBases() {}
}
