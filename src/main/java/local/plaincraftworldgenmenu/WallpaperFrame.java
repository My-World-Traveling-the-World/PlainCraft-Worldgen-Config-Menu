package local.plaincraftworldgenmenu;

/** Pixel bounds of the uncropped 16:9 artwork. An odd spare pixel goes to the right or bottom. */
record WallpaperFrame(int x, int y, int width, int height) {
    static WallpaperFrame fit(int width, int height) {
        int w = Math.min(width, Math.max(1, Math.round(height * 16f / 9)));
        int h = Math.min(height, Math.max(1, Math.round(width * 9f / 16)));
        return new WallpaperFrame((width - w) / 2, (height - h) / 2, w, h);
    }
}
