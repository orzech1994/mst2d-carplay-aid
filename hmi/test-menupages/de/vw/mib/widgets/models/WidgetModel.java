package de.vw.mib.widgets.models;
public interface WidgetModel { String get_name(); int get_x(); int get_y(); int get_width(); int get_height(); WidgetModel getParent(); void init(ViewModel v); void activate(); void deActivate(); void stopInternalAnimations(); void deInit(); }
