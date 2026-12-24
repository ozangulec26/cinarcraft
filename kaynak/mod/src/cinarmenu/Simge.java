package cinarmenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
/** 16x16 renkli simgeler (kendi çizimimiz, simge_ciz.py) */
final class Simge {
 static final int SKIN=0,ARKADAS=1,SAHNE=2,SES=3,SESSIZ=4,PATI=5;
 private static final Identifier[] D=new Identifier[6];
 static{String[] a={"skin","arkadas","sahne","ses","sessiz","pati"};for(int i=0;i<6;i++)D[i]=Identifier.parse("cinarmenu:textures/simge/"+a[i]+".png");}
 static void ciz(GuiGraphicsExtractor g,int n,int cx,int cy,int k){int b=k>1?24:16,x=cx-b/2,y=cy-b/2;g.blit(D[n],x,y,x+b,y+b,0,1,0,1);}
}
