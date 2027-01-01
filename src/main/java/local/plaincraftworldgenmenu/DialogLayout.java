package local.plaincraftworldgenmenu;

/** Logical GUI pixels. An overflowing message scrolls above the fixed button row. */
record DialogLayout(int x, int y, int width, int height, int headerHeight, int contentHeight) {
    static final int INSET = 14;
    static final int LINE_HEIGHT = 12;
    static final int BUTTON_HEIGHT = 22;
    private static final int OUTER_MARGIN = 8;
    private static final int FOOTER_HEIGHT = 38;
    private static final int BUTTON_GAP = 8;

    static int panelWidth(int screenWidth) {
        return Math.min(428, screenWidth - 2 * OUTER_MARGIN);
    }

    static DialogLayout fit(int screenWidth, int screenHeight, int titleLines, int messageLines) {
        int width = panelWidth(screenWidth);
        int header = Math.max(34, titleLines * LINE_HEIGHT + 14);
        int body = messageLines == 0 ? 0 : Math.max(40, messageLines * LINE_HEIGHT + 20);
        int maximumHeight = screenHeight - 2 * OUTER_MARGIN;
        int height = Math.min(maximumHeight, header + body + FOOTER_HEIGHT);
        return new DialogLayout((screenWidth - width) / 2, (screenHeight - height) / 2,
                width, height, header, header + body);
    }

    int viewportHeight() {
        return height - FOOTER_HEIGHT;
    }

    int maxScroll() {
        return Math.max(0, contentHeight - viewportHeight());
    }

    int buttonY() {
        return y + viewportHeight() + (FOOTER_HEIGHT - BUTTON_HEIGHT) / 2;
    }

    int buttonWidth(int count) {
        return Math.min(184, (width - 2 * INSET - (count - 1) * BUTTON_GAP) / count);
    }

    int buttonX(int index, int count) {
        int buttonWidth = buttonWidth(count);
        int rowWidth = count * buttonWidth + (count - 1) * BUTTON_GAP;
        return x + (width - rowWidth) / 2 + index * (buttonWidth + BUTTON_GAP);
    }
}
