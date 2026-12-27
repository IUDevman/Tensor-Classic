package vegas.tensor.misc.helpers.entity;

import net.minecraft.src.Entity;
import net.minecraft.src.Vec3D;
import vegas.tensor.feature.hacks.HephFreecam;
import vegas.tensor.misc.helpers.rotation.Rotation;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 12-16-2026
 */

public final class EntityRayCastHelper implements Globals {

    private final Entity entity;

    private final RayCastType rayCastType;

    public EntityRayCastHelper(Entity entity, double playerX, double playerY, double playerZ) {
        this.entity = entity;

        this.rayCastType = this.findRayCastType(entity, playerX, playerY, playerZ);
    }

    public Entity getEntity() {
        return this.entity;
    }

    public boolean canEntityBeTargeted() {
        return this.rayCastType != RayCastType.None;
    }

    public Rotation getRotationTo() {
        switch (this.rayCastType) {
            case Head:
                Rotation rotationH = this.getRotationTo(this.entity.posX, this.entity.posY + (this.entity.height * 0.8D), this.entity.posZ);
                rotationH.alwaysSendPacket = true;

                return rotationH;

            case Center:
                Rotation rotationC = this.getRotationTo(this.entity.posX, this.entity.posY + (this.entity.height / 2.0D), entity.posZ);
                rotationC.alwaysSendPacket = true;

                return rotationC;

            case Feet:
                Rotation rotationF = this.getRotationTo(this.entity.posX, this.entity.posY + (this.entity.height * 0.2D), this.entity.posZ);
                rotationF.alwaysSendPacket = true;

                return rotationF;

            default:
                return null;
        }
    }

    private RayCastType findRayCastType(Entity entity, double playerX, double playerY, double playerZ) {
        Vec3D player = Vec3D.createVector(playerX, playerY + this.getPlayer().getEyeHeight(), playerZ);

        Vec3D targetHead = Vec3D.createVector(entity.posX, entity.posY + (entity.height * 0.8D), entity.posZ);

        if (this.getWorld().rayTraceBlocks(player, targetHead) == null) {
            return RayCastType.Head;
        }

        Vec3D targetCenter = Vec3D.createVector(entity.posX, entity.posY + (double) entity.height / 2.0D, entity.posZ);

        if (this.getWorld().rayTraceBlocks(player, targetCenter) == null) {
            return RayCastType.Center;
        }

        Vec3D targetFeet = Vec3D.createVector(entity.posX, entity.posY + (entity.height * 0.2D), entity.posZ);

        if (this.getWorld().rayTraceBlocks(player, targetFeet) == null) {
            return RayCastType.Feet;
        }

        return RayCastType.None;
    }

    @Override
    public Rotation getRotationTo(double x, double y, double z) {
        double playerX = this.getPlayer().posX;
        double playerY = this.getPlayer().posY;
        double playerZ = this.getPlayer().posZ;

        HephFreecam freecam = this.getHackManager().getHack(HephFreecam.class);

        if (freecam != null && freecam.isEnabled()) {
            playerX = freecam.oldX;
            playerY = freecam.oldY;
            playerZ = freecam.oldZ;
        }

        float[] angles = this.calculateAngles(playerX, playerY + this.getPlayer().getEyeHeight(), playerZ, x, y, z);

        return new Rotation(angles[0], angles[1]);
    }

    //I vibecoded this since the rotations can't be exactly where the point is.
    //Accounts for 0.16 block offset to the right where the arrow comes out.
    //Approximates the angle needed to hit the desired point.
    private float[] calculateAngles(double playerX, double playerY, double playerZ, double targetX, double targetY, double targetZ) {
        double roughDx = targetX - playerX;
        double roughDz = targetZ - playerZ;
        double roughYawDeg = Math.toDegrees(Math.atan2(roughDz, roughDx)) - 90.0;
        double roughYawRad = Math.toRadians(roughYawDeg);

        double spawnX = playerX - Math.cos(roughYawRad) * 0.16;
        double spawnY = playerY - 0.1;
        double spawnZ = playerZ - Math.sin(roughYawRad) * 0.16;

        double dx = targetX - spawnX;
        double dy = targetY - spawnY;
        double dz = targetZ - spawnZ;
        double distXZ = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);

        double directPitch = Math.toDegrees(-Math.atan2(dy, distXZ));
        double high = directPitch;
        double low = Math.min(-45.0, directPitch);

        double v0 = 1.5;

        for (int i = 0; i < 18; i++) {
            double mid = (low + high) / 2.0;
            double rad = Math.toRadians(mid);

            double simDist = 0.0;
            double simY = 0.0;
            double velH = v0 * Math.cos(rad);
            double velY = -v0 * Math.sin(rad);

            boolean reachedTargetX = false;

            for (int tick = 0; tick < 200; tick++) {
                double prevDist = simDist;
                double prevY = simY;

                simDist += velH;
                simY += velY;

                velH *= 0.99;
                velY = velY * 0.99 - 0.03;

                if (simDist >= distXZ) {
                    double t = (distXZ - prevDist) / (simDist - prevDist);
                    double hitY = prevY + t * (simY - prevY);

                    if (hitY < dy) {
                        high = mid;
                    } else {
                        low = mid;
                    }
                    reachedTargetX = true;
                    break;
                }

                if (velY < 0 && simY < dy) {
                    break;
                }
            }

            if (!reachedTargetX) {
                high = mid;
            }
        }

        float pitch = (float) ((low + high) / 2.0);

        return new float[]{pitch, yaw};
    }

    private enum RayCastType {
        None,
        Center,
        Head,
        Feet
    }
}
