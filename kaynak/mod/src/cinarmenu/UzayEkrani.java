package cinarmenu;
import cinarmenu.sahne.*;
import cinarmenu.sahne.Uzay.Gezegen;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.*;
import net.minecraft.client.input.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.world.level.storage.LevelSummary;
import java.nio.file.*;import java.text.SimpleDateFormat;import java.util.*;
/** Dünyalar (tek oyunculu) ve sunucular (çok oyunculu) uzayda gezegen olarak seçilir. */
public class UzayEkrani extends Screen {
 final Screen ana;final boolean tek;private ServerStatusPinger yoklayici;private ServerList sunucular;private boolean bekliyor=true,bos;private final Map<Gezegen,FaviconTexture> simge=new HashMap<>();private final List<Dugme> dg=new ArrayList<>();private float ac;
 private static String son="";
 UzayEkrani(Screen a,boolean tek){super(Component.literal(tek?"Tek Oyunculu":"Çok Oyunculu"));ana=a;this.tek=tek;}
 @Override protected void init(){
  var y=Yonetmen.BEN;if(y.hal!=Yonetmen.Hal.UZAY)y.uzayaCik();else if(!y.kam.gidiyorMu())y.uzayKamera(.9f);
  gidiyor=false;dg.clear();int bh=Layout.size(height),ar=Math.max(3,bh/6),bw=Math.clamp(width/6,84,150),top=bw*3+ar*2,x=(width-top)/2,yy=height-bh-Math.max(8,height/28);
  ekle(new Dugme(x,yy,bw,bh,tek?"Yeni Dünya":"Sunucu Ekle",Dugme.YESIL,-1,tek?this::yeni:this::liste));ekle(new Dugme(x+bw+ar,yy,bw,bh,tek?"Listeyi Düzenle":"Sunucu Listesi",0,-1,this::liste));ekle(new Dugme(x+2*(bw+ar),yy,bw,bh,"Geri",0,-1,this::onClose));
  ok(-1,Math.max(6,width/60),"<");ok(1,width-Math.max(6,width/60)-bh,">");
  if(bekliyor)yukle();
 }
 private Dugme onceki,sonraki;
 private void ok(int d,int x,String s){int bh=Layout.size(height);var b=new Dugme(x,height/2-bh/2,bh,bh,s,0,-1,()->sayfa(d));if(d<0)onceki=b;else sonraki=b;ekle(b);}
 private void ekle(Dugme b){dg.add(b);addRenderableWidget(b);}
 private void sayfa(int d){var u=Yonetmen.BEN.uzay;u.sayfa=Math.clamp(u.sayfa+d,0,u.sayfaSay()-1);}
 private static int tur(String s){return Math.floorMod(s.hashCode()*31+7,8);}
 private void yukle(){
  bekliyor=false;var mc=Minecraft.getInstance();var u=Yonetmen.BEN.uzay;List<Gezegen> l=new ArrayList<>();
  if(!tek){sunucular=new ServerList(mc);sunucular.load();yoklayici=new ServerStatusPinger();
   for(int i=0;i<sunucular.size();i++){ServerData d=sunucular.get(i);Gezegen[] g=new Gezegen[1];g[0]=new Gezegen(d.name,tur(d.ip),d.ip.hashCode(),()->baglan(d,g[0]));g[0].veri=d;g[0].bilgi=new String[]{d.ip,"Yoklanıyor…"};l.add(g[0]);yokla(d,g[0]);}
   bos=l.isEmpty();l.add(new Gezegen("Sunucu Ekle",Uzay.ARTI,1,this::liste));u.ac(l);return;}
  try{var c=mc.getLevelSource().findLevelCandidates();mc.getLevelSource().loadLevelSummaries(c).thenAcceptAsync(s->{
    var q=new ArrayList<>(s);Collections.sort(q);var f=new SimpleDateFormat("dd.MM.yyyy HH:mm");
    for(LevelSummary w:q){int t=w.isHardcore()?Uzay.NETHER:tur(w.getLevelId());Gezegen[] g=new Gezegen[1];g[0]=new Gezegen(w.getLevelName().isBlank()?w.getLevelId():w.getLevelName(),t,w.getLevelId().hashCode(),()->gir(w,g[0]));g[0].veri=w;g[0].etkin=!w.isDisabled();
     String mod=w.isHardcore()?"Zorlu mod":w.getGameMode().getLongDisplayName().getString();g[0].bilgi=new String[]{mod+(w.hasCommands()?" • Hileler açık":""),"Son oynanış: "+(w.getLastPlayed()>0?f.format(new Date(w.getLastPlayed())):"hiç"),w.isLocked()?"Dünya şu an kullanımda":"Sürüm "+w.getWorldVersionName().getString()};l.add(g[0]);resim(g[0],w.getIcon());}
    bos=l.isEmpty();l.add(new Gezegen("Yeni Dünya",Uzay.ARTI,1,this::yeni));u.ac(l);},mc).exceptionally(e->{org.slf4j.LoggerFactory.getLogger("cinarmenu").error("Dünyalar okunamadı",e);return null;});
  }catch(Exception e){liste();}
 }
 private void resim(Gezegen g,Path p){if(p==null||!Files.isRegularFile(p))return;try(var in=Files.newInputStream(p)){NativeImage i=NativeImage.read(in);if(i.getWidth()!=64||i.getHeight()!=64){i.close();return;}var t=FaviconTexture.forWorld(Minecraft.getInstance().getTextureManager(),"cinar_"+Integer.toHexString(g.ad.hashCode()));t.upload(i);simge.put(g,t);}catch(Exception e){}}
 private void yokla(ServerData d,Gezegen g){
  var mc=Minecraft.getInstance();Thread.ofVirtual().start(()->{try{yoklayici.pingServer(d,()->{},()->mc.execute(()->durum(d,g)),EventLoopGroupHolder.remote(mc.options.useNativeTransport()));}catch(java.net.UnknownHostException e){mc.execute(()->g.bilgi=new String[]{d.ip,"Adres bulunamadı"});}catch(Exception e){mc.execute(()->g.bilgi=new String[]{d.ip,"Bağlanılamıyor"});}});
 }
 private static void durum(ServerData d,Gezegen g){var p=d.players;String o=p!=null?p.online()+"/"+p.max()+" oyuncu":d.status==null?"":d.status.getString();g.bilgi=new String[]{d.ip,o+(d.ping>0?" • "+d.ping+" ms":""),d.motd==null?"":d.motd.getString().replace('\n',' ').strip()};}
 private boolean gidiyor;
 private void uc(Gezegen g,Runnable r){if(gidiyor)return;gidiyor=true;son=g.ad;for(var b:dg)b.visible=false;var y=Yonetmen.BEN;y.uzay.git(g);y.warpHedef=.55f;y.sonra(1.35f,()->{y.warpHedef=0;bekliyor=true;r.run();});}
 private void gir(LevelSummary w,Gezegen g){if(w.isDisabled()||!w.primaryActionActive()){liste();return;}uc(g,()->minecraft.createWorldOpenFlows().openWorld(w.getLevelId(),()->{Yonetmen.BEN.uzay.gidilen=null;Minecraft.getInstance().gui.setScreen(new UzayEkrani(ana,true));}));}
 private void baglan(ServerData d,Gezegen g){uc(g,()->ConnectScreen.startConnecting(new UzayEkrani(ana,false),minecraft,ServerAddress.parseString(d.ip),d,false,null));}
 private void yeni(){bekliyor=true;CreateWorldScreen.openFresh(minecraft,()->minecraft.gui.setScreen(this));}
 private void liste(){bekliyor=true;minecraft.gui.setScreen(tek?new SelectWorldScreen(this):new JoinMultiplayerScreen(this));}
 @Override public void tick(){if(yoklayici!=null)yoklayici.tick();for(Gezegen g:Yonetmen.BEN.uzay.liste)if(g.veri instanceof ServerData d&&d.players!=null)durum(d,g);}
 @Override public void removed(){if(yoklayici!=null){yoklayici.removeAll();}for(var t:simge.values())t.close();simge.clear();}
 @Override public void onClose(){if(!gidiyor)minecraft.gui.setScreen(ana);}
 @Override public void extractBackground(GuiGraphicsExtractor g,int x,int y,float t){Yonetmen.BEN.bas(g);}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float t){
  super.extractRenderState(g,mx,my,t);var u=Yonetmen.BEN.uzay;onceki.visible=!gidiyor&&u.sayfa>0;sonraki.visible=!gidiyor&&u.sayfa<u.sayfaSay()-1;if(gidiyor)return;
  float k=Math.clamp(height/250f,1.2f,2.6f);yazi(g,getTitle().getString(),width/2f,height*.055f,k,0xffffffff);yazi(g,tek?"Bir gezegen seç, dünyana in":"Bir gezegen seç, sunucuya bağlan",width/2f,height*.055f+11*k,k*.55f,0xffb9c4e6);
  if(u.sayfaSay()>1)yazi(g,(u.sayfa+1)+" / "+u.sayfaSay(),width/2f,height-Layout.size(height)-height/28f-14,1,0xffb9c4e6);
  for(Gezegen z:u.liste)if(z.gorunur()&&z!=u.ustunde)yazi(g,kis(z.ad,20),z.gx()*width,(z.gy()+z.gr())*height+3,Math.clamp(height/420f,.75f,1.3f),0xddffffff);
  Gezegen z=u.ustunde;if(z!=null){List<String> s=new ArrayList<>(List.of(z.bilgi));s.removeIf(String::isBlank);int w=font.width(z.ad);for(int i=0;i<s.size();i++){s.set(i,kis(s.get(i),46));w=Math.max(w,font.width(s.get(i)));}var im=simge.get(z);int ix=im==null?0:38,kw=w+14+ix,kh=Math.max(17+s.size()*10+(z.etkin?0:0),im==null?0:42);
   int kx=Math.clamp(Math.round(z.gx()*width)-kw/2,6,Math.max(6,width-kw-6)),ky=Math.round((z.gy()+z.gr()*.92f)*height);if(ky+kh>height-Layout.size(height)-14)ky=Math.max(6,Math.round((z.gy()-z.gr()*.92f)*height)-kh);
   g.nextStratum();g.fill(kx-1,ky-1,kx+kw+1,ky+kh+1,0xff6f7fd6);g.fill(kx,ky,kx+kw,ky+kh,0xee0d1022);if(im!=null)g.blit(im.textureLocation(),kx+5,ky+5,kx+37,ky+37,0,1,0,1);
   g.text(font,z.ad,kx+7+ix,ky+5,0xffffffff,true);for(int i=0;i<s.size();i++)g.text(font,s.get(i),kx+7+ix,ky+16+i*10,i==0?0xffb9c4e6:0xff8f9ac0,false);}
 }
 private static String kis(String s,int n){return s.length()>n?s.substring(0,n-1)+"…":s;}
 private void yazi(GuiGraphicsExtractor g,String s,float x,float y,float k,int r){var p=g.pose();p.pushMatrix();p.translate(x,y);p.scale(k,k);g.text(font,s,-font.width(s)/2,0,r,true);p.popMatrix();}
 @Override public boolean mouseClicked(MouseButtonEvent e,boolean c){if(super.mouseClicked(e,c))return true;Gezegen g=Yonetmen.BEN.uzay.ustunde;if(e.button()==com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT&&g!=null&&!gidiyor){g.is.run();return true;}return false;}
 @Override public boolean mouseScrolled(double x,double y,double a,double b){sayfa(b<0?1:-1);return true;}
}
