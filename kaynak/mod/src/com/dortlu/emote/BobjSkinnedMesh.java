package com.dortlu.emote;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** CPU skinned BOBJ mesh. Format and bind-pose convention follow McHorse BOBJLoader/BOBJBone (GPL-3.0). */
public final class BobjSkinnedMesh {
    public interface VertexSink {
        void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz);
    }
    private record Weight(int bone, float amount) {}
    private record Vertex(float x, float y, float z, List<Weight> weights) {}
    private record Corner(int vertex, int uv, int normal) {}
    private record Triangle(Corner a, Corner b, Corner c) {}
    private static final class Bone {
        String name, parentName;
        int parent = -1;
        Matrix4f bind, inverse, relative, world = new Matrix4f(), skin = new Matrix4f();
        float[] translation = new float[3], rotation = new float[3], scale = {1,1,1};
    }
    private final List<Bone> bones = new ArrayList<>();
    private final Map<String,Integer> boneIds = new HashMap<>();
    private final List<Vertex> vertices = new ArrayList<>();
    private final List<float[]> uvs = new ArrayList<>(), normals = new ArrayList<>();
    private final List<Triangle> triangles = new ArrayList<>();

    public static BobjSkinnedMesh read(InputStream input) throws IOException {
        BobjSkinnedMesh model = new BobjSkinnedMesh();
        BufferedReader lines = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        String line;
        while ((line = lines.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.charAt(0) == '#') continue;
            String[] p = line.split("\\s+");
            try {
                switch (p[0]) {
                    case "arm_bone" -> {
                        Bone b = new Bone(); b.name = p[1];
                        // Root bones have an empty parent field, represented by double whitespace.
                        int matrixStart = p.length == 21 ? 5 : 6;
                        b.parentName = matrixStart == 5 ? "" : p[2];
                        float[] m = new float[16];
                        for (int i = 0; i < 16; i++) m[i] = Float.parseFloat(p[i+matrixStart]);
                        b.bind = new Matrix4f().set(m).transpose();
                        b.inverse = new Matrix4f(b.bind).invert();
                        model.boneIds.put(b.name, model.bones.size()); model.bones.add(b);
                    }
                    case "v" -> model.vertices.add(new Vertex(Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3]), new ArrayList<>()));
                    case "vw" -> {
                        if (model.vertices.isEmpty()) throw new IOException("Weight without vertex");
                        float weight = Float.parseFloat(p[2]);
                        Integer id = model.boneIds.get(p[1]);
                        if (id != null && weight > 0.00001f) model.vertices.getLast().weights.add(new Weight(id, weight));
                    }
                    case "vt" -> model.uvs.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2])});
                    case "vn" -> model.normals.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                    case "f" -> {
                        Corner first = corner(p[1]), prev = corner(p[2]);
                        for (int i = 3; i < p.length; i++) {
                            Corner next = corner(p[i]); model.triangles.add(new Triangle(first, prev, next)); prev = next;
                        }
                    }
                }
            } catch (RuntimeException ex) { throw new IOException("Invalid BOBJ line: " + line, ex); }
        }
        for (Bone b : model.bones) {
            Integer parent = model.boneIds.get(b.parentName);
            b.parent = parent == null ? -1 : parent;
            b.relative = b.parent < 0 ? new Matrix4f(b.bind) : new Matrix4f(model.bones.get(b.parent).inverse).mul(b.bind);
        }
        return model;
    }
    private static Corner corner(String data) {
        String[] p = data.split("/");
        return new Corner(Integer.parseInt(p[0])-1, p.length > 1 && !p[1].isEmpty() ? Integer.parseInt(p[1])-1 : -1,
            p.length > 2 && !p[2].isEmpty() ? Integer.parseInt(p[2])-1 : -1);
    }

    public int boneCount() { return bones.size(); }
    public int triangleCount() { return triangles.size(); }

    /** Samples channels in Blender frames, computes parent-relative bone matrices, and emits triangles. */
    public synchronized void draw(BobjAnimations.Clip clip, double frame, VertexSink sink) {
        pose(clip, frame);
        // Entity render types use quad topology; duplicate the final corner as a degenerate fourth vertex.
        for (Triangle t : triangles) { emit(t.a, sink); emit(t.b, sink); emit(t.c, sink); emit(t.c, sink); }
    }
    /** Kemiklerin o kareki hareketi (duruş uzayından), adıyla. */
    public synchronized Map<String,Matrix4f> bones(BobjAnimations.Clip clip, double frame) {
        pose(clip, frame);
        Map<String,Matrix4f> out = new HashMap<>();
        for (Bone b : bones) out.put(b.name, new Matrix4f(b.skin));
        return out;
    }
    private void pose(BobjAnimations.Clip clip, double frame) {
        for (Bone b : bones) { Arrays.fill(b.translation, 0); Arrays.fill(b.rotation, 0); Arrays.fill(b.scale, 1); }
        if (clip != null) for (BobjAnimations.Channel c : clip.channels()) {
            Integer id = boneIds.get(c.bone());
            if (id == null || c.axis() < 0 || c.axis() > 2) continue;
            Bone b = bones.get(id);
            float value = (float)c.sample(frame);
            switch (c.property()) {
                case "location" -> b.translation[c.axis()] = value;
                case "rotation" -> b.rotation[c.axis()] = value;
                case "scale" -> b.scale[c.axis()] = value;
            }
        }
        for (int i = 0; i < bones.size(); i++) compute(i, new boolean[bones.size()]);
    }
    private void compute(int i, boolean[] active) {
        Bone b = bones.get(i);
        if (active[i]) throw new IllegalStateException("BOBJ bone cycle");
        active[i] = true;
        Matrix4f local = new Matrix4f(b.relative).translate(b.translation[0], b.translation[1], b.translation[2])
            .rotateZ(b.rotation[2]).rotateY(b.rotation[1]).rotateX(b.rotation[0])
            .scale(b.scale[0], b.scale[1], b.scale[2]);
        if (b.parent >= 0) {
            // File order is parent first for these assets; recurse for arbitrary valid BOBJ ordering.
            if (b.parent >= i) compute(b.parent, active);
            b.world.set(bones.get(b.parent).world).mul(local);
        } else b.world.set(local);
        b.skin.set(b.world).mul(b.inverse);
        active[i] = false;
    }
    private void emit(Corner c, VertexSink sink) {
        Vertex v = vertices.get(c.vertex);
        Vector3f position = new Vector3f();
        Vector3f normal = new Vector3f();
        float[] n = c.normal < 0 ? new float[]{0, 1, 0} : normals.get(c.normal);
        float total = 0;
        for (Weight w : v.weights) {
            Matrix4f m = bones.get(w.bone).skin;
            Vector3f p = m.transformPosition(new Vector3f(v.x, v.y, v.z));
            Vector3f q = m.transformDirection(new Vector3f(n[0], n[1], n[2]));
            position.fma(w.amount, p); normal.fma(w.amount, q); total += w.amount;
        }
        if (total == 0) { position.set(v.x, v.y, v.z); normal.set(n[0], n[1], n[2]); }
        else { position.div(total); normal.div(total); }
        normal.normalize();
        float[] uv = c.uv < 0 ? new float[]{0,0} : uvs.get(c.uv);
        sink.vertex(position.x, position.y, position.z, uv[0], 1-uv[1], normal.x, normal.y, normal.z);
    }
}
