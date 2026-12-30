package net.solidhorizons.wartornextraction.world;

import static net.minecraft.world.level.block.Blocks.*;
import static net.solidhorizons.wartornextraction.world.Blueprint.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

/** Reusable buildings. Coordinates are relative to the site's deck, including underground rooms. */
final class Facilities {
    static void road(Blueprint b, int x, int z, int end) {
        b.box(x,0,z-4,end,0,z+4,ASPHALT);
        for (int i = x; i <= end; i++) {
            if ((i-x)%8 < 4) b.set(i,0,z,YELLOW);
            for (int sign : new int[]{-1,1}) b.set(i,0,z+4*sign,WHITE);
        }
    }

    static void northRoad(Blueprint b, int x, int start, int end) {
        b.box(x-4,0,start,x+4,0,end,ASPHALT);
        for (int z = start; z <= end; z++) {
            if ((z-start)%8 < 4) b.set(x,0,z,YELLOW);
            for (int sign : new int[]{-1,1}) b.set(x+4*sign,0,z,WHITE);
        }
    }

    // Open-sided field tent, 13 by 15. Curved canvas, cots and lit central aisle.
    static void tent(Blueprint b, int x, int z, boolean medical) {
        Block fabric = medical ? WHITE : OLIVE;
        b.box(x-6,0,z-7,x+6,0,z+7,SPRUCE_PLANKS);
        for (int i = -6; i <= 6; i++) {
            int roof = 4+(6-Math.abs(i))/2;
            b.box(x+i,roof,z-7,x+i,roof,z+7,fabric);
            for (int d : new int[]{-7,7}) {
                int start = Math.abs(i) < 2 ? 4 : 1;
                b.box(x+i,start,z+d,x+i,roof,z+d,fabric);
                if (medical && Math.abs(i)<=1) b.set(x+i,5,z+d,RED);
                if (medical && i==0) b.box(x,4,z+d,x,6,z+d,RED);
            }
        }
        for (int sign : new int[]{-1,1}) {
            b.box(x+6*sign,1,z-6,x+6*sign,3,z+6,fabric);
            for (int k : new int[]{-4,0,4}) {
                b.box(x+6*sign,1,z+k,x+6*sign,4,z+k,DARK);
                b.box(x+3*sign,1,z+k,x+3*sign,1,z+k+1,SMOOTH_STONE_SLAB);
                b.set(x+4*sign,1,z+k,WHITE);
            }
        }
        b.set(x,7,z,SEA_LANTERN);
        b.cache(x-4,1,z-6,medical ? "infirmary" : "rations");
    }

    static void tank(Blueprint b, int x, int z) {
        for (int dx=-5; dx<=5; dx++) for (int dz=-5; dz<=5; dz++) {
            int r = dx*dx+dz*dz;
            if (r>27) continue;
            b.set(x+dx,0,z+dz,POLISHED_ANDESITE);
            if (r>=18) for (int y=1;y<=9;y++) b.set(x+dx,y,z+dz,y==6 || y==7 ? RED : STEEL);
            b.set(x+dx,10,z+dz,DARK);
            if (r<17) b.set(x+dx,11,z+dz,SLAB);
        }
        b.box(x,1,z+5,x,11,z+5,DARK);
        b.ladder(x,1,11,z+6,Direction.SOUTH);
        b.set(x,12,z+5,REDSTONE_TORCH);
    }

    /** Mobile anti-aircraft emplacement with twin barrels behind stepped earthworks. */
    static void gun(Blueprint b, int x, int z) {
        b.box(x-6,0,z-6,x+6,0,z+6,POLISHED_TUFF);
        for (int k=-5;k<=5;k++) b.box(x+k,1,z-6,x+k,2,z-6,MUD_BRICKS);
        for (int side : new int[]{-1,1}) {
            b.box(x+6*side,1,z-5,x+6*side,2,z+2,MUD_BRICKS);
            b.box(x+2*side,1,z-2,x+2*side,1,z+3,BLACK);
            b.box(x+2*side,3,z,x+2*side,4,z+2,OLIVE);
            for (int i=0;i<9;i++) b.set(x+side,4+i/2,z-i,i==8?BLACK:DARK);
        }
        b.box(x-2,2,z-2,x+2,2,z+3,OLIVE);
        b.box(x-1,3,z-1,x+1,4,z+2,DARK);
        b.box(x-1,5,z,x+1,5,z+2,OLIVE);
        b.set(x,4,z+2,WINDOW);
        b.cache(x+4,1,z+1,"ordnance");
    }

    static void armor(Blueprint b, int x, int z) {
        for (int side : new int[]{-1,1}) {
            b.box(x-4,1,z+2*side,x+4,2,z+2*side,BLACK);
            b.box(x-4,3,z+2*side,x+4,3,z+2*side,OLIVE);
            for (int i=-3;i<=3;i+=2) b.set(x+i,1,z+2*side,POLISHED_TUFF);
        }
        b.box(x-4,2,z-1,x+4,3,z+1,OLIVE);
        b.box(x-2,4,z-1,x+2,5,z+1,DARK);
        b.box(x-1,6,z,x,6,z,OLIVE);
        b.box(x+2,5,z,x+8,5,z,BLACK);
        b.set(x+8,5,z,DARK);
        b.set(x+2,4,z,WINDOW);
    }

    static void radar(Blueprint b, int x, int z) {
        b.box(x-2,1,z-2,x+2,3,z+2,POLISHED_TUFF);
        b.box(x-1,4,z-1,x+1,10,z+1,STEEL);
        for (int i=0; i<10; i++) b.set(x,10+i,z,i%2==0?RED:WHITE);
        // Concave dish faces the apron, with a red feed horn.
        for (int dx=-7;dx<=7;dx++) for (int dy=-6;dy<=6;dy++) {
            int r=dx*dx+dy*dy;
            if (r<=47) b.set(x+dx,15+dy,z+1+r/15,r>36?STEEL:WHITE);
        }
        b.box(x,15,z+1,x,15,z+7,DARK);
        b.set(x,15,z+8,RED);
        b.set(x,22,z+3,REDSTONE_TORCH);
    }

    static void crane(Blueprint b, int x, int z) {
        for (int i : new int[]{-10,10}) for (int k : new int[]{-2,2}) {
            b.box(x+i,1,z+k,x+i,12,z+k,YELLOW);
            b.set(x+i,1,z+k,BLACK);
        }
        b.box(x-12,12,z-2,x+12,12,z+2,DARK);
        for (int i=-12;i<=12;i++) {
            b.set(x+i,13,z-2,i%4==0?BLACK:YELLOW);
            b.set(x+i,13,z+2,YELLOW);
        }
        b.box(x-8,13,z-1,x-5,15,z+1,WINDOW);
        b.box(x-8,16,z-1,x-5,16,z+1,YELLOW);
        b.box(x+2,6,z,x+2,11,z,IRON_CHAIN);
        b.box(x+1,5,z,x+3,5,z,BLACK);
        b.ladder(x+10,1,13,z+3,Direction.SOUTH);
        b.cache(x+5,13,z,"engineering");
    }

    static void helicopter(Blueprint b, int x, int z) {
        b.helipad(x,z);
        for (int s : new int[]{-1,1}) b.box(x-2,1,z+2*s,x+4,1,z+2*s,BLACK);
        b.box(x-3,2,z-2,x+4,4,z+2,OLIVE);
        b.box(x+2,3,z-2,x+4,4,z+2,WINDOW);
        b.box(x+3,2,z-1,x+5,3,z+1,OLIVE);
        b.box(x-8,3,z,x-3,4,z,OLIVE);
        b.box(x-8,4,z,x-8,6,z,DARK);
        b.box(x-8,5,z-2,x-8,5,z+2,BLACK);
        b.box(x-1,5,z-1,x+2,5,z+1,OLIVE);
        b.box(x,6,z,x,7,z,BLACK);
        b.set(x-5,1,z+1,SPRUCE_PLANKS);
        b.box(x-4,1,z+1,x-4,2,z+1,DARK);
        b.box(x-7,7,z,x+7,7,z,DARK);
        b.box(x,7,z-7,x,7,z+7,DARK);
        b.cache(x-3,3,z+1,"supplies");
    }

    /** Open the roof at the stairwell. The ladder on the opposite wall is a second way out. */
    static void bunker(Blueprint b, int x, int z, boolean command) {
        b.box(x-17,-8,z-13,x+17,0,z+13,STONE_BRICKS);
        b.box(x-16,-7,z-12,x+16,-1,z+12,AIR);
        b.box(x-16,-7,z-1,x+16,-1,z+1,DARK);
        for (int i : new int[]{-10,0,10}) {
            b.box(x+i-1,-7,z-1,x+i+1,-4,z+1,AIR);
            b.box(x+i-1,-3,z-1,x+i+1,-3,z+1,YELLOW);
        }
        for (int i : new int[]{-6,6}) {
            b.box(x+i,-7,z-12,x+i,-1,z+12,POLISHED_TUFF);
            b.box(x+i,-7,z-8,x+i,-4,z-6,AIR);
            b.box(x+i,-7,z+4,x+i,-4,z+6,AIR);
        }
        for (int i : new int[]{-11,0,11}) for (int k : new int[]{-7,7}) {
            b.set(x+i,-1,z+k,SEA_LANTERN);
            b.box(x+i-2,-7,z+k+2,x+i+2,-7,z+k+2,SPRUCE_PLANKS);
            b.set(x+i,-6,z+k+2,k>0 ? LANTERN : BLACK);
        }
        b.box(x-5,1,z+4,x+5,5,z+13,STEEL);
        b.box(x-3,1,z+5,x+3,4,z+13,AIR);
        b.box(x-2,-7,z+4,x+2,0,z+12,AIR);
        for (int k=0;k<8;k++) b.box(x-2,-7,z+5+k,x+2,-7+k,z+5+k,POLISHED_ANDESITE);
        b.box(x-3,5,z+13,x+3,5,z+13,YELLOW);
        b.box(x+12,-7,z-12,x+12,1,z-12,DARK);
        b.ladder(x+12,-7,0,z-11,Direction.SOUTH);
        b.set(x+12,2,z-12,REDSTONE_TORCH);
        b.cache(x-14,-7,z-10,command?"command":"engineering");
        b.cache(x-14,-7,z+10,"infirmary");
        b.cache(x+14,-7,z+11,"ordnance");
        b.cache(x+3,-7,z-10,command?"intel":"rations");
        b.guard(x-10,-7,z+4,GuardRole.BREACHER);
        b.guard(x+9,-7,z-3);
        if (command) {
            b.guard(x-11,-7,z-8,GuardRole.COMMANDER);
            b.guard(x+3,-7,z+3,GuardRole.BREACHER);
        }
    }

    private Facilities() {}
}
