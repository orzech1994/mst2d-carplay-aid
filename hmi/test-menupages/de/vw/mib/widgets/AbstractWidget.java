package de.vw.mib.widgets;
import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.*;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.widgets.controller.*;
import de.vw.mib.widgets.interfaces.*;
import de.vw.mib.widgets.models.*;
import de.vw.mib.widgets.ui.*;
/* Stand-ins of the widgets: they only keep what the menu tells them. living = made ready and not yet put away. */
public class AbstractWidget implements WidgetModel, WidgetCloneable {
    public static int living; private boolean ready,on=true; private String name=""; private int x,y,w,h; private AbstractWidget parent; private WidgetController controller;
    public void init(boolean a,int al,boolean v,EasingParams[] e,boolean en,int height,boolean l,String n,int t,Insets i,boolean vis,int width,int x,int y){h=height;w=width;name=n;this.x=x;this.y=y;}
    public void init(ViewModel v){if(ready)throw new IllegalStateException("twice: "+name);ready=true;living++;}
    public void deInit(){if(!ready)throw new IllegalStateException("not ready: "+name);ready=false;living--;}
    public void activate(){} public void deActivate(){} public void stopInternalAnimations(){} public final void repaint(){}
    public final String get_name(){return name;} public final void set_name(String n){name=n;}
    public final int get_x(){return x;} public final int get_y(){return y;} public final int get_width(){return w;} public final int get_height(){return h;} public final void set_y(int v){y=v;}
    public final void set_easing(EasingParams[] e){} public final void setUI(WidgetUI u){} public final void setController(WidgetController c){controller=c;} public final WidgetController getController(){return controller;}
    public final WidgetModel getParent(){return parent;} public final void setParent(AbstractWidget p){parent=p;}
    public final boolean is_enabled(){return on;} public final void set_enabled(boolean b){on=b;}
}
