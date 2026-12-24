package com.dortlu.rol;

import com.google.gson.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.*;
import java.util.*;

/** sekil/*.json kutu modellerini oyunun model parçalarına çevirir. */
public final class SekilYukle {
    public final ModelPart kok; public final Map<String, ModelPart> parca = new HashMap<>(); public final boolean isik; public final Identifier doku, isikDoku;
    private static final Map<String, String> INSAN = Map.of("bas", "head", "govde", "body", "sag_kol", "right_arm", "sol_kol", "left_arm", "sag_bacak", "right_leg", "sol_bacak", "left_leg");
    /** yuva null: hepsi (yaratık); değilse yalnız o yuvanın kutuları ve oyuncu iskeleti adları (zırh) */
    public SekilYukle(ResourceManager rm, String ad, String yuva) {
        String kl = yuva == null ? "yaratik" : "zirh"; doku = Identifier.fromNamespaceAndPath("modsoforosbular", "textures/entity/" + kl + "/" + ad + ".png"); isikDoku = Identifier.fromNamespaceAndPath("modsoforosbular", "textures/entity/" + kl + "/" + ad + "_isik.png");
        JsonObject o; try (Reader r = rm.openAsReader(Identifier.fromNamespaceAndPath("modsoforosbular", "sekil/" + ad + ".json"))) { o = JsonParser.parseReader(r).getAsJsonObject(); } catch (IOException e) { throw new UncheckedIOException(e); }
        float W = o.get("w").getAsFloat(), H = o.get("h").getAsFloat(); isik = o.get("isik").getAsBoolean(); Map<String, Map<String, ModelPart>> cocuk = new HashMap<>(); cocuk.put("", new HashMap<>()); JsonArray p = o.getAsJsonArray("parca"); for (var e : p) cocuk.put(e.getAsJsonArray().get(0).getAsString(), new HashMap<>());
        for (var e : p) {
            JsonArray a = e.getAsJsonArray(); String n = a.get(0).getAsString(), u = a.get(1).getAsString(); List<ModelPart.Cube> k = new ArrayList<>();
            for (var q : a.get(8).getAsJsonArray()) { JsonArray b = q.getAsJsonArray(); if (yuva != null && !b.get(10).getAsString().equals(yuva)) continue; float s = b.get(8).getAsFloat(); k.add(new ModelPart.Cube(b.get(6).getAsInt(), b.get(7).getAsInt(), f(b, 0), f(b, 1), f(b, 2), f(b, 3), f(b, 4), f(b, 5), s, s, s, b.get(9).getAsInt() == 1, W, H, EnumSet.allOf(Direction.class))); }
            ModelPart m = new ModelPart(k, cocuk.get(n)); PartPose z = PartPose.offsetAndRotation(f(a, 2), f(a, 3), f(a, 4), f(a, 5), f(a, 6), f(a, 7)); m.setInitialPose(z); m.loadPose(z); parca.put(n, m); cocuk.get(u).put(yuva != null && u.isEmpty() ? INSAN.getOrDefault(n, n) : n, m);
        }
        if (yuva != null) { ModelPart hat = new ModelPart(List.of(), Map.of()); cocuk.get("bas").put("hat", hat); }
        kok = new ModelPart(List.of(), cocuk.get(""));
    }
    private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }
}
