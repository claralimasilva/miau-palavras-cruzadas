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
assert '12345' not in src and 'class CellInput extends EditText' in src
assert 'Inserir na grade' not in src and 'InputConnectionWrapper' in src
assert 'Build.VERSION.SDK_INT>=33)currentConnection=new Api33Connection' in src
assert '@android.annotation.TargetApi(33)' in src
for signature in ('commitText(CharSequence text,int newCursorPosition,TextAttribute attribute)','setComposingText(CharSequence text,int newCursorPosition,TextAttribute attribute)','setComposingRegion(int start,int end,TextAttribute attribute)'):
    assert signature in src
assert 'generation==connectionGeneration' in src and 'Crossword.InputEdits' in src
assert 'return super.commitText(text,newCursorPosition);' in src
assert 'return super.setComposingText(text,newCursorPosition);' in src

assert 'frame.addView(cell,new FrameLayout.LayoutParams(-1,-1))' in src
assert 'boardVertical,bp' in src and 'addOnGlobalLayoutListener' in src
assert all(x in src for x in ('putInt("economy:balance",economy.balance())','putStringSet("economy:claimed",economy.claimedKeys())','putStringSet("economy:tainted",economy.taintedKeys())','persistEconomy(prefs.edit().putString("puzzle:"+game.puzzle.id,game.encode())','economy.migrateLegacy(p,saved(p)','putBoolean("economy:v1",true)'))
assert 'putInt("points:"+game.puzzle.id' not in src
assert 'revealLetter' in src and 'revealWord' in src and 'confirmHint' in src
assert src.count('setAccessibilityHeading(true)')==src.count('Build.VERSION.SDK_INT>=28')
assert "Desenvolvido por: Clara Cavalcante" in src
for f in main.rglob('*.xml'): ET.parse(f)
launcher=ET.parse(main/'res/drawable-anydpi-v26/ic_launcher.xml').getroot()
assert launcher.tag=='adaptive-icon'
assert launcher.find('background').attrib[android+'drawable']=='@color/launcher_background'
assert launcher.find('foreground').attrib[android+'drawable']=='@drawable/ic_launcher_art'
import struct
for name,digest in {
    'ic_launcher.png':'549423b71e134dfc538f9ab28b250eb50a27bbdaef39e106e3e3260b2af1ef08',
    'ic_launcher_art.png':'3351e5cecaa2722b0c9bda821e49c5c2348a78b83c529086d8ba2abfc849eadc',
}.items():
    png=(main/'res/drawable-nodpi'/name).read_bytes()
    assert png.startswith(b'\x89PNG\r\n\x1a\n') and struct.unpack('>II',png[16:24])==(432,432)
    assert hashlib.sha256(png).hexdigest()==digest
assert not (main/'res/drawable/ic_launcher.xml').exists()
fonts={'Nunito.ttf':'35c9ccde80bd7e3d202db03a9c1e949250a05b1c','Quicksand.ttf':'03482442e553ad861f9aa370b0a257483b137f2c','Nunito-OFL.txt':'4950a581beaa98348962ef525d7857166fa32dbd','Quicksand-OFL.txt':'c94d5ac363c3a64d8daeb850c33dfe58887ddfa4'}
for name,sha in fonts.items():
    data=(main/'assets/fonts'/name).read_bytes()
    actual=hashlib.sha1(f'blob {len(data)}\0'.encode()+data).hexdigest()
    assert actual==sha,(name,actual)
assert 'versionName \'0.1.6\'' in (root/'app/build.gradle').read_text()
assert 'minSdk 26' in (root/'app/build.gradle').read_text()
assert 'versionCode 7' in (root/'app/build.gradle').read_text()
print('Static checks: manifest permissions, local data, no background/web, accessibility gates, XML, SDK typography hashes, identity OK.')


assert 'root.bringChildToFront(shown?clueBar:boardVertical)' in src
assert 'insets.isVisible(WindowInsets.Type.ime())' in src and 'Build.VERSION.SDK_INT>=30' in src
assert 'stepClue(-1)' in src and 'stepClue(1)' in src and 'if(editing){' in src
assert 'Sem acentos; toque na casa para digitar.' not in src
assert src.index('previous.settleForClueChange()')<src.index('entry=Crossword.adjacentEntry')
assert 'previous.edits.retireForNavigation()' in src and '++connectionGeneration' in src
assert 'restartInput(previous)' in src and 'retired&&previous==cells[row][col]' in src
assert 'if(currentConnection==this)currentConnection=null' in src

# Both wrap-content labels retain the full weighted space between equal arrows.
assert 'direction.setGravity(Gravity.CENTER_HORIZONTAL)' in src
assert 'clue.setGravity(Gravity.CENTER_HORIZONTAL)' in src
assert 'clueBar.addView(clueScroll,new LinearLayout.LayoutParams(0,-2,1f))' in src
assert 'addIcon(clueBar,previous,false)' in src and 'addIcon(clueBar,next,false)' in src
assert 'stack(cluePanel,direction,0);stack(cluePanel,clue,0)' in src

# Measured board width, no horizontal scrolling; resize existing editor instances.
assert 'HorizontalScrollView' not in src and 'boardScroll' not in src
assert 'int availableWidth=MeasureSpec.getSize(width)-getPaddingLeft()-getPaddingRight()' in src
assert 'Crossword.fitCell(availableWidth,availableHeight,game.puzzle.size' in src
assert 'lp.width=side;lp.height=side;' in src
assert 'boardVertical.addView(board,new ScrollView.LayoutParams(-2,-2,Gravity.CENTER_HORIZONTAL))' in src
assert 'viewport.scrollTo(0,' in src and 'appliedSide=side' in src
assert 'setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,letterSize)' in src

assert all(x in src for x in ("ValueAnimator.areAnimatorsEnabled()","animator.setDuration(750)","owner.getOverlay().add(stars)","new AlertDialog.Builder(this).setView(scroll).create()","Crossword.nextPhase(completed.puzzle)","content.setAccessibilityPaneTitle(message)","dialog.setOnDismissListener","dialog.setCanceledOnTouchOutside(false)","canvas.clipRect(x0,y0,right,bottom)","completionAnimator.removeAllUpdateListeners()","clearCompletionCelebration();super.onStop()","clearCompletionCelebration();super.onDestroy()"))

assert "postDelayed(completionDismiss" not in src
assert "Crossword.phaseLabel(puzzle)" in src and "ForegroundColorSpan(accent)" in src

cat_header=ET.parse(main/'res/drawable/miau_header_cat.xml').getroot()
assert cat_header.tag=='vector' and cat_header.attrib[android+'viewportWidth']=='140' and cat_header.attrib[android+'viewportHeight']=='120' and len(cat_header.findall('path'))==9
assert 'homeHeader();' in src and 'new android.text.style.ImageSpan(cat' in src and 'icon("⚙︎","Ajustes",this::settings)' in src
assert 'Uma pausa gostosa' not in src and '+1 por palavra certa sem dica' not in src
assert 'stack(root,button("Ajustes",this::settings,false),GROUP)' not in src
