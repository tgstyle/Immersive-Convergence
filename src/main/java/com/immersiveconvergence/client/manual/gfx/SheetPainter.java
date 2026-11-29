package com.immersiveconvergence.client.manual.gfx;

public final class SheetPainter {
    private final ManualCanvas canvas;

    public SheetPainter(ManualCanvas canvas) {
        this.canvas = canvas;
    }

    public void blit(Region r, int x, int y) {
        canvas.drawTexture(r.sheet, x, y, r.u, r.v, r.w, r.h, r.sheetW, r.sheetH);
    }

    public void blitState(Region r, int state, int count, int x, int y) {
        blit(r.state(state, count), x, y);
    }

    public void nineSlice(Region r, int x, int y, int w, int h) {
        int b = r.border;
        if (w < 2 * b || h < 2 * b) {
            return;
        }
        int innerW = w - 2 * b;
        int innerH = h - 2 * b;
        int cw = r.w - 2 * b;
        int ch = r.h - 2 * b;
        int right = r.u + r.w - b;
        int bottom = r.v + r.h - b;
        piece(r, r.u, r.v, b, b, x, y);
        piece(r, right, r.v, b, b, x + w - b, y);
        piece(r, r.u, bottom, b, b, x, y + h - b);
        piece(r, right, bottom, b, b, x + w - b, y + h - b);
        if (cw <= 0 || ch <= 0) {
            return;
        }
        for (int dx = 0; dx < innerW; dx += cw) {
            int pw = Math.min(cw, innerW - dx);
            piece(r, r.u + b, r.v, pw, b, x + b + dx, y);
            piece(r, r.u + b, bottom, pw, b, x + b + dx, y + h - b);
        }
        for (int dy = 0; dy < innerH; dy += ch) {
            int ph = Math.min(ch, innerH - dy);
            piece(r, r.u, r.v + b, b, ph, x, y + b + dy);
            piece(r, right, r.v + b, b, ph, x + w - b, y + b + dy);
            for (int dx = 0; dx < innerW; dx += cw) {
                piece(r, r.u + b, r.v + b, Math.min(cw, innerW - dx), ph, x + b + dx, y + b + dy);
            }
        }
    }

    public void tile(Region r, int x, int y, int w, int h) {
        if (r.w <= 0 || r.h <= 0) {
            return;
        }
        for (int dy = 0; dy < h; dy += r.h) {
            int ph = Math.min(r.h, h - dy);
            for (int dx = 0; dx < w; dx += r.w) {
                piece(r, r.u, r.v, Math.min(r.w, w - dx), ph, x + dx, y + dy);
            }
        }
    }

    private void piece(Region r, int u, int v, int w, int h, int x, int y) {
        canvas.drawTexture(r.sheet, x, y, u, v, w, h, r.sheetW, r.sheetH);
    }
}
