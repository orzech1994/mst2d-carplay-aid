package de.vw.mib.graphics.font;
public class FontAttribs { public final String name; public int size; public final int style; public FontAttribs(String n,int s){this(n,s,0);} public FontAttribs(String n,int s,int t){name=n;size=s;style=t;} public FontAttribs(FontAttribs o){this(o.name,o.size,o.style);} public int getSize(){return size;} public void setSize(int s){size=s;} }
