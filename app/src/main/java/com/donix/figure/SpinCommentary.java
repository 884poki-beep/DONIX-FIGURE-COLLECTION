package com.donix.figure;
import android.graphics.*;
import android.speech.tts.TextToSpeech;
import android.os.SystemClock;
import java.util.*;
final class SpinCommentary {
 final MainActivity a; TextToSpeech tts; boolean ready,closed; String line=""; String nameA="",nameB="",readA="",readB=""; long last; int lead, hits; boolean finished; final Random random=new Random(); final Paint p=new Paint(3);
 final String[][] calls={{"さあ、試合開始！","ゴングが鳴りました！","注目の一戦です！","両選手、発射！","いよいよ決戦です！"},{"おおっと、激突！","火花が散った！","強烈なぶつかり合い！","リングが揺れる！","激しい攻防です！"},{"逆転だ！","形勢が変わった！","流れが変わりました！","ここで巻き返す！","勝負は分からない！"},{"追い込まれた！","残り体力がわずか！","大ピンチです！","決着が近い！","踏ん張れるか！"},{"決着です！","勝負あり！","試合終了！","決まりました！","ゴングです！"}};
 final String[][] analysis={{"初動が重要です。","まずは位置取りですね。","回転の勢いに注目です。","両者の動きを見ましょう。","最初の衝突が鍵です。"},{"衝突の角度が重要ですね。","体力差に注目です。","勢いのある接触でした。","まだ勝負は続きます。","次の動きが重要です。"},{"体力差が入れ替わりました。","流れを取り戻しましたね。","ここからが勝負です。","まだ油断できません。","展開が変わりましたね。"},{"体力の維持が難しい局面です。","次の衝突が鍵ですね。","慎重な動きが必要です。","最後まで分かりません。","残り体力に注目です。"},{"最後まで激しい試合でした。","両者の健闘をたたえたいですね。","見応えのある試合でした。","結果が出ましたね。","お疲れさまでした。"}};
 SpinCommentary(MainActivity a){this.a=a;if(a.prefs.getBoolean("spin_voice",true))tts=new TextToSpeech(a,status->{if(!closed&&tts!=null&&status==TextToSpeech.SUCCESS){int result=tts.setLanguage(Locale.JAPANESE);ready=result>=0;}});}
 void reset(){line="";last=0;lead=hits=0;finished=false;if(tts!=null)tts.stop();}
 void say(int type,String detail,boolean force){long now=SystemClock.uptimeMillis();if(!force&&now-last<3500)return;last=now;boolean expert=type!=0&&type!=4&&random.nextBoolean();String[] pool=(expert?analysis:calls)[type];String msg=pool[random.nextInt(pool.length)]+detail;line=(expert?"解説：":"実況：")+msg;if(ready&&a.prefs.getBoolean("spin_voice",true))tts.speak(spoken(msg),TextToSpeech.QUEUE_FLUSH,null,"spin"+now);}
 String spoken(String msg){if(!nameA.isEmpty()&&nameA.equals(nameB))return msg.replace(nameA,readA);StringBuilder out=new StringBuilder();for(int i=0;i<msg.length();){boolean aa=!nameA.isEmpty()&&msg.startsWith(nameA,i),bb=!nameB.isEmpty()&&msg.startsWith(nameB,i);if(aa&&(!bb||nameA.length()>=nameB.length())){out.append(readA);i+=nameA.length();}else if(bb){out.append(readB);i+=nameB.length();}else out.append(msg.charAt(i++));}return out.toString();}
 void start(String a,String b,String ra,String rb){reset();nameA=a;nameB=b;readA=ra.isEmpty()?a:ra;readB=rb.isEmpty()?b:rb;say(0,a+" 対 "+b+"！",true);}
 void hit(int hp,int max,int ehp,int emax,String a,String b){hits++;int n=Integer.compare(hp*emax,ehp*max);int type=lead!=0&&n!=0&&n!=lead?2:Math.min(hp/(float)max,ehp/(float)emax)<.25f?3:1;if(n!=0)lead=n;say(type,type==3?(hp/(float)max<ehp/(float)emax?a:b)+"、踏ん張れるか。":"",false);}
 void end(String winner){if(finished)return;finished=true;say(4,winner.isEmpty()?"引き分け！":winner+"の勝利！",true);}
 void draw(Canvas c,float w,float y){if(line.isEmpty()||!a.prefs.getBoolean("spin_subtitles",true))return;p.setColor(0xdd111111);c.drawRoundRect(new RectF(w*.03f,y-w*.055f,w*.97f,y+w*.015f),8,8,p);p.setColor(-1);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*.036f);String s=android.text.TextUtils.ellipsize(line,new android.text.TextPaint(p),w*.9f,android.text.TextUtils.TruncateAt.END).toString();c.drawText(s,w/2,y,p);}
 void close(){closed=true;if(tts!=null){tts.stop();tts.shutdown();tts=null;}}
 static void settings(MainActivity a){String[] labels={"実況・解説音声","実況・解説字幕"};boolean[] on={a.prefs.getBoolean("spin_voice",true),a.prefs.getBoolean("spin_subtitles",true)};new android.app.AlertDialog.Builder(a).setTitle("回転バトル実況設定").setMultiChoiceItems(labels,on,(d,i,v)->on[i]=v).setPositiveButton("保存",(d,i)->a.prefs.edit().putBoolean("spin_voice",on[0]).putBoolean("spin_subtitles",on[1]).apply()).setNegativeButton("取消",null).show();}
}