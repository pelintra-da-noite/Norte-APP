p = 'android/app/src/main/AndroidManifest.xml'
s = open(p, encoding='utf-8').read()
assert '</application>' in s, 'manifest inesperado'
perm = ('    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />\n'
        '    <uses-permission android:name="android.permission.PACKAGE_USAGE_STATS" />\n'
        '    <uses-permission android:name="android.permission.USE_EXACT_ALARM" />\n'
        '    <uses-permission android:name="android.permission.WAKE_LOCK" />\n'
        '    <uses-permission android:name="android.permission.VIBRATE" />\n'
        '    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />\n'
        '    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />\n'
        '    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />\n'
        '    <uses-permission android:name="android.permission.USE_FULL_SCREEN_INTENT" />\n')
comp = ('        <receiver android:name=".AlarmReceiver" android:exported="false" />\n'
        '        <receiver android:name=".BootReceiver" android:exported="true">\n'
        '            <intent-filter>\n'
        '                <action android:name="android.intent.action.BOOT_COMPLETED" />\n'
        '                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />\n'
        '                <action android:name="android.intent.action.TIME_SET" />\n'
        '                <action android:name="android.intent.action.TIMEZONE_CHANGED" />\n'
        '            </intent-filter>\n'
        '        </receiver>\n'
        '        <service android:name=".AlarmService" android:exported="false" android:foregroundServiceType="mediaPlayback" />\n'
        '        <activity android:name=".AlarmActivity" android:exported="false" android:showWhenLocked="true" android:turnScreenOn="true"\n'
        '            android:excludeFromRecents="true" android:launchMode="singleInstance" android:taskAffinity=""\n'
        '            android:theme="@style/AppTheme.NoActionBar" />\n')
s = s.replace('</application>', comp + '    </application>\n' + perm, 1)
# A Norte não usa Bluetooth nem Wi-Fi próximo: garantir que nenhuma biblioteca junta essas permissões.
if 'xmlns:tools=' not in s:
    s = s.replace('<manifest ', '<manifest xmlns:tools="http://schemas.android.com/tools" ', 1)
rm = ''.join('    <uses-permission android:name="android.permission.%s" tools:node="remove" />\n' % n for n in
    ('BLUETOOTH_SCAN', 'BLUETOOTH_CONNECT', 'BLUETOOTH_ADVERTISE', 'NEARBY_WIFI_DEVICES'))
s = s.replace('    </application>\n', '    </application>\n' + rm, 1)
open(p, 'w', encoding='utf-8').write(s)
print(s)

# --- widget do ecrã inicial
import os
r = 'android/app/src/main/res/'
for d in ('layout', 'xml', 'drawable'):
    os.makedirs(r + d, exist_ok=True)
open(r + 'drawable/norte_widget_bg.xml', 'w', encoding='utf-8').write('''<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient android:startColor="#E6162A4A" android:endColor="#E60B1220" android:angle="315" />
    <stroke android:width="1dp" android:color="#40FFFFFF" />
    <corners android:radius="28dp" />
</shape>
''')
open(r + 'layout/norte_widget.xml', 'w', encoding='utf-8').write('''<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/nw_root" android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:padding="16dp" android:background="@drawable/norte_widget_bg">
    <TextView android:id="@+id/nw_label" android:layout_width="wrap_content" android:layout_height="wrap_content"
        android:text="PRIORIDADE DE HOJE" android:textColor="#99FFFFFF" android:textSize="10sp" android:letterSpacing="0.08" />
    <TextView android:id="@+id/nw_prio" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
        android:layout_marginTop="4dp" android:text="Abre a Norte" android:textColor="#FFFFFFFF" android:textSize="16sp"
        android:maxLines="3" android:ellipsize="end" />
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal"
        android:gravity="bottom">
        <TextView android:id="@+id/nw_score" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:text="0%" android:textColor="#FFFFFFFF" android:textSize="30sp" android:fontFamily="sans-serif-light" />
        <TextView android:id="@+id/nw_week" android:layout_width="0dp" android:layout_weight="1" android:layout_height="wrap_content"
            android:layout_marginStart="10dp" android:gravity="end" android:text="" android:textColor="#99FFFFFF"
            android:textSize="11sp" android:maxLines="2" android:ellipsize="end" />
    </LinearLayout>
</LinearLayout>
''')
open(r + 'xml/norte_widget_info.xml', 'w', encoding='utf-8').write('''<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:minWidth="180dp" android:minHeight="110dp" android:targetCellWidth="3" android:targetCellHeight="2"
    android:resizeMode="horizontal|vertical" android:updatePeriodMillis="0"
    android:initialLayout="@layout/norte_widget" android:widgetCategory="home_screen" />
''')
s = open(p, encoding='utf-8').read()
s = s.replace('    </application>', '''        <receiver android:name=".NorteWidget" android:exported="false">
            <intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE" /></intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/norte_widget_info" />
        </receiver>
    </application>''', 1)
open(p, 'w', encoding='utf-8').write(s)
print('widget ok')
