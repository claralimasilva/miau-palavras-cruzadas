package app.clarals.miaupalavrascruzadas;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.*;
import android.text.style.RelativeSizeSpan;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Activity {
    private static final int GAP=8, GROUP=12, TOUCH=48;
    private SharedPreferences prefs;
    private boolean dark;
    private int paper,card,ink,muted,accent,border,selected,word,block;
    private Typeface bodyFont,titleFont;
    private LinearLayout root;
    private ScrollView screen;
    private HorizontalScrollView boardScroll;
    private TextView[][] cells;
    private TextView clue,status,progress,direction;
    private EditText input;
    private Crossword.Game game;
    private Crossword.Entry entry;
    private int row,col,cellSide;

    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        paper=dark?0xff191419:0xfffff3f7;card=dark?0xff302630:0xffffffff;
        ink=dark?0xfffcecf5:0xff302630;muted=dark?0xffe4c9d8:0xff69495d;
        accent=dark?0xfff5a8cf:0xff9c2d60;border=dark?0xff97738a:0xffbd8ba6;
        selected=dark?0xff784364:0xffe9a4c5;word=dark?0xff503344:0xffffddeb;block=dark?0xff191419:0xff69495d;
        bodyFont=loadFont("fonts/Nunito.ttf");titleFont=loadFont("fonts/Quicksand.ttf");
        prefs=getSharedPreferences("crosswords-v1",MODE_PRIVATE);
        String active=saved==null?prefs.getString("active",""):saved.getString("active","");
        Crossword.Puzzle p=find(active);
        if(p==null){home();return;}
        open(p);
        if(saved!=null){
            int r=saved.getInt("row",-1),c=saved.getInt("col",-1);
            if(p.open(r,c)){for(Crossword.Entry e:p.at(r,c))if(e.down==saved.getBoolean("down")){entry=e;row=r;col=c;break;}}
            input.setText(saved.getString("input",""));refresh();scrollToCell();
        }
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        if(game!=null){out.putString("active",game.puzzle.id);out.putInt("row",row);out.putInt("col",col);out.putBoolean("down",entry.down);out.putString("input",input.getText().toString());}
    }
    @Override public void onBackPressed(){if(game!=null){hideKeyboard();home();}else super.onBackPressed();}
    private Crossword.Puzzle find(String id){for(Crossword.Puzzle p:Crossword.PUZZLES)if(p.id.equals(id))return p;return null;}
    private Typeface loadFont(String file){try{return Typeface.createFromAsset(getAssets(),file);}catch(RuntimeException e){return Typeface.DEFAULT;}}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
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
    private void layout(){
        screen=new ScrollView(this);screen.setFillViewport(true);screen.setBackgroundColor(paper);
        root=vertical();root.setPadding(dp(12),dp(12),dp(12),dp(24));
        screen.addView(root,new ScrollView.LayoutParams(-1,-2));setContentView(screen);
    }
    private void header(String title,String detail){
        LinearLayout p=panel();TextView h=label(title,25,ink,true);if(Build.VERSION.SDK_INT>=28)h.setAccessibilityHeading(true);
        stack(p,h,0);stack(p,label(detail,15,muted,false),GAP);stack(root,p,0);
    }
    private String saved(Crossword.Puzzle p){return prefs.getString("puzzle:"+p.id,null);}
    private void save(){prefs.edit().putString("puzzle:"+game.puzzle.id,game.encode()).putString("active",game.puzzle.id).apply();}
    private void home(){
        game=null;entry=null;prefs.edit().remove("active").apply();layout();
        header("Miau Palavras Cruzadas","Uma pausa gostosa para exercitar o vocabulário. Jogue sem internet e retome quando quiser.");
        for(String level:new String[]{"Fácil","Médio","Difícil"}){
            LinearLayout p=panel();TextView title=label(level,21,accent,true);if(Build.VERSION.SDK_INT>=28)title.setAccessibilityHeading(true);stack(p,title,0);
            for(Crossword.Puzzle puzzle:Crossword.PUZZLES)if(puzzle.level.equals(level)){
                Crossword.Game g=new Crossword.Game(puzzle,saved(puzzle));
                String note=g.complete()?"Concluído":g.filled()==0?"Começar":g.filled()+"/"+puzzle.count+" casas preenchidas";
                stack(p,button(puzzle.title+" · "+note,()->open(puzzle),false),GAP);
            }
            stack(root,p,GROUP);
        }
        stack(root,button("Sobre e privacidade",this::about,false),GROUP);
        TextView credit=label("Desenvolvido por: Clara Cavalcante",14,muted,false);credit.setGravity(Gravity.CENTER);
        stack(root,credit,GROUP);
    }
    private void about(){
        new AlertDialog.Builder(this).setTitle("Sobre o Miau").setMessage("Versão 0.1.0.\nJogo offline, sem conta, anúncios ou rastreadores. O progresso fica no armazenamento privado do aparelho; desinstalar ou limpar os dados do app remove o progresso. Nenhum dado é enviado.\n\nAs palavras não têm acentos na grade: Ã, Á e A valem A; Ç vale C. As pistas estão em português do Brasil.\n\nFontes Nunito e Quicksand (SIL Open Font License 1.1).\nDesenvolvido por: Clara Cavalcante")
            .setPositiveButton("Fechar",null).show();
    }
    private void open(Crossword.Puzzle p){
        game=new Crossword.Game(p,saved(p));
        entry=p.entries.get(0);row=entry.row;col=entry.col;
        prefs.edit().putString("active",p.id).apply();layout();
        header(p.title,p.level+" · "+p.size+"×"+p.size+" · "+p.entries.size()+" pistas");
        LinearLayout actions=panel();
        stack(actions,button("Voltar aos jogos",()->{hideKeyboard();home();},false),0);
        progress=label("",14,muted,false);stack(actions,progress,GAP);
        android.widget.ProgressBar bar=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        // A finite, real progress counter. Filled does not mean correct.
        bar.setMax(p.count);bar.setProgress(game.filled());bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
        bar.setId(12345);bar.setContentDescription("Casas preenchidas");stack(actions,bar,GAP);
        stack(root,actions,GROUP);
        LinearLayout cl=panel();TextView h=label("Pista selecionada",18,ink,true);if(Build.VERSION.SDK_INT>=28)h.setAccessibilityHeading(true);stack(cl,h,0);
        direction=label("",14,accent,true);stack(cl,direction,GAP);
        clue=label("",18,ink,false);clue.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);stack(cl,clue,GAP);
        stack(cl,button("Todas as pistas",this::chooseClue,false),GAP);
        stack(cl,button("Alternar horizontal / vertical",this::alternate,false),GAP);
        stack(root,cl,GROUP);
        TextView rule=label("Toque numa casa. Arraste o tabuleiro para os lados se precisar. Acentos e cedilha são normalizados.",14,muted,false);stack(root,rule,GROUP);
        buildBoard(p);
        LinearLayout keyboard=panel();TextView k=label("Preencher",18,ink,true);if(Build.VERSION.SDK_INT>=28)k.setAccessibilityHeading(true);stack(keyboard,k,0);
        TextView help=label("Digite uma letra ou o restante da palavra a partir da casa selecionada.",14,muted,false);stack(keyboard,help,GAP);
        input=new EditText(this);input.setId(View.generateViewId());help.setLabelFor(input.getId());
        input.setSingleLine(true);input.setMinHeight(dp(TOUCH));input.setTextSize(19);input.setTextColor(ink);input.setHintTextColor(muted);
        input.setTypeface(bodyFont);input.setHint("Digite aqui");input.setBackground(shape(paper,border,12));input.setPadding(dp(12),dp(8),dp(12),dp(8));
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeHintLocales(new LocaleList(Locale.forLanguageTag("pt-BR")));
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);input.setOnEditorActionListener((v,a,event)->{if(a==EditorInfo.IME_ACTION_DONE||(event!=null&&event.getKeyCode()==KeyEvent.KEYCODE_ENTER&&event.getAction()==KeyEvent.ACTION_DOWN)){insert();return true;}return false;});
        stack(keyboard,input,GAP);
        stack(keyboard,button("Inserir na grade",this::insert,true),GAP);
        stack(keyboard,button("Apagar esta casa",()->{game.clear(row,col);save();refresh();status.setText("Casa apagada.");},false),GAP);
        status=label("",15,accent,false);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);stack(keyboard,status,GAP);
        stack(root,keyboard,GROUP);
        LinearLayout bottom=panel();stack(bottom,button("Verificar preenchimento",this::check,false),0);
        stack(bottom,button("Reiniciar este jogo",this::confirmReset,false),GAP);stack(root,bottom,GROUP);
        root.setFocusableInTouchMode(true);root.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        refresh();
    }
    private void buildBoard(Crossword.Puzzle p){
        cells=new TextView[p.size][p.size];
        // 48dp minimum; scale cell for larger accessibility font settings. Grid
        // lines are adjacent intentionally; separate actions use the 8dp gap.
        cellSide=dp(Math.max(TOUCH,Math.min(100,TOUCH*getResources().getConfiguration().fontScale)));
        boardScroll=new HorizontalScrollView(this);boardScroll.setFillViewport(false);boardScroll.setHorizontalScrollBarEnabled(true);
        LinearLayout board=vertical();board.setPadding(dp(1),dp(1),dp(1),dp(1));board.setBackgroundColor(border);
        for(int r=0;r<p.size;r++){
            LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);
            for(int c=0;c<p.size;c++){
                TextView v=label("",18,ink,false);v.setGravity(Gravity.CENTER);v.setIncludeFontPadding(false);
                if(p.open(r,c)){
                    int rr=r,cc=c;v.setFocusable(true);v.setClickable(true);v.setOnClickListener(x->select(rr,cc));cells[r][c]=v;
                }else{v.setBackgroundColor(block);v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(cellSide,cellSide);lp.setMargins(0,0,dp(1),dp(1));line.addView(v,lp);
            }
            board.addView(line,new LinearLayout.LayoutParams(-2,-2));
        }
        boardScroll.addView(board,new HorizontalScrollView.LayoutParams(-2,-2));stack(root,boardScroll,GAP);
    }
    private void refresh(){
        Crossword.Puzzle p=game.puzzle;
        for(int r=0;r<p.size;r++)for(int c=0;c<p.size;c++)if(cells[r][c]!=null){
            TextView v=cells[r][c];int num=p.numberAt(r,c);char letter=game.get(r,c);
            String txt=(num==0?" ":String.valueOf(num))+"\n"+(letter=='.'?" ":letter);
            SpannableString ss=new SpannableString(txt);ss.setSpan(new RelativeSizeSpan(0.60f),0,txt.indexOf('\n'),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);v.setText(ss);
            boolean sel=r==row&&c==col;v.setBackground(shape(sel?selected:entry.contains(r,c)?word:card,sel?accent:0,0));
            v.setTextColor(ink);v.setSelected(sel);
            v.setContentDescription("Linha "+(r+1)+", coluna "+(c+1)+(num==0?"":", pista "+num)+", "+(letter=='.'?"vazia":letter)+(sel?", selecionada":""));
        }
        direction.setText(entry.label()+" · "+entry.length+" letras");
        clue.setText(entry.clue);
        progress.setText(game.complete()?"Concluído!":game.filled()+" de "+p.count+" casas preenchidas");
        android.widget.ProgressBar bar=findViewById(12345);bar.setProgress(game.filled());
    }
    private void select(int r,int c){
        List<Crossword.Entry> options=game.puzzle.at(r,c);
        if(r==row&&c==col&&options.size()>1){for(Crossword.Entry e:options)if(e!=entry){entry=e;break;}}
        else if(!entry.contains(r,c)){entry=options.get(0);}
        row=r;col=c;status.setText("");refresh();
        // Keep the selected grid cell visible; tap the input to summon the IME.
    }
    private void scrollToCell(){boardScroll.post(()->boardScroll.smoothScrollTo(Math.max(0,col*cellSide-boardScroll.getWidth()/2+cellSide/2),0));}
    private void chooseClue(){
        List<Crossword.Entry> options=game.puzzle.entries;
        String[] titles=new String[options.size()];for(int i=0;i<titles.length;i++){Crossword.Entry e=options.get(i);titles[i]=e.label()+" ("+e.length+") · "+e.clue;}
        new AlertDialog.Builder(this).setTitle("Todas as pistas").setItems(titles,(d,w)->{
            entry=options.get(w);row=entry.row;col=entry.col;status.setText("");refresh();scrollToCell();
        }).setNegativeButton("Voltar",null).show();
    }
    private void alternate(){
        List<Crossword.Entry> es=game.puzzle.at(row,col);for(Crossword.Entry e:es)if(e!=entry){entry=e;refresh();return;}
        status.setText("Nesta casa, só há uma direção.");
    }
    private void insert(){
        boolean wasComplete=game.complete();int i=game.index(entry,row,col);
        int next=game.put(entry,i,input.getText().toString());
        if(next<0){status.setText("Digite de 1 a "+(entry.length-i)+" letras que caibam nesta palavra.");return;}
        row=entry.r(next);col=entry.c(next);input.setText("");save();refresh();scrollToCell();
        status.setText("Letras registradas.");hideKeyboard();
        if(!wasComplete&&game.complete())new AlertDialog.Builder(this).setTitle("Miau! Você conseguiu!")
            .setMessage("Todas as palavras estão corretas. Seu progresso foi salvo.").setPositiveButton("Continuar jogando",null)
            .setNegativeButton("Escolher outro jogo",(d,w)->home()).show();
    }
    private void check(){
        String msg=game.complete()?"Tudo correto!":game.errors()==0?(game.puzzle.count-game.filled())+" casas vazias. Nenhuma letra preenchida está incorreta.":game.errors()+" letras precisam de revisão. Nenhuma resposta foi revelada.";
        status.setText(msg);new AlertDialog.Builder(this).setTitle("Resultado da conferência").setMessage(msg).setPositiveButton("Continuar",null).show();
    }
    private void confirmReset(){
        new AlertDialog.Builder(this).setTitle("Reiniciar "+game.puzzle.title+"?").setMessage("Apaga apenas as letras deste jogo. Os outros tabuleiros permanecem salvos.")
            .setNegativeButton("Cancelar",null).setPositiveButton("Reiniciar",(d,w)->{game.reset();input.setText("");entry=game.puzzle.entries.get(0);row=entry.row;col=entry.col;save();refresh();scrollToCell();status.setText("Jogo reiniciado.");}).show();
    }
    private void hideKeyboard(){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);}
}

