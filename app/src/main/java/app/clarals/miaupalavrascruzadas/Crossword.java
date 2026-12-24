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
new Puzzle("9","Geografia","Difícil",new String[]{"####DELTA##","#######A###","##MERIDIANO","#####S#G##R","#ISTMO#A##O","#####B####G","#PLANALTO#E","#####R####N","#ESTUARIO#E","##########S","###LATITUDE"},new String[][]{{"ISOBARA","Linha que une pontos de igual pressão atmosférica"},{"ESTUARIO","Trecho terminal de rio onde água doce e salgada se misturam"},{"ISTMO","Faixa estreita de terra que une porções maiores"},{"MERIDIANO","Semicírculo imaginário que liga os polos terrestres"},{"PLANALTO","Forma de relevo na qual a erosão tende a predominar"},{"OROGENESE","Processo geológico de formação de cadeias de montanhas"},{"LATITUDE","Distância angular que se mede a partir do Equador"},{"TAIGA","Bioma boreal dominado por florestas de coníferas"},{"DELTA","Depósito sedimentar em leque ou ramificado na foz de rio"}}),
new Puzzle("10","Conhecimentos gerais 1","Fácil",new String[]{"OVO####","##S####","##S#G##","#NOTA##","#E##T##","#V#GOL#","#E#####"},new String[][]{{"NOTA","Som musical de altura definida, representado por um símbolo na partitura"},{"GATO","Mamífero doméstico que costuma miar"},{"OSSO","Estrutura rígida que compõe o esqueleto"},{"OVO","Alimento de origem animal com clara e gema envolvidas por casca"},{"GOL","Ponto marcado quando a bola cruza inteiramente a linha da meta entre as traves no futebol"},{"NEVE","Precipitação em cristais de gelo"}}),
new Puzzle("11","Conhecimentos gerais 2","Fácil",new String[]{"###D###","#CHAVE#","###N##P","MUSCULO","#V#A##N","#A####T","##PEIXE"},new String[][]{{"MUSCULO","Tecido que se contrai para gerar movimento"},{"DANCA","Arte de mover o corpo ao ritmo da música"},{"UVA","Fruta cultivada em cachos, usada para fazer vinho"},{"CHAVE","Objeto que abre uma fechadura"},{"PONTE","Estrutura que permite atravessar rios ou vãos"},{"PEIXE","Nome comum dos vertebrados aquáticos que, em geral, respiram por brânquias"}}),
new Puzzle("12","Conhecimentos gerais 3","Fácil",new String[]{"#HOQUEI","###U###","#N#E##S","#U#ILHA","#V#J##P","RELOGIO","#M#####"},new String[][]{{"QUEIJO","Alimento obtido da coagulação do leite"},{"RELOGIO","Objeto usado para consultar as horas"},{"ILHA","Porção de terra cercada de água"},{"NUVEM","Conjunto visível de gotículas ou cristais na atmosfera"},{"SAPO","Anfíbio conhecido pelo coaxar"},{"HOQUEI","Esporte de equipes disputado com tacos e disco, no gelo"}}),
new Puzzle("13","Conhecimentos gerais 4","Médio",new String[]{"BAMBU####","I####M#V#","O#T#OASIS","G#O##R#N#","R#RETINA#","A#N##P#G#","FRESCO#R#","I#I##S#E#","A#O##A###"},new String[][]{{"RETINA","Camada do olho que contém cones e bastonetes"},{"VINAGRE","Líquido ácido obtido por fermentação acética"},{"OASIS","Local fértil com água em região desértica"},{"TORNEIO","Competição organizada em uma sequência de disputas"},{"MARIPOSA","Inseto lepidóptero que frequentemente tem hábitos noturnos"},{"FRESCO","Pintura feita sobre reboco ainda úmido"},{"BIOGRAFIA","Relato da vida de uma pessoa escrito por outra"},{"BAMBU","Planta de colmo oco e crescimento rápido, da família das gramíneas"}}),
new Puzzle("14","Conhecimentos gerais 5","Médio",new String[]{"####CORAL","###F###C#","##CANELA#","###B###F#","ESCULTURA","#A#L###A#","#QUARTZO#","#U#######","REPUBLICA"},new String[][]{{"ESCULTURA","Arte de modelar ou talhar formas tridimensionais"},{"FABULA","Narrativa breve que costuma apresentar uma lição moral e animais personificados"},{"CANELA","Especiaria extraída da casca interna de árvores do gênero Cinnamomum"},{"QUARTZO","Mineral de dióxido de silício"},{"ACAFRAO","Especiaria obtida dos estigmas da flor Crocus sativus"},{"SAQUE","Ação que inicia uma jogada no vôlei"},{"REPUBLICA","Forma de governo em que o cargo de chefe de Estado não decorre de sucessão hereditária"},{"CORAL","Grupo de pessoas que cantam em conjunto"}}),
new Puzzle("15","Conhecimentos gerais 6","Médio",new String[]{"#M####V#P","#U##P#I#L","#MARATONA","#I##R#L#C","PANDA#I#E","####L#N#N","#SONETO#T","####L###A","FARAO####"},new String[][]{{"PARALELO","Círculo imaginário da Terra paralelo ao Equador"},{"MARATONA","Corrida de rua de 42,195 quilômetros"},{"SONETO","Poema de catorze versos"},{"MUMIA","Corpo preservado por técnicas de conservação ou condições naturais"},{"PANDA","Urso preto e branco cuja dieta é principalmente de bambu"},{"VIOLINO","Instrumento de quatro cordas tocado com arco"},{"PLACENTA","Órgão temporário que permite trocas entre gestante e feto"},{"FARAO","Título dos soberanos do Egito antigo"}}),
new Puzzle("16","Conhecimentos gerais 7","Difícil",new String[]{"###TUNDRA##","#####A#####","###S#D#N##A","###APOGEU#R","###T###U##P","#XEROFITA#E","###A###R##G","#L#P#HAICAI","#I#I###N##O","DECATHLON##","#D#########"},new String[][]{{"XEROFITA","Planta adaptada a ambientes secos"},{"NEUTRINO","Partícula elementar sem carga elétrica que interage muito fracamente com a matéria"},{"SATRAPIA","Província governada por um sátrapa na antiga Pérsia"},{"APOGEU","Ponto em que um satélite em órbita terrestre está mais distante da Terra"},{"DECATHLON","Nome em inglês do decatlo, prova de atletismo de dez modalidades"},{"HAICAI","Forma poética japonesa tradicionalmente breve, de três segmentos"},{"ARPEGIO","Execução sucessiva das notas de um acorde"},{"LIED","Canção erudita alemã, geralmente para voz e piano"},{"NADO","Técnica de deslocamento do corpo na água"},{"TUNDRA","Bioma de altas latitudes sem árvores, marcado pelo frio e solo frequentemente congelado"}}),
new Puzzle("17","Conhecimentos gerais 8","Difícil",new String[]{"##BIVALVE#P","########Q#E","M#####K#U#L","U####PAPIRO","C###E#R#N#T","I#HIPISMO#A","L###I#T#C##","A###T###I##","G##NEBULOSA","E###T######","METRONOMO##"},new String[][]{{"HIPISMO","Conjunto de modalidades esportivas praticadas a cavalo"},{"EPITETO","Qualificativo usado para caracterizar pessoa ou coisa"},{"NEBULOSA","Nuvem interestelar de gás e poeira"},{"METRONOMO","Aparelho que marca o andamento musical em batidas regulares"},{"EQUINOCIO","Momento em que o Sol cruza o equador celeste"},{"BIVALVE","Molusco cuja concha se divide em duas valvas"},{"KARST","Grafia internacional de carste, relevo de rochas solúveis com cavernas e dolinas"},{"PAPIRO","Suporte de escrita obtido da haste de uma planta do Nilo"},{"MUCILAGEM","Substância viscosa produzida por algumas plantas"},{"PELOTA","Primeira palavra do nome do esporte basco de bola e frontão"}}),
new Puzzle("18","Conhecimentos gerais 9","Difícil",new String[]{"E##PENTATLO","L######L###","I####S#V###","P#P##U#E###","T#EPISTOLA#","I#R##E#L#L#","CNIDARIO#U#","A#E##A###V#","##L##N###I#","#SINCOPA#A#","##O######O#"},new String[][]{{"SUSERANO","Senhor feudal que concedia um feudo a um vassalo"},{"CNIDARIO","Animal como água-viva, coral ou anêmona-do-mar"},{"PERIELIO","Ponto da órbita de um corpo em que ele está mais próximo do Sol"},{"SINCOPA","Deslocamento da acentuação musical para parte habitualmente fraca do tempo"},{"EPISTOLA","Carta em gênero literário ou doutrinário"},{"ALVEOLO","Pequena estrutura pulmonar em que ocorrem trocas gasosas"},{"ALUVIAO","Depósito de sedimentos transportados pela água corrente"},{"PENTATLO","Prova esportiva composta por cinco modalidades ou disciplinas"},{"ELIPTICA","Diz-se da órbita em forma de oval com dois focos"}})
    ));
    // Display order is independent from the immutable persistence IDs.
    // Existing phase numbers are stable; never renumber these IDs.
    private static final List<String> PHASE_IDS=Collections.unmodifiableList(Arrays.asList(
        "1","2","3","10","11","12","4","5","6","13","14","15","7","8","9","16","17","18"));
    public static final List<Puzzle> PHASES=buildPhaseOrder();
    private static List<Puzzle> buildPhaseOrder(){
        List<Puzzle> result=new ArrayList<>();
        for(String id:PHASE_IDS){
            Puzzle match=null;for(Puzzle p:PUZZLES)if(p.id.equals(id)){match=p;break;}
            if(match==null||result.contains(match))throw new IllegalArgumentException("Invalid phase ID "+id);
            result.add(match);
        }
        if(result.size()!=PUZZLES.size())throw new IllegalArgumentException("Missing phase IDs");
        return Collections.unmodifiableList(result);
    }
    public static int phaseNumber(Puzzle p){
        int i=PHASES.indexOf(p);if(i<0)throw new IllegalArgumentException("Unknown phase");return i+1;
    }
    public static String phaseLabel(Puzzle p){return "Fase "+phaseNumber(p);}
    public static Puzzle nextPhase(Puzzle p){
        int n=phaseNumber(p);return n<PHASES.size()?PHASES.get(n):null;
    }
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
    public static final int START_POINTS=0, LETTER_COST=3, WORD_COST=6;
    /** Shared, persistent virtual wallet; keys remain stable for immutable puzzle grids. */
    public static final class Economy {
        private int balance;
        private final Set<String> claimed,tainted;
        public Economy(){this(0,Collections.emptySet(),Collections.emptySet());}
        public Economy(int balance,Collection<String> claimed,Collection<String> tainted){
            this.balance=Math.max(0,balance);
            this.claimed=new HashSet<>(claimed);this.tainted=new HashSet<>(tainted);
        }
        public int balance(){return balance;}
        public Set<String> claimedKeys(){return new HashSet<>(claimed);}
        public Set<String> taintedKeys(){return new HashSet<>(tainted);}
        private static String key(Puzzle p,Entry e){return p.id+":"+e.row+":"+e.col+":"+(e.down?"V":"H");}
        private void award(Puzzle p,Entry e){String key=key(p,e);if(claimed.add(key)&&!tainted.contains(key))balance++;}
        private void taint(Puzzle p,Entry e){tainted.add(key(p,e));}
        private boolean spend(int cost){if(balance<cost)return false;balance-=cost;return true;}
        public void migrateLegacy(Puzzle p,String encoded,Integer legacyPoints){
            Game old=new Game(p,encoded,this);
            for(Entry e:p.entries){
                if(old.correct(e)){claimed.add(key(p,e));continue;}
                if(legacyPoints!=null&&legacyPoints<10){
                    for(int i=0;i<e.length;i++)if(old.get(e.r(i),e.c(i))!='.'){
                        taint(p,e);break;
                    }
                }
            }
        }
    }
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
        private final Economy economy;
        public Game(Puzzle puzzle,String encoded){this(puzzle,encoded,new Economy());}
        public Game(Puzzle puzzle,String encoded,Economy economy){
            this.economy=Objects.requireNonNull(economy);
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
        private boolean correct(Entry e){for(int i=0;i<e.length;i++)if(get(e.r(i),e.c(i))!=e.answer.charAt(i))return false;return true;}
        private boolean filledCrossing(Entry e,int index){
            int r=e.r(index),c=e.c(index);
            return get(r,c)!='.'&&puzzle.at(r,c).size()>1;
        }
        private int nextInputIndex(Entry e,int index,boolean skip){
            while(skip&&index<e.length&&filledCrossing(e,index))index++;
            return index;
        }
        public int firstInputIndex(Entry e,boolean skip){
            int first=nextInputIndex(e,0,skip);
            return first<e.length?first:0;
        }
        public int put(Entry e,int index,String input){return put(e,index,input,false);}
        public int put(Entry e,int index,String input,boolean skip){
            String value=normalize(input);
            if(!puzzle.entries.contains(e)||index<0||index>=e.length||value.isEmpty()||value.length()>e.length-index)return -1;
            // Plan first: a pasted string that does not fit must not partially write.
            int[] targets=new int[value.length()];int cursor=index;
            for(int i=0;i<value.length();i++){
                if(cursor>=e.length)return -1;
                targets[i]=cursor;
                cursor=nextInputIndex(e,cursor+1,skip);
            }
            Set<Entry> affected=new HashSet<>();
            for(int i=0;i<value.length();i++){
                int r=e.r(targets[i]),c=e.c(targets[i]);char letter=value.charAt(i);
                if(get(r,c)!=letter){cells[r*puzzle.size+c]=letter;affected.addAll(puzzle.at(r,c));}
            }
            for(Entry changed:affected)if(correct(changed))economy.award(puzzle,changed);
            return cursor<e.length?cursor:targets[targets.length-1];
        }
        public void clear(int r,int c){if(puzzle.open(r,c))cells[r*puzzle.size+c]='.';}
        public int backspace(Entry e,int index){return backspace(e,index,false);}
        public int backspace(Entry e,int index,boolean skip){
            if(!puzzle.entries.contains(e)||index<0||index>=e.length)return -1;
            if(get(e.r(index),e.c(index))=='.'&&index>0){
                int previous=index-1;
                while(skip&&previous>=0&&filledCrossing(e,previous))previous--;
                if(previous<0)return index;
                index=previous;
            }
            clear(e.r(index),e.c(index));return index;
        }
        public int points(){return economy.balance();}
        private void revealCell(int r,int c,char letter){
            if(get(r,c)==letter)return;
            for(Entry affected:puzzle.at(r,c))economy.taint(puzzle,affected);
            cells[r*puzzle.size+c]=letter;
        }
        public boolean revealLetter(int r,int c){
            if(!puzzle.open(r,c)||get(r,c)==puzzle.solution[r].charAt(c)||!economy.spend(LETTER_COST))return false;
            revealCell(r,c,puzzle.solution[r].charAt(c));return true;
        }
        public boolean revealWord(Entry e){
            if(!puzzle.entries.contains(e)||correct(e)||!economy.spend(WORD_COST))return false;
            for(int i=0;i<e.length;i++)revealCell(e.r(i),e.c(i),e.answer.charAt(i));
            return true;
        }
        public void reset(){Arrays.fill(cells,'.');}
    }
    private static void checkEconomy(){
        Puzzle p=PUZZLES.get(0),q=PUZZLES.get(1);
        Entry a=p.entries.stream().filter(e->e.answer.equals("PATA")).findFirst().get();
        Entry b=p.entries.stream().filter(e->e.answer.equals("BOLA")).findFirst().get();
        int r=a.r(1),c=a.c(1);
        check(b.contains(r,c),"known crossing");
        Economy wallet=new Economy();Game g=new Game(p,null,wallet);
        check(g.points()==0&&!g.revealLetter(r,c)&&!g.revealWord(a)&&g.filled()==0,"zero balance, no hints or writes");
        g.put(a,0,a.answer);check(g.points()==1,"manual correct word earns one");
        g.put(a,0,a.answer);g.put(a,0,"Z");g.put(a,0,"P");
        check(g.points()==1,"repeat and repair do not farm");
        g.reset();g.put(a,0,a.answer);check(g.points()==1,"reset does not refund or repeat reward");
        Game other=new Game(q,null,wallet);Entry otherWord=q.entries.get(0);other.put(otherWord,0,otherWord.answer);
        check(other.points()==2&&g.points()==2,"same wallet across puzzle IDs");
        Economy resumed=new Economy(wallet.balance(),wallet.claimedKeys(),wallet.taintedKeys());
        Game restored=new Game(p,g.encode(),resumed);restored.reset();restored.put(a,0,a.answer);
        check(restored.points()==2,"serialized wallet survives reopen and reset");
        Economy funded=new Economy(9,Collections.emptySet(),Collections.emptySet());
        Game hinted=new Game(p,null,funded);
        for(Entry e:new Entry[]{a,b})for(int i=0;i<e.length;i++)if(e.r(i)!=r||e.c(i)!=c)
            hinted.put(e,i,e.answer.substring(i,i+1));
        check(hinted.points()==9,"two incomplete entries before crossing hint");
        check(hinted.revealLetter(r,c)&&hinted.points()==6&&hinted.correct(a)&&hinted.correct(b),"letter costs 3; hint finishes crossing words without payout");
        check(!hinted.revealLetter(r,c)&&hinted.points()==6,"no duplicate cost");
        check(funded.taintedKeys().contains(Economy.key(p,a))&&funded.taintedKeys().contains(Economy.key(p,b)),"both entries permanently tainted");
        Economy hintResume=new Economy(funded.balance(),funded.claimedKeys(),funded.taintedKeys());
        Game afterHint=new Game(p,hinted.encode(),hintResume);afterHint.reset();afterHint.put(a,0,a.answer);afterHint.put(b,0,b.answer);
        check(afterHint.points()==6,"hint-tainted direct and crossing words cannot farm by replay");
        Economy wholeWallet=new Economy(9,Collections.emptySet(),Collections.emptySet());
        Game whole=new Game(p,null,wholeWallet);
        check(whole.revealWord(a)&&whole.points()==3&&!whole.revealWord(a)&&whole.points()==3,"word costs 6 and no repeat charge");
        for(int i=0;i<a.length;i++)for(Entry e:p.at(a.r(i),a.c(i)))check(wholeWallet.taintedKeys().contains(Economy.key(p,e)),"word hint taints all changed intersections");
        int tainted=wholeWallet.taintedKeys().size();for(Entry e:p.entries)whole.put(e,0,e.answer);
        check(whole.complete()&&whole.points()==3+p.entries.size()-tainted,"only unassisted entries pay after whole word hint");
        int spent=whole.points();whole.reset();for(Entry e:p.entries)whole.put(e,0,e.answer);
        check(whole.points()==spent,"reset never refunds or farms");
        Game legacy=new Game(p,null);legacy.put(a,0,a.answer);
        Economy migrated=new Economy();migrated.migrateLegacy(p,legacy.encode(),7);
        check(migrated.balance()==0&&migrated.claimedKeys().contains(Economy.key(p,a)),"legacy completed processed without retrocredit");
        check(migrated.taintedKeys().contains(Economy.key(p,b)),"legacy hint spending marks only potentially affected incomplete entry");
        Entry fresh=p.entries.stream().filter(e->{for(int i=0;i<e.length;i++)if(legacy.get(e.r(i),e.c(i))!='.')return false;return true;}).findFirst().get();
        check(!migrated.taintedKeys().contains(Economy.key(p,fresh)),"unfilled legacy entry stays eligible");
        Game migratedGame=new Game(p,legacy.encode(),migrated);migratedGame.put(b,0,b.answer);check(migratedGame.points()==0,"legacy affected partial cannot reward");
        migratedGame.put(fresh,0,fresh.answer);check(migratedGame.points()>=1&&migrated.claimedKeys().contains(Economy.key(p,fresh)),"remaining legacy words can earn");
        Economy noSpent=new Economy();noSpent.migrateLegacy(p,legacy.encode(),10);
        check(noSpent.balance()==0&&noSpent.taintedKeys().isEmpty()&&noSpent.claimedKeys().contains(Economy.key(p,a)),"old full free balance is not transferred");
        Game noSpentGame=new Game(p,legacy.encode(),noSpent);noSpentGame.put(b,0,b.answer);
        check(noSpentGame.points()==1,"partially filled phase with no evidenced spending remains eligible");
    }
    private static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    /** Run on stock Java 21 with source-file mode, or javac + java. */
    public static void main(String[] args){
        check(PUZZLES.size()==18,"18 puzzles");
        String[] visibleIds={"1","2","3","10","11","12","4","5","6","13","14","15","7","8","9","16","17","18"};
        check(PHASES.size()==PUZZLES.size()&&new HashSet<>(PHASES).size()==PUZZLES.size(),"phase order contains each puzzle once");
        for(int i=0;i<PHASES.size();i++){
            Puzzle p=PHASES.get(i);
            check(p.id.equals(visibleIds[i])&&phaseLabel(p).equals("Fase "+(i+1)),"stable display number and original puzzle ID");
            check(p.level.equals(i<6?"Fácil":i<12?"Médio":"Difícil"),"visible difficulty order");
            check(nextPhase(p)==(i+1<PHASES.size()?PHASES.get(i+1):null),"next visible phase or end");
        }
        checkEconomy();
        check(normalize("ação, PÃO, maçã!").equals("ACAOPAOMACA"),"PT-BR normalization");
        InputEdits ime=new InputEdits();
        check(ime.compose("a").equals("A")&&ime.compose("ã").equals("A"),"accent composition preview");
        check(ime.commit("ã").equals("A")&&ime.finish().isEmpty(),"commit then finish once");
        check(ime.compose("ç").equals("C")&&ime.finish().equals("C"),"finish-only keyboard");
        check(ime.commit("ç").isEmpty(),"duplicate post-finish commit suppressed once");
        check(ime.commit("ç").equals("C"),"later same key independent");
        check(ime.compose("á").equals("A")&&ime.cancel()&&ime.finish().isEmpty(),"delete cancels composition");
        check(!ime.cancel()&&ime.commit("ó").equals("O"),"physical/direct input afterward");

        Puzzle crossingPuzzle=PUZZLES.get(0);
        Entry pata=crossingPuzzle.entries.stream().filter(e->e.answer.equals("PATA")).findFirst().get();
        Game off=new Game(crossingPuzzle,null);
        off.put(pata,1,"Z");
        check(off.firstInputIndex(pata,false)==0&&off.put(pata,0,"P",false)==1,"skip OFF legacy advance");
        check(off.put(pata,1,"A",false)==2&&off.get(pata.r(1),pata.c(1))=='A',"OFF overwrites crossing normally");
        Game on=new Game(crossingPuzzle,null);
        on.put(pata,1,"Z");on.put(pata,3,"X");
        check(on.put(pata,0,"P",true)==2&&on.get(pata.r(1),pata.c(1))=='Z',"ON preserves crossing even when incorrect, no answer oracle");
        check(on.firstInputIndex(pata,true)==2,"leading filled crossings skipped");
        Game resumed=new Game(crossingPuzzle,on.encode());
        check(resumed.firstInputIndex(pata,true)==2&&resumed.firstInputIndex(pata,false)==0,"resumed letters and independent preference");
        String beforeOverflow=on.encode();
        check(on.put(pata,2,"AB",true)==-1&&on.encode().equals(beforeOverflow),"skip paste overflow atomic");
        check(on.backspace(pata,2,true)==2&&on.encode().equals(beforeOverflow),"empty backspace does not erase skipped crossings");
        check(on.put(pata,2,"T",true)==2&&on.get(pata.r(3),pata.c(3))=='X',"end stays at last edited cell");
        check(on.put(pata,1,"A",true)==2&&on.get(pata.r(1),pata.c(1))=='A',"explicit cross correction allowed");
        check(on.backspace(pata,1,true)==1&&on.get(pata.r(1),pata.c(1))=='.',"explicit crossing deletion allowed");
        Game pasted=new Game(crossingPuzzle,null);
        pasted.put(pata,1,"A");pasted.put(pata,3,"A");
        check(pasted.put(pata,0,"PT",true)==2&&pasted.get(pata.r(2),pata.c(2))=='T',"multi-letter input skips filled crossings");
        check(!pasted.revealWord(pata),"hint remains unaffected when word complete");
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
            check(g.points()==p.entries.size(),"complete earns exactly one per entry");
            Game deletion=new Game(p,null);
            deletion.put(e,0,e.answer);
            check(deletion.backspace(e,1)==1&&deletion.get(e.r(1),e.c(1))=='.',"delete filled");
            check(deletion.backspace(e,1)==0&&deletion.get(e.r(0),e.c(0))=='.',"empty goes back");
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
        check(levels.size()==3&&levels.values().stream().allMatch(n->n==6),"6 per level");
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
        System.out.println("18/18 puzzles solved; direct input, crossing, erase, hint costs, legacy migration, layout geometry and reset OK.");
    }
}

