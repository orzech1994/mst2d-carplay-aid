package de.vw.mib.widgets;
import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.graphics.*;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.widgets.controller.*;
import de.vw.mib.widgets.interfaces.*;
import de.vw.mib.widgets.models.*;
import de.vw.mib.widgets.ui.*;
public class View extends AbstractContainer implements ViewModel { public boolean is_activated(){return true;} public boolean is_visible(){return true;} public void addViewChangedListener(de.vw.mib.widgets.event.ViewChangedListener l){} public void removeViewChangedListener(de.vw.mib.widgets.event.ViewChangedListener l){} }
