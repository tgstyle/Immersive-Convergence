package com.immersiveconvergence.api.manual.client;

public interface ICRecipeRenderer {
    boolean matches(String recipeId);

    int size();

    void render(ICCanvas canvas, ICLayout layout, String recipeId, int x, int y, int mouseX, int mouseY);
}
