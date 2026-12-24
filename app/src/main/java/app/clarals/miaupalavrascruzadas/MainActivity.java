package app.clarals.miaupalavrascruzadas;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Activity {
    private static final int GAP=8, GROUP=12, TOUCH=48;
    private static final String SKIP_FILLED_CROSSINGS="skipFilledCrossings";
    private SharedPreferences prefs;
    private Crossword.Economy economy;
    private boolean dark,updatingCells,programmaticFocus;
    private int paper,card,ink,muted,accent,border,selected,word,block;
    private Typeface bodyFont,titleFont;
    private LinearLayout root,gameToolbar,clueBar;
    private boolean imeOpen;
    private int normalGameHeight,lastGameHeight;
    private ScrollView screen,boardVertical,clueScroll;
    private CellInput[][] cells;
    private FrameLayout[][] cellFrames;
    private TextView[][] cellNumbers;
    private TextView clue,direction,gameTitle;
    private Button hintButton;
    private Crossword.Game game;
    private Crossword.Entry entry;
    private int row,col,cellSide,cellPitch;
    private android.animation.ValueAnimator completionAnimator;
    private LinearLayout completionRoot;
    private View completionOverlay;
    private AlertDialog completionDialog;

    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        paper=dark?0xff191419:0xfffff3f7;card=dark?0xff302630:0xffffffff;
        ink=dark?0xfffcecf5:0xff302630;muted=dark?0xffe4c9d8:0xff69495d;
        accent=dark?0xfff5a8cf:0xff9c2d60;border=dark?0xff97738a:0xffbd8ba6;
        selected=dark?0xff784364:0xffe9a4c5;word=dark?0xff503344:0xffffddeb;block=dark?0xff191419:0xff69495d;
        bodyFont=loadFont("fonts/Nunito.ttf");titleFont=loadFont("fonts/Quicksand.ttf");
        prefs=getSharedPreferences("crosswords-v1",MODE_PRIVATE);
        loadEconomy();
        String active=saved==null?prefs.getString("active",""):saved.getString("active","");
        Crossword.Puzzle p=find(active);
        if(p==null){home();return;}
        open(p);
        if(saved!=null){
            int r=saved.getInt("row",-1),c=saved.getInt("col",-1);
            if(p.open(r,c)){for(Crossword.Entry e:p.at(r,c))if(e.down==saved.getBoolean("down")){entry=e;row=r;col=c;break;}}
            refresh();scrollToCell();
        }
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        if(game!=null){out.putString("active",game.puzzle.id);out.putInt("row",row);out.putInt("col",col);out.putBoolean("down",entry.down);}
    }
    @Override public void onBackPressed(){if(game!=null){hideKeyboard();home();}else super.onBackPressed();}
    @Override protected void onStop(){clearCompletionCelebration();super.onStop();}
    @Override protected void onDestroy(){clearCompletionCelebration();super.onDestroy();}
    private Crossword.Puzzle find(String id){for(Crossword.Puzzle p:Crossword.PUZZLES)if(p.id.equals(id))return p;return null;}
    private Typeface loadFont(String file){try{return Typeface.createFromAsset(getAssets(),file);}catch(RuntimeException e){return Typeface.DEFAULT;}}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private float fontScale(){return getResources().getConfiguration().fontScale;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));if(stroke!=0)g.setStroke(dp(1),stroke);return g;}
    private TextView label(String text,int sp,int color,boolean heading){
        TextView v=new TextView(this);v.setText(text);v.setTextSize(sp);v.setTextColor(color);
        v.setTypeface(heading?titleFont:bodyFont,heading?Typeface.BOLD:Typeface.NORMAL);return v;
    }
    private void stack(LinearLayout parent,View child,int top){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);parent.addView(child,lp);
    }
    private LinearLayout panel(){
        LinearLayout p=vertical();p.setPadding(dp(16),dp(14),dp(16),dp(14));p.setBackground(shape(card,border,18));return p;
    }
    private Button button(String text,Runnable click,boolean primary){
        Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setMinimumHeight(dp(TOUCH));b.setMinHeight(dp(TOUCH));
        b.setTypeface(bodyFont,Typeface.BOLD);b.setTextSize(16);b.setTextColor(primary?(dark?0xff302630:0xffffffff):ink);
        b.setPadding(dp(12),dp(8),dp(12),dp(8));b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(dark?0x33ffffff:0x33732c54),
            shape(primary?accent:card,primary?0:border,14),null));
        b.setOnClickListener(v->click.run());return b;
    }
    private Button icon(String text,String explanation,Runnable click){
        Button b=button(text,click,false);b.setPadding(0,0,0,0);b.setMinWidth(dp(TOUCH));b.setMinimumWidth(dp(TOUCH));
        b.setContentDescription(explanation);b.setTooltipText(explanation);b.setTextSize(20);return b;
    }
    private void layout(){
        screen=new ScrollView(this);screen.setFillViewport(true);screen.setBackgroundColor(paper);
        root=vertical();root.setPadding(dp(12),dp(12),dp(12),dp(24));
        screen.addView(root,new ScrollView.LayoutParams(-1,-2));setContentView(screen);
    }
    private void homeHeader(){
        LinearLayout p=panel();
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=label("",18,ink,true);
        SpannableString logo=new SpannableString("MIAU\u00a0\uFFFC CRUZADAS");
        android.graphics.drawable.Drawable cat=getDrawable(R.drawable.miau_header_cat);
        cat.setBounds(0,0,dp(35),dp(30));
        int position=logo.toString().indexOf('\uFFFC');
        logo.setSpan(new android.text.style.ImageSpan(cat,android.text.style.ImageSpan.ALIGN_BOTTOM),position,position+1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        title.setText(logo);title.setContentDescription("Miau Cruzadas");
        if(Build.VERSION.SDK_INT>=28)title.setAccessibilityHeading(true);
        LinearLayout.LayoutParams textParams=new LinearLayout.LayoutParams(0,-2,1f);
        textParams.rightMargin=dp(GAP);row.addView(title,textParams);
        row.addView(icon("⚙︎","Ajustes",this::settings),new LinearLayout.LayoutParams(dp(TOUCH),dp(TOUCH)));
        stack(p,row,0);stack(root,p,0);
    }
    private String saved(Crossword.Puzzle p){return prefs.getString("puzzle:"+p.id,null);}
    private void loadEconomy(){
        if(prefs.getBoolean("economy:v1",false)){
            economy=new Crossword.Economy(prefs.getInt("economy:balance",0),
                prefs.getStringSet("economy:claimed",Collections.emptySet()),
                prefs.getStringSet("economy:tainted",Collections.emptySet()));
            return;
        }
        economy=new Crossword.Economy();
        for(Crossword.Puzzle p:Crossword.PUZZLES){
            String key="points:"+p.id;
            economy.migrateLegacy(p,saved(p),prefs.contains(key)?prefs.getInt(key,10):null);
        }
        persistEconomy(prefs.edit()).putBoolean("economy:v1",true).apply();
    }
    private SharedPreferences.Editor persistEconomy(SharedPreferences.Editor editor){
        return editor.putInt("economy:balance",economy.balance())
            .putStringSet("economy:claimed",economy.claimedKeys())
            .putStringSet("economy:tainted",economy.taintedKeys());
    }
    private Crossword.Game loadGame(Crossword.Puzzle p){return new Crossword.Game(p,saved(p),economy);}
    private void save(){
        persistEconomy(prefs.edit().putString("puzzle:"+game.puzzle.id,game.encode())
            .putString("active",game.puzzle.id)).apply();
    }
    private void home(){
        clearCompletionCelebration();
        game=null;entry=null;prefs.edit().remove("active").apply();layout();
        homeHeader();
        stack(root,label("Saldo: "+economy.balance()+" pontos",16,accent,true),GAP);
        for(String level:new String[]{"Fácil","Médio","Difícil"}){
            LinearLayout p=panel();TextView title=label(level,21,accent,true);if(Build.VERSION.SDK_INT>=28)title.setAccessibilityHeading(true);stack(p,title,0);
            for(Crossword.Puzzle puzzle:Crossword.PHASES)if(puzzle.level.equals(level)){
                Crossword.Game g=loadGame(puzzle);
                String name=Crossword.phaseLabel(puzzle);
                Button phase=button(name,()->open(puzzle),false);
                if(g.complete()){
                    SpannableString text=new SpannableString(name+"  ✓");
                    text.setSpan(new android.text.style.ForegroundColorSpan(accent),text.length()-1,text.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    phase.setText(text);
                }
                phase.setContentDescription(g.complete()?name+", concluída":name);
                stack(p,phase,GAP);
            }
            stack(root,p,GROUP);
        }
        stack(root,button("Sobre e privacidade",this::about,false),GROUP);
        TextView credit=label("Desenvolvido por: Clara Cavalcante",14,muted,false);credit.setGravity(Gravity.CENTER);
        stack(root,credit,GROUP);
    }
    private boolean skipFilledCrossings(){return prefs.getBoolean(SKIP_FILLED_CROSSINGS,false);}
    private void settings(){
        hideKeyboard();
        LinearLayout content=vertical();content.setPadding(dp(24),dp(GAP),dp(24),dp(12));
        Switch skip=new Switch(this);skip.setText("Pular letras preenchidas nos cruzamentos");
        skip.setTextSize(16);skip.setTextColor(ink);skip.setTypeface(bodyFont);
        skip.setMinimumHeight(dp(TOUCH));skip.setPadding(0,dp(GAP),0,dp(GAP));
        skip.setChecked(skipFilledCrossings());
        skip.setOnCheckedChangeListener((v,enabled)->prefs.edit().putBoolean(SKIP_FILLED_CROSSINGS,enabled).apply());
        stack(content,skip,0);
        stack(content,label("Ao digitar, avance sobre as letras de palavras que se cruzam. Toque em qualquer casa para corrigir.",14,muted,false),GAP);
        new AlertDialog.Builder(this).setTitle("Ajustes").setView(content).setPositiveButton("Fechar",null).show();
    }
    private void selectClueStart(){
        int index=game.firstInputIndex(entry,skipFilledCrossings());row=entry.r(index);col=entry.c(index);
    }
    private void about(){
        new AlertDialog.Builder(this).setTitle("Sobre o Miau").setMessage("Versão 0.1.6.\nJogo offline, sem conta, anúncios ou rastreadores. O progresso e os pontos de dicas ficam no aparelho. Desinstalar ou limpar os dados remove o progresso. Nenhum dado é enviado.\n\nDigite nas casas; a letra passa para a seguinte. Acentos e cedilha são normalizados. As pistas estão em português. O saldo é compartilhado entre as fases e começa em zero. Ganhe 1 ponto por palavra certa sem dica, uma vez por palavra. Revelar uma letra custa 3; revelar uma palavra custa 6. Sem compras.\n\nFontes Nunito e Quicksand (SIL Open Font License 1.1).\nDesenvolvido por: Clara Cavalcante")
            .setPositiveButton("Fechar",null).show();
    }
    private void open(Crossword.Puzzle p){
        clearCompletionCelebration();
        game=loadGame(p);entry=p.entries.get(0);selectClueStart();
        prefs.edit().putString("active",p.id).apply();
        // The board owns scrolling; the clue bar changes position without
        // removing the board or any editor from its parent.
        root=vertical();root.setBackgroundColor(paper);root.setPadding(dp(GAP),dp(GAP),dp(GAP),dp(GAP));setContentView(root);
        LinearLayout toolbar=new LinearLayout(this);gameToolbar=toolbar;toolbar.setGravity(Gravity.CENTER_VERTICAL);
        addIcon(toolbar,icon("‹","Voltar aos jogos",()->{hideKeyboard();home();}),false);
        gameTitle=label("",17,ink,true);gameTitle.setSingleLine(true);gameTitle.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(0,-2,1f);titleParams.leftMargin=dp(GAP);titleParams.rightMargin=dp(GAP);toolbar.addView(gameTitle,titleParams);
        addIcon(toolbar,icon("☷","Todas as pistas",this::chooseClue),false);
        hintButton=icon("?","Dicas",this::chooseHint);addIcon(toolbar,hintButton,true);
        addIcon(toolbar,icon("⋮","Mais opções",this::moreOptions),true);
        stack(root,toolbar,0);
        imeOpen=false;normalGameHeight=0;lastGameHeight=0;
        clueBar=new LinearLayout(this);clueBar.setGravity(Gravity.CENTER_VERTICAL);
        clueBar.setBackground(shape(card,border,14));clueBar.setPadding(dp(4),0,dp(4),0);
        Button previous=icon("‹","Pista anterior",()->stepClue(-1));
        Button next=icon("›","Próxima pista",()->stepClue(1));
        // Arrow taps must not steal the currently active editor's focus.
        previous.setFocusableInTouchMode(false);next.setFocusableInTouchMode(false);
        addIcon(clueBar,previous,false);
        clueScroll=new ClueViewport();clueScroll.setFillViewport(false);
        LinearLayout cluePanel=vertical();cluePanel.setPadding(dp(4),dp(4),dp(4),dp(4));
        direction=label("",13,accent,true);direction.setGravity(Gravity.CENTER_HORIZONTAL);direction.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        clue=label("",15,ink,false);clue.setGravity(Gravity.CENTER_HORIZONTAL);clue.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        stack(cluePanel,direction,0);stack(cluePanel,clue,0);
        clueScroll.addView(cluePanel,new ScrollView.LayoutParams(-1,-2));
        clueBar.addView(clueScroll,new LinearLayout.LayoutParams(0,-2,1f));
        addIcon(clueBar,next,false);
        stack(root,clueBar,GAP);
        buildBoard(p);
        final LinearLayout gameRoot=root;
        ViewTreeObserver.OnGlobalLayoutListener observer=()->{
            if(game==null||root!=gameRoot||gameRoot.getHeight()==0)return;
            updateKeyboardLayout(gameRoot);
        };
        gameRoot.getViewTreeObserver().addOnGlobalLayoutListener(observer);
        gameRoot.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View view){}
            @Override public void onViewDetachedFromWindow(View view){
                view.getViewTreeObserver().removeOnGlobalLayoutListener(observer);
                view.removeOnAttachStateChangeListener(this);
            }
        });
        root.setFocusableInTouchMode(true);root.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        refresh();scrollToCell();
    }
    private final class ClueViewport extends ScrollView {
        private int maxHeight=dp(112);
        ClueViewport(){super(MainActivity.this);}
        boolean setMaxHeight(int height){
            if(maxHeight==height)return false;
            maxHeight=height;requestLayout();return true;
        }
        @Override protected void onMeasure(int width,int height){
            int limit=MeasureSpec.getMode(height)==MeasureSpec.UNSPECIFIED?maxHeight:
                Math.min(maxHeight,MeasureSpec.getSize(height));
            super.onMeasure(width,MeasureSpec.makeMeasureSpec(limit,MeasureSpec.AT_MOST));
        }
    }
    private void updateKeyboardLayout(LinearLayout layout){
        int h=layout.getHeight();
        boolean shown;
        if(Build.VERSION.SDK_INT>=30){
            WindowInsets insets=layout.getRootWindowInsets();
            if(insets==null)return;
            shown=insets.isVisible(WindowInsets.Type.ime());
        }else{
            // Since adjustResize shrinks the actual content, keep the largest
            // normal viewport of this Activity. Configuration is the fallback
            // before the first unresized layout (e.g. restored process).
            android.graphics.Rect visible=new android.graphics.Rect();
            layout.getWindowVisibleDisplayFrame(visible);
            int baseline=Math.max(normalGameHeight,dp(getResources().getConfiguration().screenHeightDp));
            shown=Crossword.legacyImeVisible(baseline,Math.min(h,visible.height()),dp(80))
                &&(imeOpen||getCurrentFocus() instanceof CellInput);
        }
        if(!shown)normalGameHeight=Math.max(normalGameHeight,h);
        int heightDp=Math.round(h/getResources().getDisplayMetrics().density);
        boolean compact=Crossword.hideToolbarForIme(shown,heightDp);
        boolean changed=h!=lastGameHeight;
        lastGameHeight=h;
        if(gameToolbar.getVisibility()!=(compact?View.GONE:View.VISIBLE)){
            gameToolbar.setVisibility(compact?View.GONE:View.VISIBLE);changed=true;
        }
        if(shown!=imeOpen){
            imeOpen=shown;
            // Move only the cue, not the board or its focused EditText.
            // bringChildToFront preserves the parent's child instances.
            root.bringChildToFront(shown?clueBar:boardVertical);changed=true;
        }
        if(((ClueViewport)clueScroll).setMaxHeight(dp(Crossword.clueDp(heightDp,fontScale()))))changed=true;
        if(changed)scrollToCell();
    }
    private void stepClue(int delta){
        if(game==null)return;
        boolean editing=imeOpen||getCurrentFocus() instanceof CellInput;
        CellInput previous=cells[row][col];
        boolean wasComplete=game.complete();
        // Finalize the old editor while its entry and coordinates still refer
        // to the old clue. Do not advance/focus until the arrow selects its
        // destination. A same-cell intersection gets a fresh connection.
        boolean retired=previous.settleForClueChange();
        entry=Crossword.adjacentEntry(game.puzzle,entry,delta);
        selectClueStart();refresh();
        if(editing){
            focusCell();
            if(retired&&previous==cells[row][col])
                ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).restartInput(previous);
        }else scrollToCell();
        checkComplete(wasComplete);
    }
    private void addIcon(LinearLayout rowLayout,Button b,boolean gap){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(TOUCH),dp(TOUCH));if(gap)p.leftMargin=dp(GAP);rowLayout.addView(b,p);
    }
    private final class BoardViewport extends ScrollView {
        private int appliedSide;
        BoardViewport(){super(MainActivity.this);}
        @Override protected void onMeasure(int width,int height){
            // The parent gives us the actual available width and weighted
            // height between toolbar and clue, including IME/window resizing.
            int availableWidth=MeasureSpec.getSize(width)-getPaddingLeft()-getPaddingRight();
            int availableHeight=MeasureSpec.getMode(height)==MeasureSpec.UNSPECIFIED?0:
                MeasureSpec.getSize(height)-getPaddingTop()-getPaddingBottom();
            if(availableWidth>0&&game!=null){
                int side=Crossword.fitCell(availableWidth,availableHeight,game.puzzle.size,
                    dp(1),dp(1),dp(Crossword.cellDp(fontScale())));
                if(side!=appliedSide){
                    appliedSide=side;cellSide=side;cellPitch=side+dp(1);
                    resizeCells(side);
                }
            }
            super.onMeasure(width,height);
        }
        @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
            super.onSizeChanged(w,h,oldw,oldh);
            if(w!=oldw||h!=oldh)scrollToCell();
        }
    }
    private void resizeCells(int side){
        final int numberHeight=Math.max(1,Math.round(side*.34f));
        float numberSize=Math.min(android.util.TypedValue.applyDimension(
            android.util.TypedValue.COMPLEX_UNIT_SP,10,getResources().getDisplayMetrics()),side*.22f);
        float letterSize=Math.min(android.util.TypedValue.applyDimension(
            android.util.TypedValue.COMPLEX_UNIT_SP,19,getResources().getDisplayMetrics()),side*.46f);
        for(int r=0;r<cellFrames.length;r++)for(int c=0;c<cellFrames[r].length;c++){
            FrameLayout frame=cellFrames[r][c];
            // Resize existing views in place. Their editable buffers, focus and
            // input connections remain untouched across viewport changes.
            ViewGroup.LayoutParams lp=frame.getLayoutParams();
            lp.width=side;lp.height=side;
            if(cells[r][c]!=null){
                cells[r][c].setPadding(0,numberHeight,0,0);
                cells[r][c].setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,letterSize);
            }
            TextView number=cellNumbers[r][c];
            if(number!=null){
                number.getLayoutParams().height=numberHeight;
                number.setPadding(Math.min(dp(3),Math.round(side*.08f)),Math.min(dp(2),Math.round(side*.03f)),0,0);
                number.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,numberSize);
            }
        }
    }
    private void buildBoard(Crossword.Puzzle p){
        cells=new CellInput[p.size][p.size];cellFrames=new FrameLayout[p.size][p.size];
        cellNumbers=new TextView[p.size][p.size];
        cellSide=dp(1);cellPitch=cellSide+dp(1);
        boardVertical=new BoardViewport();boardVertical.setFillViewport(false);boardVertical.setVerticalScrollBarEnabled(true);
        boardVertical.setHorizontalScrollBarEnabled(false);boardVertical.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        LinearLayout board=vertical();board.setPadding(dp(1),dp(1),dp(1),dp(1));board.setBackgroundColor(border);
        for(int r=0;r<p.size;r++){
            LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);
            for(int c=0;c<p.size;c++){
                FrameLayout frame=new FrameLayout(this);cellFrames[r][c]=frame;
                if(p.open(r,c)){
                    CellInput cell=new CellInput(r,c);
                    frame.addView(cell,new FrameLayout.LayoutParams(-1,-1));
                    // Number and editable letter occupy separate regions.
                    int num=p.numberAt(r,c);
                    if(num>0){
                        TextView number=label(String.valueOf(num),10,muted,false);number.setIncludeFontPadding(false);number.setGravity(Gravity.TOP|Gravity.START);
                        number.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                        FrameLayout.LayoutParams np=new FrameLayout.LayoutParams(-1,1,Gravity.TOP|Gravity.START);
                        frame.addView(number,np);cellNumbers[r][c]=number;
                    }
                    cells[r][c]=cell;
                }else{frame.setBackgroundColor(block);frame.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(cellSide,cellSide);lp.setMargins(0,0,dp(1),dp(1));line.addView(frame,lp);
            }
            board.addView(line,new LinearLayout.LayoutParams(-2,-2));
        }
        boardVertical.addView(board,new ScrollView.LayoutParams(-2,-2,Gravity.CENTER_HORIZONTAL));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,0,1f);bp.topMargin=dp(GAP);root.addView(boardVertical,bp);
    }
    private final class CellInput extends EditText {
        final int r,c;
        boolean focusedAtTouch;
        int connectionGeneration;
        CellConnection currentConnection;
        CellInput(int r,int c){
            super(MainActivity.this);this.r=r;this.c=c;
            setSingleLine(true);setIncludeFontPadding(false);setGravity(Gravity.CENTER);
            setPadding(0,dp(15f*Math.max(1f,fontScale())),0,0);
            setBackgroundColor(android.graphics.Color.TRANSPARENT);setTextColor(ink);setTextSize(19);setTypeface(bodyFont,Typeface.BOLD);
            setMinWidth(0);setMinHeight(0);setMinimumHeight(0);setMinimumWidth(0);setCursorVisible(false);setSelectAllOnFocus(true);
            setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            setImeHintLocales(new LocaleList(Locale.forLanguageTag("pt-BR")));
            setImeOptions(EditorInfo.IME_ACTION_DONE|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            setOnEditorActionListener((v,a,event)->{if(a==EditorInfo.IME_ACTION_DONE){hideKeyboard();return true;}return false;});
            setOnFocusChangeListener((v,has)->{if(has&&!programmaticFocus&&game!=null){select(r,c,false);scrollToCell();}});
            setOnTouchListener((v,event)->{if(event.getActionMasked()==MotionEvent.ACTION_DOWN)focusedAtTouch=hasFocus()&&row==r&&col==c;return false;});
            setOnClickListener(v->{if(focusedAtTouch){select(r,c,true);focusedAtTouch=false;}scrollToCell();});
            // Some accessibility services use ACTION_SET_TEXT instead of the
            // IME connection. Route that through the same single game state.
            addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int start,int count,int after){}
                public void onTextChanged(CharSequence s,int start,int before,int count){}
                public void afterTextChanged(Editable value){
                    if(updatingCells||game==null||!hasFocus())return;
                    String text=value.toString();if(text.isEmpty())eraseAt(r,c);else typeAt(r,c,text);
                }
            });
        }
        @Override public InputConnection onCreateInputConnection(EditorInfo outAttrs){
            InputConnection base=super.onCreateInputConnection(outAttrs);
            if(base==null)return null;
            int generation=++connectionGeneration;
            // TextAttribute is an API-33 type. Only load the dedicated
            // subclass on API 33+, keeping the legacy API-26 path separate.
            if(Build.VERSION.SDK_INT>=33)currentConnection=new Api33Connection(base,generation);
            else currentConnection=new CellConnection(base,generation);
            return currentConnection;
        }
        boolean settleForClueChange(){
            CellConnection previous=currentConnection;
            if(previous==null||previous.closed||previous.generation!=connectionGeneration)return false;
            String pending=previous.edits.retireForNavigation();
            ++connectionGeneration;
            currentConnection=null;
            if(!pending.isEmpty()){
                String before=game.encode();
                int next=game.put(entry,game.index(entry,r,c),pending,skipFilledCrossings());
                if(next<0)say("Digite apenas letras que caibam nesta palavra.");
                else if(!before.equals(game.encode()))save();
            }
            return true;
        }
        private class CellConnection extends InputConnectionWrapper {
            private final Crossword.InputEdits edits=new Crossword.InputEdits();
            private final int generation;
            private boolean closed;
            CellConnection(InputConnection base,int generation){super(base,false);this.generation=generation;}
            private boolean live(){return !closed&&generation==connectionGeneration&&hasFocus()&&game!=null&&row==r&&col==c;}
            private void applyLetters(String value){
                if(!live())return;
                if(value.isEmpty()){refresh();return;}
                typeAt(r,c,value);
            }
            @Override public boolean commitText(CharSequence text,int newCursorPosition){
                if(!live())return false;applyLetters(edits.commit(text));return true;
            }
            @Override public boolean setComposingText(CharSequence text,int newCursorPosition){
                if(!live())return false;
                String composing=edits.compose(text);
                if(composing.isEmpty()){refresh();return true;}
                updatingCells=true;
                try{Editable value=getText();value.replace(0,value.length(),composing.substring(0,1));}
                finally{updatingCells=false;}
                return true;
            }
            @Override public boolean finishComposingText(){
                if(!live())return false;applyLetters(edits.finish());return true;
            }
            @Override public boolean setComposingRegion(int start,int end){return live();}
            @Override public boolean deleteSurroundingText(int before,int after){
                if(!live())return false;
                if(before+after>0){if(edits.cancel())refresh();else eraseAt(r,c);}
                return true;
            }
            @Override public boolean deleteSurroundingTextInCodePoints(int before,int after){return deleteSurroundingText(before,after);}
            @Override public boolean sendKeyEvent(KeyEvent event){
                if(!live())return false;
                if(event.getKeyCode()==KeyEvent.KEYCODE_DEL&&event.getAction()==KeyEvent.ACTION_DOWN)return deleteSurroundingText(1,0);
                if(event.getKeyCode()==KeyEvent.KEYCODE_DEL&&event.getAction()==KeyEvent.ACTION_UP)return true;
                return super.sendKeyEvent(event);
            }
            @Override public void closeConnection(){
                closed=true;edits.cancel();if(currentConnection==this)currentConnection=null;super.closeConnection();
            }
        }
        @android.annotation.TargetApi(33)
        private final class Api33Connection extends CellConnection {
            Api33Connection(InputConnection base,int generation){super(base,generation);}
            @Override public boolean commitText(CharSequence text,int newCursorPosition,TextAttribute attribute){
                return super.commitText(text,newCursorPosition);
            }
            @Override public boolean setComposingText(CharSequence text,int newCursorPosition,TextAttribute attribute){
                return super.setComposingText(text,newCursorPosition);
            }
            @Override public boolean setComposingRegion(int start,int end,TextAttribute attribute){
                return super.setComposingRegion(start,end);
            }
        }
        @Override public boolean onKeyDown(int key,KeyEvent event){
            if(game!=null&&hasFocus()&&!event.isCtrlPressed()&&!event.isAltPressed()&&!event.isMetaPressed()){
                if(key==KeyEvent.KEYCODE_DEL||key==KeyEvent.KEYCODE_FORWARD_DEL){eraseAt(r,c);return true;}
                if(key==KeyEvent.KEYCODE_DPAD_LEFT||key==KeyEvent.KEYCODE_DPAD_RIGHT||key==KeyEvent.KEYCODE_DPAD_UP||key==KeyEvent.KEYCODE_DPAD_DOWN){
                    int rr=r+(key==KeyEvent.KEYCODE_DPAD_UP?-1:key==KeyEvent.KEYCODE_DPAD_DOWN?1:0),cc=c+(key==KeyEvent.KEYCODE_DPAD_LEFT?-1:key==KeyEvent.KEYCODE_DPAD_RIGHT?1:0);
                    if(game.puzzle.open(rr,cc)){select(rr,cc,false);focusCell();}return true;
                }
                int unicode=event.getUnicodeChar();if(unicode>0&&Character.isLetter(unicode)){typeAt(r,c,new String(Character.toChars(unicode)));return true;}
            }
            return super.onKeyDown(key,event);
        }
    }
    private void refresh(){
        if(game==null)return;
        updatingCells=true;
        try{
            Crossword.Puzzle p=game.puzzle;
            for(int r=0;r<p.size;r++)for(int c=0;c<p.size;c++)if(cells[r][c]!=null){
                CellInput cell=cells[r][c];int num=p.numberAt(r,c);char letter=game.get(r,c);
                String value=letter=='.'?"":String.valueOf(letter);
                if(!cell.getText().toString().equals(value)){Editable editable=cell.getText();editable.replace(0,editable.length(),value);}
                boolean sel=r==row&&c==col;cellFrames[r][c].setBackground(shape(sel?selected:entry.contains(r,c)?word:card,sel?accent:0,0));
                cell.setSelected(sel);cell.setContentDescription("Linha "+(r+1)+", coluna "+(c+1)+(num==0?"":", pista "+num)+", "+(letter=='.'?"vazia":letter)+(sel?", selecionada":""));
            }
            direction.setText(entry.label()+" · "+entry.length+" letras · "+game.points()+" pts");
            String clueText=entry.clue;
            if(!clue.getText().toString().equals(clueText)){clue.setText(clueText);clueScroll.scrollTo(0,0);}
            String title=Crossword.phaseLabel(p)+(game.complete()?" · ✓":" "+game.filled()+"/"+p.count);gameTitle.setText(title);gameTitle.setContentDescription(Crossword.phaseLabel(p)+(game.complete()?", concluída":", "+game.filled()+" de "+p.count+" casas"));
            hintButton.setContentDescription("Dicas, "+game.points()+" pontos virtuais disponíveis");
        }finally{updatingCells=false;}
    }
    private void select(int r,int c,boolean alternate){
        List<Crossword.Entry> options=game.puzzle.at(r,c);
        if(alternate&&r==row&&c==col&&options.size()>1){for(Crossword.Entry e:options)if(e!=entry){entry=e;break;}}
        else if(!entry.contains(r,c))entry=options.get(0);
        row=r;col=c;refresh();
    }
    private void scrollToCell(){
        if(game==null||boardVertical==null)return;
        final ScrollView viewport=boardVertical;
        viewport.post(()->{
            if(game==null||boardVertical!=viewport)return;
            int y=dp(1)+row*cellPitch,visible=viewport.getHeight(),offset=viewport.getScrollY();
            if(y<offset||y+cellSide>offset+visible)
                viewport.scrollTo(0,Math.max(0,y-(visible-cellSide)/2));
        });
    }
    private void focusCell(){
        if(game==null)return;
        programmaticFocus=true;try{cells[row][col].requestFocus();cells[row][col].selectAll();}finally{programmaticFocus=false;}
        refresh();scrollToCell();
    }
    private void chooseClue(){
        hideKeyboard();List<Crossword.Entry> options=game.puzzle.entries;
        String[] titles=new String[options.size()];for(int i=0;i<titles.length;i++){Crossword.Entry e=options.get(i);titles[i]=e.label()+" ("+e.length+") · "+e.clue;}
        new AlertDialog.Builder(this).setTitle("Todas as pistas").setItems(titles,(d,w)->{
            entry=options.get(w);selectClueStart();refresh();focusCell();
        }).setNegativeButton("Voltar",null).show();
    }
    private void alternate(){
        List<Crossword.Entry> es=game.puzzle.at(row,col);for(Crossword.Entry e:es)if(e!=entry){entry=e;refresh();return;}
        say("Nesta casa, só há uma direção.");
    }
    private void typeAt(int r,int c,String text){
        if(game==null)return;if(row!=r||col!=c)select(r,c,false);
        boolean wasComplete=game.complete();String previous=game.encode();int i=game.index(entry,row,col);
        int next=game.put(entry,i,text,skipFilledCrossings());
        if(next<0){refresh();say("Digite apenas letras que caibam nesta palavra.");return;}
        row=entry.r(next);col=entry.c(next);if(!game.encode().equals(previous))save();focusCell();checkComplete(wasComplete);
    }
    private void eraseAt(int r,int c){
        if(game==null)return;if(row!=r||col!=c)select(r,c,false);
        int prev=game.backspace(entry,game.index(entry,row,col),skipFilledCrossings());if(prev<0)return;
        row=entry.r(prev);col=entry.c(prev);save();focusCell();
        if(!game.complete())clearCompletionCelebration();
    }
    private void checkComplete(boolean wasComplete){
        if(!game.complete()){clearCompletionCelebration();return;}
        if(!wasComplete){hideKeyboard();celebrateCompletion();}
    }
    private void clearCompletionCelebration(){
        if(completionAnimator!=null){
            completionAnimator.removeAllListeners();
            completionAnimator.removeAllUpdateListeners();
            completionAnimator.cancel();completionAnimator=null;
        }
        if(completionRoot!=null){
            if(completionOverlay!=null)completionRoot.getOverlay().remove(completionOverlay);
        }
        completionRoot=null;completionOverlay=null;
        if(completionDialog!=null){
            AlertDialog dialog=completionDialog;completionDialog=null;dialog.dismiss();
        }
    }
    private boolean celebrationCurrent(LinearLayout owner,Crossword.Game completed){
        return !isFinishing()&&!isDestroyed()&&root==owner&&owner.isAttachedToWindow()&&game==completed&&completed.complete();
    }
    private void celebrateCompletion(){
        clearCompletionCelebration();
        final LinearLayout owner=root;
        final ScrollView viewport=boardVertical;
        final Crossword.Game completed=game;
        if(!celebrationCurrent(owner,completed)||viewport==null)return;
        if(!android.animation.ValueAnimator.areAnimatorsEnabled()){
            showCompletionBubble(owner,completed);return;
        }
        final CompletionStars stars=new CompletionStars(viewport);
        completionRoot=owner;completionOverlay=stars;
        owner.getOverlay().add(stars);
        stars.layout(0,0,owner.getWidth(),owner.getHeight());
        android.animation.ValueAnimator animator=android.animation.ValueAnimator.ofFloat(0f,1f);
        completionAnimator=animator;animator.setDuration(750);
        animator.addUpdateListener(value->{
            if(completionAnimator!=animator)return;
            stars.layout(0,0,owner.getWidth(),owner.getHeight());
            stars.progress=(Float)value.getAnimatedValue();stars.invalidate();
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator ended){
                if(completionAnimator!=animator)return;
                completionAnimator=null;
                clearCompletionCelebration();
                if(celebrationCurrent(owner,completed))showCompletionBubble(owner,completed);
            }
        });
        animator.start();
    }
    private void showCompletionBubble(LinearLayout owner,Crossword.Game completed){
        if(!celebrationCurrent(owner,completed))return;
        final String message="Parabéns! Você acertou tudo!";
        final Crossword.Puzzle next=Crossword.nextPhase(completed.puzzle);
        LinearLayout content=panel();
        TextView title=label(message,22,ink,true);title.setGravity(Gravity.CENTER);
        if(Build.VERSION.SDK_INT>=28){title.setAccessibilityHeading(true);content.setAccessibilityPaneTitle(message);}
        stack(content,title,0);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        AlertDialog dialog=new AlertDialog.Builder(this).setView(scroll).create();
        if(next!=null)stack(content,button("Próxima fase",()->{
            if(completionDialog!=dialog||!celebrationCurrent(owner,completed))return;
            completionDialog=null;dialog.dismiss();open(next);
        },true),GROUP);
        stack(content,button("Voltar às fases",()->{
            if(completionDialog!=dialog||!celebrationCurrent(owner,completed))return;
            completionDialog=null;dialog.dismiss();home();
        },next==null),GAP);
        dialog.setOnDismissListener(d->{if(completionDialog==dialog)completionDialog=null;});
        dialog.setCancelable(true);dialog.setCanceledOnTouchOutside(false);
        completionDialog=dialog;dialog.show();
        if(dialog.getWindow()!=null){
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            dialog.getWindow().setTitle(message);
        }
    }
    private final class CompletionStars extends View {
        private final ScrollView viewport;
        private final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path=new android.graphics.Path();
        private float progress;
        CompletionStars(ScrollView viewport){
            super(MainActivity.this);this.viewport=viewport;
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setClickable(false);setFocusable(false);
        }
        @Override protected void onDraw(android.graphics.Canvas canvas){
            super.onDraw(canvas);
            if(viewport.getChildCount()==0)return;
            View board=viewport.getChildAt(0);
            float bx=viewport.getLeft()+board.getLeft()-viewport.getScrollX();
            float by=viewport.getTop()+board.getTop()-viewport.getScrollY();
            float x0=Math.max(viewport.getLeft(),bx),y0=Math.max(viewport.getTop(),by);
            float right=Math.min(viewport.getRight(),bx+board.getWidth());
            float bottom=Math.min(viewport.getBottom(),by+board.getHeight());
            float w=right-x0,h=bottom-y0;
            if(w<=0||h<=0)return;
            float diag=(float)Math.hypot(w,h);
            float dx=w/diag,dy=h/diag;
            int clip=canvas.save();canvas.clipRect(x0,y0,right,bottom);
            for(int band=0;band<2;band++){
                float t=progress*1.20f-band*.20f;
                if(t<=0||t>=1)continue;
                float cx=x0+t*w,cy=y0+t*h;
                // Intersection of the line perpendicular to the diagonal
                // with the board rect: every star belongs to the wave front.
                float low=Math.max((cx-right)/dy,(y0-cy)/dx);
                float high=Math.min((cx-x0)/dy,(bottom-cy)/dx);
                float span=high-low;
                int count=Math.max(1,Math.min(9,Math.round(span/dp(33))));
                for(int i=0;i<count;i++){
                    float fraction=(i+.5f)/count;
                    float z=low+span*fraction;
                    float bend=(float)Math.sin(fraction*2*Math.PI+progress*6)*dp(4);
                    float x=cx-z*dy+bend*dx,y=cy+z*dx+bend*dy;
                    float radius=Math.min(dp(band==0?(i%3==0?10:7):5),w*.04f);
                    path.reset();
                    for(int k=0;k<8;k++){
                        double a=-Math.PI/2+k*Math.PI/4;
                        float r=k%2==0?radius:radius*.24f;
                        float px=x+(float)Math.cos(a)*r,py=y+(float)Math.sin(a)*r;
                        if(k==0)path.moveTo(px,py);else path.lineTo(px,py);
                    }
                    path.close();paint.setColor(i%2==0?0xffffc857:accent);
                    paint.setAlpha(Math.round((band==0?255:130)*(float)Math.sin(Math.PI*t)));
                    canvas.drawPath(path,paint);
                }
            }
            canvas.restoreToCount(clip);
        }
    }
    private void chooseHint(){
        hideKeyboard();
        new AlertDialog.Builder(this).setTitle("Dicas · "+game.points()+" pontos virtuais")
            .setItems(new String[]{"Revelar letra ("+Crossword.LETTER_COST+" pontos)","Revelar palavra ("+Crossword.WORD_COST+" pontos)"},(d,w)->confirmHint(w==1))
            .setNegativeButton("Cancelar",null).show();
    }
    private void confirmHint(boolean wholeWord){
        int cost=wholeWord?Crossword.WORD_COST:Crossword.LETTER_COST;
        if(game.points()<cost){say("Você tem "+game.points()+" pontos; esta dica custa "+cost+".");return;}
        new AlertDialog.Builder(this).setTitle(wholeWord?"Revelar palavra?":"Revelar letra?")
            .setMessage("Usar "+cost+" pontos virtuais do saldo compartilhado? Nenhum pagamento real.")
            .setNegativeButton("Cancelar",null).setPositiveButton("Revelar",(d,w)->{
                boolean before=game.complete();boolean revealed=wholeWord?game.revealWord(entry):game.revealLetter(row,col);
                if(revealed){save();refresh();checkComplete(before);}else say("Já está correta; nenhum ponto foi usado.");
            }).show();
    }
    private void moreOptions(){
        hideKeyboard();new AlertDialog.Builder(this).setTitle("Opções do jogo")
            .setItems(new String[]{"Alternar horizontal / vertical","Apagar ou voltar uma casa","Verificar preenchimento","Reiniciar este jogo","Ajustes"},(d,w)->{
                if(w==0)alternate();else if(w==1)eraseAt(row,col);else if(w==2)check();else if(w==3)confirmReset();else settings();
            }).setNegativeButton("Voltar",null).show();
    }
    private void check(){
        String msg=game.complete()?"Tudo correto!":game.errors()==0?(game.puzzle.count-game.filled())+" casas vazias. Nenhuma letra preenchida está incorreta.":game.errors()+" letras precisam de revisão. Nenhuma resposta foi revelada.";
        new AlertDialog.Builder(this).setTitle("Resultado da conferência").setMessage(msg).setPositiveButton("Continuar",null).show();
    }
    private void confirmReset(){
        new AlertDialog.Builder(this).setTitle("Reiniciar "+Crossword.phaseLabel(game.puzzle)+"?").setMessage("Apaga apenas as letras deste jogo. O saldo, os prêmios já obtidos e as dicas usadas permanecem; outros tabuleiros continuam salvos.")
            .setNegativeButton("Cancelar",null).setPositiveButton("Reiniciar",(d,w)->{clearCompletionCelebration();game.reset();entry=game.puzzle.entries.get(0);row=entry.row;col=entry.col;save();refresh();scrollToCell();say("Jogo reiniciado.");}).show();
    }
    private void say(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
    private void hideKeyboard(){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);}
}

