import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

class moleBusterGame extends JFrame 
{
    JPanel moleGrid;
    JButton[][] moleButtons;
    int score = 0;
    static int highestScore = 0;
    JLabel scoreLabel, timeLabel;
    Timer moleTimer, gameTimer;
    int moleSpeed = 1500;
    int timeLeft = 10; 
    boolean gameStarted = false;
    boolean paused = false;
    int gridSize = 3; 
    Image moleImage;
    
    public moleBusterGame() 
    {
        setTitle("Mole Buster Game");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        loadMoleImage();
        showWelcomeScreen();
    }
    private void loadMoleImage() 
    {
        try {
            moleImage = ImageIO.read(new File("D:\\java project\\mole1.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    class MoleButton extends JButton 
    {
        @Override
        protected void paintComponent(Graphics g) 
        {
            super.paintComponent(g);
            if (getBackground() == Color.black && moleImage != null) 
            {
                g.drawImage(moleImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
    private void showWelcomeScreen() 
    {
        JPanel welcomePanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("<html><h1>Welcome to Mole Buster Game!</h1></html>", SwingConstants.CENTER);
        welcomePanel.add(welcomeLabel, BorderLayout.NORTH);

        JButton startButton = new JButton("Start Game");
        startButton.setFont(new Font("Arial", Font.BOLD, 20));
        startButton.addActionListener(new ActionListener() 
        {
            @Override
            public void actionPerformed(ActionEvent e) 
            {
                remove(welcomePanel);
                initializeGame();
            }
        });
        welcomePanel.add(startButton, BorderLayout.CENTER);
        add(welcomePanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
    private void initializeGame() 
    {
        scoreLabel = new JLabel("Score: 0");
        timeLabel = new JLabel("Time Left: 10 seconds");
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(scoreLabel, BorderLayout.WEST);
        topPanel.add(timeLabel, BorderLayout.EAST);
        JButton pauseButton = new JButton("Pause");
        pauseButton.addActionListener(new ActionListener() 
        {
            @Override
            public void actionPerformed(ActionEvent e) 
            {
                if (gameStarted) {
                    if (!paused) {
                        pauseGame();
                        pauseButton.setText("Resume");
                    } else {
                        resumeGame();
                        pauseButton.setText("Pause");
                    }
                }
            }
        });
        topPanel.add(pauseButton, BorderLayout.SOUTH);

        JButton endButton = new JButton("End");
        endButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                endGame();
            }
        });
        topPanel.add(endButton, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);
        initializeBoard(gridSize);
        startGame();
    }
    private void initializeBoard(int gridSize) 
    {
        if (moleGrid != null) {
            remove(moleGrid);
        }
        moleGrid = new JPanel(new GridLayout(gridSize, gridSize));
        moleButtons = new JButton[gridSize][gridSize];
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                MoleButton moleButton = new MoleButton();
                moleButton.setBackground(Color.LIGHT_GRAY);
                moleButton.setEnabled(false); 
                moleButton.addActionListener(new ActionListener() 
                {
                    @Override
                    public void actionPerformed(ActionEvent e) 
                    {
                        if (moleButton.getBackground() == Color.black) 
                        {
                            score += 10;
                            scoreLabel.setText("Score: " + score);
                            moleButton.setBackground(Color.LIGHT_GRAY);
                        }
                    }
                });
                moleButtons[i][j] = moleButton;
                moleGrid.add(moleButton);
            }
        }
        add(moleGrid, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
    public void startGame() 
    {
        gameStarted = true;
        score = 0;
        timeLeft = 30;
        scoreLabel.setText("Score: " + score);
        timeLabel.setText("Time Left: " + timeLeft + " seconds");
        moleTimer = new Timer(moleSpeed, new ActionListener() 
        {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRandomMole();
            }
        });
        moleTimer.start();
        gameTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                timeLabel.setText("Time Left: " + timeLeft + " seconds");

                if (timeLeft <= 0) {
                    endGame();
                }
            }
        });
        gameTimer.start();
    }
    private void showRandomMole() 
    {
        Random rand = new Random();
        int randomRow = rand.nextInt(gridSize);
        int randomCol = rand.nextInt(gridSize);
        for (int i = 0; i < gridSize; i++) 
        {
            for (int j = 0; j < gridSize; j++) 
            {
                moleButtons[i][j].setBackground(Color.LIGHT_GRAY);
                moleButtons[i][j].setEnabled(false);
            }
        }
        moleButtons[randomRow][randomCol].setBackground(Color.black);
        moleButtons[randomRow][randomCol].setEnabled(true);
    }
    private void endGame() {
        gameStarted = false;
        if (moleTimer != null) {
            moleTimer.stop();
        }
        if (gameTimer != null) {
            gameTimer.stop();
        }

        if (score > highestScore) {
            highestScore = score;
        }
        Object[] options = {"Home", "Restart", "Next Level"};
        int option = JOptionPane.showOptionDialog(this,
                "<html><h1>Congratulations!</h1><br>" +
                        "<h2>Your final score is: " + score + "</h2>" +
                        "<h2>Highest score: " + highestScore + "</h2></html>",
                "Game Over", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);
        if (option == JOptionPane.YES_OPTION) {
            showLevelSelectionDialog();
        } else if (option == JOptionPane.NO_OPTION) {
            startGame();
        } else if (option == JOptionPane.CANCEL_OPTION) {
            goToNextLevel();
        }
    }
    private void goToNextLevel() {
        if (gridSize == 3) {
            gridSize = 4; // Go to Level 2
            moleSpeed = 1000;
        } else if (gridSize == 4) {
            gridSize = 5; // Go to Level 3
            moleSpeed = 700;
        }
        initializeBoard(gridSize);
        startGame();
    }
    private void pauseGame() {
        paused = true;
        if (moleTimer != null) moleTimer.stop();
        if (gameTimer != null) gameTimer.stop();
    }
    private void resumeGame() {
        paused = false;
        if (moleTimer != null) moleTimer.start();
        if (gameTimer != null) gameTimer.start();
    }
    private void showLevelSelectionDialog() 
    {
        Object[] levels = {"Level 1", "Level 2", "Level 3"};
        int choice = JOptionPane.showOptionDialog(this, "Choose a level:", "Level Selection",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, levels, levels[0]);
        switch (choice) {
            case 0:
                gridSize = 3;
                moleSpeed = 1500;
                break;
            case 1:
                gridSize = 4;
                moleSpeed = 1000;
                break;
            case 2:
                gridSize = 5;
                moleSpeed = 700;
                break;
            default:
                return;
        }
        initializeBoard(gridSize);
        startGame();
    }
    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(new Runnable() 
        {
            @Override
            public void run() {
                new moleBusterGame().setVisible(true);
            }
        });
    }
}
