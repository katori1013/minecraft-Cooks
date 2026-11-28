package jp.minecraftcooks.core.kitchen;

import jp.minecraftcooks.core.BlockPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpawnPointTest {
    @Test
    void centersOnTopOfBlock() {
        SpawnPoint p = SpawnPoint.onTopOf(new BlockPos(10, 64, -3), 0f);
        assertEquals(10.5, p.x());
        assertEquals(65.0, p.y());
        assertEquals(-2.5, p.z());
    }

    @Test
    void snapsYawToNearestCardinal() {
        BlockPos b = new BlockPos(0, 0, 0);
        assertEquals(0f, SpawnPoint.onTopOf(b, 10f).yaw());
        assertEquals(90f, SpawnPoint.onTopOf(b, 80f).yaw());
        assertEquals(180f, SpawnPoint.onTopOf(b, -170f).yaw());
        assertEquals(-90f, SpawnPoint.onTopOf(b, -100f).yaw());
        assertEquals(0f, SpawnPoint.onTopOf(b, 350f).yaw());
    }

    @Test
    void blockUnderInvertsOnTopOf() {
        BlockPos b = new BlockPos(-7, 70, 12);
        SpawnPoint p = SpawnPoint.onTopOf(b, 0f);
        assertEquals(b, SpawnPoint.blockUnder(p.x(), p.y(), p.z()));
    }
}
