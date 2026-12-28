package de.vw.mib.widgets;
import de.vw.mib.animation.animations.KeyframeAnimation;
import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.*;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.properties.values.LayoutAttribs;
import de.vw.mib.widgets.interfaces.Adjustable;
import de.vw.mib.widgets.models.*;
public class Scrollbar extends AbstractContainer { public Adjustable list; private boolean pressed;
    public void init(boolean a1,Adjustable list,int a3,Image a4,boolean a5,boolean a6,Color[] a7,Color[] a8,Color[] a9,EasingParams[] b1,EasingParams[] b2,boolean b3,Color[] b4,int height,StaticImageModel b6,StaticImageModel b7,Image[] b8,StaticImageModel b9,Image[] c1,Image[] c2,boolean c3,boolean c4,KeyframeAnimation[] c5,boolean c6,LayoutAttribs c7,int c8,String name,int d1,int d2,int d3,int d4,int d5,Image d6,int d7,boolean d8,int d9,boolean e1,int e2,int e3,int e4,int e5,int e6,Insets e7,int e8,int e9,int f1,int f2,boolean f3,int width,boolean f5,int x,int y){init(true,255,true,null,true,height,true,name,0,null,true,width,x,y);this.list=list;}
    public final boolean isPressed(){return pressed;} public final void set_adjustableWidgetRef(Adjustable a){list=a;}
}
