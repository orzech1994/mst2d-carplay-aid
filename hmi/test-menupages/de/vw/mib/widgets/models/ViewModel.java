package de.vw.mib.widgets.models;
import de.vw.mib.widgets.event.ViewChangedListener;
public interface ViewModel extends ContainerModel { boolean is_activated(); boolean is_visible(); void repaint(); void setChildren(WidgetModel[] c); void addViewChangedListener(ViewChangedListener l); void removeViewChangedListener(ViewChangedListener l); }
