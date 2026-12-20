package me.moonscenty.thaumicrekindled.item;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.Util;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

// original ItemCompassStone: wakes while aimed at a sinister node the client heard from in the last ten seconds
public class SinisterStoneItem extends Item {
    public static final Map<GlobalPos, Long> SINISTER_NODES = new ConcurrentHashMap<>();
    public static final long FORGETS_AFTER = 10000L;
    // reach along the line of sight, and cone half-angle in radians
    public static final double REACH = 256.0;
    public static final double CONE = 0.33;

    public SinisterStoneItem(Properties properties) {
        super(properties);
    }

    public static void heard(GlobalPos node) {
        SINISTER_NODES.put(node, Util.getMillis());
    }

    public static boolean feels(Entity looker) {
        if (looker == null) {
            return false;
        }
        long stale = Util.getMillis() - FORGETS_AFTER;
        SINISTER_NODES.values().removeIf(heard -> heard < stale);
        Vec3 eye = looker.getEyePosition();
        Vec3 look = looker.getLookAngle();
        for (GlobalPos node : SINISTER_NODES.keySet()) {
            if (node.dimension() == looker.level().dimension() && aimedAt(eye, look, Vec3.atCenterOf(node.pos()))) {
                return true;
            }
        }
        return false;
    }

    public static boolean aimedAt(Vec3 eye, Vec3 look, Vec3 point) {
        Vec3 to = point.subtract(eye);
        double along = to.dot(look);
        if (along <= 0.0 || along > REACH) {
            return false;
        }
        double length = to.length();
        return length > 0.0 && Math.acos(Math.min(1.0, along / length)) < CONE;
    }
}
