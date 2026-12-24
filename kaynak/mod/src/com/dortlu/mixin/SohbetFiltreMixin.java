package com.dortlu.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dünya açılınca çıkan kalabalık yazıları gizler; sadece e4mc adresi ve kopyala düğmesi kalır. */
@Mixin(ChatComponent.class)
public class SohbetFiltreMixin {
    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"), cancellable = true)
    private void dortlu$filtre(Component m, MessageSignature imza, GuiMessageSource kaynak, GuiMessageTag etiket, CallbackInfo ci) {
        String t = m.getString();
        if (t.contains("Local game hosted on domain")) {
            ci.cancel();
            int a = t.indexOf('['), b = t.indexOf(']', a + 1);
            if (a < 0 || b < 0) return;
            String ip = t.substring(a + 1, b);
            ChatComponent c = (ChatComponent) (Object) this;
            c.addClientSystemMessage(Component.literal("Dünyanı arkadaşlarına paylaş!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
            c.addClientSystemMessage(Component.literal("Server IP: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(ip).withStyle(ChatFormatting.AQUA))
                    .append(Component.literal("  [Kopyala]").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withBold(true)
                            .withClickEvent(new ClickEvent.CopyToClipboard(ip))
                            .withHoverEvent(new HoverEvent.ShowText(Component.literal("IP'yi panoya kopyala"))))));
            return;
        }
        if (t.contains("thank you for downloading Terralith") || t.contains("yerel ağda paylaşıldı")
                || t.contains("Adresin:") || t.contains("portunu modemden"))
            ci.cancel();
    }
}
