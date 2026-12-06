package demonslayer;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;


public class LirioAzul extends JPanel {

    static final int COLS = 192, ROWS = 60;
    static final double T = 10.0;
    static final int FPS = 30;
    static final String RAMP =
            " .'`^\",:;Il!i><~+_-?][}{1)(|\\/tfjrxnuvczXYUJCLQ0OZmwqpdbkhao*#MW&8%B@$";
    static final String CODE = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz+/";


    static final int LILY_C = 83, LILY_R = 33;
    static final int FIRE_C = 131, FIRE_R = 22;

    final char[][] art = new char[ROWS][COLS];
    final int[][] rgb = new int[ROWS][COLS];
    final float[][] sway = new float[ROWS][COLS]; 
    final boolean[][] blue = new boolean[ROWS][COLS], warm = new boolean[ROWS][COLS];
    final double[][] flkPh = new double[ROWS][COLS];
    final int[][] flkK = new int[ROWS][COLS];

    final Particle[] petals, sparks, embers;
    final long start = System.nanoTime();
    int modo = 0;
    static final String[] MODOS = {"areia", "pontos", "ASCII"};
    static final int GRAINS = 1_100_000;
    final float[] grainX = new float[GRAINS], grainY = new float[GRAINS];
    final float[] grainU = new float[GRAINS], grainTone = new float[GRAINS];
    final boolean[] grainBig = new boolean[GRAINS];
    final float[] cellB = new float[ROWS * COLS], cellR = new float[ROWS * COLS],
                  cellG = new float[ROWS * COLS], cellBl = new float[ROWS * COLS];
    static final int DOTS = 3;
    final float[][][] dotJx = new float[ROWS][COLS][DOTS], dotJy = new float[ROWS][COLS][DOTS];
    final float[][][] dotTint = new float[ROWS][COLS][DOTS], dotSize = new float[ROWS][COLS][DOTS];


    final char[][] chOut = new char[ROWS][COLS];
    final int[][] colOut = new int[ROWS][COLS];

    static class Particle {
        double x0, y0, off, dist, drift, wob, wph; int m, wk, spin; boolean near;
    }

    LirioAzul() {
        Random rnd = new Random(7);
        float[][] red = new float[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
            art[r][c] = ARTE[r].charAt(c);
            int p = PALETA[CODE.indexOf(CORES[r].charAt(c))];
            rgb[r][c] = p;
            int R = (p >> 16) & 255, G = (p >> 8) & 255, B = p & 255;
            boolean palace = c > 74 && r < 36;
            red[r][c] = (!palace && R > G + 60 && R > B + 40) ? 1 : 0;
            blue[r][c] = B > R + 40 && B > 120 && Math.abs(c - LILY_C) < 34 && r > 18 && r < 50;
            warm[r][c] = palace && R > 150 && G > 60 && B < G;
            flkPh[r][c] = rnd.nextDouble() * 2 * Math.PI;
            flkK[r][c] = 2 + rnd.nextInt(5);
        }

        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
            double acc = 0; int n = 0;
            for (int dr = -3; dr <= 3; dr++) for (int dc = -6; dc <= 6; dc++) {
                int rr = r + dr, cc = c + dc;
                if (rr >= 0 && rr < ROWS && cc >= 0 && cc < COLS) { acc += red[rr][cc] + (blue[rr][cc] ? 1 : 0); n++; }
            }
            double m = Math.min(1, acc / n * 2.2);
            sway[r][c] = (float) (m * (0.35 + 1.9 * r / (double) ROWS));
        }

        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) for (int d = 0; d < DOTS; d++) {
            dotJx[r][c][d] = rnd.nextFloat();
            dotJy[r][c][d] = rnd.nextFloat();
            dotTint[r][c][d] = (float) (rnd.nextGaussian() * 0.12);
            dotSize[r][c][d] = 0.75f + rnd.nextFloat() * 0.5f;
        }

        for (int g = 0; g < GRAINS; g++) {
            grainX[g] = rnd.nextFloat() * COLS;
            grainY[g] = rnd.nextFloat() * ROWS;
            grainU[g] = rnd.nextFloat();
            grainTone[g] = (float) Math.max(0.35, 1 + rnd.nextGaussian() * 0.28);
            grainBig[g] = rnd.nextDouble() < 0.18;
        }
        petals = new Particle[46];
        for (int i = 0; i < petals.length; i++) {
            Particle p = new Particle();
            p.near = i < 8;
            p.x0 = rnd.nextDouble() * (COLS + 40); p.off = rnd.nextDouble();
            p.m = p.near ? 2 : 1; p.drift = 15 + rnd.nextDouble() * 25;
            p.wob = 1 + rnd.nextDouble() * 3; p.wk = 1 + rnd.nextInt(2); p.wph = rnd.nextDouble() * 6.28;
            p.spin = 1 + rnd.nextInt(3);
            petals[i] = p;
        }
        sparks = new Particle[30];
        for (int i = 0; i < sparks.length; i++) {
            Particle p = new Particle();
            p.x0 = LILY_C + rnd.nextGaussian() * 11; p.y0 = LILY_R + rnd.nextGaussian() * 2.5;
            p.off = rnd.nextDouble(); p.m = 1 + rnd.nextInt(2); p.dist = 12 + rnd.nextDouble() * 12;
            p.wob = 1 + rnd.nextDouble() * 3; p.wk = 1 + rnd.nextInt(2); p.wph = rnd.nextDouble() * 6.28;
            sparks[i] = p;
        }
        embers = new Particle[22];
        for (int i = 0; i < embers.length; i++) {
            Particle p = new Particle();
            boolean fromFire = i < 12;
            p.x0 = fromFire ? FIRE_C + rnd.nextGaussian() * 4 : 90 + rnd.nextDouble() * 80;
            p.y0 = fromFire ? FIRE_R : 6 + rnd.nextDouble() * 24;
            p.off = rnd.nextDouble(); p.m = 1 + rnd.nextInt(2); p.dist = 6 + rnd.nextDouble() * 10;
            p.wob = 0.5 + rnd.nextDouble() * 1.5; p.wk = 1 + rnd.nextInt(2); p.wph = rnd.nextDouble() * 6.28;
            embers[i] = p;
        }
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(1344, 756));
    }


    void update(double t) {
        double ph = 2 * Math.PI * t / T;
        double pulse = 0.55 + 0.45 * Math.sin(2 * ph - 1.2);
        double fire = 0.5 * Math.sin(7 * ph) + 0.3 * Math.sin(11 * ph + 1.3) + 0.2 * Math.sin(17 * ph + 0.4);

        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
            double dx = sway[r][c] * (0.7 * Math.sin(ph + c / 13.0 - r / 6.0) + 0.3 * Math.sin(2 * ph + c / 5.0 + r / 4.0));
            double dy = sway[r][c] * 0.25 * Math.sin(2 * ph + c / 9.0 + 1);
            int sc = clampI((int) Math.round(c - dx), 0, COLS - 1), sr = clampI((int) Math.round(r - dy), 0, ROWS - 1);
            char ch = art[sr][sc];
            int p = rgb[sr][sc];
            double k = 1;
            if (blue[sr][sc]) {
                k = 0.75 + 0.55 * pulse;
                ch = shiftRamp(ch, (int) Math.round((pulse - 0.5) * 6));
            }
            if (warm[sr][sc]) {
                double f = 0.6 * Math.sin(flkK[sr][sc] * ph + flkPh[sr][sc]);
                double nearFire = Math.exp(-(sq((sc - FIRE_C) / 5.0) + sq((sr - FIRE_R) / 3.0)));
                k = 1 + 0.4 * f + 0.5 * fire * nearFire;
                ch = shiftRamp(ch, (int) Math.round(f * 5 + fire * nearFire * 8));
            }
            chOut[r][c] = ch;
            colOut[r][c] = scale(p, k);
        }

        for (Particle s : sparks) {
            double fr = (t / T * s.m + s.off) % 1.0, a = Math.pow(Math.sin(Math.PI * fr), 1.5);
            int x = (int) Math.round(s.x0 + s.wob * Math.sin(2 * Math.PI * s.wk * t / T + s.wph));
            int y = (int) Math.round(s.y0 - s.dist * fr);
            put(x, y, a > 0.7 ? '*' : a > 0.35 ? '+' : '.', scale(0xA0C8FF, 0.4 + 0.8 * a));
        }

        for (Particle e : embers) {
            double fr = (t / T * e.m + e.off) % 1.0, a = Math.sin(Math.PI * fr);
            int x = (int) Math.round(e.x0 + e.wob * Math.sin(2 * Math.PI * e.wk * t / T + e.wph));
            int y = (int) Math.round(e.y0 - e.dist * fr);
            put(x, y, a > 0.6 ? '\'' : '.', scale(0xFF9A40, 0.4 + 0.8 * a));
        }

        String spinChars = "-\\|/";
        for (Particle p : petals) {
            double fr = (t / T * p.m + p.off) % 1.0;
            int x = (int) Math.round(p.x0 - p.drift * fr + p.wob * Math.sin(2 * Math.PI * p.wk * t / T + p.wph));
            int y = (int) Math.round(-3 + fr * (ROWS + 6));
            int si = (int) Math.floor((t / T * 4 * p.spin * 4 + p.off * 4)) & 3;
            if (p.near) {
                put(x, y, '@', 0xFF3030);
                put(x + 1, y, ')', 0xD81E28);
            } else {
                put(x, y, spinChars.charAt(si), 0xE02028);
            }
        }
    }

    void put(int x, int y, char ch, int color) {
        if (x < 0 || y < 0 || x >= COLS || y >= ROWS) return;
        chOut[y][x] = ch;
        colOut[y][x] = color;
    }


    BufferedImage layer;
    final BufferedImage[] half = new BufferedImage[4];


    void paintGrid(Graphics2D g, int pw, int ph) {
        if (layer == null || layer.getWidth() != pw || layer.getHeight() != ph) {
            layer = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_ARGB);
            for (int i = 0; i < half.length; i++)
                half[i] = new BufferedImage(Math.max(1, pw >> (i + 1)), Math.max(1, ph >> (i + 1)), BufferedImage.TYPE_INT_ARGB);
        }

        Graphics2D lg = layer.createGraphics();
        lg.setComposite(AlphaComposite.Clear);
        lg.fillRect(0, 0, pw, ph);
        lg.setComposite(AlphaComposite.SrcOver);
        if (modo == 0) drawSand(pw, ph); else if (modo == 1) drawDots(lg, pw, ph); else drawChars(lg, pw, ph);
        lg.dispose();


        shrink(layer, half[0]);
        for (int i = 1; i < half.length; i++) shrink(half[i - 1], half[i]);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, pw, ph);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, modo == 0 ? 0.6f : 0.9f));
        g.drawImage(half[3], 0, 0, pw, ph, null);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, modo == 0 ? 0.3f : 0.55f));
        g.drawImage(half[1], 0, 0, pw, ph, null);
        g.setComposite(AlphaComposite.SrcOver);


        g.drawImage(layer, 0, 0, null);
    }

    void drawChars(Graphics2D lg, int pw, int ph) {
        double cw = (double) pw / COLS, chh = (double) ph / ROWS;
        lg.setFont(new Font(Font.MONOSPACED, Font.BOLD, (int) Math.round(chh * 0.95)));
        lg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int base = (int) Math.round(chh * 0.8);
        char[] one = new char[1];
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
            char ch = chOut[r][c];
            if (ch == ' ') continue;
            lg.setColor(new Color(colOut[r][c]));
            one[0] = ch;
            lg.drawChars(one, 0, 1, (int) (c * cw), (int) (r * chh) + base);
        }
    }


    void drawSand(int pw, int ph) {
        int[] px = ((java.awt.image.DataBufferInt) layer.getRaster().getDataBuffer()).getData();
        int n = RAMP.length() - 1;
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
            int i = RAMP.indexOf(chOut[r][c]);
            if (i < 0) i = n / 2;
            int ci = r * COLS + c, p = colOut[r][c];
            cellB[ci] = i / (float) n;
            cellR[ci] = (p >> 16) & 255; cellG[ci] = (p >> 8) & 255; cellBl[ci] = p & 255;
        }
        double sx = pw / (double) COLS, sy = ph / (double) ROWS;
        for (int g = 0; g < GRAINS; g++) {
            double gx = clampD(grainX[g] - 0.5, 0, COLS - 1.001), gy = clampD(grainY[g] - 0.5, 0, ROWS - 1.001);
            int ix = (int) gx, iy = (int) gy;
            float fx = (float) (gx - ix), fy = (float) (gy - iy);
            int a = iy * COLS + ix, b = a + 1, c = a + COLS, d = c + 1;
            float w0 = (1 - fx) * (1 - fy), w1 = fx * (1 - fy), w2 = (1 - fx) * fy, w3 = fx * fy;
            float bri = cellB[a] * w0 + cellB[b] * w1 + cellB[c] * w2 + cellB[d] * w3;
            float dens = (float) (0.05 + 0.95 * Math.pow(bri, 0.85));
            if (grainU[g] > dens) continue;
            float t = grainTone[g] * (float) (0.35 + 0.65 * Math.sqrt(bri));
            int R = clampI((int) ((cellR[a] * w0 + cellR[b] * w1 + cellR[c] * w2 + cellR[d] * w3) * t), 0, 255);
            int G = clampI((int) ((cellG[a] * w0 + cellG[b] * w1 + cellG[c] * w2 + cellG[d] * w3) * t), 0, 255);
            int B = clampI((int) ((cellBl[a] * w0 + cellBl[b] * w1 + cellBl[c] * w2 + cellBl[d] * w3) * t), 0, 255);
            int x = (int) (grainX[g] * sx), y = (int) (grainY[g] * sy);
            if (x >= pw || y >= ph) continue;
            int argb = 0xFF000000 | (R << 16) | (G << 8) | B;
            px[y * pw + x] = argb;
            if (grainBig[g]) {
                if (x + 1 < pw) px[y * pw + x + 1] = argb;
                if (y + 1 < ph) px[(y + 1) * pw + x] = argb;
            }
        }
    }


    void drawDots(Graphics2D lg, int pw, int ph) {
        lg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double cw = (double) pw / COLS, chh = (double) ph / ROWS;
        double rMax = cw * 0.62;
        java.awt.geom.Ellipse2D.Double dot = new java.awt.geom.Ellipse2D.Double();
        int n = RAMP.length() - 1;
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) {
            char ch = chOut[r][c];
            int i = RAMP.indexOf(ch);
            if (i < 0) i = n / 2;
            if (i == 0) continue;
            double b = i / (double) n;
            int p = colOut[r][c];
            for (int d = 0; d < DOTS; d++) {
                double rad = rMax * (0.22 + 0.78 * Math.sqrt(b)) * dotSize[r][c][d];
                double x = (c + dotJx[r][c][d]) * cw, y = (r + (d + dotJy[r][c][d]) / DOTS) * chh;
                double k = (1 + dotTint[r][c][d]) * (0.3 + 0.7 * Math.sqrt(b));
                int R = clampI((int) (((p >> 16) & 255) * k), 0, 255);
                int G = clampI((int) (((p >> 8) & 255) * (k + dotTint[r][c][(d + 1) % DOTS] * 0.6)), 0, 255);
                int B = clampI((int) ((p & 255) * k), 0, 255);
                lg.setColor(new Color(R, G, B));
                dot.setFrame(x - rad, y - rad, rad * 2, rad * 2);
                lg.fill(dot);
            }
        }
    }

    static void shrink(BufferedImage from, BufferedImage to) {
        Graphics2D g = to.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(from, 0, 0, to.getWidth(), to.getHeight(), null);
        g.dispose();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        paintGrid((Graphics2D) g0, getWidth(), getHeight());
    }


    static char shiftRamp(char ch, int steps) {
        int i = RAMP.indexOf(ch);
        if (i <= 0) return ch;
        return RAMP.charAt(clampI(i + steps, 1, RAMP.length() - 1));
    }
    static int scale(int p, double k) {
        int R = clampI((int) (((p >> 16) & 255) * k), 0, 255);
        int G = clampI((int) (((p >> 8) & 255) * k), 0, 255);
        int B = clampI((int) ((p & 255) * k), 0, 255);
        return (R << 16) | (G << 8) | B;
    }
    static double clampD(double v, double lo, double hi) { return v < lo ? lo : (v > hi ? hi : v); }
    static int clampI(int v, int lo, int hi) { return v < lo ? lo : (v > hi ? hi : v); }
    static double sq(double v) { return v * v; }


    public static void main(String[] args) throws Exception {
        LirioAzul anim = new LirioAzul();
        String mode = args.length > 0 ? args[0] : "";

        if (mode.equals("--teste")) {
            anim.update(2.5);
            BufferedImage img = new BufferedImage(1920, 1080, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            anim.paintGrid(g, 1920, 1080);
            g.dispose();
            ImageIO.write(img, "png", new File("teste_ascii.png"));
            return;
        }
        if (mode.equals("--video")) {
            BufferedImage img = new BufferedImage(1920, 1080, BufferedImage.TYPE_3BYTE_BGR);
            byte[] bgr = ((java.awt.image.DataBufferByte) img.getRaster().getDataBuffer()).getData();
            byte[] out = new byte[bgr.length];
            java.io.OutputStream os = new java.io.BufferedOutputStream(System.out, 1 << 22);
            for (int f = 0; f < T * FPS; f++) {
                anim.update(f / (double) FPS);
                Graphics2D g = img.createGraphics();
                anim.paintGrid(g, 1920, 1080);
                g.dispose();
                for (int i = 0; i < bgr.length; i += 3) { out[i] = bgr[i + 2]; out[i + 1] = bgr[i + 1]; out[i + 2] = bgr[i]; }
                os.write(out);
            }
            os.flush();
            return;
        }

        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Lírio Azul  [areia]  —  P: muda o estilo   F: tela cheia   ESC: sair");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(anim);
            f.pack();
            f.setLocationRelativeTo(null);
            f.addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) System.exit(0);
                    if (e.getKeyCode() == KeyEvent.VK_P) {
                        anim.modo = (anim.modo + 1) % 3;
                        f.setTitle("Lírio Azul  [" + MODOS[anim.modo] + "]  —  P: muda o estilo   F: tela cheia   ESC: sair");
                    }
                    if (e.getKeyCode() == KeyEvent.VK_F) {
                        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
                        gd.setFullScreenWindow(gd.getFullScreenWindow() == null ? f : null);
                    }
                }
            });
            f.setVisible(true);
            new Timer(1000 / FPS, e -> {
                anim.update(((System.nanoTime() - anim.start) / 1e9) % T);
                anim.repaint();
            }).start();
        });
    }


    static final String[] ARTE = {
        "                      . `II<' \"{.li          . `  '`'.        ....  ...''...'`^;,...            . '.            '^                                                                              ",
        "                      .:.-<]\\-f\"]}r1c\"{    ..'.^?i;;;}Co$$8oL_``^^^''.''''`^`^'',....             .                           '...           .      .:      . +                                 ",
        "                 `   '`,lI:I'' ....^+/0c .. ``\"::;+w$$$$$$$$$$$W_,\"\"`'.. .`....  '`   ^.'^.`.     \"}/.        `^:                             <l'1n~_U!     l   ^                               ",
        "   ':             . ..      ,>I,^,<<~/(- '' .`,I!X$$$da#$$8&W$$$$%!:,\"`'.      ..I\"'^,I`'^``.    `   `    .                .  .      .`\" .   ']c}UY< ,                  ..'            ;l       ",
        " ;Qo.                       `\":^`'`I}XC,(',)rcf<L$$*o*#M$$d#a#$$$@$!I:,^''.    .^'i!:'      .    . \"^             .     `\"l,        ..\"'                                   '^'        _C`       ",
        "`;X'               .            .....^((jJ]l>_LJ%dp8@$$&o@8$ppwp$$$YiI:\"`'..      I\"            .v.I\\`.   ^: I^ I:.                   ` ^                    c?      ..'            ^vX`        ",
        "'                  $8(         ..'''':!:\";l!!!)r0db8O8$M$$$$$$$$Mb$$<i;,^'..    .^i.`'    '    '    `               ^^~nZ[j~.I         .                '    ,`              '                  ",
        "                    Uhx       ...''''.`\";:\"\"\"\"\";!?<<_)UB$$$$$$$@$$$@_~!l;\"''         :    'I,',!\"`.               '(/iMl)\"                  .^`^'\"l):^ ''  .     .            ..             .  ",
        "                                 ..''`',:;;><}]!;;l~-JOq@$$$$$$$$$$x?+!:,`''        .      .                                           . . \"<` . :.`,  '#$,   `  ''           .'             .  ",
        "                             ..... '''^:::ir<~(\\z$8Q[-+(Z$$$$hq$$$m_-+;^^'..        ``]i~` .                .I^!         .'`,,'`\"   '.\"  '  ::\\)LZ\\)?i.`pU}., Y  .^  '' '  ''\"^'             .  ",
        "                                 ...^,l,\"^\"\"\";~+{X$$$$$$pw0u/}?]]([1f[!<\".'!\"`.\"^'^ .       ^r{                    .    `:;i]/}//{+':       )\\cvqLz|0\\  :`\"           .  ...            \";'`.   ",
        "           :                       .`,,\"\"'''^\"l?+-{v#$$$$$$$pU1-~+iI>i;!?]~<_<;:, .             . .               \">    1cla$$J|+`          `.\"- ';                      .               I.`^'''",
        "  ' '             `     ; !          .'.`^^\"\"^\"~<i><<~-|rYn)(-][_<I;\"\"\":\"^^''\"`'       '   '     '.     ` '  '                                                                     \";;!II\",`;   ",
        "   .' :     .     ^ .  `  ` I.          .'\";\"``>!!!Iliii!!ll!!i<><i:\"\"^`'^,`'!:^;`. :      cO: '.. .                    .      . '                           .                     _<I \", <Ct   ",
        ".  !~_> ^   rQU>{]ct'  \"  ;''.            .`,~i:II\",:;;lll;;,^',''`.'``^.'^,>(}l\".    .' .   ,                     ,Il^mLi; `   ^.                           'i,\"    ..      '^\",  \" \"^, fQz    ",
        "-,. +<; +{]Yi~+!c):v]_f$+i\"\"-    \" .       '''`.'\";;:\"\",,\"\"`__|r][X?^>   .''`I,`..  . ,  .                       . ,\"   ' .,.                   ' `^'  . ' '.`jdnI'   f\".    ` '. I;\"\"` [tl     ",
        " }^< ]#Y)/j[ t/(!({tv' Oh $(. '. 'l';;;`,...'`.f,```,Il`,^`++[\"...-(tI       ..,'''`~l$x\"!..              `.         ` `^    ...`'\"'''' II/^^.'            ''IQvx!.          \",\" ,I,^;:'`       ",
        "  ::/QIIc\\^^\"\"'`.;r;z>_}[tnd<...\"`.. ,    .. '\"iO`\",' .  :<++,`:i:_?||}|/- \"'.. .\",.<^I\" \" .   ':!?x '   .x:''^1|mt1rI\"   .^`''`^,,^\"^'.;~\"`..'     ` `` .'`'                '`.  .             ",
        "`,. l^)v){li''\",,..+>i?[d0 do]^I\"'' ;        ...`'^     'iI   \"^>+(!.\"\"_>?  '.'^,\"\"         .  ;'~\".   . \"Q/\".         ``'\"\"'.^I;I<IIl^`:;:I`.l;l!Q,Lc))I'                     ..  :|]  .  . .  ",
        "   `.`  ```\"`\"\"i;l+\"\"i;!nBmpta\"~l^.^^     .'.. ..'.<_l:'        '\"'..   .I``I_>!.      .  .                  `' ^'!!!\"^^`^>>IIl!<+_+_?,+I]l>^:>;`;l                   .      ,:>,^/U_..,. ...   ",
        " .;<;.,.' :\"!!,,: ';/[_JU(/\\]m`   ^` . >    .`',\"'^^+<.            ..   ^+}~;-~,i^^:.I:~, `,ll;(!f>:.~>'l '            ,\"\",i<:<))1\\/(j~<+~!I!;`. '                      ..'`I:;l\":`;'\":`''.     ",
        "i;'..^\"``.\"\"I .^. :l)_<l[Jbpmi':{{; i'   .''.            . .   .'     '.   '''I,^I!!I]?><<{{*\\rYI}'.            '   ..`'^Ii_]]frYw$$BWU<0Oc_l:I\"`,''..            .    .  , `.\"..:\"^^,` .^`     ",
        "^.\"`^`''``I^,''^.`\",lIli_|/v%({}!^,:,`^^'.'.`'''.'...     .|...~]'.   .`'^i!;^\",;~-1[?>;I~<i!l..  ...          .\"\";^\".^^^\"\"_fX0h$$$$$$$)x?[{+>I\". . . ..        .''  .\"`'.'.``:i!,'^            ",
        "!:;I;;;,i\"\"\":^`'.\";I;_l\"v~]IY}ti[/>\":^^^^^Z'^^``''``'''''.;`.'.<..''){'. .^``.'^^:!<]_l..';il>~^^`'.'.\"`.. .      . .```\"Il{!lvzLYn\\]lI;`^!+<<+I;!l,' ..         .         ...^^. `^  `         ",
        "[~':,I+llilIllI \",;I;IIi;\":!~:l]>!I:::;:,^!I^^\"^\"^```^i,``]\">1?>t,``i''`;...'',!_+l+>i:\"`.   .:~i+_!\"':;,:\".      . '`I;;l.'^'^[+~-i</L/,:_k[i-\"\"I`^','^`\"...'.`'^.   '.     `  '    If       .'",
        "`I]<}\"l`\"_<<+i:li:>~;>I:;;:,,:;:i>>>>l>!I::,:,:\"\"\",b,\"I[^\"~?I]\\I-1?:>`_~^``^\";l;Il\";lI^\";`.....<lI;;'.''``\"^`....   ..^I,~<(1l`\"`''''. .....  '`^><:\"^`:;<lIi>I:,!I`  \"il'^'.' '    +$u      '`^",
        "::\":>~?wx-i_-?_??{[__~[-~ilIIIl!li-,<?~!ll;:II;II;:i,:;Yi;:q~r}]C}l--|):lII!_)\\fJ{{(t)]_l:\"^``\"l1l::\".'`^...'''``````:\"'         .. .   '. ..'`,ilIl;>:I!!\"` `.I:,!li<!!:,,\"^`.    'dY        ``",
        ";l+,>l\\uU/\\]1`~[[!-+\\{<]]_i<i>!!<~-++~???<+>ii;!i!l!)!!{((iuxL}Yzrz_U>t}O$$$$$$$$$$$$$$@\\<I,\"\"^\",;lin\".`''``...'\"lI;>u'`''....\"`>I__]`0~)z`i`,;:_)hMYv+I`  .   .\":;'^` \"^``''...          ''..`'",
        "{1))_){vwt\\--^1;{(?\\)ffz/Y\\tv/)1_~>_+-?-?}}]-~<;>~++/]>/_]\\rvJmO\\vm)qY$$$$$$$$$$$$$$$$$$0(-~<>l}I,:i[!,:II-],'.`..',\"``!:\"{\"``z,(;<l, .     .`;lLO$OY)l....^'``        '''.'..  .      .II:I;:,\"",
        "`i\\z[</\\()[[<{);l+f++~}>_[_tzLc(}Y/?[}--?-[<>+?+?+]~[t{_n++?0k%$$Qd#$$$$$$$$$$$$$$$$$$$$$#$$$B$$X|){l!<)r}???!++'`.'.``]|l1\"`.   ..'''',.'..^\"^ !.\" '';.]}-i\"`'           '''`''''''.'.',I!I,\"^^",
        "+LXrUxfwL/|)1fbU_{<ll:-i+t\\j{-z|uUY\\)t\\1?1|[{)?+_~-[?+1\\[z}]}Y8$$$$$$$$$$$$$$$$$$$$$$$$$$$$M$$$h$$$$(];!!liIl>Il}!\"\"'';`,^^,;\"\";;:I:,;\";'`,!,\"l'`    .. ',\"^' 1      .....'`^\",\"^`\"\",,,:I;;\"\",,\"",
        "CLLdv' .l|X?{]}jr]!?+i><i:il-fn<rw\\%{fnYv((1-{?)})?}/uXx}/rzvjL$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$c)/<i``'.\":+iI^-~:-!??!<lIi_;:,,:,:,,\",'...         \"ll\"\"/b\"`'''`'''`\":\"Il:;I:,:l!!il;,,::,,",
        "X|mQ' ;;+I+]wwo&pv{/Oti>}-\\f!])n|xjr??{CZr/tz|vf1v1_-<frX|-|vhb$$$$$$$$$$$$$$$$$$$$$$$$$$Z$$$$$$$$$@&8L?;\",\":u;>++~rlI:\"i+[[_!+_l!l!,^`. ``;' : .  .  .,`' :JqU`Il;^\"\"\",:Il!<>!\",Ii>iIllII:,:I!l",
        "jnw/rii.+umQZLpdwv]trd$$k[[`~n)k<|nWCff|+q}[Xjuj)L}kZjwjQ/c11j$$hqW$$$$$$$$$$$$oCu?nC$$$$$$$$$$$$$$$$$r_~iI;<::l_1O)il:::>[[}{{}?-+i,^,````\"I,`..'^..;`... vpol;l!l!!lIII!<+_-~]+iI;;;;;::I!i!II",
        "/J)v> +}t_;iIi_cU(//ll|m%Y}^_+<11,^/-)~/-[{\\?~:(~!}>jtu[vQ/n|$8fU$$$$$$%$$$$$$$$B$O\\irMa$$$$$$$$$$$$$$*x)?[r}~i-u\\}~-?|f-~>>+_~--~_?-+?<II!+!I;\"^;l`\"^'```}$$~^:'\";;l>+_><~++>I\";!+}|1]?-_~l:III",
        "{].)L^Cl>x0\\+i-)0cnq%k]-\\d!ll^?\\}!|v1\"^;\"+>!:;\",,^,;\"l)?v-bt1|)1$$wkcQ$$$WM$*mxWfhk\"}jfYLdb$$$$$$$$$$$$oXYO/)rnru(\\i>}fi>~<~?-<I,,:;ll!<-_<:^\"I>i><!>!;\",>}i`\":\"`:,:;;l!i>i!I'}C#$$bx)))||||)],^",
        "j,. iQnfavL;_:!_>??r/LLZaX<+\\jZLjz)>0Ljd[l!i:I\"^II!i^(,I{}cm))/?zv/]]$$0[*$$z{j~{<]!n+]$JzB$$$$$$$$$$$$$$8kUcfUOfj/\\}<~/!!!>~~i;,\"^\",,,I:I+-<!i~~<~~?--___<llI;;,,,,:;l;I;:\"+a$$$p1_?)\\/t\\|)}}]^",
        "Y!'.cXUZ! ,]/]_+<Y0t(j]I!fw$BQJ0LM()?1(]0fCq]?]~]+?> ?<+!~-mb[1{,,;}O$\\nx$$0~^^I[..`\"{$$$Z8$$$$$$$$$$$$$$@%$$$$OQf~-{Qr}~>~+]-+<>iI;I;,I!>~_???-_-]_]~~_!!I,,;;:;::;\"\";,,\"^/%%%ov~!_lI!;Ii_][?~'",
        "z[,'U}tlat]}:;,cI}x|{nfU)mJ1ln{|Wm@j[lpz!l:;#i|\"I\"I\";+}_]~!:],!l>t/fl\\^I}<a:r?c|- 't+L$$&$b$$$$$$$$$$$$$$$$$bt_<+}jYQc1?_]}?(((}!?-?--_]]????--?_-<~}-]?>]?]]>;;:_!,:\"^\",\"c%*Mc:'!:::_!\",^'  \"I,",
        "f[:+-1?IxZwbL){c++)f)}'kmXwI,i')$*$1[jLjZ#?l$>;,.:>.\"i!+c!i<v',|]!><+,>~{ii,I:}Yi.f_-)/M$$J$$$8b$$$$$$$$$&Cf1fXn/|t}]!_]]{1_{]?]]]1{-][]]??]---++]~+>i-~?[~]\\),;t?+-i,:,:!&M8Y`^^:\":`'`'`\"``':.\"",
        ",fI-+t(Uwp0j([^'~/mLO^'Jdub{\";Iz$a$w[\\<?-bkUd!,~~>i\"~;lJm\\Xa$pZkc,]1(;I_>[-:`I{{^,}}}_\\rxu$$$$Qxf*$$UCm$$&wYOZ]__]|r1\\1_<-+?1)1}}---~+_~_-~>_<~?_?><;l;:;lI<[_]1\\1+->II<:IbBp:,,\"+^\"\":^<`:`^,i`^",
        ".~1~1{j}:`:...'``,<k#`Ifhnk)`l`)hJcX0k0qbqYZu?I!l,\\1<~-qO\\-tBcL0[0{$_Ovj>(l>^<`t.iII_i[{>-nZpjf/($$X_1xz\\vL1jf_+>!~\"{t]t])t\\|{}~}((|nfr\\(t1<[_]]{<<\",,:l^,Ii~}?i\\I;!!i<+j;<#c\"!I,[^I;:`>\"l\"\":\"`^",
        "}:+/>})t>' ^|i^\"\"!>i+-+ OQ)<;^`i]vn-[)trd$$8XX()n$wudxff{i;+-]^wb{^O[zrzkl>iI,-'\"ll^<+-lI+l<~>ii][U_l;Il_nb{!)\\f{i>++i;j/fZ/cQ0OCvjc{?~l!-t)][}-__i?{><<l^_il}1]_!+->lI!li!!|_I;,]\">>><>>;,IC\\c\\",
        "':'il,( ;; .'!.^`''.`WC )~iv\"<-uOUu^v|[0U$$$$ur-:\"?>C^ii}])C<Q?$c!tpCt\",$1+,!:!'<(`i\">!l!\"!l\">;:l<?{[i}<>{jJn]>>0x<f|f[}-\\tuJYUuUqx000Qxr)\\u\\\\f|]}[}]+?[-.+<!}QX!<1~[tfnj?>>!>!;>c>||x{?,[hbhpUt",
        " .......;[v:'^ ^.`'`'\\|^.'^~!--+::<|(0C(up$$$Jrj/([{r+`^~ `u.\"!_<]: ]Zt(O\"-')u>{-tI)|[~\"\"`I,!I_+^,li;;:^\":^^:>~;l_:}?/u~1v[l;)<oO+\\rzr\\\\C[|XCt(tU|(]\\f}[?^+i+f{t>ct{mOXjpLt]~![#$$$$L\\{i!{_}>.  ",
        "' '.'.'.. ^q} .,^'`..\"),l[><?1ChbhM\\_^Y/iv$8$C?/</1/}-i` `Jl.[i[I<^?az+\"+;,x[>,t<v/1_\\CqdXn/u](}<,li?_Il_-{(~l;}\"1:,i}!}(!Zrl>Y|?fYIj|1>|n_~~-1rQZO?~>{fuz_()zv8?}bCk_-)*dctft&k&M*|11?-){\\](zdb",
        ".''`'````' '-.'   \"'.:l`\"_/)`+< +bhz^lY  m$&$] )Cv_/~t:!'|\\'\"^l- '`\"]'\\-~t}~+`,~~,I+|;{+c/X(q1Zav-\",^<?{}\"+i1j?/I]]_<!](!.::+;-_l}'_<zn{~xx-,I|>[x)]v)l`<? x/n8px&$k&Xk$$#koWMdC{?(nYovCzt/(|_!;",
        " . ^>?` . :;...'\\Bci'\"`>~; ... ')p$8rqZI~uh%W  <\"~\"`\"J.`-Q;i+<  \"+`!'\"<m_I,:, iI\".>?})ri}j^b]j$lWJI,,ii:\";I~|:]+1)tzx(+_\":,.\".>i<`:;.I~{},[-+[;_}+>f?||nf/`frn%OooQtYLUnnbk*kZ0ahf_<jxjt_tl ' ;\"",
        "^.`'l]>   ,  \".   ,\"''..^^''.^]LY; I}h\\zmw$*!.. _, .;(_r0j?+i  >!.i.   ._  !  <'^`,^\"f,  fiJ/;LYd;,,>>c:f<i\"^^+,`:tf}rq_>`I.\"\". ,,^:j:/>!!IJ]-rt?\\)>I\"!_i~!d]{8/}(YUJ[})8&oYwMhQqhba~^f{}/,`,,>I",
        ":\",`:I)I+        ^ ',`''.'^l+i/{f~JzxmYz0dv` ,l^   .vq-j!!\" \"i;`;vq:  .^'.'` .''; `` \"\"\"IlI!^iLju$ab|)~~-.<(>-  ^\"<`'.u['::\";^^ I!.:\"^> +-~iY//\\f, `:`!!!mbzaxru}~vc/]r}]?]aqJJ*w0qz'>n?|)[;^.,\"",
        "]]^  '\"{,   >~_];\". .:` \"~.)XXn_x0LvzC(/{>,_!]}\\>I^]$cC<i_~i\" '\\~v1?' !\" '.   `?X`^.`'`^ `I}-'|z/t{bJj]}li ^>!i?(?r], >i;`.',,I (,`:.^:l;^l`\"]^:vUM$$$$$w&wLfrn})[\\c_l,.+,!iI~\"'1QwQ^?n+f<--i0hQ",
        "{vl     . >(,^)>\">; .`)!!vJXz{j+<lI++: ^ `' ~<i/fabq$dt_!. ,_+>. .`^' }{!^^   ,^  .\".;il'..!,`.;>\"l}'i~< :' ),'`|;I^~?]+!1(]~>: l~<` .   .I^..-w$$$$*qmjj[)\\1n*0}>Lh?'`+'!?_l+~~ `?a\"!\\+n, _Ucun",
        " ,<^\"         . ;CU\"I''-{?]0hYb%/_(tjf1?(nC0kOwQLx[/-    ;_-I    !`.. .  ^  '_.   '   .  .;,`'`i\".\"I`  \"^iil;'  >:^\"'''..~`', ^ '^I\" ;`^{i_:\".v%$$r-I .qCrMcUX_1:+:x(0\\><++___iI>. (;';>> {u)Xv(",
        "         .`''.^\"wh|[n+~  ;)|p&O$L+;~1\\LLuC?      '.;I!!><;       <    \"` . >[` .;:;   ,> \"'  '.`       _;  ^.?I,!1\"'    <}  .Lz  .`~    ^<-).X$Br:!^I,t*Qdd(tz>`.;~pa_;;l<<<<<<<~'  ^` >\"\\C|{I  ",
        "          .^l+l+QYxbp0vri^'i{haqb-?< .10CzLdt<-~![-+i'        ,,^,\"   . l}>'\",\" ;>?|-^\"\" :\";:.\"-'      .^\"<].|{-[?^]i'  I{{1 .n}<. .}l   '`[!O8X^ . ' ~aqhk\\-<^^;.|a):l>II;:>,I}Xw` '` \".\"^l,  '",
        "  '     \"_?:'`  ,^-/?<<]`^\";!0mjCj{-_`  <]YOwq{ida^ .    ','    ^   'I-)i  ..` .]._!j\".' IlI:`^\"^.: \"I,I ,\" . ~[^.}^   +<'-<  w,^}[I ^<\" ''  :Q, <|l  _kbmbnz?..`_},l>]OI^.'-!!c^!l...'`f`,i  ..",
        "            ',+->I;`   ^`'.`.[CtQxYlj<I^   |kco$$kn/[\\]+:;^\"  ru<-?]<:.   .     \" .I-,\"'  :>)vi;\"       i+i    ,{:l/,- :[+!;c+\"M ..;|xjrXt{)[{ZZM$$Bh{c/hOmo[>}` ,I;>' <tx-.~B0: .^`  ^``.      ",
        "      ^^^`>CvtzCO|    ,I'^\".`>J]!:/rwY>~[~~|xti .,;I)](-~!li,I)/       '`<`      `: !;'  ,:,!{)!+ .   '   .f[\": !Li>O?       \"?J8,   .:~_Q$*mCXm-]LZCrUl,0_?.`I`.;^I . .\"    `! `<\"`  ^^.    .;-",
        "   .   .^``,tvr<      ^;';^ '}/''^\":>-uQcd0*Yv~. '^;`.       ,[      .,        `         : .. ;`  -\" ...^   !t>>^:{c`]ri!l; `'  /*Y?I'  ~UcU(^-bU/[t/uj|:.  .`:-+\".'n|>    .    .^,;'''`\",,:\"`^`",
        "  '                  `:\"`~|  |'  ,.   >i_{   +vJCx1+I`; .  ^'}:\"I,'^ '                   . '   '^        .^   _?!`: ]1|u-^{tUnt;` +J$$hUoJO\\)[tZti:i~ ~)\",[+`l~+,.,  ,^. .:. ...    .           "
    };

    static final String[] CORES = {
        "CCCCCCCCCCggssgggssssVo0o7ccoo7joccoooooooooo77t777777777777777777ooooooooooo7777oooooooooo00oYKF9FF999YY0Y000009FVY9VsssVsVV0Y00YYKYYVVsVsgggggX3iiii33sgggs3ssssssgggggggggsgssssssssggggCCCCC",
        "CCCCCCCCCCCggsVVVgsss0o7occjHcH7jjHjH7joooo7777ua2cccjRRRRRRRj7777777777oo77o7oo7ooooooooooooooYKKFFF9KY0000VVVV9Vsssf9VVV00KKKK9KYYVsssss333iiiiiiiiiy3ssgyiyUyfssgggsgsVsgsVssVsssssggggCCCCCC",
        "CCCCCCCCCCCggsVV0oVsVoo77777ooooooo7cH5Hoooo777cccjRRRRRRRRRRRRRjccc7777oo7ooooooooooo7ooooooooooKFUwF9YVf99K9yFFY9Y00Y0900000YY0VVVssVV33333iGiiUIGGIG3ssssG3F3F3fVVoVs0VVV00VVVsssgggg3gCCCCCC",
        "CCX48CCCCCCCggsssYoVoY0VV0oo7c7777cccHjjo77o77ccc5RRR5RRRRRRRRRRRRccc777ooooooooo77o777oo7ooooooouK9KFKYY99K0000YKKYYYKKKK9f9K9Y00YY9fyGfffVYiUIUIMGiii3sss3ff3VVVVVVV00ooooooooosgggggZZ3ggCCCC",
        "X8LL4CCCCCCCCCggssssVVVVooooo777oo7cj557j77jHHHc5RRRRRRRRRRRRRRRRRRccc777ooooooo7occ7ooooooooooKKF9FF9KYY009ff9Kfff9KKKKFFFFKKKKYKKK99FFKKKYV3iyy3333sgggs33fyf9K0Vo0V0o0ooo7oo0Vgggg31kOsgCCCCC",
        "48L4CCCCCCCCCCCCCgOO33VVV0ooooooooooo7jjH5jccj55555RRRRRRRRR5555RRR5ccc7777ooooooo77oooooooooooYuwFFwFFKKKFGyGFKGG9KK999f9ffff99KYYYKKFKF9Vsssggsssssssss3333wU9KoY0ooooo0o0oooVssK9ikkOgCCCCCCC",
        "44XCCCCCCCCCCggCCgOnn+fV0ooooooooooo77c777ccccjH555R5RRRRRRRRRRRRRRRcccc777oooooo7cooooooo7o7YoYYYY0oKK00VVVVVVYff9yiiGIwUIGyGffYV00YYK9KVsss333yyyyyy3iiiiyfGifYo0ooooo0ggg0ooV0o0sggCCCCCCCgsC",
        "gCCCCCCCCCCCCggCgg3Enzn90oooooooooooooo777777777cjccjj5RRRRRRRRRRRRRjjccc77oooooooooo7YYYoouu7up00000VVVVVVVVVVV9fyUUGMGwGyy999VVVssVYY33fyfiiiiiiiUiiiiiiiiyfff9YYoooVVssggg0ooVV0gCCCCCCCCsos0",
        "gggggCCCCCCCCCCCCgggss3fV0ooooooooooo7o7777ccjjcccccj555RRRRRRRRRRR5jjcc7777oooooYoYYK9K9KYYYKYY0090000Y0V00YKKY9KK999ff99fff9999999YY9yyyfiGiiiiiiiiiiiMMiiffy9K77oYoooVssgg0oo0VsggCCCCgCCVooo",
        "ggggggggCCCCCC3gCCCgggsssV0ooooooooooo7777cHcjjH5RR5jjjH5RRRRRRRRRRjjjc777oooooooooYtFUGGF99999KY990V00VVVVVyFFG99KYY9K9fyyyiiiiiyffffyffyf9iiUUIIUUUGiiMMUiGFwf9K7uYu7o7oooo77o0sgCCCCsoogsVoVg",
        "ggg3gggggggggggggggggssssVV00ooooooo77c777777cjjj5RRRRRRRRR5HjjjjjjjHjcc7ooc77o7oo70uKYY0YKKFMwYYY00000K000099YYYY9fffffyGGGUUUUUUGfF9KKK999UUIIwwwUwUyiiiiyff3333YYsKK3oooo0ooVsggggggo7c77oosV",
        "gs33sgs9ggsGsggOyf3s3s333VYYYYYYYoooo7777oo777cjjjj5RRRRRRRRR5jjcccccc7cjjcccc777ooYYKKK9YKKKKYYK9KKKY0000KYYKYYYKGGff9fUIGwMMwUUF9KYY0VYKKKiiiUiiFiiyf3333333333ssssssVYKsVVsssggggsssVoc777777",
        "gsysyfyysssgsyO333y333ffFfPKKKYYYYoooooo7777777jcccjjjjH555jjjjjjccc777777ooo7oooYYYYYKFKYYFff9YKY0000KYFK9KKfKYY00VYYYYK9fyyfffKKYYYYYYYK9YY999fff3333ss333333333ss3sgsgssVVVsssss77cccc77udYoo",
        "ssyyOOGyy333iOOOyOOOOyyyyyFfF9KKKYYYooooo777777cccccccccccccccccccc77777o77ooc7o7oKYFKKYYYKwwGKYYYK9Y0000V0YKY00YYKKK99fyff99KK9ffK9Y0Y0K999VVVVVVV33VVV3f33yiiyiy33ss3sgsVYYY00YVojcco77KdkTY0s",
        "O3yGGGGyOyyOS66/QDk+OOOyOOyyyyf9KKKYYYYYooo77cc7cc777ccccccc7777777o7777oo77cjj77oYYK999KKKKKFYY000VVVVVVVY9YV99fffGGGywIGG9FKKKFFKYYYKYYYYK99KK9K9KKYY9KffffiGiiyyy3yyf9VVsYo777oo7o777KT669YYY",
        "DZOyG1ZO/DDL///8LSZLQ/Sk11OO1yffff99KKKYYYYY777777ucc777c777j2er2jrj7coYoYooo77oYYKK9fFf99KKKYYY0000000009K99KKKK99FF99FyffbKYYK99fff9ffffyffffKf9FFF9YFKFfFfiIwIGyf9fwifVVVooooooc7777KTT19Y0sg",
        "O+O1O16nS+SQ4SSQ/SQSL4EL6OkTOyyyffPKbbbKuKKYK77xb7777cc777722j7oY72erpYoYoooYoo7ooouvGwIFd9KYYYYKKKKKK9fKfyyf9KK99ffyyfff9K99fyyyyyfyfyyGGIyyf9KYYYYKYYKKKFFFGMMwGF9999FYVVYV777o7c77u777YVssggg",
        "ffyO+LZZnS444444E8S8L//QQS6kGyyyyyffKtKKKKKYYY7Pxu7u7oYoou222u7upu22eeeee2YuYYooo7uKPFFF9FKKYKKfGGUIffYKKfIGyfyUUIUUIGyffffyyyyyyyyyyyyyFGGyffyfffyfyfyyffFFf9ff99K9VVVVVVVV0oooooooYYYYYsssssss",
        "fyyyZE+LSQ8/4448EEE///QQn6E6kTy1yyyfdfKKKKYYYYYY7o7YYYYYYppYoYuup2epKuu222YYYYYo777YK9KKKYYYKKKFfPFFKYYY9yMIyf9f9999999ffyyyyyy1111111yy11y1yfGGGGIiIIUUGFfffKKKKKKY0000000000ooooYdTTKYYVYYYY00",
        "YK9yyOOEEEEEEEZZZZ/E4888n666+xO11yfy99K9KKKKKYYYYoKPvtbYYYYYYYYYYuKKKYYYKb77u2ppoooYYKKKKKKKKK999f9999KK9K999ff9ffGGGffyyy111y11111111y11UG1yyGGfGGfFf99KKYYYKYYKYYYoouoo000o77c7uxxPuouKYYYYYYY",
        "YKbdZyZyy9ZOZZOyOEEZSD/LnSSSD6Oyf9ffK9KPKKKKYYY77Y7tvdKY0000Y00000YKKYYYK2e2u2pup777YttPtK9FGGGUGIGF9GG9GKfKY9KYKKKKK99yyyy1111UUUUUUUG1111111yyfyfff9KK9KKYYY00YYKY00oooooo777c7u7u7uuKYYYYYYYY",
        "PdYK9OOyyYffZ9K9OOyZS11ZQnn661OyBvd9dff9KoYKYYY000000000000000000000YYKYYYYYYYuuuupp722pppaPwIwwFUF9YKKY0YYYYKKKf999ffffy11111kzIIwMwIIGIII11y1yyyfff999KKYYY0Y00YYY000ooo70oo77YuuuuuKKYuKYYYY0",
        "fKttttKKt9dtd9K9OfyO1td1D++6kTTT1yydd9ttY0K0000Yo0000000000N000hN000000YYKppuYYuuppj2pp7722ccpYYYYYYYYYYY0YYYY99fyyfyffyyyy1UIIIwMRRRMMUIUUUG1Gyfffff9999KKKKYYYooYY007ooooooouppuKuYV33YYYYYVVV",
        "ddttttttPttttttyyttttvdtk1T1kTxdvxdtttbootxY00000000000000h0000h0000NN0000YYY0YYYu7p2p700Yupupp77YYYYYYo0Y0YYYKKKK9KfffyyddTGGIIMwwIU1iiyyGGGGGGyGGyffff9KKKKYYYooYYY0oooooooouuKKtt9fO3333YYYYY",
        "T1O1ydvttddttttOttttttddyfddvttvPPtbu77ooobt0ooooo0000hh00NhhNNhNh00h00070000007pphp77hoY00YYKb2ppp7YY7777oYYYYYYK9K9fddddffyyyUGGGGGUIUyyUMUGGffGfyfyfff99KKKK7o7oKKY7uYYYYYuYYKK9ffZ+y333VYYY7",
        "EZD/DZZEOvdvvPddPtPPtbbbbbbbuubuppppp7p777oooooooooAhhhN00hNhNNhhNNhh0hh0000hhhhhhhhhh00Y000YYKbu777o000ooooYYYYYYYYKK9ddvdUUdfyyyfyfffffffff9fffGGdff9dtPbb2puu7puuKY7cc777YKKKKK9f1z6f333VY777",
        "ZEEZZDD66111vvGvvvBPPPBaabbbbbbbbppup2puu77o777u7oohhhhWhhhAhNNNWNhhhNNhhhhhhNNNWNNNNNNhhh0YYYKuN7777000Y000YYYKK7YYtttKKKKKK9K999999999ff9ffffyGGGGddttPPbKK7YuuupppccpuuuuuuKKKK9yzzy99VVYoo77",
        "ZZDZZZ+66+TTTOGTT1TdxvdvPPbbbPbbaa22ppp22ppp7uuuu77hN7hNNNhWWWNAWWqhWhNNWAAWWllAAAAAlllWNhhY0YYY07u7qooooYYYYYYKuuuuPwKYKKKKK999ddvGUfwGUIfGfdddGUwwIxGdf9K9KKKKuuu777Yu7uuuYYKKKKK9KKKKYY77Yo7o",
        "DD+TD+Tx5x+11i+Z++1TTTTxxxxxxBBBaabaa2222222pppuppppqppqNNNqWAAWNWANAWWAAAWAllAAWWAWAllAWNNhhhhNh0opN777uu2abKKKYKYuuuuPt9v9t9IdBdPd9KKKKKKK99ddwwMwwUd99999KttKKKKKKKKYYKKKKYYKYKKKYKKYucucc777",
        "E/S6Q/T+TTDDDU+ZZ1T111+ZDDD+6kkTvBBaBaaaaaaba222222p2q2pHppNqAAAAWAAAAAAWWAllWWAWAAAAAllAWWWAqAqqNNNhup2q22aabaaKtKKKtuPBPBttKKKKKKKKKK9KKKK9tt9dfyfffF9PvvdttKKKKKKKYYYYYYYKuYYKKKKYKYYuccc7777",
        "/LLSLLS6nSSSQS6kD+DZZZD//S+SDDn+nkxTTxxBPBvBaaaaaaaaaaej2H2ppqAAlllllAAlWWAAWWAWJWWWWWAllWWWWWWqAAlqNN77ubbbbbbbabttKKbutbubbttttbtbbtttKttPttP999999999fd999fT9KKKKKYYYYYYY7uuuuYuuuuuuuuu77777",
        "L66LL444/SLQQQDkkDZDDZZ//EZ/DSn/SnSk++kkkTTTvvvBvvvvTxBBaeerqqqAlllllllllWWWAAlWAWAAWJJAAWWWAAWWWllqqNqpuKKKKtbabbtppbabaabbbbbabuuuuuuuubt999f999999KK99dd9fTkfKKKKKKKYYuuuupuuuuuuppppp777uu77",
        "LSLLEEZZ/Z/QLL666LQ+k+ZGQ/++ZDQnSnSSDD+kk6++k+k+TkT111TxxBamrHHAAAAAllllAWWJWAAJWWAAAWWJJWJJAlWWllAqHHqpuuuKuHbbaaaqbbttb2ee2baabbpbuutKK99d99F999KKKK9d99fdkkktupuuuuuuuuupp2putbpppuppuu77uupp",
        "SLLSS/ZE/LLLLLnL6nDSS6kkxDDE/nQn/Sn66+++DkDD6+66+6DkkkkTxxxaaeAAHrHAWWWAlAWWJJJWWJhJJWJJJJJWJWWWAAAllqqpppuup7ub2eHebbbbb222eeee222puubKtttbbttKKttKKt99K9fkkktuppppppuupp22222aPbbbbbuuuuupppuu",
        "SLQzZE/QSQ8888QL6+++11+66k+ZDD/DSZESD+D+D+++DDZS//D/S+6D6kxBmHqerqAWJJJAAWWJJJJJJWANhJJJJJJWJJAAWAlAlHqq2p2qppp2qNNp22eq22pp222222222222bup2bbbuubbubuKtttvkxPuuKuuupp22p22222btdPPvBvvvvvvPbpuu",
        "QQ4SzEL88LLS88QQn66wmmvDS6ZZZED+DZ+6+OOZZ11ZZZEEEEZZEZ+D6DkxBeNaqqrreqAAWWWJJJNWJHHhNJJJJJJJJWJWAllll5AHqqHq2qqqqNqpppqpp2p222pbubbbbbbp22puuuuppp2bppuuubBPuuuuuuuuuuppp22bb9vzzzzznSSSS++++1tu",
        "S444/LLSLLnZ84888QD6Tk6kx6/DSS6LSLS/Ln+kD11ZZZEEZZZZE+ZZDD6xTvBaqmmaaAAreHAAWNNhjcchqhhJJJJJJJJAllAllllHHHHqqqqqqqqqpppjpppp22bbuubbbbuuuup2pppppp22222222pppuuuuuuuuupbbbbtGzzzznQ/DSSSSSSSQDDy",
        "L84ELLLL/4EQSQ888LnSSSQ88+LLLLLk6x+SQQSQn+6kDDDDDDD1ED/DZDDkxTTv9KtBrWeBBAAratfdv000t2WWWWJJWWAAllAAllHHHHHHHHHHHqpp2rq2ppp22222ppbbbbbbpppp222222222222bbbbbbuubbbbubttttFUzzzzzGPabtPddd1DQQ/E",
        "LQ44LQS/6SQQ884n8QLSQLSLQLLQ/LQSLLnSQ8Ln/ZZZ61+OZOZOZD+1D11O1y1ddxxxtNKtvaqtxTkTv0KBaqWJqJqWWqqAWllHHlll5HHHrqppp2eHHHe22222eeeep2222222222222222222aaPPPvPPPPbbbPPtttttt9zzzzzdtdtbbvbtbtKK9yZE",
        "SQ8/QQD8LLLLLQQL//SSSQ4LLLL8484QnnnQQSnSnnDZLZZZEZZEZZZD6Z11xyyTT11ddddvvddddy+ku0BaNNNrAqrAAqrrqWAHrrrHlrre2errmmmaabaeeee2eeeaeeee222222222222222P1dvdTv1TxTbbxvPvPbbbtdzzzz9ttttttK9KtttKKtKy",
        "8S8//SQLLLLSQQ448Snnn44LLLLQ488LnnnnQS/QQnnnnZE////E/ZZnzSnkwx666O1vTyd11TvdfdTa0KBBBaeeemrAHHreerArrrrHHrrrrraaaaaBBBBabaaaBaaBBaaaaaaa222a22aa22dPddyddd11T11TxvPPbbbabtzzzdtttvtttttd9dtttdtt",
        "4/Q/QQSQ84844444448nn48SLLLQ484QnLLLLLLnznnnnQZ/8ESS//DLLSQ+knnLD6+6Dkkk1Tddfdtq0bbbPtBBupNrremmmqHmaaeqemmBBBvvddv9vTvxvvxxvvvvvBvBBxxxBBabaaaaBddyyddPfddPPTvdBbbbb2bPBbPzktbbtvtttt9d9df9df99",
        "Q8/S8QQS8444S8444888/Q/4LLQ/8448QLLQQQSSzzIIznSQLLnnnLSSQ88/DQE66DE6D66kx111yd20KtttvvvtbPbbPPubpaBPddddvBmabBBBvtPv11OTTTkTkkxkkkTkTT1111TvPBaaaPPPePaabuabbTBPabaaPbbPPPbPxvtbtvtdddddddddmTxT",
        "484888Q48Z4448iE44444LL4Q88L488LLLLELSQnnkwwwnnQ84Q/LE88QQQk/LQ6n/S66+OO6T1O1dpydB9dyddddttttPtttvvvvdT11TkkkT11kk1TTT1+D++666666k6kkkkkkTTxTTxBvvvaaaaaaK22bBBBbPBPvxxxxvPPPPPtPxdTTxTvtTxkkkkT",
        "444444448QL844ii44444SQ444488QQ888/SSnnQnzzIwznSSSQQS/44/4Ek44///DEED6+S6O1yTm1TTxyTTT1yyfdtddvv9ttddtt99dfyy11O111T1T6DD6DZZS/66D+666++6D+kk++TkTTTTTTTvyPPvxvxPkT+6n6kkkxvPPvkkzzk6SQ11Q/QZf99",
        "44444444444LQ4i4EE4444Q48Q88QQLLnnnS/ELS/nzzzzQS/SQSQQ8444kZ4Q/QZ/4Qxk/EDZZ6Tdy+1kT+1+kkk66TkTTTddddvv1dd1+T11Z+O+OO1DZDSZ66Z/6SDS6ZS+DZ+6DDDD+6666DDZ++661++k6kDDnnn//+Ik6TTU6n66kTT+D/QQSD+k66",
        "444444444444Q4EiiE44448448SQ4/84/LnLEZnEEnnzzDEQLL/S/S884++44EZ/E44EQES//SDDvEO11ZZ/+ZQ/LSn+nD6kk1yyy1vT+y1Z+6D+ZDDD/ZDS/EZZ/Z///QE//L6D/66DZZ+ZD6+D6SZODDE6+6nLLLnnnnIzznnnnnnnQQSLL6nLLSSSS/88",
        "44448QEEE4E84444SnL8444888444444QnnnSLnZ/LnnzOO/E/4446EEDk8///4EE/4/EE/6/ZEOFi1yOE//QSS8QS4nQSzZzk1yO111OZ11UZDD+D+nSS//EEE4EEZZ/E884Z/QQEDDDDZD+DZ+D++6++E+6nLLnnLSLLnnnznnnnnnnS//SLSS/S84EEZE",
        "44448Q/4EEZ4iF4444444444444444QLL848QnSLLnnn1iOODE4EZ+D6kkD/ZOE//E/EEEEE/OOPFiDEEEZ44SE44S8nS8nnnZZO11kOU11Oyy1ZOZSSQS6//EZ4EEEEZE4ESES/8886DD6+D++ZZZZD1116DDLSQSLLLQQSnnnnnnnnnnnn/4SQQS8EOOZ8",
        "444488S8PFXXiE4EE44444444448/8SQS/nLSnLLLn6EEZZOOOOOxxD+1ZEEOZZOZkxZEE4EEEOFiOEE8EE4444EZ/88E8nSnnnz++DDDOD+ZDOOOZ/EOEnDOZZEZEEE1ZEZEO14D///n++++ZEEZEZZZ6666LSLQ/LLSQSQQQQLnnnnnnnL4/LQSQQZEEZE",
        "QQ44444QGiX48//Q84444444484QLLL/LLnLLLSSQ/EDZDQS/ZODxkkDZDD1yFO+1k+DOE1OEEFFiEE/zEE4444EiE8QQ4SnSSQznnQDZZOO/ZZD+DSDZO/ZZOOEZO1E+OyOOOZZZOZOODOixnLLnLnLLLnL+SLQQQSLQ844/4888844Qnnn4QL/S8/Q/L6L",
        "DL8E4444i4/Q44Q8488444Q88LLLLQS88888/8EEEEEEG1ZSS6kkww+DZOOyd11yOEEOOO+DZZuXFy44EEEEEZZZEEE/8EO8/EZDE1DDOZEEQZEESZZE/DD//++D/Z1iZD1OOOOOyOZOOOD6nnnnnLLSSQQSSzLLQ8nnQ44848Q/8///44Qn48S/L84/LLLL",
        "EZ/444XXCCX4E4448LL4844QQQQLnLnzS8QSSSQQSLLL6666kkT+GOEEyG1DZEffy1fFF3yOOFFiF1OyE4EEOOOOEOZZEOE/EEEZEOOEEZZ/8EOE/ZOEEOOEEDOOEEOiyOZOOdyO+ZDZZOLLnz6DZOOLLSLnnLQQ488LSnS888888888/44S848884QLQLLS",
        "CCXXXX4444444444nnSQL/8448QSzzzzz888QSLLLLQEEEEEEEEZFGZZ11OEEXiOF1FFFgbuKui1+OyyOZZOOOZZEZEOEEEEEOEEEOO/ZOEEEQZZZDZOOOOy/UyyOk6iiOO/OOOOO11+OLLLniZOZZ+LLLnSSn84488zn88888888888844444484SLSQ844",
        "yXXXi444X444888/LnLk6zLS8448QnzznQQ8E4QLLLLLS///ZDDD1OOOOOOEEXFFyFc99sfyG+ZOZZOEZ/DSDEEEOZEZZEZDEOOOOOEEEO/DESDDDDEDZOOyF+D+EO6+/OEEDZOOOOO+1LLLEOOOEO/nnnnS//4484SnQ4888888848QLL44444444484444",
        "XOFF4444E/Q8444444QSQ//Q44488nnSnSQQ84OE/QLLL6+GwxiiiOOFifFyyFFyEFFfO8/SGiiEEOEEDE/ZSZEEiZZZZEEEEEZOOZEZEEEEEE/DEEQEEEED1OD/OE6iEDDZEE/EOEEEEZLEE1UZEE/nnnnnnQ4448Q488QL8444QZ/LE8844444S4484444",
        "CoFXX4444XX444/Q888E444444444QnSnLL8S88E4EESLLkxkx6+TBPPGGiiiOwx//DQ/EEiiEEEOOiOOOOZDZZEFEZZ+nZZEEEEOEEEZ//OEOEEQZZ+ZDEZDDZZLDiwEEE8SnSnnSUUQQLLLLnLLQzSnnnnQ8Q44488844/SLQ4DzzZEE44444444444X44",
        "KFXXi44444/nnSznnS4X4448444448nQ88SSzn//Q/1+6+/EEZZZUUT111Z1ZGUTOEEEEE4i4/EOEOOyKOiiZZOO7ZZZZD+ZDOEEEEEEEEEkUZZEZk1ZkDEEEEEEEEDkIZE4EEZ/Dkw6LLLLQQLLLSL84n/Q448448484444444444/iE/444444E444448Q",
        "XXiF3XX44444Snz/EEEXX44848444QS444488QLLLI66LL/OEEEZEEiEOyyOXFUFEOO444EEXXXXXXXF933Offy3FOOOOOZOOODOOOEOOOOOGU11EZ+6EDL//ZZOEEEEzInQZEEE/L66SEDLLSQSSLSS8444448Q/444LQ84444444444448444444484444",
        "CFFXCCCXCXXXEXXXXEXXX44448S44S44484444///Q4EE/nxx6D/ZEGOEEEOE+GO8444EiFXXOOOiiOyyfyy3yyf7fFFyyyOOOOyyOffyyOOEiU1ZEZOD++zDED+zn+ZEE/zzzz6LLLSSQSLS888848Q48Q/488/44444444448444444444444444444EEE"
    };

    static final int[] PALETA = {
        0x5E3D8C, 0xB31D46, 0xA363C0, 0x632054, 0x920105, 0xDDC7FD, 0xFB183E, 0x77589A,
        0xAC020B, 0x8D3779, 0x7C93FF, 0xDC4191, 0x0D071A, 0xC41030, 0x910820, 0x954562,
        0xAD394E, 0xAA92F9, 0xF95C56, 0x4761FD, 0x88408C, 0xFD0724, 0xFEB289, 0x6855D4,
        0x911239, 0xB64584, 0xCC0517, 0xFEF9FE, 0xE20A22, 0xD72258, 0xD3464D, 0x553270,
        0x667AFF, 0x530A0F, 0x74408D, 0xA60D2B, 0xC254B1, 0xA34FA1, 0x896BAC, 0xA92D6A,
        0xB968D9, 0x8E2E66, 0x29163B, 0x5545AC, 0x912D39, 0x9E83C8, 0xFC2855, 0x96B5FF,
        0xEE5BCB, 0xFD1A29, 0x68508F, 0x8D59B3, 0x8E71F5, 0xC87AFD, 0x3E2250, 0x9E4089,
        0x88519F, 0xC63273, 0xFA7C78, 0xF13973, 0x932453, 0xFE3338, 0xDB193B, 0xB7081E
    };
}