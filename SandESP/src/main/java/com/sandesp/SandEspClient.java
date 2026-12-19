package com.sandesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.client.render.DrawStyle;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class SandEspClient implements ClientModInitializer {
    private static final int RADIUS = 64;
    private static final int MAX_MARKERS = 700;
    private static final int YELLOW = 0xFFFFD21C;
    private static final int TRACE = 0xFFFFA500;
    private static final List<BlockPos> SAND = new ArrayList<>();
    private static boolean enabled = true;
    private static KeyBinding toggleKey;
    private static int scanCooldown = 0;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sandesp.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) enabled = !enabled;
            if (!enabled || client.player == null || client.world == null) {
                SAND.clear();
                return;
            }
            if (++scanCooldown >= 10) {
                scanCooldown = 0;
                scan(client);
            }
            drawMarkers(client);
        });
    }

    private static void scan(MinecraftClient client) {
        SAND.clear();
        BlockPos origin = client.player.getBlockPos();
        int r2 = RADIUS * RADIUS;
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int minY = Math.max(client.world.getBottomY(), origin.getY() - RADIUS);
        int maxY = Math.min(client.world.getTopYInclusive(), origin.getY() + RADIUS);

        for (int x = origin.getX() - RADIUS; x <= origin.getX() + RADIUS; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = origin.getZ() - RADIUS; z <= origin.getZ() + RADIUS; z++) {
                    int dx = x - origin.getX();
                    int dy = y - origin.getY();
                    int dz = z - origin.getZ();
                    if (dx * dx + dy * dy + dz * dz > r2) continue;
                    pos.set(x, y, z);
                    if (!client.world.isChunkLoaded(pos)) continue;
                    var state = client.world.getBlockState(pos);
                    if (state.isOf(Blocks.SAND) || state.isOf(Blocks.RED_SAND)) {
                        SAND.add(pos.toImmutable());
                        if (SAND.size() >= MAX_MARKERS) return;
                    }
                }
            }
        }
    }

    private static void drawMarkers(MinecraftClient client) {
        Vec3d eye = client.player.getEyePos();
        for (BlockPos block : SAND) {
            Box box = new Box(block);
            GizmoDrawing.box(box, DrawStyle.stroked(YELLOW, 2.0f));
            Vec3d center = Vec3d.ofCenter(block);
            GizmoDrawing.line(eye, center, TRACE, 2.0f);
        }
    }
}
