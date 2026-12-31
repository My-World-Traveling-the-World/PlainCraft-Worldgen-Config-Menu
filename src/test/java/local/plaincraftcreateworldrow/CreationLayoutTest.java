package local.plaincraftcreateworldrow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import local.plaincraftcreateworldrow.CreationLayout.Box;
import org.junit.jupiter.api.Test;

class CreationLayoutTest {
    @Test
    void optionalModsAndInjectedRowsKeepEveryCardDistinct() {
        for (int width : new int[]{260, 320, 427, 640, 854, 1920}) {
            for (int height : new int[]{200, 240, 360, 540, 1080}) {
                CreationLayout layout = new CreationLayout(width, height);
                for (int count = 1; count <= 7; count++) {
                    for (int extraRows : new int[]{0, 1, 8}) {
                        var game = layout.game(count, 4, extraRows);
                        var occupied = new ArrayList<Box>();
                        occupied.add(game.basics());
                        for (int i = 0; i < count; i++) {
                            Box card = game.card(i, count);
                            assertTrue(card.width() >= 60 && card.height() >= 24);
                            assertTrue(card.x() >= layout.body.x() && card.right() <= layout.body.right());
                            assertTrue(card.bottom() <= game.bottom());
                            for (Box other : occupied) {
                                assertFalse(card.x() < other.right() && other.x() < card.right()
                                        && card.y() < other.bottom() && other.y() < card.bottom());
                            }
                            occupied.add(card);
                        }
                        if (count % 2 == 1) {
                            assertEquals(game.modules().width(), occupied.getLast().width());
                        }
                    }
                }
            }
        }
    }

    @Test
    void smallestVanillaGuiFitsSevenCardsAndDownloadTab() {
        CreationLayout layout = new CreationLayout(320, 240);
        assertTrue(layout.game(7, 4, 0).bottom() <= layout.body.height());
        Box tabs = layout.tabs(4, 320);
        assertTrue(tabs.right() <= 320 - 82 || tabs.y() >= 20);
        assertTrue(tabs.bottom() <= layout.header.bottom());
        assertTrue(layout.cancel.right() < layout.create.x());
        assertTrue(layout.body.bottom() < layout.create.y());
    }
}
