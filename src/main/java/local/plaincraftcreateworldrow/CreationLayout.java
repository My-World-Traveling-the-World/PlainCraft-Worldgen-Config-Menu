package local.plaincraftcreateworldrow;

/** All dimensions are Minecraft GUI units, after the player's GUI scale. */
final class CreationLayout {
    record Box(int x, int y, int width, int height) {
        int right() {
            return x + width;
        }

        int bottom() {
            return y + height;
        }

        boolean contains(double px, double py) {
            return x <= px && px < right() && y <= py && py < bottom();
        }
    }

    final Box frame;
    final Box header;
    final Box body;
    final Box cancel;
    final Box create;
    final int gap;
    final int padding;
    final int rowHeight;

    CreationLayout(int width, int height) {
        int margin = Math.clamp(Math.min(width / 30, height / 36), 4, 26);
        int w = Math.min(width - 2 * margin, 740);
        int h = Math.min(height - 2 * margin, 450);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        gap = Math.clamp(h / 52, 3, 9);
        padding = Math.clamp(Math.min(w / 32, h / 32), 5, 16);
        rowHeight = Math.clamp(h / 12, 20, 30);
        int footer = rowHeight + padding * 2;
        frame = new Box(x, y, w, h);
        header = new Box(x + 1, y + 1, w - 2, Math.clamp(h / 6, 31, 68));
        int bodyTop = header.bottom() + padding;
        int footerTop = frame.bottom() - footer;
        body = new Box(x + padding, bodyTop, w - padding * 2, footerTop - padding - bodyTop);
        int buttonWidth = Math.min(148, (body.width - gap) / 2);
        cancel = new Box(body.x, footerTop + padding, Math.min(100, buttonWidth), rowHeight);
        create = new Box(body.right() - buttonWidth, cancel.y, buttonWidth, rowHeight);
    }

    Box tabs(int count, int screenWidth) {
        int tabHeight = Math.min(24, rowHeight);
        int y = header.y + (header.height - tabHeight) / 2;
        // Genesis owns the upper-right corner, including the expanded hover area.
        int right = y < 20 ? Math.min(body.right(), screenWidth - 82) : body.right();
        int available = right - body.x - 86;
        if (available < count * 31) {
            y = Math.max(20, y);
            right = body.right();
            available = right - body.x - 78;
        }
        int width = Math.clamp((available + 2) / count - 2, 14, 68) * count + 2 * (count - 1);
        return new Box(right - width, y, width, Math.min(tabHeight, header.bottom() - y - 1));
    }

    /** Body coordinates are relative to the top of the scrollable area. */
    record Game(Box basics, Box modules, int gap, int rows, int bottom) {
        Box card(int index, int count) {
            int row = index / 2;
            int cellWidth = (modules.width - gap) / 2;
            int y = modules.y + row * (modules.height + gap) / rows;
            int next = modules.y + (row + 1) * (modules.height + gap) / rows;
            int x = modules.x + index % 2 * (cellWidth + gap);
            boolean full = index == count - 1 && count % 2 == 1;
            int right = full || index % 2 == 1 ? modules.right() : x + cellWidth;
            return new Box(x, y, right - x, next - y - gap);
        }
    }

    Game game(int cards, int fields, int extraRows) {
        int rows = (cards + 1) / 2;
        int heading = 10 + gap;
        int available = body.height - extraRows * (rowHeight + gap);
        int minBasics = fields * (rowHeight + gap) + 10;
        int minCards = rows * (24 + gap) - gap;
        boolean stacked = cards > 0 && (body.width < 268 || (body.width < 340 && available > 300));
        int leftWidth = cards == 0 ? Math.min(body.width, 300) : (body.width - padding) * 42 / 100;
        int leftX = cards == 0 ? body.x + (body.width - leftWidth) / 2 : body.x;
        if (stacked) {
            int basicsHeight = Math.max(minBasics, (available - 2 * heading - padding) * 42 / 100);
            int cardsY = 2 * heading + basicsHeight + padding;
            int cardsHeight = Math.max(minCards, available - cardsY);
            return new Game(new Box(body.x, heading, body.width, basicsHeight),
                    new Box(body.x, cardsY, body.width, cardsHeight), gap, rows, cardsY + cardsHeight);
        }
        int gridHeight = Math.max(Math.max(minBasics, minCards), available - heading);
        Box basics = new Box(leftX, heading, leftWidth, gridHeight);
        int split = basics.right() + padding;
        return new Game(basics, new Box(split, heading, body.right() - split, gridHeight), gap, rows, basics.bottom());
    }
}
