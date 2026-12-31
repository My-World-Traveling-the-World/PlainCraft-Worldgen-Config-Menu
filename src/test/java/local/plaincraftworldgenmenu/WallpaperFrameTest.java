package local.plaincraftworldgenmenu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WallpaperFrameTest {
    @ParameterizedTest
    @CsvSource({"1920,1080", "3840,2160", "3440,1440", "5120,1440", "1024,768", "1280,800",
                "1080,1920", "321,241", "320,240", "853,480", "1921,1080", "1920,1081"})
    void fullImageFitsWithoutCropping(int width, int height) {
        WallpaperFrame f = WallpaperFrame.fit(width, height);
        int right = width - f.x() - f.width();
        int bottom = height - f.y() - f.height();
        assertTrue(f.x() >= 0 && f.y() >= 0 && right >= 0 && bottom >= 0);
        assertTrue(Math.abs(right - f.x()) <= 1 && Math.abs(bottom - f.y()) <= 1);
        assertTrue(width == f.width() || height == f.height());
        assertEquals(f.width() * 9d / 16, f.height(), 0.5);
    }

    @Test
    void allSevenScenesHaveFullReducedAndEdgeTextures() throws IOException {
        for (int i = 1; i <= 7; i++) {
            check("scene-" + i, 1536, 864);
            check("low-" + i, 640, 360);
            check("edge-" + i, 384, 216);
        }
    }

    private void check(String name, int width, int height) throws IOException {
        var image = ImageIO.read(getClass().getResource("/assets/wayfaring_menu/textures/gui/" + name + ".png"));
        assertEquals(width, image.getWidth());
        assertEquals(height, image.getHeight());
    }
}
