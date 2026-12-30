package net.solidhorizons.wartornextraction.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.solidhorizons.wartornextraction.WarTornExtraction;

/** Local cross-sections shared by the client and the offline guide. No live world or player data. */
public record SiteMap(int difficulty, List<String> palette, List<List<String>> layers, List<Marker> markers) {
    public record Marker(int x, int y, int z, String kind) {
        public boolean exit() { return kind.equals("exit"); }
        public boolean guard() { return kind.startsWith("guard:"); }
        public boolean visible(Site site, int layer) {
            if (layer < 2) return y >= 0;
            if (site != Site.CARRIER) return y < 0;
            return layer == 2 ? y >= -6 && y < 0 : y < -6;
        }
    }

    public static SiteMap create(Site site) {
        var plan = Blueprint.forSite(site);
        List<String> palette = new ArrayList<>(List.of("air"));
        List<Marker> markers = new ArrayList<>();
        List<List<String>> layers = new ArrayList<>();
        for (var guard : plan.guards()) markers.add(new Marker(guard.pos().getX(), guard.pos().getY(), guard.pos().getZ(), "guard:" + guard.role().id()));
        for (int limit : switch (site) {
            case CARRIER -> new int[]{Blueprint.TOP, 2, -4, -10};
            case GARRISON, AIRBASE, BUNKER -> new int[]{Blueprint.TOP, 2, -6};
            default -> new int[]{Blueprint.TOP, 2};
        }) {
            List<String> rows = new ArrayList<>();
            for (int z = 0; z < site.width; z++) {
                var row = new StringBuilder();
                for (int x = 0; x < site.length; x++) {
                    var column = plan.column(x, z);
                    int top = Blueprint.BOTTOM - 1;
                    int color = 0;
                    if (column != null) for (int y = limit; y >= Blueprint.BOTTOM; y--) {
                        var state = column[y-Blueprint.BOTTOM];
                        if (state == null || state.isAir()) continue;
                        var block = state.getBlock();
                        if (top < Blueprint.BOTTOM) {
                            top = y;
                            var key = BuiltInRegistries.BLOCK.getKey(block).getPath();
                            if (!palette.contains(key)) palette.add(key);
                            color = palette.indexOf(key);
                        }
                        if (limit == Blueprint.TOP) {
                            if (state.is(Blocks.BARREL)) markers.add(new Marker(x, y, z, plan.lootAt(x, y, z)));
                            if (state.is(BuiltInRegistries.BLOCK.getValue(WarTornExtraction.id(WarTornExtraction.EXIT))))
                                markers.add(new Marker(x, y, z, "exit"));
                        }
                    }
                    row.append((char) (65 + color)).append((char) (65 + top - Blueprint.BOTTOM + 1));
                }
                rows.add(row.toString());
            }
            layers.add(rows);
        }
        return new SiteMap(site.difficulty(), palette, layers, markers);
    }

    private static int color(String block) {
        return switch (block) {
            case "target" -> 0xdfb49a;
            case "gravel" -> 0x908883;
            case "spruce_log" -> 0x71503a;
            case "iron_chain" -> 0x5c626d;
            case "lime_stained_glass" -> 0xa8d75c;
            case "grindstone" -> 0x596360;
            case "air" -> 0x20465b;
            case "black_concrete" -> 0x21252b;
            case "light_gray_concrete" -> 0xa3acaa;
            case "gray_concrete" -> 0x4a5458;
            case "blue_concrete" -> 0x446399;
            case "green_terracotta" -> 0x656f46;
            case "gray_terracotta" -> 0x474242;
            case "red_concrete" -> 0xb94d40;
            case "yellow_concrete" -> 0xf9bf4c;
            case "white_concrete" -> 0xeef0dc;
            case "lime_concrete" -> 0x99d738;
            case "sea_lantern" -> 0xdcfff4;
            case "packed_mud" -> 0x8c7458;
            case "coarse_dirt" -> 0x8c7458;
            case "barrel" -> 0xcd904d;
            case "cyan_stained_glass" -> 0x488992;
            case "iron_bars" -> 0x808c90;
            case "ladder" -> 0xb99862;
            case "extraction_radio" -> 0xbdff68;
            case "smooth_stone" -> 0xa0a5a4;
            case "polished_tuff" -> 0x677571;
            case "polished_andesite" -> 0x909799;
            case "stone_bricks" -> 0x85867e;
            case "spruce_planks" -> 0x825f46;
            case "mud_bricks" -> 0x936c53;
            case "redstone_torch" -> 0xff5545;
            case "dried_kelp_block" -> 0x384234;
            case "smooth_stone_slab" -> 0xa2acaa;
            case "light_gray_concrete_slab" -> 0xb5bcb9;
            case "polished_blackstone" -> 0x302c35;
            case "lantern" -> 0xffe0a2;
            case "dark_oak_planks" -> 0x755838;
            default -> 0x7b7771;
        };
    }

    /** One ARGB pixel per block. The height channel casts small northwest shadows. */
    public int[] pixels(int layer) {
        var rows = layers.get(layer);
        int width = rows.getFirst().length()/2;
        int[] pixels = new int[width * rows.size()];
        int[] colors = palette.stream().mapToInt(SiteMap::color).toArray();
        for (int z=0; z<rows.size(); z++) for (int x=0; x<width; x++) {
            var row = rows.get(z);
            int index = row.charAt(x*2)-65;
            int y = row.charAt(x*2+1);
            int c = colors[index];
            for (int i=1; i<=6 && i<=x && i<=z; i++) {
                if (rows.get(z-i).charAt(2*(x-i)+1)>y+i) {
                    c = (c>>1 & 0x7f7f7f) + (c>>2 & 0x3f3f3f);
                    break;
                }
            }
            pixels[z*width+x] = index == 0 ? 0 : 0xff000000 | c;
        }
        return pixels;
    }
}
