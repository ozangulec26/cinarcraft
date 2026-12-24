package com.dortlu.emote;
import cinarmenu.anim.Bukulen;
import java.io.InputStream;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;
/** Dans kemiklerini oyuncu modeline aktarır: zırh, pelerin ve eldeki eşya gövdeyle birlikte dans eder. */
public final class EmotePoz {
    private static BobjSkinnedMesh iskelet; private static EmoteRenderBinding.Snapshot son; private static Map<String,Matrix4f> kemik;
    private EmotePoz() {}
    /** dans modeli (ayak merkezli, y yukarı, yüzü +z) ile oyuncu modeli arasındaki dönüşüm; kendisinin tersidir */
    private static Matrix4f donus() { return new Matrix4f().translation(0, 1.5f, 0).scale(1, -1, -1); }
    public static boolean uygula(HumanoidModel<?> m, HumanoidRenderState s) {
        if (!(s instanceof AvatarRenderState a)) return false;
        EmoteRenderBinding.Snapshot k = EmoteRenderBinding.get(a); if (k == null) return false;
        if (iskelet == null) try (InputStream in = EmotePoz.class.getResourceAsStream("/assets/modsoforosbular/emotes/animasyonlar/emoticons/models/entity/default.bobj")) { iskelet = BobjSkinnedMesh.read(in); } catch (Exception e) { return false; }
        if (son != k) { kemik = iskelet.bones(k.clip(), k.frame()); son = k; }
        parca(m.head, "head", null, 0, 0, 0, 0); parca(m.body, "low_body", "body", 6, 0, 0, 0);
        parca(m.rightArm, "right_arm", "low_right_arm", 4, -5, 2, 0); parca(m.leftArm, "left_arm", "low_left_arm", 4, 5, 2, 0);
        parca(m.rightLeg, "right_leg", "low_leg_right", 6, -1.9f, 12, 0); parca(m.leftLeg, "left_leg", "low_left_leg", 6, 1.9f, 12, 0);
        return true;
    }
    private static void parca(ModelPart p, String ust, String alt, float orta, float x, float y, float z) {
        Matrix4f u = kemik.get(ust); if (u == null) return;
        Matrix4f w = donus().mul(u).mul(donus()), t = new Matrix4f(w).translate(x / 16, y / 16, z / 16); Vector3f r = t.getEulerAnglesZYX(new Vector3f());
        p.setPos(t.m30() * 16, t.m31() * 16, t.m32() * 16); p.setRotation(r.x, r.y, r.z);
        float bak = 0; Matrix4f l = alt == null ? null : kemik.get(alt);
        if (l != null) { Matrix4f q = w.invert().mul(donus().mul(l).mul(donus())); bak = Math.clamp((float) Math.atan2(q.m12(), q.m11()), -2.3f, 2.3f); if (Math.abs(bak) < .02f) bak = 0; }
        ((Bukulen) (Object) p).cinar$buk(bak, orta);
    }
}
