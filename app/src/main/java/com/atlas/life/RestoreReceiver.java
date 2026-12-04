package com.atlas.life;
import android.content.*;
public class RestoreReceiver extends BroadcastReceiver { @Override public void onReceive(Context c,Intent i){AlarmScheduler.restore(c);} }