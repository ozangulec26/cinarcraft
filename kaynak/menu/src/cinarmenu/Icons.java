package cinarmenu;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
final class Icons {
 static void draw(GuiGraphicsExtractor g,int id,int x,int y,int size){
  g.blit(Identifier.parse("cinarmenu:textures/gui/i"+id+".png"),x,y,x+size,y+size,0,1,0,1);
 }
}
