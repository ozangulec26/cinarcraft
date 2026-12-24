package cinarmenu.sahne;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.*;
import com.mojang.renderpearl.api.commands.*;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.textures.*;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.resources.Identifier;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryUtil;
import java.nio.*;import java.util.*;
/** Menü sahnelerinin çizim motoru: HDR hedef, gök, sahne, varlıklar, parlama, ton eşleme, kenar yumuşatma. */
final class Motor {
 static final int KULLAN=GpuTexture.USAGE_RENDER_ATTACHMENT|GpuTexture.USAGE_TEXTURE_BINDING|GpuTexture.USAGE_COPY_SRC;
 private static final VertexFormat KOSE=VertexFormat.builder(0).addAttribute("Position",GpuFormat.RGB32_FLOAT).addAttribute("Uv",GpuFormat.RG32_FLOAT).addAttribute("IsikA",GpuFormat.RGBA16_FLOAT).addAttribute("IsikB",GpuFormat.RGBA16_FLOAT).addAttribute("Merkez",GpuFormat.RGBA16_FLOAT).addAttribute("Renk",GpuFormat.RGBA8_UNORM).build();
 private static final BindGroupLayout VERI=BindGroupLayout.builder().withUniform("SahneVeri",UniformType.UNIFORM_BUFFER).build(),DOKU=BindGroupLayout.builder().withUniform("Doku",UniformType.COMBINED_IMAGE_SAMPLER).build(),
  HEPSI=BindGroupLayout.builder().withUniform("SahneVeri",UniformType.UNIFORM_BUFFER).withUniform("Doku",UniformType.COMBINED_IMAGE_SAMPLER).withUniform("B1",UniformType.COMBINED_IMAGE_SAMPLER).withUniform("B2",UniformType.COMBINED_IMAGE_SAMPLER).withUniform("B3",UniformType.COMBINED_IMAGE_SAMPLER).withUniform("B4",UniformType.COMBINED_IMAGE_SAMPLER).build(),
  IKISI=BindGroupLayout.builder().withUniform("SahneVeri",UniformType.UNIFORM_BUFFER).withUniform("Doku",UniformType.COMBINED_IMAGE_SAMPLER).build();
 private static final ColorTargetState HDR=new ColorTargetState(Optional.empty(),GpuFormat.RGBA16_FLOAT,15),LDR=new ColorTargetState(Optional.empty(),GpuFormat.RGBA8_UNORM,15);
 private static RenderPipeline.Builder k(String ad){return RenderPipeline.builder().withLocation(Identifier.parse("cinarmenu:pipeline/"+ad)).withCull(false).withPrimitiveTopology(PrimitiveTopology.TRIANGLES);}
 private static RenderPipeline tam(String ad,String f,BindGroupLayout g,ColorTargetState c,String def){var b=k(ad).withVertexShader(Identifier.parse("cinarmenu:core/tam")).withFragmentShader(Identifier.parse("cinarmenu:core/"+f)).withBindGroupLayout(g).withColorTargetState(c);if(def!=null)b.withShaderDefine(def);return b.build();}
 private static RenderPipeline kar(String ad,String def,BlendFunction b){return k(ad).withVertexShader(Identifier.parse("cinarmenu:core/sahne")).withFragmentShader(Identifier.parse("cinarmenu:core/sahne")).withShaderDefine(def).withBindGroupLayout(IKISI).withVertexBinding(0,KOSE).withColorTargetState(new ColorTargetState(Optional.of(b),GpuFormat.RGBA16_FLOAT,7)).withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).build();}
 private static final RenderPipeline GOK=k("gok").withVertexShader(Identifier.parse("cinarmenu:core/tam")).withFragmentShader(Identifier.parse("cinarmenu:core/gok")).withBindGroupLayout(VERI).withColorTargetState(HDR).withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).build(),ESIK=tam("esik","kucult",DOKU,HDR,"ESIK"),KUCULT=tam("kucult","kucult",DOKU,HDR,null),SON=tam("son","birlestir",HEPSI,LDR,null),FXAA=tam("fxaa","fxaa",DOKU,LDR,null),
  SAHNE=k("sahne").withVertexShader(Identifier.parse("cinarmenu:core/sahne")).withFragmentShader(Identifier.parse("cinarmenu:core/sahne")).withBindGroupLayout(IKISI).withVertexBinding(0,KOSE).withColorTargetState(HDR).withDepthStencilState(DepthStencilState.DEFAULT).build(),
  SAYDAM=kar("saydam","SAYDAM",BlendFunction.TRANSLUCENT),GOLGE=kar("golge","GOLGE",BlendFunction.TRANSLUCENT),
  EKLE=k("ekle").withVertexShader(Identifier.parse("cinarmenu:core/sahne")).withFragmentShader(Identifier.parse("cinarmenu:core/sahne")).withShaderDefine("EKLE").withBindGroupLayout(IKISI).withVertexBinding(0,KOSE).withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.ADDITIVE),GpuFormat.RGBA16_FLOAT,7)).withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).build();
 static final class Hedef{GpuTexture t;GpuTextureView v;final int w,h;Hedef(String ad,GpuFormat f,int w,int h){this.w=w;this.h=h;var d=RenderSystem.getDevice();t=d.createTexture(ad,KULLAN,f,w,h,1,1);v=d.createTextureView(t);}void kapat(){v.close();t.close();}}
 private Hedef hdr,derin,ldr,son;private Hedef[] b=new Hedef[4];
 private GpuBuffer dortgen;private int dortgenSay;
 private GpuSampler dokuOrnek,yakin,dogru;
 private GpuTexture beyazT;GpuTextureView beyaz;
 record Parca(Orgu o,GpuTextureView doku,int tur){ /** 0 opak, 1 yarı saydam, 2 gölge, 3 ekleme */ Parca(Orgu o,GpuTextureView d,boolean e){this(o,d,e?3:0);}}
 final List<Parca> parca=new ArrayList<>();
/** geçiş: tür, r,g,b, merkez x,y,z */ float[] gecis=new float[7];
 final float[] sis={0,0,0,0};float zaman,titreme=1,kopma,warp,karart,poz=1,gokT,gokT2,gokG;
 private void hazirla(int w,int h){
  var d=RenderSystem.getDevice();
  if(dokuOrnek==null){dokuOrnek=d.createSampler(AddressMode.CLAMP_TO_EDGE,AddressMode.CLAMP_TO_EDGE,FilterMode.NEAREST,FilterMode.NEAREST,1,OptionalDouble.of(4));yakin=d.createSampler(AddressMode.CLAMP_TO_EDGE,AddressMode.CLAMP_TO_EDGE,FilterMode.NEAREST,FilterMode.NEAREST,1,OptionalDouble.of(0));dogru=d.createSampler(AddressMode.CLAMP_TO_EDGE,AddressMode.CLAMP_TO_EDGE,FilterMode.LINEAR,FilterMode.LINEAR,1,OptionalDouble.of(0));
   beyazT=d.createTexture("cinar beyaz",GpuTexture.USAGE_COPY_DST|GpuTexture.USAGE_TEXTURE_BINDING,GpuFormat.RGBA8_UNORM,1,1,1,1);try(NativeImage i=new NativeImage(1,1,false)){i.setPixel(0,0,-1);d.createCommandEncoder().writeToTexture(beyazT,i);}beyaz=d.createTextureView(beyazT);}
  if(hdr!=null&&hdr.w==w&&hdr.h==h)return;kapatHedef();
  hdr=new Hedef("cinar hdr",GpuFormat.RGBA16_FLOAT,w,h);derin=new Hedef("cinar derinlik",GpuFormat.D32_FLOAT,w,h);ldr=new Hedef("cinar ldr",GpuFormat.RGBA8_UNORM,w,h);son=new Hedef("cinar son",GpuFormat.RGBA8_UNORM,w,h);
  for(int i=0;i<4;i++)b[i]=new Hedef("cinar parlama "+i,GpuFormat.RGBA16_FLOAT,Math.max(1,w>>(i+1)),Math.max(1,h>>(i+1)));
 }
 private void kapatHedef(){for(Hedef x:new Hedef[]{hdr,derin,ldr,son,b[0],b[1],b[2],b[3]})if(x!=null)x.kapat();hdr=null;}
 private GpuBuffer dortgenler(int n){
  if(dortgen==null||dortgenSay<n){if(dortgen!=null)dortgen.close();dortgenSay=Math.max(n,8192)*3/2;IntBuffer i=MemoryUtil.memAllocInt(dortgenSay*6);for(int q=0;q<dortgenSay;q++){int a=q*4;i.put(a).put(a+1).put(a+2).put(a).put(a+2).put(a+3);}i.flip();dortgen=RenderSystem.getDevice().createBuffer(()->"cinar dortgen",GpuBuffer.USAGE_INDEX|GpuBuffer.USAGE_COPY_DST,MemoryUtil.memByteBuffer(i));MemoryUtil.memFree(i);}
  return dortgen;
 }
 private void gecis(CommandEncoder ce,Hedef h,RenderPipeline p,GpuBufferSlice veri,GpuTextureView doku,GpuSampler s){
  try(RenderPass r=ce.createRenderPass(()->"cinar gecis",h.v,Optional.empty())){r.setPipeline(RenderSystem.getCompiledPipeline(p));if(veri!=null)r.setUniform("SahneVeri",veri);if(doku!=null)r.setUniform("Doku",doku,s);r.draw(3,1,0,0);}
 }
 GpuTextureView ciz(int w,int h,Kamera k,Sahne[] sahneler){
  double bk=Math.sqrt(3.0e6/((double)w*h));if(bk<1){w=(int)(w*bk);h=(int)(h*bk);} // büyük ekranlarda çizim boyunu sınırla
  hazirla(w,h);var d=RenderSystem.getDevice();var ce=d.createCommandEncoder();
  ByteBuffer u=MemoryUtil.memAlloc(256);k.vp.get(0,u);k.vpi.get(64,u);u.position(128);
  for(float f:new float[]{k.son.x,k.son.y,k.son.z,zaman,kopma,titreme,warp,karart,sis[0],sis[1],sis[2],sis[3],poz,gokT,gokT2,gokG,w,h,1f/w,1f/h,gecis[1],gecis[2],gecis[3],gecis[0],gecis[4],gecis[5],gecis[6],0})u.putFloat(f);u.position(0).limit(240);
  GpuBufferSlice veri=ce.transientMemory().uploadGpu(u,256,GpuBuffer.USAGE_UNIFORM);MemoryUtil.memFree(u);
  List<GpuBufferSlice> yuk=new ArrayList<>();int enb=0;for(var p:parca){p.o.b.flip();yuk.add(p.o.n==0?null:ce.transientMemory().uploadGpu(p.o.b,48,GpuBuffer.USAGE_VERTEX));enb=Math.max(enb,p.o.n/4);}
  GpuBuffer dg=dortgenler(enb);
  try(RenderPass r=ce.createRenderPass(()->"cinar sahne",hdr.v,Optional.empty(),derin.v,OptionalDouble.of(0))){
   var sp=RenderSystem.getCompiledPipeline(SAHNE);
   for(Sahne s:sahneler)if(s!=null){r.setPipeline(sp);r.setUniform("SahneVeri",veri);r.setUniform("Doku",s.atlas.gor,dokuOrnek);r.setVertexBuffer(0,s.kose.slice());r.setIndexBuffer(s.indis,IndexType.INT);r.drawIndexed(s.indisSay,1,0,0,0);
    if(kopma>0&&s.gizliSay>0){r.setVertexBuffer(0,s.gizliKose.slice());r.setIndexBuffer(s.gizliIndis,IndexType.INT);r.drawIndexed(s.gizliSay,1,0,0,0);}}
   for(int tur:new int[]{0,2,1,3}){if(tur==2){r.setPipeline(RenderSystem.getCompiledPipeline(GOK));r.setUniform("SahneVeri",veri);r.draw(3,1,0,0);}
    for(int i=0;i<parca.size();i++){var p=parca.get(i);if(yuk.get(i)==null||p.tur!=tur)continue;r.setPipeline(tur==0?sp:RenderSystem.getCompiledPipeline(tur==1?SAYDAM:tur==2?GOLGE:EKLE));r.setUniform("SahneVeri",veri);r.setUniform("Doku",p.doku==null?beyaz:p.doku,yakin);r.setVertexBuffer(0,yuk.get(i));r.setIndexBuffer(dg,IndexType.INT);r.drawIndexed(p.o.n/4*6,1,0,0,0);}}
  }
  for(int i=0;i<4;i++)gecis(ce,b[i],i==0?ESIK:KUCULT,null,i==0?hdr.v:b[i-1].v,dogru);
  try(RenderPass r=ce.createRenderPass(()->"cinar son",ldr.v,Optional.empty())){r.setPipeline(RenderSystem.getCompiledPipeline(SON));r.setUniform("SahneVeri",veri);r.setUniform("Doku",hdr.v,dogru);for(int i=0;i<4;i++)r.setUniform("B"+(i+1),b[i].v,dogru);r.draw(3,1,0,0);}
  gecis(ce,son,FXAA,null,ldr.v,dogru);
  return son.v;
 }
 GpuSampler ornek(){return dogru;}
}
