package cinarmenu.sahne;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import org.lwjgl.system.MemoryUtil;
import java.io.*;import java.nio.*;import java.nio.file.*;import java.util.*;import java.util.zip.GZIPInputStream;
/** Işığı önceden hesaplanmış bir 3B sahne (.csh). */
public final class Sahne {
 public final String ad;public final JsonObject bilgi;
 final Atlas atlas;GpuBuffer kose,indis,gizliKose,gizliIndis;int indisSay,gizliSay;
 private final float[] slo=new float[3];private final int[] sn=new int[3];private final float sad;private final float[] sonda;
 long zaman;final Yuru yuru;
 static final Path DEV=System.getProperty("cinar.dev")==null?null:Path.of(System.getProperty("cinar.dev"));
 static Sahne yukle(String ad){try{return new Sahne(ad);}catch(IOException e){throw new UncheckedIOException(e);}}
 private Sahne(String ad)throws IOException{
  this.ad=ad;byte[] h;
  if(DEV!=null&&Files.exists(DEV.resolve(ad+".csh"))){Path p=DEV.resolve(ad+".csh");zaman=Files.getLastModifiedTime(p).toMillis();h=new GZIPInputStream(Files.newInputStream(p)).readAllBytes();}
  else if(ad.equals("sonyer"))h=new GZIPInputStream(Files.newInputStream(SonYer.DOSYA)).readAllBytes();
  else try(var in=Sahne.class.getResourceAsStream("/assets/cinarmenu/sahne/"+ad+".csh")){h=new GZIPInputStream(in).readAllBytes();}
  ByteBuffer b=ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN);b.position(4);byte[] j=new byte[b.getInt()];b.get(j);bilgi=JsonParser.parseString(new String(j,"UTF-8")).getAsJsonObject();
  List<String> tx=new ArrayList<>();int nt=b.getInt();for(int i=0;i<nt;i++){byte[] s=new byte[b.getShort()];b.get(s);tx.add(new String(s,"UTF-8"));}
  atlas=new Atlas(tx);int nf=b.getInt();
  ByteBuffer[] K={MemoryUtil.memAlloc(48*4*4096),MemoryUtil.memAlloc(48*4*4096)};IntBuffer[] I={MemoryUtil.memAllocInt(6*4096),MemoryUtil.memAllocInt(6*4096)};int[] vs={0,0};
  float[] P=new float[12],U=new float[8],e=new float[3],c=new float[3],n=new float[3];Random rr=new Random(7);Map<Long,Float> rnd=new HashMap<>();
  for(int f=0;f<nf;f++){
   for(int i=0;i<12;i++)P[i]=b.getFloat();for(int i=0;i<8;i++)U[i]=b.getFloat();float[] y=atlas.yer[b.getShort()];int tr=b.get()&255,tg=b.get()&255,tb=b.get()&255;
   for(int i=0;i<3;i++)e[i]=b.getFloat();for(int i=0;i<3;i++)c[i]=b.getFloat();for(int i=0;i<3;i++)n[i]=b.getFloat();int giz=b.get(),nu=b.get(),nv=b.get(),iki=b.get();
   float em=e[0]+e[1]+e[2];boolean doku=tx.get(0)!=null&&em>0&&iki==1;byte bayrak=(byte)(em>0?(iki==1?128:20):255);
   long an=((long)Math.floor(c[0]*4)&0xfffff)<<40|((long)Math.floor(c[1]*4)&0xfffff)<<20|((long)Math.floor(c[2]*4)&0xfffff);float rn=rnd.computeIfAbsent(an,q->.02f+.96f*rr.nextFloat());
   int q=giz;int nk=(nu+1)*(nv+1);
   if(K[q].remaining()<48*nk){ByteBuffer z=MemoryUtil.memAlloc(K[q].capacity()*2);K[q].flip();z.put(K[q]);MemoryUtil.memFree(K[q]);K[q]=z;}
   if(I[q].remaining()<6*nu*nv){IntBuffer z=MemoryUtil.memAllocInt(I[q].capacity()*2);I[q].flip();z.put(I[q]);MemoryUtil.memFree(I[q]);I[q]=z;}
   for(int v=0;v<=nv;v++)for(int u=0;u<=nu;u++){float s=u/(float)nu,t=v/(float)nv;ByteBuffer o=K[q];
    for(int i=0;i<3;i++)o.putFloat((P[i]*(1-s)+P[3+i]*s)*(1-t)+(P[9+i]*(1-s)+P[6+i]*s)*t);
    float uu=(U[0]*(1-s)+U[2]*s)*(1-t)+(U[6]*(1-s)+U[4]*s)*t,vv=(U[1]*(1-s)+U[3]*s)*(1-t)+(U[7]*(1-s)+U[5]*s)*t;
    o.putFloat(y[0]+y[2]*(.02f+uu*.99750f)/16f).putFloat(y[1]+y[3]*(.02f+vv*.99750f)/16f);
    if(giz==0){short a0=b.getShort(),a1=b.getShort(),a2=b.getShort(),b0=b.getShort(),b1=b.getShort(),b2=b.getShort();
     if(em>0){o.putShort(Orgu.h(e[0])).putShort(Orgu.h(e[1])).putShort(Orgu.h(e[2])).putShort((short)0);o.putLong(0);}
     else{o.putShort(a0).putShort(a1).putShort(a2).putShort((short)0).putShort(b0).putShort(b1).putShort(b2).putShort(Orgu.h(1));}
    }else{float k=.05f+.05f*(n[1]*.5f+.5f)+.03f*Math.abs(n[0]);if(em>0)o.putShort(Orgu.h(e[0])).putShort(Orgu.h(e[1])).putShort(Orgu.h(e[2]));else o.putShort(Orgu.h(k*.8f)).putShort(Orgu.h(k)).putShort(Orgu.h(k*1.7f));o.putShort((short)0);o.putShort(Orgu.h(em>0?0:k*1.6f)).putShort(Orgu.h(em>0?0:k*.8f)).putShort(Orgu.h(em>0?0:k*.3f)).putShort(Orgu.h(1));}
    o.putShort(Orgu.h(c[0])).putShort(Orgu.h(c[1])).putShort(Orgu.h(c[2])).putShort(Orgu.h(rn));o.put((byte)tr).put((byte)tg).put((byte)tb).put(bayrak);}
   for(int v=0;v<nv;v++)for(int u=0;u<nu;u++){int a=vs[q]+v*(nu+1)+u;I[q].put(a).put(a+1).put(a+nu+2).put(a).put(a+nu+2).put(a+nu+1);}
   vs[q]+=nk;
  }
  for(int i=0;i<3;i++)slo[i]=b.getFloat();for(int i=0;i<3;i++)sn[i]=b.getInt();sad=b.getFloat();sonda=new float[sn[0]*sn[1]*sn[2]*36];for(int i=0;i<sonda.length;i++)sonda[i]=Float.float16ToFloat(b.getShort());yuru=new Yuru(b);
  var dev=RenderSystem.getDevice();
  K[0].flip();K[1].flip();indisSay=I[0].position();gizliSay=I[1].position();I[0].flip();I[1].flip();
  kose=dev.createBuffer(()->"cinar kose",GpuBuffer.USAGE_VERTEX|GpuBuffer.USAGE_COPY_DST,K[0]);indis=dev.createBuffer(()->"cinar indis",GpuBuffer.USAGE_INDEX|GpuBuffer.USAGE_COPY_DST,MemoryUtil.memByteBuffer(I[0]));
  if(gizliSay>0){gizliKose=dev.createBuffer(()->"cinar gizli",GpuBuffer.USAGE_VERTEX|GpuBuffer.USAGE_COPY_DST,K[1]);gizliIndis=dev.createBuffer(()->"cinar gizli i",GpuBuffer.USAGE_INDEX|GpuBuffer.USAGE_COPY_DST,MemoryUtil.memByteBuffer(I[1]));}
  for(var k:K)MemoryUtil.memFree(k);for(var i:I)MemoryUtil.memFree(i);
 }
 /** (x,y,z) noktasında, n yönündeki yüzeye gelen ışık: 0-2 A grubu, 3-5 B grubu */
 void sonda(float x,float y,float z,float nx,float ny,float nz,float[] o){
  float fx=kis((x-slo[0])/sad,sn[0]),fy=kis((y-slo[1])/sad,sn[1]),fz=kis((z-slo[2])/sad,sn[2]);int ix=Math.min((int)fx,sn[0]-2),iy=Math.min((int)fy,sn[1]-2),iz=Math.min((int)fz,sn[2]-2);fx-=ix;fy-=iy;fz-=iz;
  float l=nx*nx+ny*ny+nz*nz;if(l<1e-6f)l=1;Arrays.fill(o,0);
  for(int k=0;k<8;k++){float w=((k&1)==0?1-fx:fx)*((k&2)==0?1-fy:fy)*((k&4)==0?1-fz:fz);if(w<=0)continue;int i=(((iy+(k>>1&1))*sn[2]+iz+(k>>2&1))*sn[0]+ix+(k&1))*36;
   yuz(o,i+(nx>0?0:6),w*nx*nx/l);yuz(o,i+(ny>0?12:18),w*ny*ny/l);yuz(o,i+(nz>0?24:30),w*nz*nz/l);}
 }
 private void yuz(float[] o,int i,float w){if(w>0)for(int c=0;c<6;c++)o[c]+=w*sonda[i+c];}
 private static float kis(float f,int n){return Math.max(0,Math.min(n-1.001f,f));}
 float[] dizi(String k){var a=bilgi.getAsJsonArray(k);return a==null?null:d(a);}
 static float[] d(JsonArray a){float[] r=new float[a.size()];for(int i=0;i<r.length;i++)r[i]=a.get(i).getAsFloat();return r;}
 float[][] dizi2(String k){var a=bilgi.getAsJsonArray(k);if(a==null)return new float[0][];float[][] r=new float[a.size()][];for(int i=0;i<r.length;i++)r[i]=a.get(i).isJsonArray()?d(a.get(i).getAsJsonArray()):new float[]{a.get(i).getAsFloat()};return r;}
 float sayi(String k,float v){return bilgi.has(k)?bilgi.get(k).getAsFloat():v;}
 void kapat(){kose.close();indis.close();if(gizliKose!=null){gizliKose.close();gizliIndis.close();}atlas.kapat();}
}
