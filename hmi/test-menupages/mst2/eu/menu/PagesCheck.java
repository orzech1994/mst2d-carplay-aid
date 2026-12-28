package mst2.eu.menu;

import de.vw.mib.graphics.*;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.skin.*;
import de.vw.mib.widgets.*;
import de.vw.mib.widgets.controller.DefaultPushButtonController;
import de.vw.mib.widgets.models.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;

/* Walks through every page of the real menu (NativeModMenu) by pressing its buttons, with stand-ins for the widgets of the radio, and writes down what is on them:
 * pages-<language>.txt, one line per area or writing, for a drawing on the PC. Checked: nothing sticks out, every widget is put away again, all pages work in every
 * language, saving and discarding, and the same without the pictures of the radio. */
public final class PagesCheck {
    /* the colours the skin gives by name (generated class in the radio) */
    public static final class Pool {
        static final Color C=new Color(0xff777777),RED=new Color(0xffd92400);static final Color[] A={C,C,C,C,C,C,C,C,C};static final de.vw.mib.graphics.font.FontAttribs F=new de.vw.mib.graphics.font.FontAttribs("skin",30,65536);
        public static final Color[] COLOR__ARRAY1_12=A,COLOR__ARRAY1_17=A;public static final Color COLOR_19=C,COLOR_20=RED,COLOR_0=Color.WHITE;public static final Gradient GRADIENT_0=new Gradient();
        public static final de.vw.mib.graphics.font.FontAttribs FONT_ATTRIBS_19=F,FONT_ATTRIBS_18=F;public static final Color[] COLOR__ARRAY1_28=A,COLOR__ARRAY1_30=A;public static final Color COLOR_15=C;      // the numbers of skin 5
    }
    /** The pictures of the skin, or a skin without the grey plate. */
    static final class Pictures implements SkinImagePool,SkinAnimationPool {
        final boolean parts;Pictures(boolean p){parts=p;}
        public Image getImage(int i){return new Image(i,-1);}
        public Image[] getImageArray(int i){if(!parts&&i==112)return null;Image[] a=new Image[9];for(int k=0;k<9;k++)a[k]=new Image(i,k);return a;}
        public de.vw.mib.animation.easing.EasingParams[] getEasingParamsArray(int i){return new de.vw.mib.animation.easing.EasingParams[0];}
    }
    static int checks;static NativeModMenu menu;static View root;static Object host;static PrintStream out;static String at="";static ArrayList queue=new ArrayList();
    static void check(boolean ok,String what){checks++;if(!ok){System.out.println("FAILED: "+at+": "+what);System.exit(1);}}
    static Object unsafe()throws Exception{Field f=Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");f.setAccessible(true);return f.get(null);}
    static Object bare(Class c)throws Exception{Object u=unsafe();return u.getClass().getMethod("allocateInstance",new Class[]{Class.class}).invoke(u,new Object[]{c});}
    static Field field(Object o,String n)throws Exception{for(Class c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}catch(NoSuchFieldException up){}throw new Exception("no field "+n);}
    static void set(Object o,String n,Object v)throws Exception{Object u=unsafe();Object pos=u.getClass().getMethod("objectFieldOffset",new Class[]{Field.class}).invoke(u,new Object[]{field(o,n)});u.getClass().getMethod("putObject",new Class[]{Object.class,Long.TYPE,Object.class}).invoke(u,new Object[]{o,pos,v});}
    static Object get(Object o,String n)throws Exception{return field(o,n).get(o);}
    static Object call(Object o,String n)throws Exception{Method m=o.getClass().getDeclaredMethod(n,new Class[0]);m.setAccessible(true);return m.invoke(o,new Object[0]);}

    static void open(boolean parts)throws Exception{
        AbstractWidget.living=0;
        Constructor c=StockSettingsStyle.class.getDeclaredConstructor(new Class[]{SkinImagePool.class,SkinAnimationPool.class,Class.class,SkinResources.class});c.setAccessible(true);
        Object style=c.newInstance(new Object[]{new Pictures(parts),new Pictures(parts),Pool.class,SkinResources.forId(5)});
        menu=(NativeModMenu)bare(NativeModMenu.class);host=bare(Class.forName("mst2.eu.menu.NativeModMenu$Desktop"));
        root=new View();root.init(true,255,true,null,true,480,true,"root",0,null,true,800,0,0);root.setChildren(new WidgetModel[0]);
        set(menu,"host",host);set(menu,"root",root);set(menu,"history",new ArrayList());set(menu,"settingsStyle",style);
        set(menu,"settings",MenuSettings.open(null));set(menu,"observedApplyState",MenuSettings.IDLE);set(menu,"menuChildren",root.getChildren());
        Class page=Class.forName("mst2.eu.menu.NativeModMenu$Page");Constructor p=page.getDeclaredConstructor(new Class[]{String.class,String.class,String[].class});p.setAccessible(true);
        set(menu,"page",p.newInstance(new Object[]{MenuCatalog.ROOT,MenuCatalog.title(MenuCatalog.ROOT),null}));call(menu,"renderPage");
    }

    /* ---- the page as it is ---- */
    static Button find(WidgetModel w,String name){
        if(w instanceof Button&&name.equals(w.get_name()))return (Button)w;
        WidgetModel[] all=w instanceof AbstractTemplateList?(WidgetModel[])((AbstractTemplateList)w).clones.toArray(new WidgetModel[0]):w instanceof ContainerModel?((ContainerModel)w).getChildren():new WidgetModel[0];
        for(int i=0;i<all.length;i++){Button b=find(all[i],name);if(b!=null)return b;}
        return null;
    }
    /** What the listener of the button starts, without the desktop of the radio in between. */
    static void press(String name)throws Exception{
        Button b=find(root,name);check(b!=null,"button "+name);ArrayList l=((DefaultPushButtonController)b.getController()).listeners;check(l.size()==1,"one listener: "+name);
        Object adapter=l.get(0);Runnable r=null;Field[] f=adapter.getClass().getDeclaredFields();
        for(int i=0;i<f.length;i++){f[i].setAccessible(true);Object v=f[i].get(adapter);if(v instanceof Runnable)r=(Runnable)v;}
        check(r!=null,"selection of "+name);r.run();
    }
    static void walk(WidgetModel w,int x,int y,int cx,int cy,int cw,int ch,boolean strict){
        x+=w.get_x();y+=w.get_y();int wd=w.get_width(),h=w.get_height();
        if(y<-500||y>=cy+ch)return;
        String place=x+"\t"+y+"\t"+wd+"\t"+h+"\t"+cy+"\t"+(cy+ch);
        if(strict)check(x>=cx&&x+wd<=cx+cw&&y>=cy&&y+h<=cy+ch,w.get_name()+" sticks out: "+place);
        if(w instanceof StaticImage){StaticImage s=(StaticImage)w;out.println("I\t"+place+"\t"+s.image.id+"\t"+s.image.state+"\t"+(s.colored?Integer.toHexString(s.color.argb):"-"));return;}
        if(w instanceof TextArea){TextArea t=(TextArea)w;check(t.font.style==65536,"style of the font of "+t.text);check(t.text.length()!=0,"empty writing "+t.get_name());
            out.println("T\t"+place+"\t"+Integer.toHexString(t.front.argb)+"\t"+Integer.toHexString(t.back.argb)+"\t"+t.font.name+"\t"+t.font.size+"\t"+t.horizontal+"\t"+t.vertical+"\t"+t.breaks+"\t"+t.text);return;}
        if(w instanceof Scrollbar){AbstractTemplateList l=(AbstractTemplateList)((Scrollbar)w).list;if(l.getMaximum()>0)out.println("S\t"+place+"\t"+l.getValue()+"\t"+l.getMaximum());return;}
        if(w instanceof AbstractTemplateList){AbstractTemplateList l=(AbstractTemplateList)w;for(int i=0;i<l.clones.size();i++){WidgetModel c=(WidgetModel)l.clones.get(i);
            if(c.get_y()>-500)walk(c,x,y,x,y,wd,h,false);}return;}
        if(w instanceof ContainerModel){WidgetModel[] c=((ContainerModel)w).getChildren();boolean row=w instanceof ListItem;for(int i=0;i<c.length;i++){
            if(w!=root&&!row)check(c[i].get_x()>=0&&c[i].get_y()>=0&&c[i].get_x()+c[i].get_width()<=wd&&c[i].get_y()+c[i].get_height()<=h,c[i].get_name()+" sticks out of "+w.get_name());walk(c[i],x,y,cx,cy,cw,ch,strict&&w==root);}}
    }
    static void show(String name)throws Exception{at=name;out.println("P\t"+name);walk(root,0,0,0,0,800,480,true);}
    static int count(WidgetModel w){int n=w==root?0:1;if(w instanceof AbstractTemplateList){ArrayList l=((AbstractTemplateList)w).clones;for(int i=0;i<l.size();i++)n+=count((WidgetModel)l.get(i));return n;}
        if(w instanceof ContainerModel){WidgetModel[] c=((ContainerModel)w).getChildren();for(int i=0;i<c.length;i++)n+=count(c[i]);}return n;}
    static void clean(){check(AbstractWidget.living==count(root),"widgets left over: "+AbstractWidget.living+" of "+count(root));}
    static MenuSettings settings()throws Exception{return (MenuSettings)get(menu,"settings");}
    static void scrolled(String name)throws Exception{
        WidgetModel[] all=root.getChildren();for(int i=0;i<all.length;i++)if(all[i] instanceof AbstractTemplateList){AbstractTemplateList l=(AbstractTemplateList)all[i];if(l.getMaximum()>0){l.setValue(l.getMaximum());show(name+" (end)");l.setValue(0);}}
    }
    static void all(String language,boolean parts)throws Exception{
        settings().set("settings.language",language);settings().requestApply();call(menu,"renderPage");
        show("root");scrolled("root");clean();
        press("Help");show("root help");scrolled("root help");press("Back");clean();
        for(int i=0;i<MenuCatalog.ITEMS.length;i++){String[] item=MenuCatalog.ITEMS[i];if(!"root".equals(item[0]))continue;
            press(item[3]);String name=item[3];show(name);scrolled(name);clean();
            if("page".equals(item[2]))for(int k=0;k<MenuCatalog.ITEMS.length;k++){String[] in=MenuCatalog.ITEMS[k];if(!in[0].equals(item[3])||!"choice".equals(in[2]))continue;
                press(in[3]);show(in[3]);scrolled(in[3]);check(find(root,"Help")==null,"the help is on the page itself");
                String[] choices=MenuSettings.choices(in[3]);String now=settings().get(in[3]);press("Choice."+choices[choices.length-1]);check(settings().get(in[3]).equals(choices[choices.length-1]),"chosen");show(in[3]+" changed");
                settings().set(in[3],now);press("Back");clean();}
            if("page".equals(item[2])&&!"status".equals(item[3])){press("Help");show(name+" help");scrolled(name+" help");press("Back");}
            press("Back");clean();
        }
        press("status");press("SaveLogs");show("status, logs");mst2.eu.cluster.MenuBridge.logs="";press("Back");
        // a change, the two keys, the question on the way out
        press("map");String before=settings().get("settings.eta");press("settings.eta");check(!settings().get("settings.eta").equals(before)&&settings().isDirty(),"ticked");show("map changed");scrolled("map changed");
        press("Discard");check(settings().get("settings.eta").equals(before)&&find(root,"Save")==null,"put back, the keys are gone");press("settings.eta");press("Back");press("Back");show("confirm");
        press("KeepEditing");check(find(root,"Save")!=null,"goes on");press("Save");check(!settings().isDirty()&&find(root,"Save")==null,"saved");press("map");press("settings.eta");press("Save");press("Back");clean();
        String store=MenuSettings.store;MenuSettings.store=store+"/no/such/folder";press("map");press("settings.eta");press("Save");show("map not kept");MenuSettings.store=store;press("settings.eta");press("Save");press("Back");clean();
    }
    public static void main(String[] in)throws Exception{
        File t=new File(System.getProperty("java.io.tmpdir"));MenuSettings.ramDir=t.getPath();MenuSettings.fixedDir=t.getPath()+"/none";MenuSettings.store=t.getPath()+"/menu.conf";
        String[] l={"de","en","pl"};
        for(int own=0;own<2;own++)for(int i=0;i<3;i++){
            out=new PrintStream(new FileOutputStream(new File(t,(own==0?"pages-":"own-")+l[i]+".txt")),false,"UTF-8");open(own==0);all(l[i],own==0);
            check((get(menu,"partsKnown")).equals(new Integer(own==0?2:1)),"with or without the pictures of the radio");out.close();
        }
        check(mst2.eu.cluster.MenuBridge.failures==0,"no failure noted");
        System.out.println("PAGES TESTS PASSED ("+checks+" checks)");
    }
}
