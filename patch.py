import glob, os, re, shutil
base = 'android/app/src/main'
pkg = f'{base}/java/com/vishen/lifemosaic'
os.makedirs(pkg, exist_ok=True)
for f in glob.glob('native/*.java'): shutil.copy(f, pkg)
os.makedirs(f'{base}/res/xml', exist_ok=True)
shutil.copy('native/accessibility_service_config.xml', f'{base}/res/xml/')
m = f'{base}/AndroidManifest.xml'; s = open(m).read()
perms = ''.join(f'<uses-permission android:name="android.permission.{p}"/>\n' for p in
  ['POST_NOTIFICATIONS','SCHEDULE_EXACT_ALARM','USE_EXACT_ALARM','RECEIVE_BOOT_COMPLETED','VIBRATE'])
svc = '''<service android:name="com.vishen.lifemosaic.ReelGuardService" android:exported="true"
  android:label="Life Mosaic Reel Guard" android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">
  <intent-filter><action android:name="android.accessibilityservice.AccessibilityService"/></intent-filter>
  <meta-data android:name="android.accessibilityservice" android:resource="@xml/accessibility_service_config"/>
</service>
'''
s = s.replace('<application', perms + '<application', 1).replace('</application>', svc + '</application>', 1)
open(m, 'w').write(s)
st = f'{base}/res/values/strings.xml'; t = open(st).read()
t = t.replace('</resources>', '<string name="reel_guard_desc">Counts and limits Reels and Shorts on this device only. Nothing leaves your phone.</string></resources>')
open(st, 'w').write(t)
if os.path.exists('native/debug.keystore'):
    g = 'android/app/build.gradle'; b = open(g).read()
    sign = 'android {\n  signingConfigs { debug { storeFile file("../../native/debug.keystore"); storePassword "android"; keyAlias "androiddebugkey"; keyPassword "android" } }'
    b = re.sub(r'\nandroid \{', '\n' + sign, b, count=1); open(g, 'w').write(b)
print('patched')
