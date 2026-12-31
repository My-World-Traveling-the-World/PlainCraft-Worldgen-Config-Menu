package local.plaincraftworldgenmenu;

import java.util.Map;
import local.plaincraftworldgenmenu.SnapshotOverlay.Progress;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnapshotProgressTest {
    @Test void anotherWorldCannotInheritACompletedImport() {
        var saved = Map.of("stage", "沿用已安装地形", "time", 10L, "finished", true);
        assertTrue(Progress.read(() -> saved, 8).finished());
        var next = Progress.read(() -> saved, 11);
        assertFalse(next.finished());
        assertEquals("", next.counter());
    }

    @Test void countsBelongToTheirOwnImporterAndStage() {
        assertNull(Progress.read(null, 1));
        var region = Progress.read(() -> Map.of("stage", "搬迁地形区域", "time", 2L,
                "done", 1L, "total", 104L), 1);
        var lod = Progress.read(() -> Map.of("stage", "写入远景小节", "time", 3L,
                "done", 1024L, "total", 23930L), 1);
        assertEquals("1 / 104", region.counter());
        assertEquals("1024 / 23930", lod.counter());
        assertFalse(lod.finished());
        assertEquals("", Progress.read(() -> Map.of("stage", "校验并提交远景", "time", 4L), 1).counter());
    }
}
