import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
 
// Ana oyun sınıfı - JPanel üzerine oyunu çiziyoruz
public class PINGPONG extends JPanel implements ActionListener, KeyListener {
 
    // ── Ekran boyutları ──────────────────────────────────────────────
    static final int WIDTH  = 800;
    static final int HEIGHT = 500;
 
    // ── Raket özellikleri ────────────────────────────────────────────
    static final int PADDLE_W = 14;
    static final int PADDLE_H = 90;
    static final int PADDLE_SPEED = 6;
 
    // ── Top özellikleri ──────────────────────────────────────────────
    static final int BALL_SIZE = 14;
 
    // ── Oyuncu raketi (sol) ──────────────────────────────────────────
    int playerY;          
    boolean wPressed;     
    boolean sPressed;     
 
    // ── Bot raketi (sağ) ─────────────────────────────────────────────
    int botY;
    // Orta zorluk: bot topu %50 hızda takip eder, biraz hata yapar
    static final double BOT_REACTION = 0.050;
 
    // ── Top durumu ───────────────────────────────────────────────────
    double ballX, ballY;     // topun konumu (double = akıcı hareket)
    double ballDX, ballDY;   // topun hız vektörü (her karede eklenir)
    static final double BALL_SPEED_INITIAL = 7.0;
    static final double BALL_SPEED_MAX     = 12.0;
 
    // ── Skor ─────────────────────────────────────────────────────────
    int playerScore;
    int botScore;
 
    // ── Oyun döngüsü zamanlayıcısı (60 FPS = ~16ms) ──────────────────
    Timer timer;
 
    // ── Renk paleti ──────────────────────────────────────────────────
    Color bgColor     = new Color(0, 0, 0);     
    Color lineColor   = new Color(255, 255, 255);      
    Color playerColor = new Color(255, 255, 255);     
    Color botColor    = new Color(255, 255, 255);    
    Color ballColor   = new Color(255, 255, 255);    
    Color textColor   = new Color(220, 220, 255);   
 
    // ════════════════════════════════════════════════════════════════
    // KURUCU METOD – panel ayarları ve başlangıç değerleri
    // ════════════════════════════════════════════════════════════════
    public PINGPONG() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(bgColor);
        setFocusable(true);       // tuş olaylarını alabilmek için şart
        addKeyListener(this);
 
        resetPositions();         // tüm pozisyonları sıfırla
 
        // 16 ms'de bir actionPerformed() çağrılır → ~60 FPS
        timer = new Timer(16, this);
        timer.start();
    }
 
    // ════════════════════════════════════════════════════════════════
    // POZİSYON SIFIRLAMA – sayı sonrasında her şeyi ortala
    // ════════════════════════════════════════════════════════════════
    void resetPositions() {
        playerY = HEIGHT / 2 - PADDLE_H / 2;
        botY    = HEIGHT / 2 - PADDLE_H / 2;
 
        ballX = WIDTH  / 2.0;
        ballY = HEIGHT / 2.0;
 
        // Topu rastgele bir yöne fırlat
        double angle = (Math.random() * 60 - 30) * Math.PI / 180; // -30 ile +30 derece
        int dir = (Math.random() < 0.5) ? 1 : -1;                 // sola veya sağa
        ballDX = dir * BALL_SPEED_INITIAL * Math.cos(angle);
        ballDY = BALL_SPEED_INITIAL * Math.sin(angle);
    }
 
    // ════════════════════════════════════════════════════════════════
    // OYUN DÖNGÜSÜ – her 16ms'de bir çalışır
    // ════════════════════════════════════════════════════════════════
    @Override
    public void actionPerformed(ActionEvent e) {
        movePlayer();   // 1. oyuncuyu hareket ettir
        moveBot();      // 2. botu hareket ettir
        moveBall();     // 3. topu hareket ettir
        checkScore();   // 4. sayı kontrolü
        repaint();      // 5. ekranı yeniden çiz
    }
 
    // ── Oyuncu hareketi ──────────────────────────────────────────────
    void movePlayer() {
        if (wPressed) playerY -= PADDLE_SPEED;
        if (sPressed) playerY += PADDLE_SPEED;
        playerY = clamp(playerY, 0, HEIGHT - PADDLE_H); // ekran sınırı
    }
 
    // ── Bot hareketi (orta zorluk) ───────────────────────────────────
    // Bot, topun Y merkezine doğru yavaşça yaklaşır.
    // BOT_REACTION ne kadar küçükse bot o kadar yavaş/hatalı tepki verir.
    void moveBot() {
        double botCenter  = botY + PADDLE_H / 2.0;
        double ballCenter = ballY;
        // Hedefe olan mesafenin %6.5'i kadar her karede ilerle
        botY += (int)((ballCenter - botCenter) * BOT_REACTION * 1.8);
        botY = clamp(botY, 0, HEIGHT - PADDLE_H);
    }
 
    // ── Top hareketi ─────────────────────────────────────────────────
    void moveBall() {
        ballX += ballDX;
        ballY += ballDY;
 
        // Üst / alt duvar sekmesi
        if (ballY <= 0) {
            ballY  = 0;
            ballDY = Math.abs(ballDY); // aşağı yönlendir
        }
        if (ballY + BALL_SIZE >= HEIGHT) {
            ballY  = HEIGHT - BALL_SIZE;
            ballDY = -Math.abs(ballDY); // yukarı yönlendir
        }
 
        // Oyuncu raketine çarpma (sol taraf)
        if (ballX <= PADDLE_W + 20 &&
            ballY + BALL_SIZE >= playerY &&
            ballY <= playerY + PADDLE_H &&
            ballDX < 0) {
            ballDX = Math.abs(ballDX) * 1.05; // her çarpışta %5 hızlan
            ballDX = Math.min(ballDX, BALL_SPEED_MAX);
            // Rakete nereye çarptığına göre dikey açı değişir
            double relHit = (ballY + BALL_SIZE / 2.0 - playerY) / PADDLE_H; // 0–1
            ballDY = (relHit - 0.5) * 10;
        }
 
        // Bot raketine çarpma (sağ taraf)
        if (ballX + BALL_SIZE >= WIDTH - PADDLE_W - 20 &&
            ballY + BALL_SIZE >= botY &&
            ballY <= botY + PADDLE_H &&
            ballDX > 0) {
            ballDX = -Math.abs(ballDX) * 1.05;
            ballDX = Math.max(ballDX, -BALL_SPEED_MAX);
            double relHit = (ballY + BALL_SIZE / 2.0 - botY) / PADDLE_H;
            ballDY = (relHit - 0.5) * 10;
        }
    }
 
    // ── Sayı kontrolü ────────────────────────────────────────────────
    void checkScore() {
        if (ballX < 0) {          // top sol duvardan çıktı → bot kazandı
            botScore++;
            resetPositions();
        }
        if (ballX > WIDTH) {      // top sağ duvardan çıktı → oyuncu kazandı
            playerScore++;
            resetPositions();
        }
    }
 
    // ════════════════════════════════════════════════════════════════
    // ÇİZİM – her frame'de ekrana basılan görüntü
    // ════════════════════════════════════════════════════════════════
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Kenar yumuşatma (anti-aliasing)
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
 
        // Arka plan
        g2.setColor(bgColor);
        g2.fillRect(0, 0, WIDTH, HEIGHT);
            
        // Orta kesik çizgi
        g2.setColor(lineColor);
        for (int y = 0; y < HEIGHT; y += 30) {
            g2.fillRect(WIDTH / 2 - 2, y, 4, 18);
        }

 
        // Skor
        g2.setColor(textColor);
        g2.setFont(new Font("Arial", Font.PLAIN, 42));
        g2.drawString(String.valueOf(playerScore), WIDTH / 2 - 80, 60);
        g2.drawString(String.valueOf(botScore),    WIDTH / 2 + 45, 60);
 
        // Etiketler
        g2.setFont(new Font("Arial", Font.PLAIN, 13));
        g2.setColor(playerColor);
        g2.drawString("SEN", 30, 30);
        g2.setColor(botColor);
        g2.drawString("BOT", WIDTH - 65, 30);
 
        // Oyuncu raketi (yuvarlak köşeli dikdörtgen)
        g2.setColor(playerColor);
        g2.fillRoundRect(20, playerY, PADDLE_W, PADDLE_H, 0, 0);
 
        // Bot raketi
        g2.setColor(botColor);
        g2.fillRoundRect(WIDTH - 20 - PADDLE_W, botY, PADDLE_W, PADDLE_H, 0, 0);
 
        // Top (daire)
        g2.setColor(ballColor);
        g2.fillOval((int) ballX, (int) ballY, BALL_SIZE, BALL_SIZE);
 
        // Kontrol ipucu
        g2.setColor(new Color(100, 100, 140));
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.drawString("W / S  ile oyna", WIDTH / 2 - 60, HEIGHT - 12);
    }
 
    // ════════════════════════════════════════════════════════════════
    // KLAVYE OLAYLARI
    // ════════════════════════════════════════════════════════════════
    @Override public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) wPressed = true;
        if (e.getKeyCode() == KeyEvent.VK_S) sPressed = true;
    }
    @Override public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) wPressed = false;
        if (e.getKeyCode() == KeyEvent.VK_S) sPressed = false;
    }
    @Override public void keyTyped(KeyEvent e) {}
 
    // ── Yardımcı: değeri [min, max] aralığına sıkıştır ──────────────
    int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }
 
    // ════════════════════════════════════════════════════════════════
    // MAIN – pencereyi oluştur ve oyunu başlat
    // ════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        JFrame frame = new JFrame("Ping Pong");
        PINGPONG game = new PINGPONG();
        frame.add(game);
        frame.pack();                              // panelin tercih ettiği boyutu al
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);         // ekranın ortasında aç
        frame.setResizable(false);
        frame.setVisible(true);
    }
}
