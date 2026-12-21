package com.donix.figure;
import android.app.*;import android.widget.*;import java.io.File;
final class AttackStyle {
 static final String[] LABEL={"パンチ・格闘","キック","ビーム・光線","刀・剣・斬撃","銃・射撃","雷・電撃","炎・火炎","氷・冷気","竜巻・衝撃波","コンボ必殺技"};
 static int group(int id){return id<10?0:id<20?1:id<30?2:id<35?3:id<40?4:id<43?id-35:id<45?8:9;}
 static int mask(MainActivity a,File f,boolean special){return a.prefs.getInt("attackstyle_"+f.getName()+(special?"_special":"_normal"),0);}
 static void edit(MainActivity a,File f){LinearLayout root=new LinearLayout(a);root.setOrientation(1);TextView hint=new TextView(a);hint.setText("複数選択できます。未選択は自動。");root.addView(hint);CheckBox[][] boxes=new CheckBox[2][10];for(int j=0;j<2;j++){TextView title=new TextView(a);title.setText(j==0?"通常攻撃・反撃・支援":"必殺技（Lv10以上・EN40以上）");root.addView(title);int m=mask(a,f,j==1);for(int i=0;i<10;i++){CheckBox b=new CheckBox(a);b.setText(LABEL[i]);b.setChecked((m&(1<<i))!=0);boxes[j][i]=b;root.addView(b);}}ScrollView scroll=new ScrollView(a);scroll.addView(root);new AlertDialog.Builder(a).setTitle("攻撃スタイル設定").setView(scroll).setPositiveButton("保存",(d,w)->{android.content.SharedPreferences.Editor ed=a.prefs.edit();for(int j=0;j<2;j++){int m=0;for(int i=0;i<10;i++)if(boxes[j][i].isChecked())m|=1<<i;ed.putInt("attackstyle_"+f.getName()+(j==1?"_special":"_normal"),m);}ed.apply();}).setNegativeButton("取消",null).show();}
}