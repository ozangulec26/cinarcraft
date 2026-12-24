package com.dortlu.rol;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import static com.dortlu.content.ModContent.id;

public final class RolPaket {
    private RolPaket() { }
    /** istemci → sunucu: sec / guc / ogren / sifirla / ekipman */
    public record Istek(String is, String deger) implements CustomPacketPayload {
        public static final Type<Istek> TYPE = new Type<>(id("rol_istek"));
        public static final StreamCodec<FriendlyByteBuf, Istek> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Istek::is, ByteBufCodecs.STRING_UTF8, Istek::deger, Istek::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
    /** sunucu → istemci: slot -1 = rol seçme ekranını aç, -2 = seviye atladın; diğerleri bekleme süresi */
    public record Durum(int slot, int kalan, int toplam) implements CustomPacketPayload {
        public static final Type<Durum> TYPE = new Type<>(id("rol_durum"));
        public static final StreamCodec<FriendlyByteBuf, Durum> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Durum::slot, ByteBufCodecs.VAR_INT, Durum::kalan, ByteBufCodecs.VAR_INT, Durum::toplam, Durum::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
