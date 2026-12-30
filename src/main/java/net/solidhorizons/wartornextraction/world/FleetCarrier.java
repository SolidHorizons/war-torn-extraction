package net.solidhorizons.wartornextraction.world;

import static net.minecraft.world.level.block.Blocks.*;
import static net.solidhorizons.wartornextraction.world.Blueprint.*;
import static net.solidhorizons.wartornextraction.world.Facilities.*;
import static net.solidhorizons.wartornextraction.world.GuardRole.*;

import net.minecraft.core.Direction;

/** Flight deck at 0, hangar at -6, engineering at -12 and waterline at -10. */
final class FleetCarrier {
    static final int[] BOARDING = {34,105,192};
    static int halfWidth(int x) {
        return Math.min(50, Math.min(25+x, 7+(262-x)*2/3));
    }

    static void build(Blueprint b) {
        hull(b);
        flightDeck(b);
        island(b);
        hangar(b);
        engineering(b);
        for (int z : new int[]{35,76}) {
            for (int x : new int[]{49,183}) stairwell(b,x,0,z);
            for (int x : new int[]{70,157}) stairwell(b,x,-6,z);
        }
    }

    private static void hull(Blueprint b) {
        for (int x=0;x<=262;x++) {
            int half=halfWidth(x), h=half-4;
            b.box(x,0,50-half,x,0,50+half,DARK);
            for (int sign : new int[]{-1,1}) {
                b.set(x,0,50+half*sign,x%7==0?SEA_LANTERN:STEEL);
                b.set(x,0,50+(half-1)*sign,WHITE);
            }
            if (x<2 || x>260) continue;
            for (int y=-16;y<=-12;y++) {
                int radius=Math.max(1,h-(-12-y)*2);
                b.box(x,y,50-radius,x,y,50+radius,y==-12?POLISHED_TUFF:RED);
            }
            // The low deck crosses the waterline. Leave a closed shell around its explicitly dried interior.
            b.box(x,-11,50-h,x,-1,50+h,STEEL);
            if (x<=5 || x>=242) continue;
            b.box(x,-11,52-h,x,-1,48+h,AIR);
            b.box(x,-6,51-h,x,-6,49+h,STEEL);
            for (int sign : new int[]{-1,1}) {
                int rim=50+h*sign;
                b.set(x,-10,rim,BLACK);
                b.set(x,-11,rim,RED);
                if (x%5==0) b.box(x,-4,Math.min(rim,rim-sign),x,-3,Math.max(rim,rim-sign),WINDOW);
            }
        }
        for (int x : BOARDING) for (int sign : new int[]{-1,1}) {
            int z=50+48*sign;
            b.box(x-2,-11,z,x+2,0,z,DARK);
            b.box(x-2,-10,z+sign,x+2,-10,z+sign,STEEL);
            b.box(x-1,0,z+2*sign,x+1,0,z+2*sign,AIR);
            b.ladder(x,-9,0,z+sign,sign>0 ? Direction.SOUTH : Direction.NORTH);
            for (int i : new int[]{-2,2}) {
                b.set(x+i,-8,z+sign,SEA_LANTERN);
                b.set(x+i,0,z,YELLOW);
            }
        }
        for (int floor : new int[]{-6,-12}) {
            for (int x=20;x<=228;x+=10) {
                for (int z=20;z<=80;z+=10) {
                    if (Math.abs(z-50)<halfWidth(x)-6) b.set(x,floor+5,z,SEA_LANTERN);
                }
                b.box(x,floor,50,x+4,floor,50,YELLOW);
            }
            for (int x : new int[]{60,117,174}) {
                b.box(x,floor+1,6,x,floor+5,94,DARK);
                for (int z : new int[]{16,37,50,78,88}) {
                    b.box(x,floor+1,z-2,x,floor+4,z+2,AIR);
                    b.box(x,floor+5,z-2,x,floor+5,z+2,YELLOW);
                }
            }
        }
    }

    private static void stairwell(Blueprint b, int x, int y, int z) {
        b.frame(x-1,y,z-1,x+6,y,z+5,YELLOW);
        b.box(x,y-5,z,x+5,y,z+4,AIR);
        for (int i=0;i<6;i++) b.box(x+i,y-5,z,x+i,y-5+i,z+4,POLISHED_ANDESITE);
    }

    private static void flightDeck(Blueprint b) {
        for (int z : new int[]{22,56}) {
            for (int x=6;x<257;x++) {
                for (int sign : new int[]{-1,1}) {
                    if (Math.abs(z+10*sign-50)<halfWidth(x)-1) b.set(x,0,z+10*sign,WHITE);
                    if (x>115 && Math.abs(z+6*sign-50)<halfWidth(x)-2) b.set(x,0,z+6*sign,BLACK);
                }
                if (x%9<5 && Math.abs(z-50)<halfWidth(x)-2) b.set(x,0,z,YELLOW);
            }
            for (int x : new int[]{28,34,40,46}) b.box(x,0,z-9,x,0,z+9,BLACK);
        }
        b.jet(78,1,22,NAVY);
        b.jet(132,1,22,RED);
        b.jet(193,1,22,YELLOW);
        b.jet(105,1,56,RED);
        b.jet(162,1,56,NAVY);
        b.jet(220,1,55,YELLOW);
        helicopter(b,33,78);
        b.helipad(165,82);
        b.container(67,1,79,OLIVE,"supplies");
        b.container(67,1,86,RED,"ordnance");
        b.truck(89,80);
        b.truck(126,40);
        b.exit(12,46);
        b.exit(197,86);
        b.exit(239,49);
        b.patrol(21,1,38,43,38);
        b.patrol(77,1,42,99,42);
        b.guard(55,1,18,MARKSMAN);
        b.guard(98,1,75,BREACHER);
        b.guard(150,1,67,HEAVY);
        b.guard(203,1,47,MARKSMAN);
        b.guard(151,1,24);
        b.guard(43,1,81);
        b.guard(122,1,67);
    }

    private static void island(Blueprint b) {
        for (int f : new int[]{0,6,12}) {
            int x=105+f/2, z=71+f/6;
            b.frame(x,f+1,z,144-f/2,f+5,91-f/6,STEEL);
            b.frame(x,f+2,z,144-f/2,f+4,91-f/6,WINDOW);
            b.box(x-1,f+6,z-1,145-f/2,f+6,92-f/6,DARK);
            b.box(123,f+1,z,125,f+3,z,AIR);
            b.box(122,f+1,91-f/6,124,f+3,91-f/6,AIR);
            b.box(129,f+1,84,129,f+6,84,POLISHED_ANDESITE);
            b.ladder(129,f+1,f+6,83,Direction.NORTH);
            for (int i : new int[]{115,119,126,133}) {
                b.box(i,f+1,76,i+2,f+1,77,DARK);
                b.set(i+1,f+2,76,BLACK);
                b.set(i,f+6,80,SEA_LANTERN);
            }
            b.cache(x+3,f+1,86,f==0?"supplies":f==6?"intel":"command");
            b.guard(132,f+1,81,f==0?BREACHER:f==6?CROSSBOW:COMMANDER);
        }
        b.box(120,19,80,121,28,81,STEEL);
        b.box(113,23,80,128,23,81,WHITE);
        b.box(117,26,80,124,26,81,BLACK);
        b.set(120,29,80,REDSTONE_TORCH);
        b.box(130,19,77,136,20,83,STEEL);
        b.box(131,21,78,135,23,82,WHITE);
        b.box(132,24,79,134,24,81,WHITE);
    }

    private static void hangar(Blueprint b) {
        for (int x : new int[]{33,85,144,200}) {
            b.jet(x,-5,24,x<100?NAVY:RED);
            b.jet(x,-5,60,YELLOW);
            b.box(x-10,-5,14,x+10,-5,14,DARK);
            b.cache(x,-4,14,"engineering");
            b.cache(x-9,-5,69,"ordnance");
            b.guard(x-7,-5,45,BREACHER);
            b.guard(x+7,-5,33);
        }
        for (int x : new int[]{31,83,131,184}) b.container(x,-5,84,x==83?RED:OLIVE,x==83?"infirmary":"rations");
        b.patrol(73,-5,48,93,48);
        b.guard(129,-5,46,HEAVY);
        b.guard(214,-5,52,MARKSMAN);
        b.cache(225,-5,48,"intel");
    }

    private static void engineering(Blueprint b) {
        // Turbines and paired overhead service pipes.
        for (int z : new int[]{28,65}) {
            for (int x : new int[]{24,41,77,94}) {
                b.box(x-5,-11,z-3,x+5,-9,z+3,DARK);
                b.box(x-4,-8,z-2,x+4,-8,z+2,STEEL);
                for (int d : new int[]{-4,0,4}) b.box(x+d,-11,z-4,x+d,-8,z+4,YELLOW);
                b.cache(x+1,-11,z+5,"engineering");
            }
            b.box(14,-7,z,110,-7,z,RED);
        }
        // Crew bunks, sickbay and secure magazine.
        for (int x : new int[]{125,141,158,181}) {
            for (int z : new int[]{21,26,31,61,66,71}) {
                b.box(x,-11,z,x+5,-11,z+2,SMOOTH_STONE_SLAB);
                b.box(x,-9,z,x+5,-9,z+2,STEEL);
                b.box(x,-11,z,x,-9,z,WHITE);
            }
            b.cache(x+7,-11,23,x<145?"infirmary":"rations");
        }
        b.frame(192,-11,35,221,-7,65,POLISHED_TUFF);
        b.box(192,-11,48,192,-8,52,AIR);
        b.box(209,-11,65,211,-9,65,AIR);
        b.box(205,-11,36,205,-7,56,DARK);
        b.cache(216,-11,40,"command");
        b.cache(216,-11,44,"intel");
        b.cache(197,-11,40,"ordnance");
        b.guard(211,-11,52,COMMANDER);
        b.guard(201,-11,49,BREACHER);
        b.guard(183,-11,42,MARKSMAN);
        b.guard(152,-11,49);
        b.patrol(123,-11,46,145,46);
        b.guard(83,-11,46,BREACHER);
        b.guard(50,-11,17);
        b.guard(43,-11,75,BREACHER);
    }

    private FleetCarrier() {}
}
