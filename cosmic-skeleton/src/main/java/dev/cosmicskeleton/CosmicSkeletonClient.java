package dev.cosmicskeleton;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

public class CosmicSkeletonClient implements ClientModInitializer {
    public static final String MOD_ID = "cosmicskeleton";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Identifier TEXTURE_ID = Identifier.fromNamespaceAndPath(MOD_ID, "skin");

    private static final ClientAsset.Texture BODY = new ClientAsset.ResourceTexture(TEXTURE_ID, TEXTURE_ID);
    private static final SkinPainter PAINTER = new SkinPainter();
    private static final long START = System.nanoTime();
    private static DynamicTexture texture;
    private static volatile boolean dirty = true;

    @Override
    public void onInitializeClient() {
        CosmicConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(CosmicSkeletonClient::tick);
        registerCommands();
        LOGGER.info("Cosmic Skeleton carregado. Use /cosmicskeleton para configurar.");
    }

    public static ClientAsset.Texture body() {
        return BODY;
    }

    public static boolean shouldApply(Entity entity) {
        CosmicConfig cfg = CosmicConfig.get();
        if (!cfg.enabled || texture == null) return false;
        return cfg.everyone || entity == Minecraft.getInstance().player;
    }

    private static void tick(Minecraft mc) {
        CosmicConfig cfg = CosmicConfig.get();
        if (!cfg.enabled || mc.player == null) return;

        if (texture == null) {
            NativeImage image = new NativeImage(NativeImage.Format.RGBA, 64, 64, true);
            texture = new DynamicTexture(() -> "cosmicskeleton skin", image);
            mc.getTextureManager().register(TEXTURE_ID, texture);
            dirty = true;
        }
        if (dirty) {
            PAINTER.rebuild(cfg.slim, cfg.hood, cfg.robe);
            dirty = false;
        }
        NativeImage img = texture.getPixels();
        if (img == null) return;
        float t = (System.nanoTime() - START) / 1.0e9f * cfg.speed;
        PAINTER.paint(img, t, cfg);
        texture.upload();
    }

    // ---------------------------------------------------------------- comandos

    private static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommands.literal("cosmicskeleton");

            root.then(toggle("enabled", v -> CosmicConfig.get().enabled = v));
            root.then(toggle("hood", v -> CosmicConfig.get().hood = v));
            root.then(toggle("robe", v -> CosmicConfig.get().robe = v));
            root.then(toggle("slim", v -> CosmicConfig.get().slim = v));
            root.then(toggle("everyone", v -> CosmicConfig.get().everyone = v));

            root.then(ClientCommands.literal("palette")
                    .then(choice("cosmic", "Paleta: cósmica", () -> CosmicConfig.get().rainbow = false))
                    .then(choice("rainbow", "Paleta: arco-íris", () -> CosmicConfig.get().rainbow = true)));

            root.then(ClientCommands.literal("skull")
                    .then(choice("bone", "Crânio: osso claro", () -> CosmicConfig.get().cosmicSkull = false))
                    .then(choice("cosmic", "Crânio: cósmico", () -> CosmicConfig.get().cosmicSkull = true)));

            root.then(ClientCommands.literal("speed")
                    .then(ClientCommands.argument("value", FloatArgumentType.floatArg(0.1f, 5f))
                            .executes(ctx -> {
                                float v = FloatArgumentType.getFloat(ctx, "value");
                                return apply(ctx, "Velocidade: " + v, () -> CosmicConfig.get().speed = v);
                            })));

            dispatcher.register(root);
        });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> toggle(String name, Consumer<Boolean> setter) {
        return ClientCommands.literal(name)
                .then(ClientCommands.literal("on")
                        .executes(ctx -> apply(ctx, name + ": ligado", () -> setter.accept(true))))
                .then(ClientCommands.literal("off")
                        .executes(ctx -> apply(ctx, name + ": desligado", () -> setter.accept(false))));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> choice(String name, String msg, Runnable action) {
        return ClientCommands.literal(name).executes(ctx -> apply(ctx, msg, action));
    }

    private static int apply(CommandContext<FabricClientCommandSource> ctx, String msg, Runnable action) {
        action.run();
        CosmicConfig.save();
        dirty = true;
        ctx.getSource().sendFeedback(Component.literal("[Cosmic Skeleton] " + msg));
        return 1;
    }
}
