package de.vw.mib.widgets;
import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.*;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.widgets.controller.*;
import de.vw.mib.widgets.interfaces.*;
import de.vw.mib.widgets.models.*;
import de.vw.mib.widgets.ui.*;
public class AbstractContainer extends AbstractWidget implements ContainerModel {
    private WidgetModel[] children=new WidgetModel[0];
    public WidgetModel[] getChildren(){return children;}
    public void setChildren(WidgetModel[] c){for(int i=0;i<children.length;i++)((AbstractWidget)children[i]).setParent(null);children=c;for(int i=0;i<c.length;i++)((AbstractWidget)c[i]).setParent(this);}
    public void init(ViewModel v){super.init(v);for(int i=0;i<children.length;i++)children[i].init(v);}
    public void deInit(){for(int i=0;i<children.length;i++)children[i].deInit();super.deInit();}
    public final void set_scalingX(float f){} public final void set_scalingY(float f){} public final void set_scalingZ(float f){}
}
