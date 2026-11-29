package com.immersiveconvergence.core.manual.multiblock;

public final class ViewState {
    private static final float DEFAULT_YAW = 45.0F;
    private static final float DEFAULT_PITCH = 30.0F;
    private static final float MAX_PITCH = 85.0F;
    private static final float MIN_ZOOM = 0.4F;
    private static final float MAX_ZOOM = 4.0F;
    private static final float ZOOM_STEP = 0.15F;
    private static final float ORBIT_SCALE = 0.5F;

    private final int sizeY;
    private float yaw = DEFAULT_YAW;
    private float pitch = DEFAULT_PITCH;
    private float zoom = 1.0F;
    private int layer = -1;
    private boolean formed;
    private int highlight = -1;
    private int materialScroll;

    public ViewState(int sizeY) { this.sizeY = sizeY; }

    public float yaw() { return yaw; }

    public float pitch() { return pitch; }

    public float zoom() { return zoom; }

    public int layer() { return layer; }

    public boolean formed() { return formed; }

    public int highlight() { return highlight; }

    public int materialScroll() { return materialScroll; }

    public void orbit(float dx, float dy) {
        yaw = ((yaw + dx * ORBIT_SCALE) % 360.0F + 360.0F) % 360.0F;
        pitch = Math.max(-MAX_PITCH, Math.min(MAX_PITCH, pitch + dy * ORBIT_SCALE));
    }

    public void zoom(float wheelSteps) { zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom + wheelSteps * ZOOM_STEP)); }

    public void layerUp() { layer = Math.min(sizeY - 1, layer + 1); }

    public void layerDown() { layer = Math.max(-1, layer - 1); }

    public void showAllLayers() { layer = -1; }

    public void toggleFormed() { formed = !formed; }

    public void reset() {
        yaw = DEFAULT_YAW;
        pitch = DEFAULT_PITCH;
        zoom = 1.0F;
        layer = -1;
        formed = false;
        highlight = -1;
        materialScroll = 0;
    }

    public boolean layerHidden(int y) { return layer != -1 && layer != y; }

    public void highlight(int materialIndex) { highlight = highlight == materialIndex ? -1 : materialIndex; }

    public void scrollMaterials(int delta, int rows, int visible) { materialScroll = Math.max(0, Math.min(Math.max(0, rows - visible), materialScroll + delta)); }
}
