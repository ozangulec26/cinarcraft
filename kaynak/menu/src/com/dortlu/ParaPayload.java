package com.dortlu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Sunucu → istemci: XP barının üstünde gösterilecek para/arkadaş satırı (§ renk kodlu). */
public record ParaPayload(String metin) implements CustomPacketPayload {
    public static final Type<ParaPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("modsoforosbular", "para"));
    public static final StreamCodec<FriendlyByteBuf, ParaPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ParaPayload::metin, ParaPayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
