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
open(p, 'w', encoding='utf-8').write(s)
print(s)
