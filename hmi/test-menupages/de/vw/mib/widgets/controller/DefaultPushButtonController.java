package de.vw.mib.widgets.controller;
import de.vw.mib.widgets.event.OutEventListener;
public class DefaultPushButtonController implements WidgetController { public java.util.ArrayList listeners=new java.util.ArrayList(); public void addOutEventListener(OutEventListener l){listeners.add(l);} public void removeOutEventListener(OutEventListener l){listeners.remove(l);} }
