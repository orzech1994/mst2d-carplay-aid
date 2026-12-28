package de.vw.mib.graphics.image;
/* id = the number in the skin, state = the picture of an array */
public class Image { public final int id,state; public Image(int i,int s){id=i;state=s;} public ScaleImage getDayImage(){return ScaleImage.ANY;} public ScaleImage getNightImage(){return ScaleImage.ANY;} }
