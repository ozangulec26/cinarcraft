package com.dortlu.takim;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
public final class TakimPaket {
    private TakimPaket() { }
    /** istemciden sunucuya: "ac" veya seçilen taraf */
    public record Sec(String taraf) implements CustomPacketPayload { public static final Type<Sec> TYPE = new Type<>(Identifier.parse("modsoforosbular:taraf_sec")); public static final StreamCodec<FriendlyByteBuf, Sec> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Sec::taraf, Sec::new); @Override public Type<? extends CustomPacketPayload> type() { return TYPE; } }
    /** sunucudan istemciye: kendi tarafın, üyeler (virgüllü) ve ekran açılsın mı */
    public record Durum(String benim, String saldiran, String olu, String kacan, boolean ac) implements CustomPacketPayload { public static final Type<Durum> TYPE = new Type<>(Identifier.parse("modsoforosbular:taraf_durum")); public static final StreamCodec<FriendlyByteBuf, Durum> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Durum::benim, ByteBufCodecs.STRING_UTF8, Durum::saldiran, ByteBufCodecs.STRING_UTF8, Durum::olu, ByteBufCodecs.STRING_UTF8, Durum::kacan, ByteBufCodecs.BOOL, Durum::ac, Durum::new); @Override public Type<? extends CustomPacketPayload> type() { return TYPE; } }
}
