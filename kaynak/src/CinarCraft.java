import com.google.gson.*;
import com.sun.net.httpserver.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.net.*;
import java.util.*;

public class CinarCraft {
    static final Path home=Path.of(System.getProperty("user.home"));
    static final Path root=Path.of(System.getenv().getOrDefault("CINARCRAFT_MINECRAFT",Game.WIN?Path.of(System.getenv("APPDATA"),".minecraft").toString():Files.isDirectory(home.resolve("Library/Application Support/minecraft/versions"))?home.resolve("Library/Application Support/minecraft").toString():home.resolve(".minecraft").toString()));
    static final Game game=new Game(root);
    static final Path settings=root.resolve("cinarcraft-yerel.json");
    static final String token=UUID.randomUUID().toString();
    static final Gson gson=new Gson();
    static volatile JsonObject config=new JsonObject();
    static volatile Process running;
    static void save(String key,String val)throws IOException{
        Files.createDirectories(root);var next=config.deepCopy();next.addProperty(key,val);
        var tmp=Files.createTempFile(root,".cinar-",".tmp");try{Files.writeString(tmp,gson.toJson(next));Files.move(tmp,settings,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);config=next;}finally{Files.deleteIfExists(tmp);}
    }
    static String setting(String key,String fallback){return Game.str(config,key,fallback);}
    static int ram(){return Integer.parseInt(setting("ram","4"));}
    static String choice(String mode,List<String> ids){String pref=setting(mode,"");return ids.contains(pref)?pref:ids.isEmpty()?"":ids.get(0);}
    static void send(HttpExchange x,int code,String type,byte[] b)throws IOException{x.getResponseHeaders().set("Content-Type",type);x.sendResponseHeaders(code,b.length);try(var out=x.getResponseBody()){out.write(b);}}
    // Video parça parça istenir; WebKit bunsuz oynatmaz.
    static final Object API_KILIT=new Object(); // API istekleri eskisi gibi sırayla işlenir
    static final Map<String,byte[]> MEDYA=new java.util.concurrent.ConcurrentHashMap<>();
    /** Video: istenen aralık eksiksiz verilir. Safari/WebKit kırpılmış aralıkta oynatmayı bırakır. */
    static void sendRange(HttpExchange x,String type,byte[] b)throws IOException{
        var h=x.getResponseHeaders();h.set("Accept-Ranges","bytes");h.set("Content-Type",type);h.set("Cache-Control","no-store");
        long from=0,to=b.length-1L;int kod=200;
        var m=java.util.regex.Pattern.compile("bytes=(\\d*)-(\\d*)").matcher(Objects.toString(x.getRequestHeaders().getFirst("Range"),""));
        if(m.matches()&&!(m.group(1).isEmpty()&&m.group(2).isEmpty()))try{
            if(m.group(1).isEmpty())from=Math.max(0,b.length-Long.parseLong(m.group(2)));
            else{from=Long.parseLong(m.group(1));if(!m.group(2).isEmpty())to=Math.min(to,Long.parseLong(m.group(2)));}
            if(from>to){h.set("Content-Range","bytes */"+b.length);x.sendResponseHeaders(416,-1);return;}
            kod=206;h.set("Content-Range","bytes "+from+"-"+to+"/"+b.length);
        }catch(NumberFormatException e){from=0;to=b.length-1L;}
        long n=to-from+1;
        if(x.getRequestMethod().equals("HEAD")){h.set("Content-Length",Long.toString(n));x.sendResponseHeaders(kod,-1);return;}
        x.sendResponseHeaders(kod,n);
        try(var out=x.getResponseBody()){out.write(b,(int)from,(int)n);}catch(IOException kapandi){/* oynatıcı bağlantıyı kesti */}
    }
    static Map<String,Object> ok(String msg){return Map.of("ok",true,"mesaj",msg);}
    static synchronized Object api(String action,JsonObject body)throws Exception{
        if(action.equals("giris-durum")) return java.util.Map.of("acik",Kilit.acik());
        if(action.equals("giris-dene")){ boolean ok=Kilit.dene(Game.str(body,"sifre","")); return java.util.Map.of("ok",ok,"mesaj",ok?"":"Şifre yanlış"); }
        if(action.startsWith("gorunus")) return Appearance.handle(PackProfiles.dir(root,PackProfiles.selected()), action, body);
        if(action.equals("guncelle-denetle")){Guncelleme.denetle(root);return Guncelleme.durum();}
        if(action.equals("guncelle-durum")) return Guncelleme.durum();
        if(action.equals("tema")){
            String theme=Game.str(body,"theme","koyu");
            if(!List.of("koyu","aydinlik").contains(theme)) throw new IOException("Geçersiz tema.");
            save("theme",theme);return Map.of("ok",true,"sidebarTheme",setting("sidebarTheme",theme));
        }
        if(action.equals("sol-tema")){
            String theme=Game.str(body,"theme","koyu");
            if(!List.of("koyu","aydinlik").contains(theme)) throw new IOException("Geçersiz tema.");
            save("sidebarTheme",theme);return ok("Sol panel teması kaydedildi.");
        }
        if(action.equals("durum")){
            var a=PackProfiles.IDS;var b=game.installed(false);var d=new HashMap<String,Object>();
            d.put("girisAcik",Kilit.acik());d.put("tema",setting("theme","koyu"));d.put("solTema",setting("sidebarTheme",setting("theme","koyu")));d.put("kullanici",setting("name",""));d.put("ram",ram());d.put("modlu",a);d.put("modsuz",b);d.put("modluSurum",PackProfiles.selected());d.put("modsuzSurum",choice("modsuz",b));
            var bean=(com.sun.management.OperatingSystemMXBean)java.lang.management.ManagementFactory.getOperatingSystemMXBean();d.put("toplamRam",Math.max(2,bean.getTotalMemorySize()>>30));return d;
        }
        if(action.equals("ad")){String n=Game.str(body,"name","");if(!n.matches("[A-Za-z0-9_]{3,16}"))throw new IOException("3–16 harf, rakam veya alt çizgi kullanın.");save("name",n);return ok("Ad kaydedildi.");}
        if(action.equals("ram")){int gb=body.get("gb").getAsInt();if(gb<2||gb>64)throw new IOException("Geçersiz RAM.");save("ram",""+gb);return ok("RAM kaydedildi.");}
        if(action.equals("klasor")){Path folder=PackProfiles.dir(root,PackProfiles.selected());Files.createDirectories(folder);java.awt.Desktop.getDesktop().open(folder.toFile());return ok("");}
        String mode=Game.str(body,"mod","modlu");if(!List.of("modlu","modsuz").contains(mode))throw new IOException("Geçersiz mod.");
        var ids=mode.equals("modlu")?PackProfiles.IDS:game.installed(false);String id=Game.str(body,"id",mode.equals("modlu")?PackProfiles.selected():choice(mode,ids));if(!ids.contains(id))throw new IOException("Kurulu "+mode+" sürüm bulunamadı.");
        if(action.equals("sec")){save(mode.equals("modlu")?"paket":mode,id);if(mode.equals("modlu"))Guncelleme.denetle(root);return ok("");}
        if(!action.equals("oyna"))throw new IOException("Bilinmeyen işlem.");
        if(running!=null&&running.isAlive())throw new IOException("Oyun zaten çalışıyor.");
        Path instance=mode.equals("modlu")?PackProfiles.dir(root,id):root;
        if(mode.equals("modlu")&&!PackProfiles.ready(root,id)){Guncelleme.denetle(root);return ok(PackProfiles.ad(id)+" indiriliyor. Kurulum bitince OYNA’ya bas.");}
        if(mode.equals("modlu")&&Guncelleme.is!=null&&Guncelleme.is.isAlive())return ok("Güncelleme tamamlanıyor, lütfen bekle.");
        Path logDir=instance.resolve("logs");Files.createDirectories(logDir);Path log=logDir.resolve("cinarcraft-oyun.log");
        Path temp=Files.createTempDirectory("cinar-natives-");try{
            String runtime=mode.equals("modlu")?PackProfiles.runtime(root,id):id;
            var pb=new Game(root,instance).prepare(runtime,setting("name",""),ram(),temp); running=pb.redirectErrorStream(true).redirectOutput(log.toFile()).start();
            running.onExit().thenRun(()->cleanup(temp));
            if(running.waitFor(800,java.util.concurrent.TimeUnit.MILLISECONDS)&&running.exitValue()!=0)throw new IOException("Oyun açılamadı. Günlük: "+log);
            return ok(PackProfiles.ad(id)+" başlatıldı.");
        }catch(Exception e){cleanup(temp);throw e;}
    }
    static void cleanup(Path dir){try(var paths=Files.walk(dir)){for(var p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}catch(IOException ignored){}}
    public static void main(String[] args)throws Exception{
        if(Files.exists(settings))config=Game.read(settings);
        if(args.length>0 && args[0].equals("--check")){
            for(boolean m:List.of(true,false)){var ids=game.installed(m);String id=args.length>1 && ids.contains(args[1])?args[1]:choice(m?"modlu":"modsuz",ids);
                var t=Files.createTempDirectory("cinar-check");try{var p=game.prepare(id,"CinarTest",4,t);System.out.println(id+" -> "+p.command().get(0)+" [OK]");}finally{cleanup(t);}}return;}
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);String prefix="/"+token+"/";
        server.createContext(prefix,x->{try{
            String path=x.getRequestURI().getPath().substring(prefix.length());
            if(path.startsWith("api/")){
                if(!x.getRequestMethod().equals("POST")||!"1".equals(x.getRequestHeaders().getFirst("X-Cinar"))){send(x,403,"text/plain",new byte[0]);return;}
                Object result;synchronized(API_KILIT){try{var body=JsonParser.parseString(new String(x.getRequestBody().readNBytes(2_000_001),StandardCharsets.UTF_8)).getAsJsonObject();result=Kesfet.api(path.substring(4),body);}
                catch(Exception e){result=Map.of("ok",false,"mesaj",String.valueOf(e.getMessage()));}}
                send(x,200,"application/json; charset=utf-8",gson.toJson(result).getBytes(StandardCharsets.UTF_8));return;
            }
            if(path.isEmpty())path="index.html";if(!path.matches("[a-zA-Z0-9_.-]+")){send(x,404,"text/plain",new byte[0]);return;}
            if(path.endsWith(".mp4")){byte[] v=MEDYA.get(path);if(v==null){try(var in=CinarCraft.class.getResourceAsStream("/ui/"+path)){if(in!=null)MEDYA.put(path,v=in.readAllBytes());}}if(v==null)send(x,404,"text/plain",new byte[0]);else sendRange(x,"video/mp4",v);return;}
            try(var in=CinarCraft.class.getResourceAsStream("/ui/"+path)){if(in==null){send(x,404,"text/plain",new byte[0]);return;}
                String mime=path.endsWith(".html")?"text/html; charset=utf-8":path.endsWith(".jpg")?"image/jpeg":path.endsWith(".woff2")?"font/woff2":path.endsWith(".woff")?"font/woff":path.endsWith(".gif")?"image/gif":"image/png";send(x,200,mime,in.readAllBytes());}
        }finally{x.close();}});
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool(r->{var t=new Thread(r,"cinar-http");t.setDaemon(true);return t;})); // video akarken arayüz beklemesin
        server.start();Guncelleme.denetle(root);String url="http://127.0.0.1:"+server.getAddress().getPort()+prefix;
        try{
            if(!Game.WIN){
                Path script=Files.createTempFile("cinar-window",".js");try(var in=CinarCraft.class.getResourceAsStream("/pencere.js")){Files.copy(in,script,StandardCopyOption.REPLACE_EXISTING);}
                try{var w=new ProcessBuilder("/usr/bin/osascript","-l","JavaScript",script.toString(),url).start();Guncelleme.pencere=w;w.waitFor();}finally{Files.deleteIfExists(script);}
            }else{
                Path edge=null;for(String env:List.of("ProgramFiles(x86)","ProgramFiles","LOCALAPPDATA")){String base=System.getenv(env);if(base!=null){Path p=Path.of(base,"Microsoft/Edge/Application/msedge.exe");if(Files.exists(p)){edge=p;break;}}}
                if(edge==null)throw new IOException("Pencere için Microsoft Edge bulunamadı.");
                var profile=Files.createTempDirectory("cinar-ui-");try{var w=new ProcessBuilder(edge.toString(),"--app="+url,"--user-data-dir="+profile,"--no-first-run","--disable-background-mode","--window-size=1280,820").start();Guncelleme.pencere=w;w.waitFor();}finally{cleanup(profile);}
            }
            if(running!=null)running.waitFor();
        }finally{server.stop(0);}
    }
}

