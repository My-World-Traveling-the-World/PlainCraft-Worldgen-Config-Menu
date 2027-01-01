package local.plaincraftworldgenmenu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DialogLayoutTest {
    @Test
    void wrappedWarningAndButtonsStayInsideNarrowAndWideWindows() {
        int[][] screens = {{128, 82}, {160, 120}, {320, 240}, {359, 236}, {854, 480}, {1920, 1080}};
        for (int[] screen : screens) {
            DialogLayout layout = DialogLayout.fit(screen[0], screen[1], 2, 3);
            assertTrue(layout.x() >= 0 && layout.y() >= 0);
            assertTrue(layout.x() + layout.width() <= screen[0]);
            assertTrue(layout.y() + layout.height() <= screen[1]);
            assertTrue(layout.buttonX(0, 2) >= layout.x());
            assertTrue(layout.buttonX(0, 2) + layout.buttonWidth(2) < layout.buttonX(1, 2));
            assertTrue(layout.buttonX(1, 2) + layout.buttonWidth(2) <= layout.x() + layout.width());
            assertTrue(layout.buttonY() >= layout.y() + layout.viewportHeight());
            assertTrue(layout.buttonY() + DialogLayout.BUTTON_HEIGHT < layout.y() + layout.height());
        }
    }

    @Test
    void longNameCanScrollToLastLineWithoutMovingActions() {
        DialogLayout shortMessage = DialogLayout.fit(320, 180, 1, 12);
        DialogLayout longMessage = DialogLayout.fit(320, 180, 1, 60);
        assertTrue(shortMessage.maxScroll() > 0);
        assertEquals(shortMessage.buttonY(), longMessage.buttonY());
        assertEquals(longMessage.contentHeight(), longMessage.maxScroll() + longMessage.viewportHeight());
        assertEquals(0, DialogLayout.fit(400, 240, 1, 2).maxScroll());
    }

    @Test
    void linkWithWrappedHeadingKeepsAllThreeActionsBelowTheScrollableText() {
        DialogLayout link = DialogLayout.fit(240, 150, 8, 15);
        assertTrue(link.headerHeight() >= 8 * DialogLayout.LINE_HEIGHT);
        assertTrue(link.contentHeight() >= (8 + 15) * DialogLayout.LINE_HEIGHT);
        assertEquals(link.contentHeight(), link.maxScroll() + link.viewportHeight());
        assertTrue(link.buttonY() >= link.y() + link.viewportHeight());
        for (int i = 1; i < 3; i++) {
            assertTrue(link.buttonX(i - 1, 3) + link.buttonWidth(3) < link.buttonX(i, 3));
        }
        assertTrue(link.buttonX(2, 3) + link.buttonWidth(3) <= link.x() + link.width());
    }
}
