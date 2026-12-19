package com.donix.figure;
import android.media.*;
import android.net.Uri;
import java.nio.*;
import java.util.concurrent.*;
final class MusicLevel {
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 static void apply(MainActivity a, Uri uri, String key, java.util.function.Consumer<Float> done){
  String cache="music_gain_v1_"+key;
  if(a.prefs.contains(cache)){done.accept(a.prefs.getFloat(cache,1f));return;}
  worker.execute(()->{float gain=measure(a,uri);a.prefs.edit().putFloat(cache,gain).apply();a.runOnUiThread(()->done.accept(gain));});
 }
 static float measure(MainActivity a,Uri uri){
  MediaExtractor ex=new MediaExtractor();MediaCodec codec=null;
  try{
   ex.setDataSource(a,uri,null);MediaFormat fmt=null;
   for(int i=0;i<ex.getTrackCount();i++){MediaFormat f=ex.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("audio/")){fmt=f;ex.selectTrack(i);break;}}
   if(fmt==null)return 1;
   codec=MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME));codec.configure(fmt,null,null,0);codec.start();
   boolean inputEnd=false;MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();double sum=0,peak=0;long count=0;int encoding=2;long deadline=android.os.SystemClock.elapsedRealtime()+12000;
   while(android.os.SystemClock.elapsedRealtime()<deadline){
    if(!inputEnd){int i=codec.dequeueInputBuffer(5000);if(i>=0){ByteBuffer b=codec.getInputBuffer(i);int n=ex.readSampleData(b,0);long t=ex.getSampleTime();if(n<0||t>15000000){codec.queueInputBuffer(i,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inputEnd=true;}else{codec.queueInputBuffer(i,0,n,t,0);ex.advance();}}}
    int o=codec.dequeueOutputBuffer(info,5000);
    if(o==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){MediaFormat f=codec.getOutputFormat();if(f.containsKey(MediaFormat.KEY_PCM_ENCODING))encoding=f.getInteger(MediaFormat.KEY_PCM_ENCODING);}
    if(o>=0){ByteBuffer b=codec.getOutputBuffer(o);if(b!=null){b.order(ByteOrder.LITTLE_ENDIAN);b.position(info.offset);b.limit(info.offset+info.size);while(b.remaining()>=(encoding==4?4:2)){double v=encoding==4?b.getFloat():b.getShort()/32768.0;if(Math.abs(v)>.003){sum+=v*v;count++;}peak=Math.max(peak,Math.abs(v));}}codec.releaseOutputBuffer(o,false);if((info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0)break;}
   }
   if(count<100||peak<=0)return 1;double rms=Math.sqrt(sum/count);return (float)Math.max(.15,Math.min(3,Math.min(.12/rms,.95/peak)));
  }catch(Exception e){return 1;}finally{if(codec!=null)try{codec.release();}catch(Exception ignored){}ex.release();}
 }
}
