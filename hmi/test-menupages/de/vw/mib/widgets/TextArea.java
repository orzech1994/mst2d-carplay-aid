package de.vw.mib.widgets;
import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.*;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.widgets.controller.*;
import de.vw.mib.widgets.interfaces.*;
import de.vw.mib.widgets.models.*;
import de.vw.mib.widgets.ui.*;
public class TextArea extends AbstractWidget implements TextAreaModel {
    public String text; public Color front,back; public FontAttribs font; public int horizontal,vertical,breaks;
    public final void set_text(String t){if(t==null)throw new IllegalArgumentException("no text");text=t;} public final void set_colorForeground(Color c){front=c;} public final void set_colorBackground(Color c){back=c;}
    public final void set_padding(Insets i){} public final void set_font(FontAttribs f){font=f;} public final void set_alignmentHorizontal(int a){horizontal=a;} public final void set_alignmentVertical(int a){vertical=a;} public final void set_lineBreakMode(int m){breaks=m;}
}
