package de.vw.mib.widgets;
import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.*;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.widgets.controller.*;
import de.vw.mib.widgets.interfaces.*;
import de.vw.mib.widgets.models.*;
import de.vw.mib.widgets.ui.*;
public class StaticImage extends AbstractWidget implements StaticImageModel {
    public Image image; public Color color; public boolean colored;
    public void init(boolean a,int al,boolean v,Color b,int bm,Color c,boolean ce,EasingParams[] e,boolean en,Color g,int gt,boolean gv,Gradient gr,Color[] gc,int height,Image i,boolean l,String n,int t,Insets in,boolean vis,int width,int x,int y){
        init(a,al,v,e,en,height,l,n,t,in,vis,width,x,y);image=i;color=c;colored=ce;}
}
