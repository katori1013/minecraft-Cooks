package jp.minecraftcooks.core.kitchen;

import jp.minecraftcooks.core.BlockPos;

/** スポーン地点。ワンドでブロックを右クリックすると、そのブロックの上の真ん中になる。 */
public record SpawnPoint(double x, double y, double z, float yaw) {

    /** ブロックの上の真ん中。向きは東西南北の近いほうにそろえる。 */
    public static SpawnPoint onTopOf(BlockPos block, float playerYaw) {
        return new SpawnPoint(block.x() + 0.5, block.y() + 1.0, block.z() + 0.5, snapYaw(playerYaw));
    }

    /** スポーン地点の足場になっているブロック。 */
    public static BlockPos blockUnder(double x, double y, double z) {
        return new BlockPos((int) Math.floor(x), (int) Math.floor(y) - 1, (int) Math.floor(z));
    }

    /** 0 / 90 / 180 / -90 のどれかに丸める。 */
    static float snapYaw(float yaw) {
        float y = ((yaw % 360f) + 360f) % 360f;
        int q = Math.round(y / 90f) % 4;
        return switch (q) {
            case 0 -> 0f;
            case 1 -> 90f;
            case 2 -> 180f;
            default -> -90f;
        };
    }
}
