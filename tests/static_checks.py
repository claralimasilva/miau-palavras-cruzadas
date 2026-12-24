from pathlib import Path
import xml.etree.ElementTree as ET
import hashlib
root=Path(__file__).resolve().parent.parent
main=root/'app/src/main'
manifest=ET.parse(main/'AndroidManifest.xml').getroot()
assert not manifest.findall('uses-permission')
assert not manifest.findall('uses-feature')
app=manifest.find('application')
android='{http://schemas.android.com/apk/res/android}'
assert app.attrib[android+'allowBackup']=='false'
assert app.attrib[android+'icon']=='@drawable/ic_launcher'
assert app.attrib[android+'label']=='Miau Cruzadas'
assert len(app.findall('activity'))==1 and not app.findall('service') and not app.findall('receiver')
src=(main/'java/app/clarals/miaupalavrascruzadas/MainActivity.java').read_text()
assert all(s in src for s in ('SharedPreferences','confirmReset','setImeHintLocales','pt-BR','TOUCH=48','GAP=8','GROUP=12','android:','Miau Cruzadas') if s!='android:')
assert all(s not in src for s in ('WebView','HttpURLConnection','android.permission.INTERNET','TimerTask','WakeLock','setKeepScreenOn'))
assert '12345' not in src and 'boardProgress.setProgress(game.filled())' in src
assert src.count('setAccessibilityHeading(true)')==src.count('Build.VERSION.SDK_INT>=28')
assert "Desenvolvido por: Clara Cavalcante" in src
for f in main.rglob('*.xml'): ET.parse(f)
fonts={'Nunito.ttf':'35c9ccde80bd7e3d202db03a9c1e949250a05b1c','Quicksand.ttf':'03482442e553ad861f9aa370b0a257483b137f2c','Nunito-OFL.txt':'4950a581beaa98348962ef525d7857166fa32dbd','Quicksand-OFL.txt':'c94d5ac363c3a64d8daeb850c33dfe58887ddfa4'}
for name,sha in fonts.items():
    data=(main/'assets/fonts'/name).read_bytes()
    actual=hashlib.sha1(f'blob {len(data)}\0'.encode()+data).hexdigest()
    assert actual==sha,(name,actual)
assert 'versionName \'0.1.0\'' in (root/'app/build.gradle').read_text()
assert 'minSdk 26' in (root/'app/build.gradle').read_text()
print('Static checks: manifest permissions, local data, no background/web, accessibility gates, XML, SDK typography hashes, identity OK.')

