package app.clarals.miaupalavrascruzadas;

import java.text.Normalizer;
import java.util.*;

/** Pure Java crossword rules; no Android, network, or time dependencies. */
public final class Crossword {
    public static final class Entry {
        public final int number, row, col, length;
        public final boolean down;
        public final String answer, clue;
        Entry(int number,int row,int col,boolean down,String answer,String clue) {
            this.number=number; this.row=row; this.col=col; this.down=down;
            this.answer=answer; this.clue=clue; length=answer.length();
        }
        public int r(int i){return row+(down?i:0);}
        public int c(int i){return col+(down?0:i);}
        public boolean contains(int r,int c){return down?c==col&&r>=row&&r<row+length:r==row&&c>=col&&c<col+length;}
        public String label(){return number+" "+(down?"Vertical":"Horizontal");}
    }
    public static final class Puzzle {
        public final String id,title,level;
        public final int size;
        final String[] solution;
        public final List<Entry> entries;
        public final int count;
        Puzzle(String id,String title,String level,String[] solution,String[][] clues){
            this.id=id;this.title=title;this.level=level;this.solution=solution;size=solution.length;
            Map<String,String> words=new HashMap<>();
            for(String[] pair:clues) if(words.put(pair[0],pair[1])!=null||pair[1].isEmpty())throw new IllegalArgumentException("Clue duplicate/empty");
            for(String row:solution) if(row.length()!=size||!row.matches("[A-Z#]+"))throw new IllegalArgumentException("Grid");
            List<Entry> result=new ArrayList<>(); Set<String> used=new HashSet<>();
            int number=0,cells=0;
            for(int r=0;r<size;r++) for(int c=0;c<size;c++) if(open(r,c)){
                cells++;
                boolean across=!open(r,c-1)&&open(r,c+1);
                boolean down=!open(r-1,c)&&open(r+1,c);
                if(across||down)number++;
                for(boolean d:new boolean[]{false,true}) if(d?down:across){
                    StringBuilder word=new StringBuilder();
                    int a=r,b=c;
                    while(open(a,b)){word.append(solution[a].charAt(b));a+=d?1:0;b+=d?0:1;}
                    String s=word.toString();
                    if(!words.containsKey(s)||!used.add(s))throw new IllegalArgumentException(id+" invalid run "+s);
                    result.add(new Entry(number,r,c,d,s,words.get(s)));
                }
            }
            if(!used.equals(words.keySet())||cells==0)throw new IllegalArgumentException("Unplaced clues");
            entries=Collections.unmodifiableList(result);count=cells;
            // Every cell must belong to a clued entry; and every entry must cross
            // another entry (connected graph, excluding accidental adjacent runs).
            for(int r=0;r<size;r++)for(int c=0;c<size;c++)if(open(r,c)){
                int rr=r,cc=c;if(entries.stream().noneMatch(e->e.contains(rr,cc)))throw new IllegalArgumentException("Orphan cell");
            }
            Set<Entry> reached=new HashSet<>();reached.add(entries.get(0));
            boolean changed=true;while(changed){changed=false;for(Entry e:entries)if(!reached.contains(e)){
                for(Entry v:new ArrayList<>(reached)) if(e.down!=v.down&&e.contains(v.down?e.row:v.row,v.down?v.col:e.col)&&v.contains(v.down?e.row:v.row,v.down?v.col:e.col)){reached.add(e);changed=true;break;}
            }}
            if(reached.size()!=entries.size())throw new IllegalArgumentException("Disconnected puzzle "+id);
        }
        public boolean open(int r,int c){return r>=0&&c>=0&&r<size&&c<size&&solution[r].charAt(c)!='#';}
        public List<Entry> at(int r,int c){List<Entry> list=new ArrayList<>();for(Entry e:entries)if(e.contains(r,c))list.add(e);return list;}
        public int numberAt(int r,int c){for(Entry e:entries)if(e.row==r&&e.col==c)return e.number;return 0;}
    }
    public static final List<Puzzle> PUZZLES=Collections.unmodifiableList(Arrays.asList(
new Puzzle("1","Gatinhos","Fácil",new String[]{"#B#####","#O#M#N#","#L#I#I#","PATA#N#","E##UNHA","L####O#","O######"},new String[][]{{"MIAU","Som típico do gato"},{"PATA","Pé de um felino"},{"UNHA","Parte que o gato afia no arranhador"},{"PELO","Cobertura do corpo do gato"},{"NINHO","Lugar aconchegante para um filhote"},{"BOLA","Brinquedo redondo"}}),
new Puzzle("2","Cozinha","Fácil",new String[]{"#PAO###","#A#####","#N##G##","FEIJAO#","#L##R##","SAL#F##","###SOPA"},new String[][]{{"FEIJAO","Companheiro clássico do arroz"},{"GARFO","Talher com dentes"},{"SOPA","Caldo servido quente"},{"PANELA","Utensílio em que se cozinha"},{"SAL","Tempero mineral"},{"PAO","Alimento assado de farinha"}}),
new Puzzle("3","Natureza","Fácil",new String[]{"##CHUVA","#S###E#","#O#M#N#","#LUA#T#","###RIO#","#######","#######"},new String[][]{{"MAR","Grande extensão de água salgada"},{"LUA","Satélite natural da Terra"},{"RIO","Curso natural de água"},{"VENTO","Ar em movimento"},{"CHUVA","Água que cai das nuvens"},{"SOL","Estrela que ilumina a Terra"}}),
new Puzzle("4","Biblioteca","Médio",new String[]{"#PAGINA#E","#O######N","#E#LEITOR","#S##D###E","#INDICE#D","#A##T###O","###CONTO#","####R####","###CAPA##"},new String[][]{{"INDICE","Lista organizada de assuntos ou seções"},{"EDITORA","Empresa que publica livros"},{"CONTO","Narrativa literária breve"},{"POESIA","Arte que explora ritmo e linguagem"},{"CAPA","Parte externa que protege o livro"},{"LEITOR","Quem lê"},{"PAGINA","Cada face de uma folha de livro"},{"ENREDO","Sequência dos acontecimentos de uma história"}}),
new Puzzle("5","Viagem","Médio",new String[]{"BAGAGEM##","######A##","####M#L##","##PRAIA##","#H##P##F#","MOEDA##U#","#T#####S#","#ESTACAO#","#L#######"},new String[][]{{"MAPA","Representação espacial de uma região"},{"MOEDA","Unidade monetária de um país"},{"PRAIA","Faixa de areia junto ao mar"},{"MALA","Objeto em que se levam roupas"},{"BAGAGEM","Conjunto de pertences transportados"},{"HOTEL","Estabelecimento de hospedagem"},{"ESTACAO","Local de embarque ferroviário"},{"FUSO","Divisão geográfica relacionada ao horário"}}),
new Puzzle("6","Cinema","Médio",new String[]{"D###F####","ROTEIRO##","A###G####","M###U###T","A#DIRETOR","#T##I###I","#E##N###L","PLANO###H","#A###CENA"},new String[][]{{"FIGURINO","Conjunto de roupas usadas por personagens"},{"PLANO","Trecho filmado sem corte"},{"ROTEIRO","Texto que orienta as cenas de um filme"},{"DIRETOR","Responsável pela direção artística de um filme"},{"TELA","Superfície em que se projeta uma imagem"},{"TRILHA","Conjunto de músicas que acompanha um filme"},{"CENA","Unidade dramática de uma narrativa audiovisual"},{"DRAMA","Gênero centrado em conflitos humanos"}}),
new Puzzle("7","Ciências","Difícil",new String[]{"######R###G","#MEIOSE###E","C#####FOTON","A#####R###O","T#M###A#V#T","A#INERCIA#I","L#T###A#C#P","ISOTOPO#U#O","S#S#####O##","E#E#####L##","#####OSMOSE"},new String[][]{{"INERCIA","Propriedade de resistir a mudanças no movimento"},{"MITOSE","Divisão celular que gera duas células geneticamente equivalentes"},{"REFRACAO","Mudança na direção de uma onda ao mudar de meio"},{"ISOTOPO","Átomo com mesmo número de prótons e diferente número de nêutrons"},{"VACUOLO","Compartimento celular delimitado por membrana"},{"MEIOSE","Divisão celular que reduz à metade o número de cromossomos"},{"CATALISE","Aumento de velocidade de reação por meio de um catalisador"},{"FOTON","Quantum da radiação eletromagnética"},{"GENOTIPO","Constituição genética de um organismo"},{"OSMOSE","Passagem de solvente por membrana semipermeável"}}),
new Puzzle("8","Linguagem","Difícil",new String[]{"D##ANAFORA#","I#####O###P","P#METONIMIA","T#####E###R","O##H##M###A","N#SINTAXE#D","G##A####L#O","OXITONA#I#X","###O####P#O","########S##","##VERBETE##"},new String[][]{{"SINTAXE","Estudo das relações entre palavras na oração"},{"HIATO","Encontro de vogais em sílabas diferentes"},{"OXITONA","Palavra cuja última sílaba é tônica"},{"ELIPSE","Omissão de termo recuperável pelo contexto"},{"DIPTONGO","Encontro de vogal e semivogal numa mesma sílaba"},{"VERBETE","Unidade de entrada de um dicionário"},{"FONEMA","Unidade sonora capaz de distinguir significados"},{"ANAFORA","Repetição de palavra no início de segmentos sucessivos"},{"METONIMIA","Figura em que um termo substitui outro por proximidade de sentido"},{"PARADOXO","Enunciado que parece contraditório, mas pode revelar sentido"}}),
new Puzzle("9","Geografia","Difícil",new String[]{"####DELTA##","#######A###","##MERIDIANO","#####S#G##R","#ISTMO#A##O","#####B####G","#PLANALTO#E","#####R####N","#ESTUARIO#E","##########S","###LATITUDE"},new String[][]{{"ISOBARA","Linha que une pontos de igual pressão atmosférica"},{"ESTUARIO","Trecho terminal de rio onde água doce e salgada se misturam"},{"ISTMO","Faixa estreita de terra que une porções maiores"},{"MERIDIANO","Semicírculo imaginário que liga os polos terrestres"},{"PLANALTO","Forma de relevo na qual a erosão tende a predominar"},{"OROGENESE","Processo geológico de formação de cadeias de montanhas"},{"LATITUDE","Distância angular que se mede a partir do Equador"},{"TAIGA","Bioma boreal dominado por florestas de coníferas"},{"DELTA","Depósito sedimentar em leque ou ramificado na foz de rio"}})
    ));
    public static String normalize(String input){
        return Normalizer.normalize(input,Normalizer.Form.NFD).replaceAll("\\p{M}+","").toUpperCase(Locale.ROOT).replaceAll("[^A-Z]","");
    }
    /** Connection-local composition state, shared by Android API adapters. */
    public static final class InputEdits {
        private String pending="", finishedOnce=null;
        private boolean retired;
        public String compose(CharSequence text){
            if(retired)return "";
            finishedOnce=null;pending=normalize(text.toString());return pending;
        }
        public String commit(CharSequence text){
            if(retired)return "";
            String value=normalize(text.toString());
            boolean duplicate=finishedOnce!=null&&finishedOnce.equals(value);
            pending="";finishedOnce=null;return duplicate?"":value;
        }
        public String finish(){
            if(retired)return "";
            if(pending.isEmpty())return "";
            String value=pending;pending="";finishedOnce=value;return value;
        }
        // Retire the previous editor before navigation. Preserve its pending
        // composition exactly once; delayed callbacks cannot write elsewhere.
        public String retireForNavigation(){
            String value=finish();retired=true;return value;
        }
        public boolean cancel(){
            boolean wasComposing=!pending.isEmpty();pending="";finishedOnce=null;return wasComposing;
        }
    }
    public static final int START_POINTS=10, LETTER_COST=1, WORD_COST=3;
    // Preferred readable size, constrained by the board viewport below.
    public static int cellDp(float fontScale){return Math.round(Math.max(48f,Math.min(144f,48f*fontScale)));}
    // Pixel geometry: n square cells, one gutter after each cell and
    // padding on both sides. Width is authoritative; height may reduce a
    // roomy board only as far as the preferred size (or width limit).
    public static int fitCell(int width,int height,int size,int gap,int padding,int preferred){
        int allowance=2*padding+size*gap;
        int widthCell=Math.max(1,(width-allowance)/size);
        int heightCell=height>0?Math.max(1,(height-allowance)/size):widthCell;
        return Math.min(widthCell,Math.max(Math.min(widthCell,preferred),heightCell));
    }
    public static int clueDp(int availableHeightDp,float fontScale){
        return Math.max(48,Math.min(Math.round(112f*Math.max(1f,fontScale)),Math.max(48,availableHeightDp/3)));
    }
    // Number order, horizontal before vertical for a shared number; wrap.
    public static Entry adjacentEntry(Puzzle puzzle,Entry current,int delta){
        return puzzle.entries.get(Math.floorMod(puzzle.entries.indexOf(current)+delta,puzzle.entries.size()));
    }
    public static boolean legacyImeVisible(int full,int visible,int threshold){
        return full-visible>=threshold;
    }
    public static boolean hideToolbarForIme(boolean ime,int heightDp){
        return ime&&heightDp<220;
    }
    public static final class Game {
        public final Puzzle puzzle;
        private final char[] cells;
        private int points;
        public Game(Puzzle puzzle,String encoded){this(puzzle,encoded,START_POINTS);}
        public Game(Puzzle puzzle,String encoded,int points){
            this.points=Math.max(0,Math.min(START_POINTS,points));
            this.puzzle=puzzle; cells=new char[puzzle.size*puzzle.size];Arrays.fill(cells,'.');
            if(encoded!=null&&encoded.length()==cells.length&&encoded.matches("[A-Z.]+"))
                for(int r=0;r<puzzle.size;r++) for(int c=0;c<puzzle.size;c++) if(puzzle.open(r,c)) cells[r*puzzle.size+c]=encoded.charAt(r*puzzle.size+c);
        }
        public String encode(){return new String(cells);}
        public char get(int r,int c){return cells[r*puzzle.size+c];}
        public int filled(){int n=0;for(char c:cells)if(c!='.')n++;return n;}
        public int errors(){int n=0;for(int r=0;r<puzzle.size;r++)for(int c=0;c<puzzle.size;c++)if(puzzle.open(r,c)&&get(r,c)!='.'&&get(r,c)!=puzzle.solution[r].charAt(c))n++;return n;}
        public boolean complete(){return filled()==puzzle.count&&errors()==0;}
        public int index(Entry e,int r,int c){return e.down?r-e.row:c-e.col;}
        public int put(Entry e,int index,String input){
            String value=normalize(input);if(index<0||index>=e.length||value.isEmpty()||value.length()>e.length-index)return -1;
            for(int i=0;i<value.length();i++)cells[e.r(index+i)*puzzle.size+e.c(index+i)]=value.charAt(i);
            return Math.min(index+value.length(),e.length-1);
        }
        public void clear(int r,int c){if(puzzle.open(r,c))cells[r*puzzle.size+c]='.';}
        public int backspace(Entry e,int index){
            if(index<0||index>=e.length)return -1;
            if(get(e.r(index),e.c(index))=='.'&&index>0)index--;
            clear(e.r(index),e.c(index));return index;
        }
        public int points(){return points;}
        public boolean revealLetter(int r,int c){
            if(!puzzle.open(r,c)||points<LETTER_COST||get(r,c)==puzzle.solution[r].charAt(c))return false;
            cells[r*puzzle.size+c]=puzzle.solution[r].charAt(c);points-=LETTER_COST;return true;
        }
        public boolean revealWord(Entry e){
            if(!puzzle.entries.contains(e)||points<WORD_COST)return false;
            boolean differs=false;
            for(int i=0;i<e.length;i++)if(get(e.r(i),e.c(i))!=e.answer.charAt(i))differs=true;
            if(!differs)return false;
            put(e,0,e.answer);points-=WORD_COST;return true;
        }
        public void reset(){Arrays.fill(cells,'.');points=START_POINTS;}
    }
    private static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    /** Run on stock Java 21 with source-file mode, or javac + java. */
    public static void main(String[] args){
        check(PUZZLES.size()==9,"9 puzzles");
        check(normalize("ação, PÃO, maçã!").equals("ACAOPAOMACA"),"PT-BR normalization");
        InputEdits ime=new InputEdits();
        check(ime.compose("a").equals("A")&&ime.compose("ã").equals("A"),"accent composition preview");
        check(ime.commit("ã").equals("A")&&ime.finish().isEmpty(),"commit then finish once");
        check(ime.compose("ç").equals("C")&&ime.finish().equals("C"),"finish-only keyboard");
        check(ime.commit("ç").isEmpty(),"duplicate post-finish commit suppressed once");
        check(ime.commit("ç").equals("C"),"later same key independent");
        check(ime.compose("á").equals("A")&&ime.cancel()&&ime.finish().isEmpty(),"delete cancels composition");
        check(!ime.cancel()&&ime.commit("ó").equals("O"),"physical/direct input afterward");

        Set<String> ids=new HashSet<>(), words=new HashSet<>();
        Map<String,Integer> levels=new HashMap<>();
        for(Puzzle p:PUZZLES){
            check(ids.add(p.id),"unique ids");levels.merge(p.level,1,Integer::sum);
            Game g=new Game(p,null);
            check(!g.complete()&&g.filled()==0,"empty");check(p.size==(p.level.equals("Fácil")?7:p.level.equals("Médio")?9:11),"levels");
            for(Entry e:p.entries){check(words.add(e.answer),"unique answers");check(g.put(e,0,e.answer)>=0,"entry input");check(p.numberAt(e.row,e.col)==e.number,"numbering");}
            check(g.complete()&&g.errors()==0&&g.filled()==p.count,"solves "+p.title);
            Game restored=new Game(p,g.encode());check(restored.complete(),"restores");
            Entry e=p.entries.get(0);String original=restored.encode();check(restored.put(e,0,"AAAAAAAAAAAAAA")==-1&&restored.encode().equals(original),"overflow atomic");
            restored.clear(e.row,e.col);check(!restored.complete()&&restored.filled()==p.count-1,"erase");
            String wrong=e.answer.charAt(0)=='Z'?"A":"Z";restored.put(e,0,wrong);check(restored.errors()==1&&!restored.complete(),"nonspoiler check");
            restored.reset();check(restored.filled()==0,"reset");
            check(new Game(p,"corrupt").filled()==0,"invalid progress");
            Game hints=new Game(p,null);check(hints.points()==START_POINTS,"starting points");
            check(hints.revealLetter(e.row,e.col)&&hints.points()==9,"letter costs one");
            check(!hints.revealLetter(e.row,e.col)&&hints.points()==9,"same letter not charged");
            check(hints.revealWord(e)&&hints.points()==6,"word costs three");
            check(!hints.revealWord(e)&&hints.points()==6,"same word not charged");
            Game resumedHints=new Game(p,hints.encode(),hints.points());
            check(resumedHints.encode().equals(hints.encode())&&resumedHints.points()==6,"legacy encoding plus hint resume");
            check(new Game(p,hints.encode()).points()==START_POINTS,"v0.1.0 defaults");
            Game poor=new Game(p,null,0);check(!poor.revealLetter(e.row,e.col)&&!poor.revealWord(e)&&poor.filled()==0,"insufficient points no effect");
            check(hints.backspace(e,1)==1&&hints.get(e.r(1),e.c(1))=='.',"delete filled");
            check(hints.backspace(e,1)==0&&hints.get(e.r(0),e.c(0))=='.',"empty goes back");
            hints.reset();check(hints.points()==START_POINTS&&hints.filled()==0,"reset points and letters");
            Game moving=new Game(p,null);
            InputEdits oldEditor=new InputEdits();
            oldEditor.compose("á");
            String settled=oldEditor.retireForNavigation();
            check(moving.put(e,0,settled)==1&&moving.get(e.row,e.col)=='A',"settle old clue before arrow");
            Entry target=adjacentEntry(p,e,1);String beforeLate=moving.encode();
            check(oldEditor.commit("á").isEmpty()&&oldEditor.commit("B").isEmpty()&&oldEditor.finish().isEmpty()&&oldEditor.compose("C").isEmpty(),"late callbacks retired");
            check(moving.encode().equals(beforeLate),"late callbacks leave target untouched");
            InputEdits newEditor=new InputEdits();
            check(newEditor.commit("ç").equals("C")&&moving.put(target,0,"C")==1,"new editor accepts new key");
            Game direct=new Game(p,null);
            check(direct.put(e,0,"ç")==1&&direct.get(e.r(0),e.c(0))=='C',"direct key normalized and advances");
            check(direct.put(e,e.length-1,"á")==e.length-1&&direct.get(e.r(e.length-1),e.c(e.length-1))=='A',"last key stays in entry");
            for(Entry crossing:p.at(e.row,e.col))check(direct.get(crossing.r(direct.index(crossing,e.row,e.col)),crossing.c(direct.index(crossing,e.row,e.col)))=='C',"crossing shared storage");

            System.out.println(p.title+" / "+p.level+": "+p.entries.size()+" clues, "+p.count+" cells OK");
        }
        check(levels.size()==3&&levels.values().stream().allMatch(n->n==3),"3 per level");
        for(Puzzle p:PUZZLES){
            Entry first=p.entries.get(0),last=p.entries.get(p.entries.size()-1);
            check(adjacentEntry(p,first,-1)==last&&adjacentEntry(p,last,1)==first,"clue arrows wrap");
            for(Entry e:p.entries)check(adjacentEntry(p,adjacentEntry(p,e,1),-1)==e,"clue arrows reversible");
        }
        check(legacyImeVisible(700,400,80)&&!legacyImeVisible(700,680,80),"legacy IME threshold");
        check(hideToolbarForIme(true,180)&&!hideToolbarForIme(false,180)&&!hideToolbarForIme(true,300),"compact keyboard only");
        // Actual measured container widths after outer padding, in dp at 1x.
        for(int width:new int[]{304,344,396,624,784}){
            for(int n:new int[]{7,9,11,15}){
                int byWidth=fitCell(width,0,n,1,1,48);
                check(n*(byWidth+1)+2<=width,"all columns fit with padding/gutters");
                check(n*(byWidth+2)+2>width,"no arbitrary width inset");
                for(int height:new int[]{100,180,300,610,900}){
                    for(int preferred:new int[]{48,96}){
                        int side=fitCell(width,height,n,1,1,preferred);
                        check(side<=byWidth&&side>=Math.min(byWidth,preferred),"height never forces below legible width limit");
                        check(n*(side+1)+2<=width,"no side clip when keyboard resizes");
                        if(height>=n*(Math.min(byWidth,preferred)+1)+2)
                            check(n*(side+1)+2<=height,"fit both axes when readable");
                        int lastCellEnd=1+(n-1)*(side+1)+side;
                        check(lastCellEnd<=width-1,"last touchable cell within viewport");
                    }
                }
            }
        }
        // Density rounding and a wider landscape container with a short IME viewport.
        check(11*(fitCell(900,560,11,3,3,144)+3)+6<=900,"physical pixels");
        check(fitCell(784,180,7,1,1,48)==48,"short landscape scrolls vertically");
        check(cellDp(1f)==48&&cellDp(2f)==96,"cell targets/text scale");
        check(clueDp(250,2f)==83&&250-48-83-24>=cellDp(1f),"keyboard viewport room");
        check(clueDp(180,1f)==60&&180-48-60-16>=48,"compact keyboard viewport");
        System.out.println("9/9 puzzles solved; direct input, crossing, erase, hint costs, legacy migration, layout geometry and reset OK.");
    }
}

