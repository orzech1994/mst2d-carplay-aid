package de.vw.mib.widgets;
import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.*;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.widgets.controller.*;
import de.vw.mib.widgets.interfaces.*;
import de.vw.mib.widgets.models.*;
import de.vw.mib.widgets.ui.*;
/* A list with everything it holds, shown through clones as in the radio; the value counts whole rows. */
public class AbstractTemplateList extends AbstractWidget implements ContainerModel, Adjustable {
    private WidgetModel[] masters=new WidgetModel[0]; private WidgetCloneFactory factory; public java.util.ArrayList clones=new java.util.ArrayList(); private ViewModel view; private int value,spacing;
    public WidgetModel[] getChildren(){return masters;} public void setChildren(WidgetModel[] c){masters=c;} public void setWidgetCloneFactory(WidgetCloneFactory f){factory=f;} public WidgetCloneFactory getWidgetCloneFactory(){return factory;}
    public void init(ViewModel v){super.init(v);view=v;}
    public void validateListImmediately(int w){drop();for(int i=0;i<masters.length;i++){AbstractWidget c=(AbstractWidget)factory.createWidgetCloneable((WidgetCloneable)masters[i]);c.setParent(this);c.init(view);clones.add(c);}place();}
    private void place(){int y=0;for(int i=0;i<clones.size();i++){AbstractWidget c=(AbstractWidget)clones.get(i);if(i<value)c.set_y(-1000);else{c.set_y(y);y+=c.get_height()+spacing;}}}
    private void drop(){for(int i=0;i<clones.size();i++){AbstractWidget c=(AbstractWidget)clones.get(i);c.deInit();factory.destroyWidgetCloneable((WidgetCloneable)c);}clones.clear();}
    public void deInit(){drop();super.deInit();}
    public int getMinimum(){return 0;} public int getMaximum(){int h=0;for(int i=clones.size()-1;i>=0;i--){h+=((AbstractWidget)clones.get(i)).get_height()+(h==0?0:spacing);if(h>get_height())return i+1;}return 0;}
    public int getValue(){return value;} public void setValue(int v){value=v;place();}
    public void set_spacingVertical(int s){spacing=s;} public void set_interactive(boolean b){} public void set_browsingHideScrollBar(boolean b){} public void set_scrollTypeTouch(int t){} public void set_scrollTypeRotary(int t){} public void set_forwardPressDelay(int d){}
}
