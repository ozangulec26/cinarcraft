import com.google.gson.*;
import java.io.*;import java.nio.file.*;import java.util.*;

/** Versioned packs share the game cache, but never their mods, saves or settings. */
final class PackProfiles {
 static final List<String> IDS=List.of("manhunt","rpg");
 static String selected(){String id=CinarCraft.setting("paket","rpg");return IDS.contains(id)?id:"rpg";}
 static String ad(String id){return id.equals("manhunt")?"ÇınarCraft - Manhunt":id.equals("rpg")?"ÇınarCraft - RPG":id;}
 static Path dir(Path root,String id){if(!IDS.contains(id))throw new IllegalArgumentException("Geçersiz paket.");return root.resolve("cinarcraft-instances").resolve(id);}
 static Path receipt(Path root,String id){return dir(root,id).resolve(".cinarcraft-managed.json");}
 static boolean ready(Path root,String id){
  try{JsonObject saved=Game.read(receipt(root,id));for(JsonElement e:saved.getAsJsonObject("manifest").getAsJsonArray("modlar")){
   JsonObject m=e.getAsJsonObject();if(!Guncelleme.sha(dir(root,id).resolve("mods").resolve(Game.str(m,"ad",""))).equalsIgnoreCase(Game.str(m,"sha256","")))return false;
  }return true;}catch(Exception e){return false;}
 }
 static JsonObject catalog(Path root)throws Exception{
  Path cached=root.resolve("cinarcraft-paket/paketler.json");
  try{
   String json=Kesfet.metin(Guncelleme.DEPO+"paketler.json?t="+System.currentTimeMillis(),false,null);
   JsonObject c=JsonParser.parseString(json).getAsJsonObject();
   for(String id:IDS)if(!c.getAsJsonObject("paketler").has(id))throw new IOException("Paket bilgisi eksik: "+id);
   Files.createDirectories(cached.getParent());Path temp=Files.createTempFile(cached.getParent(),"catalog-",".tmp");
   try{Files.writeString(temp,json);Files.move(temp,cached,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temp);}
   return c;
  }catch(Exception e){if(Files.isRegularFile(cached))return Game.read(cached);throw e;}
 }
 static JsonObject entry(Path root,String id)throws Exception{Path file=root.resolve("cinarcraft-paket/paketler.json");JsonObject c=Files.isRegularFile(file)?Game.read(file):catalog(root);return c.getAsJsonObject("paketler").getAsJsonObject(id);}
 static String runtime(Path root,String id)throws Exception{
  JsonObject p=entry(root,id);return "fabric-loader-"+Game.str(p,"fabric","0.20.1")+"-"+Game.str(p,"minecraft","");
 }
 /** Yeni RPG temiz klasörde başlar: eski 1.3 klasörü ve dünyaları yerinde kalır, yalnız ayarlar ve görünüş kopyalanır. */
 private static void ayarTasi(Path eski,Path yeni){for(String f:List.of("options.txt","config/dortlu.json","config/dortlu_gorunum.txt"))try{if(Files.isRegularFile(eski.resolve(f))){Files.createDirectories(yeni.resolve(f).getParent());Files.copy(eski.resolve(f),yeni.resolve(f));}}catch(IOException e){}}
 static void install(Path root,String id,JsonObject p)throws Exception{
  String mc=Game.str(p,"minecraft","");if(!Set.of("26.3","26.4","26.4.1").contains(mc))throw new IOException("Desteklenmeyen oyun sürümü.");
  Guncelleme.yaz("asama","indiriliyor");Guncelleme.yaz("dosya",ad(id)+" — Minecraft "+mc);
  synchronized(Kesfet.class){Kesfet.surumKur(mc,"fabric",Game.str(p,"fabric","0.20.1"));Kesfet.adim="";}
  Path instance=dir(root,id),mods=instance.resolve("mods");if(id.equals("rpg")&&!Files.exists(instance))ayarTasi(root.resolve("cinarcraft-instances/1.3"),instance);Files.createDirectories(mods);
  Path stage=Files.createTempDirectory(instance,".update-");Set<String> keep=new HashSet<>();
  try{
   for(JsonElement e:p.getAsJsonArray("modlar")){
    JsonObject m=e.getAsJsonObject();String name=Game.str(m,"ad","");
    if(!name.matches("[^/\\\\:]+\\.jar")||name.equals(".."))throw new IOException("Geçersiz paket dosyası.");
    keep.add(name);String sha=Game.str(m,"sha256","");if(!sha.matches("[a-fA-F0-9]{64}"))throw new IOException("Eksik dosya doğrulaması.");
    if(!Guncelleme.sha(mods.resolve(name)).equalsIgnoreCase(sha)){
     Guncelleme.yaz("dosya",name);Guncelleme.indir(Game.str(m,"dosya",name),stage.resolve(name),sha);
    }
   }
   // Commit files only after every new download has passed its hash check.
   for(String name:keep)if(Files.isRegularFile(stage.resolve(name)))Files.move(stage.resolve(name),mods.resolve(name),StandardCopyOption.REPLACE_EXISTING);
   Path receipt=receipt(root,id);
   if(Files.isRegularFile(receipt))for(JsonElement e:Game.read(receipt).getAsJsonArray("files")){
    String name=e.getAsString();if(!keep.contains(name)&&name.matches("[^/\\\\:]+\\.jar"))Files.deleteIfExists(mods.resolve(name));
   }
   JsonObject installed=new JsonObject();installed.addProperty("version",Game.str(p,"surum",id));installed.addProperty("minecraft",mc);
   JsonArray files=new JsonArray();keep.stream().sorted().forEach(files::add);installed.add("files",files);installed.add("manifest",p.deepCopy());
   Path tmp=Files.createTempFile(instance,"receipt-",".tmp");try{Files.writeString(tmp,installed.toString());Files.move(tmp,receipt,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(tmp);}
  }finally{CinarCraft.cleanup(stage);}
 }
}
