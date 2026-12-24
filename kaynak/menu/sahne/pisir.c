// Sahne isigi pisirici: yol izleme, kose basina iki isik grubu (A: gok/ay/ekran, B: ates/fener)
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <math.h>
#include <pthread.h>
typedef struct{float x,y,z;}V;
static inline V v(float a,float b,float c){V r={a,b,c};return r;}
static inline V add(V a,V b){return v(a.x+b.x,a.y+b.y,a.z+b.z);}static inline V sub(V a,V b){return v(a.x-b.x,a.y-b.y,a.z-b.z);}
static inline V mul(V a,float s){return v(a.x*s,a.y*s,a.z*s);}static inline V had(V a,V b){return v(a.x*b.x,a.y*b.y,a.z*b.z);}
static inline float dot(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;}static inline V cross(V a,V b){return v(a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x);}
static inline V norm(V a){float l=sqrtf(dot(a,a));return l>0?mul(a,1/l):a;}
typedef struct{V p,eu,ev,n;float iu,iv;float uv[8];int tex;V tint;int flag;}Q; // p + s*eu + t*ev
typedef struct{V p,c;float r;int grp;}L;
typedef struct{int w,h;float*d;}T;
static Q*q;static int nq;static L*l;static int nl;static T*t;static int nt;
static int gx,gy,gz,ox,oy,oz;static int*bas,*ic;
static V sunD,sunC,skyT,skyH,skyG;static float sunR;static int nb;
typedef struct{unsigned long s;}R;static inline float rnd(R*r){r->s^=r->s<<13;r->s^=r->s>>7;r->s^=r->s<<17;return (r->s>>40)*(1.f/16777216.f);}
static inline const float*texel(const Q*a,float s,float tt){const T*k=&t[a->tex];float u=(a->uv[0]*(1-s)+a->uv[2]*s)*(1-tt)+(a->uv[6]*(1-s)+a->uv[4]*s)*tt,w=(a->uv[1]*(1-s)+a->uv[3]*s)*(1-tt)+(a->uv[7]*(1-s)+a->uv[5]*s)*tt;
 int x=(int)(u/16*k->w),y=(int)(w/16*k->h);x=x<0?0:x>=k->w?k->w-1:x;y=y<0?0:y>=k->h?k->h-1:y;return k->d+4*(y*k->w+x);}
static int trace(V o,V d,float mx,int prox,V*alb,V*nn,float*td,int*back){
 float tm=mx;int hit=-1;const float*ha=0;
 int x=floorf(o.x)-ox,y=floorf(o.y)-oy,z=floorf(o.z)-oz;float t0=0;
 float inv[3]={1/(fabsf(d.x)<1e-9f?1e-9f:d.x),1/(fabsf(d.y)<1e-9f?1e-9f:d.y),1/(fabsf(d.z)<1e-9f?1e-9f:d.z)};
 int st[3]={d.x>=0?1:-1,d.y>=0?1:-1,d.z>=0?1:-1};
 // izgaraya gir
 float lo=0,hi=mx;float O[3]={o.x-ox,o.y-oy,o.z-oz};int G[3]={gx,gy,gz};
 for(int a=0;a<3;a++){float A=(0-O[a])*inv[a],B=(G[a]-O[a])*inv[a];if(A>B){float s=A;A=B;B=s;}if(A>lo)lo=A;if(B<hi)hi=B;}
 if(lo>hi)return 0;if(lo>0){t0=lo+1e-4f;x=floorf(O[0]+(&d.x)[0]*t0);y=floorf(O[1]+(&d.x)[1]*t0);z=floorf(O[2]+(&d.x)[2]*t0);}
 float tx=((x+(st[0]>0))-O[0])*inv[0],ty=((y+(st[1]>0))-O[1])*inv[1],tz=((z+(st[2]>0))-O[2])*inv[2];float dx=fabsf(inv[0]),dy=fabsf(inv[1]),dz=fabsf(inv[2]);
 while(x>=0&&y>=0&&z>=0&&x<gx&&y<gy&&z<gz){int c=(y*gz+z)*gx+x;float te=tx<ty?(tx<tz?tx:tz):(ty<tz?ty:tz);
  for(int i=bas[c];i<bas[c+1];i++){const Q*a=&q[ic[i]];if((a->flag&1)&&!prox)continue;float dn=dot(a->n,d);if(fabsf(dn)<1e-7f)continue;float h=dot(a->n,sub(a->p,o))/dn;if(h<1e-4f||h>=tm)continue;V p=sub(add(o,mul(d,h)),a->p);
   float s=dot(p,a->eu)*a->iu,w=dot(p,a->ev)*a->iv;if(s<-1e-4f||s>1.0001f||w<-1e-4f||w>1.0001f)continue;const float*e=texel(a,s,w);if(e[3]<.1f)continue;tm=h;hit=ic[i];ha=e;}
  if(hit>=0&&tm<=te+1e-4f)break;
  if(tx<ty&&tx<tz){x+=st[0];tx+=dx;}else if(ty<tz){y+=st[1];ty+=dy;}else{z+=st[2];tz+=dz;}
  if(te>mx)break;}
 if(hit<0)return 0;if(alb){const Q*a=&q[hit];*alb=v(ha[0]*a->tint.x,ha[1]*a->tint.y,ha[2]*a->tint.z);*nn=dot(a->n,d)>0?mul(a->n,-1):a->n;*td=tm;*back=(dot(a->n,d)>0)&&!(a->flag&2);}return 1;}
static V hemi(V n,R*r){float a=6.2831853f*rnd(r),u=2*rnd(r)-1,s=sqrtf(1-u*u);V d=add(n,v(s*cosf(a),s*sinf(a),u));float m=dot(d,d);return m<1e-6f?n:norm(d);}
static V ball(R*r){for(;;){V p=v(2*rnd(r)-1,2*rnd(r)-1,2*rnd(r)-1);if(dot(p,p)<=1)return p;}}
static V sky(V d){if(d.y<0)return skyG;float k=powf(1-d.y,3);return add(mul(skyT,1-k),mul(skyH,k));}
static void direct(V p,V n,int prox,R*r,V*A,V*B){
 float c=dot(n,sunD);if(sunC.x+sunC.y+sunC.z>0){V d=norm(add(sunD,mul(ball(r),sunR)));c=dot(n,d);if(c>0&&!trace(p,d,1e3,prox,0,0,0,0))*A=add(*A,mul(sunC,c));}
 float w[256],s=0;for(int i=0;i<nl;i++){V d=sub(l[i].p,p);float k=dot(d,d);float cc=dot(n,d);w[i]=cc<=-l[i].r?0:(l[i].c.x+l[i].c.y+l[i].c.z)/(k+.05f);s+=w[i];}
 if(s<=0)return;float u=rnd(r)*s;int i=0;for(;i<nl-1&&u>w[i];i++)u-=w[i];if(w[i]<=0)return;float pr=w[i]/s;
 V d=sub(add(l[i].p,mul(ball(r),l[i].r)),p);float k=dot(d,d),m=sqrtf(k);d=mul(d,1/m);float cc=dot(n,d);if(cc<=0)return;if(trace(p,d,m-l[i].r*.6f-.02f,prox,0,0,0,0))return;
 V e=mul(l[i].c,cc/(k+.05f)/pr);if(l[i].grp)*B=add(*B,e);else *A=add(*A,e);}
static float gather(V p,V n,int N,int prox,R*r,V*A,V*B){V a=v(0,0,0),b=a;int bk=0;
 for(int i=0;i<N;i++){V T_=v(1,1,1),o=p,nn=n;V da=v(0,0,0),db=da;direct(o,nn,prox,r,&da,&db);
  for(int j=0;j<nb;j++){V d=hemi(nn,r);V al,n2;float td;int back;if(!trace(o,d,1e3,prox,&al,&n2,&td,&back)){da=add(da,had(T_,sky(d)));break;}
   if(back){if(!j)bk++;break;}
   T_=had(T_,al);o=add(add(o,mul(d,td)),mul(n2,2e-3f));nn=n2;V x=v(0,0,0),y=x;direct(o,nn,prox,r,&x,&y);da=add(da,had(T_,x));db=add(db,had(T_,y));}
  // ates bocekleri icin kirpma
  float m=fmaxf(da.x,fmaxf(da.y,da.z));if(m>30)da=mul(da,30/m);m=fmaxf(db.x,fmaxf(db.y,db.z));if(m>30)db=mul(db,30/m);a=add(a,da);b=add(b,db);}
 *A=mul(a,1.f/N);*B=mul(b,1.f/N);return bk/(float)N;}
static float*pt;static int np;static float*out;static int NS;static int nxt;static pthread_mutex_t mu=PTHREAD_MUTEX_INITIALIZER;
static void*isci(void*_){for(;;){pthread_mutex_lock(&mu);int i=nxt;nxt+=64;pthread_mutex_unlock(&mu);if(i>=np)return 0;for(int k=i;k<i+64&&k<np;k++){float*p=pt+k*7;R r={0x9E3779B97F4A7C15ul*(k+1)};for(int j=0;j<4;j++)rnd(&r);V A,B;float b=gather(v(p[0],p[1],p[2]),v(p[3],p[4],p[5]),p[6]>0?NS:NS,p[6]>0,&r,&A,&B);float*o=out+k*7;o[0]=A.x;o[1]=A.y;o[2]=A.z;o[3]=B.x;o[4]=B.y;o[5]=B.z;o[6]=b;}}}
int main(int c,char**a){FILE*f=fopen(a[1],"rb");int h[8];if(fread(h,4,8,f)!=8)return 1;nq=h[0];nl=h[1];nt=h[2];np=h[3];NS=h[4];nb=h[5];
 float s[16];fread(s,4,16,f);sunD=norm(v(s[0],s[1],s[2]));sunR=s[3];sunC=v(s[4],s[5],s[6]);skyT=v(s[7],s[8],s[9]);skyH=v(s[10],s[11],s[12]);skyG=v(s[13],s[14],s[15]);
 t=calloc(nt,sizeof(T));for(int i=0;i<nt;i++){fread(&t[i].w,4,2,f);t[i].d=malloc(16*t[i].w*t[i].h);fread(t[i].d,16,t[i].w*t[i].h,f);}
 l=malloc(sizeof(L)*(nl+1));for(int i=0;i<nl;i++){float x[8];fread(x,4,8,f);l[i].p=v(x[0],x[1],x[2]);l[i].c=v(x[3],x[4],x[5]);l[i].r=x[6];l[i].grp=x[7]>0;}
 q=malloc(sizeof(Q)*nq);float mn[3]={1e9,1e9,1e9},mxx[3]={-1e9,-1e9,-1e9};float(*bb)[6]=malloc(24*nq);
 for(int i=0;i<nq;i++){float x[25];fread(x,4,25,f);V p[4];for(int k=0;k<4;k++)p[k]=v(x[k*3],x[k*3+1],x[k*3+2]);Q*z=&q[i];z->p=p[0];z->eu=sub(p[1],p[0]);z->ev=sub(p[3],p[0]);z->n=norm(cross(z->ev,z->eu));z->iu=1/fmaxf(dot(z->eu,z->eu),1e-12);z->iv=1/fmaxf(dot(z->ev,z->ev),1e-12);memcpy(z->uv,x+12,32);z->tex=x[20];z->tint=v(x[21],x[22],x[23]);z->flag=x[24];
  for(int d=0;d<3;d++){bb[i][d]=1e9;bb[i][d+3]=-1e9;for(int k=0;k<4;k++){float e=(&p[k].x)[d];bb[i][d]=fminf(bb[i][d],e);bb[i][d+3]=fmaxf(bb[i][d+3],e);}mn[d]=fminf(mn[d],bb[i][d]);mxx[d]=fmaxf(mxx[d],bb[i][d+3]);}}
 ox=floorf(mn[0])-1;oy=floorf(mn[1])-1;oz=floorf(mn[2])-1;gx=ceilf(mxx[0])+1-ox;gy=ceilf(mxx[1])+1-oy;gz=ceilf(mxx[2])+1-oz;int nc=gx*gy*gz;bas=calloc(nc+2,4);
 for(int pass=0;pass<2;pass++){for(int i=0;i<nq;i++){int a0[3],b0[3];for(int d=0;d<3;d++){int o=d==0?ox:d==1?oy:oz;a0[d]=floorf(bb[i][d]-1e-3f)-o;b0[d]=floorf(bb[i][d+3]+1e-3f)-o;}
   for(int y=a0[1];y<=b0[1];y++)for(int z=a0[2];z<=b0[2];z++)for(int x=a0[0];x<=b0[0];x++){int k=(y*gz+z)*gx+x;if(!pass)bas[k+2]++;else ic[bas[k+1]++]=i;}}
  if(!pass){for(int k=1;k<=nc+1;k++)bas[k]+=bas[k-1];ic=malloc(4*(bas[nc+1]+1));}}
 pt=malloc(28*np);fread(pt,28,np,f);fclose(f);out=malloc(28*np);pthread_t th[2];for(int i=0;i<2;i++)pthread_create(&th[i],0,isci,0);for(int i=0;i<2;i++)pthread_join(th[i],0);
 f=fopen(a[2],"wb");fwrite(out,28,np,f);fclose(f);return 0;}
