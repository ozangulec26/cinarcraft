package cinarmenu.sahne;
import org.joml.*;
/** Yumuşak geçişli kamera. */
public final class Kamera {
 public final float[] p={0,2,6},h={0,1.6f,0};public float fov=46;
 final float[] sag=new float[3],ust=new float[3],on=new float[3];
 final Matrix4f vp=new Matrix4f(),vpi=new Matrix4f();
 private final float[] p0=new float[3],h0=new float[3];private float f0;private float[] ph,hh;private float fh,t=1,sure=1;
 void koy(float[] a,float[] b,float f){for(int i=0;i<3;i++){p[i]=a[i];h[i]=b[i];}fov=f;t=1;ph=null;}
 void git(float[] a,float[] b,float f,float s){System.arraycopy(p,0,p0,0,3);System.arraycopy(h,0,h0,0,3);f0=fov;ph=a.clone();hh=b.clone();fh=f;t=0;sure=s;}
 public boolean gidiyorMu(){return gidiyor();}
 boolean gidiyor(){return ph!=null&&t<1;}
 void tik(float dt){
  if(ph==null)return;t=java.lang.Math.min(1,t+dt/sure);float k=t<.5f?4*t*t*t:1-(float)java.lang.Math.pow(-2*t+2,3)/2;
  for(int i=0;i<3;i++){p[i]=p0[i]+(ph[i]-p0[i])*k;h[i]=h0[i]+(hh[i]-h0[i])*k;}fov=f0+(fh-f0)*k;if(t>=1)ph=null;
 }
 void hesapla(float oran,float sx,float sy,float egim){
  Vector3f g=new Vector3f(p[0],p[1],p[2]),b=new Vector3f(h[0],h[1],h[2]),d=new Vector3f(b).sub(g);float uz=d.length();d.normalize();
  Vector3f s=new Vector3f(d).cross(0,1,0).normalize(),u=new Vector3f(s).cross(d);
  g.add(new Vector3f(s).mul(sx)).add(new Vector3f(u).mul(sy)); // fareyle hafif paralaks
  d.set(b).sub(g).normalize();s.set(d).cross(0,1,0).normalize();u.set(s).cross(d);
  if(egim!=0){Quaternionf q=new Quaternionf().rotationAxis(egim,d);s.rotate(q);u.rotate(q);}
  son.set(g);sag[0]=s.x;sag[1]=s.y;sag[2]=s.z;ust[0]=u.x;ust[1]=u.y;ust[2]=u.z;on[0]=d.x;on[1]=d.y;on[2]=d.z;
  vp.identity().setPerspective((float)java.lang.Math.toRadians(fov),oran,400f,.05f,true).mul(new Matrix4f().setLookAt(g.x,g.y,g.z,g.x+d.x,g.y+d.y,g.z+d.z,u.x,u.y,u.z));
  vp.invert(vpi);
 }
 final Vector3f son=new Vector3f();
 /** ekran (0..1, üst sol) -> dünya ışını */
 float[] isin(double mx,double my){Vector4f a=new Vector4f((float)(mx*2-1),(float)(1-my*2),.5f,1).mul(vpi);Vector3f d=new Vector3f(a.x/a.w,a.y/a.w,a.z/a.w).sub(son).normalize();return new float[]{son.x,son.y,son.z,d.x,d.y,d.z};}
 /** dünya -> ekran 0..1 ; z<=0 arkada */
 float[] ekran(float x,float y,float z){Vector4f a=new Vector4f(x,y,z,1).mul(vp);return new float[]{a.x/a.w*.5f+.5f,.5f-a.y/a.w*.5f,a.w};}
}
