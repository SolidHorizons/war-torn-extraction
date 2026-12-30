package net.solidhorizons.wartornextraction.world;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Conservative two-block-high routes. No mining, flight, swimming, diagonal squeezes or parkour. */
final class RouteCheck {
    private final Site site;
    private final Blueprint plan;
    private final Set<BlockPos> visited = new HashSet<>();
    private final ArrayDeque<BlockPos> queue = new ArrayDeque<>();

    RouteCheck(Site site, Blueprint plan) {
        this.site = site;
        this.plan = plan;
    }

    private BlockState block(BlockPos p) {
        int x = p.getX(), y = p.getY(), z = p.getZ();
        if (x < 0 || z < 0 || x >= site.length || z >= site.width || y < Blueprint.BOTTOM || y > Blueprint.TOP)
            return Blocks.AIR.defaultBlockState();
        var col = plan.column(x, z);
        var state = col == null ? null : col[y-Blueprint.BOTTOM];
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    private boolean free(BlockPos p) {
        var state = block(p);
        return state.isAir() || state.is(Blocks.LADDER);
    }

    private void visit(BlockPos p) {
        if (visited.contains(p) || !free(p) || !free(p.above())) return;
        var below = block(p.below());
        if (below.isAir() && !block(p).is(Blocks.LADDER)) return;
        if (below.is(Blocks.IRON_BARS) || below.is(Blocks.LANTERN) || below.is(Blocks.REDSTONE_TORCH)) return;
        visited.add(p);
        queue.addLast(p);
    }

    void verify(GameTestHelper h, BlockPos start, Set<BlockPos> objectives) {
        visit(start.above());
        while (!queue.isEmpty()) {
            var p = queue.removeFirst();
            if (block(p).is(Blocks.LADDER)) visit(p.above());
            if (block(p.below()).is(Blocks.LADDER)) visit(p.below());
            for (var dir : Direction.Plane.HORIZONTAL) {
                var next = p.relative(dir);
                visit(next);
                if (free(p.above(2))) visit(next.above());
                if (free(next.above())) visit(next.below());
            }
        }
        for (var guard : plan.guards()) {
            h.assertTrue(visited.contains(guard.pos()), "Guard trapped on " + site + " at " + guard.pos());
            h.assertTrue(visited.contains(guard.waypoint()), "No route to patrol point on " + site + " at " + guard.waypoint());
        }
        for (var target : objectives) {
            boolean reachable = visited.contains(target.above());
            for (var dir : Direction.Plane.HORIZONTAL) {
                if (visited.contains(target.relative(dir))) reachable = true;
            }
            h.assertTrue(reachable, "No walking route on " + site + " to " + target);
        }
        if (site == Site.CARRIER) {
            for (int x : FleetCarrier.BOARDING) for (int z : new int[]{1,99})
                h.assertTrue(visited.contains(new BlockPos(x,-9,z)), "Boarding ladder connects to deck");
        }
    }
}
